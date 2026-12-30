
package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserResume;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.dto.resume.ResumeUploadResponse;
import com.trailblaze.backend.dto.resume.ResumeParserAccessResponse;
import com.trailblaze.backend.dto.resume.ResumeParseResponse;
import com.trailblaze.backend.repository.UserResumeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.List;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class UserResumeService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final UserResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ResumeStorageService storageService;
    private final SignedResumeUrlService signedResumeUrlService;

    public UserResumeService(
            UserResumeRepository resumeRepository,
            UserRepository userRepository,
            ResumeStorageService storageService,
            SignedResumeUrlService signedResumeUrlService) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.signedResumeUrlService = signedResumeUrlService;
    }

    public ResumeUploadResponse upload(
            UUID userId,
            MultipartFile file,
            String requestedTitle,
            boolean makePrimary) {

        validateFile(file);

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String fileType = extension.toUpperCase(Locale.ROOT);

        String mimeType = switch (extension) {
            case "pdf" -> "application/pdf";
            case "doc" -> "application/msword";
            case "docx" ->
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unsupported file format");
        };

        try {
            if (!storageService.hasValidSignature(file, extension)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "File content does not match its extension");
            }

            User user = userRepository.findByIdForUpdate(userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "User not found"));

            String checksum = calculateChecksum(file);

            String storageKey = storageService.store(file, extension);

            try {
                if (makePrimary) {
                    resumeRepository.findAllByUserUserIdOrderByUploadedAtDesc(userId)
                            .forEach(resume -> resume.setPrimary(false));
                }

                UserResume resume = new UserResume();
                resume.setUser(user);
                resume.setTitle(resolveTitle(requestedTitle, originalFilename));
                resume.setOriginalFilename(originalFilename);
                resume.setStorageKey(storageKey);
                resume.setFileType(fileType);
                resume.setMimeType(mimeType);
                resume.setFileSizeBytes(file.getSize());
                resume.setChecksumSha256(checksum);
                resume.setStatus("UPLOADED");
                resume.setPrimary(
                        makePrimary
                                || !resumeRepository.existsByUserUserIdAndPrimaryTrue(userId)
                );

                UserResume savedResume = resumeRepository.save(resume);
                return toResponse(savedResume);

            } catch (RuntimeException exception) {
                storageService.delete(storageKey);
                throw exception;
            }

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to store resume file",
                    exception);
        }
    }

    @Transactional(readOnly = true)
    public List<ResumeUploadResponse> getAllResumes(UUID userId) {
        return resumeRepository
                .findAllByUserUserIdOrderByUploadedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StoredResumeFile getResumeFile(UUID userId, UUID resumeId) {
        UserResume resume = resumeRepository
                .findByResumeIdAndUserUserId(resumeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));

        try {
            return new StoredResumeFile(resume, storageService.load(resume.getStorageKey()));
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Stored resume file not found", exception);
        }
    }

    @Transactional(readOnly = true)
    public ResumeParserAccessResponse createParserAccess(UUID userId, UUID resumeId) {
        UserResume resume = resumeRepository
                .findByResumeIdAndUserUserId(resumeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));

        ensurePdf(resume);
        ensureStoredFileExists(resume);

        SignedResumeUrlService.SignedResumeAccess access =
                signedResumeUrlService.createParserAccess(resumeId);
        return new ResumeParserAccessResponse(access.url(), access.expiresAt());
    }

    @Transactional(readOnly = true)
    public StoredResumeFile getParserResumeFile(UUID resumeId, String token) {
        signedResumeUrlService.validateParserAccess(token, resumeId);

        UserResume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));
        ensurePdf(resume);

        return loadStoredFile(resume);
    }

    @Transactional(readOnly = true)
    public void validateParserResume(UUID userId, UUID resumeId) {
        UserResume resume = resumeRepository
                .findByResumeIdAndUserUserId(resumeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));
        ensurePdf(resume);
    }

    public Optional<ResumeParseResponse> claimParsing(UUID userId, UUID resumeId) {
        UserResume resume = resumeRepository
                .findByResumeIdAndUserUserId(resumeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));
        ensurePdf(resume);

        if ("PARSED".equals(resume.getStatus())) {
            return Optional.of(toParseResponse(resume));
        }

        int claimed = resumeRepository.claimForParsing(resumeId, userId);
        if (claimed == 1) {
            return Optional.empty();
        }

        UserResume current = resumeRepository
                .findByResumeIdAndUserUserId(resumeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));
        if ("PARSED".equals(current.getStatus())) {
            return Optional.of(toParseResponse(current));
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Resume parsing is already in progress or the resume cannot be parsed in its current state");
    }

    public ResumeParseResponse completeParsing(
            UUID resumeId,
            Map<String, Object> parsedData) {
        UserResume resume = resumeRepository.findByResumeIdForUpdate(resumeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));
        if (!"PROCESSING".equals(resume.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Resume is no longer in the processing state");
        }

        Map<String, Object> completeResponse = new LinkedHashMap<>(parsedData);
        resume.setParsedData(completeResponse);
        Object extractedText = completeResponse.get("extracted_text");
        resume.setExtractedText(
                extractedText instanceof String text ? text : null);
        resume.setParsedAt(Instant.now());
        resume.setStatus("PARSED");

        return toParseResponse(resumeRepository.saveAndFlush(resume));
    }

    public void markParsingFailed(UUID resumeId) {
        resumeRepository.markParsingFailed(resumeId);
    }

    public ResumeUploadResponse makePrimary(UUID userId, UUID resumeId) {
        userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        UserResume selected = resumeRepository
                .findByResumeIdAndUserUserId(resumeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));

        if (!selected.isPrimary()) {
            List<UserResume> resumes =
                    resumeRepository.findAllByUserUserIdOrderByUploadedAtDesc(userId);
            resumes.stream()
                    .filter(UserResume::isPrimary)
                    .forEach(resume -> resume.setPrimary(false));
            resumeRepository.saveAllAndFlush(resumes);

            selected.setPrimary(true);
            selected = resumeRepository.saveAndFlush(selected);
        }

        return toResponse(selected);
    }
    
    public void deleteResume(UUID userId, UUID resumeId) {
        userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        UserResume resume = resumeRepository
                .findByResumeIdAndUserUserId(resumeId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));
    
        boolean wasPrimary = resume.isPrimary();
    
        try {
            storageService.delete(resume.getStorageKey());
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to delete resume file",
                    exception);
        }
    
        resumeRepository.delete(resume);
    
        // Promote the newest remaining resume if the primary was deleted.
        if (wasPrimary) {
            List<UserResume> remainingResumes =
                    resumeRepository.findAllByUserUserIdOrderByUploadedAtDesc(userId);
    
            if (!remainingResumes.isEmpty()) {
                UserResume newPrimary = remainingResumes.get(0);
                newPrimary.setPrimary(true);
                resumeRepository.save(newPrimary);
            }
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select a resume file");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Resume file must not exceed 5 MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()
                || filename.contains("/") || filename.contains("\\")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid filename");
        }

        if (filename.length() > 255) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Filename must not exceed 255 characters");
    }

        String extension = getExtension(filename);

        if (!extension.equals("pdf")
                && !extension.equals("doc")
                && !extension.equals("docx")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF, DOC and DOCX files are supported");
        }
    }

    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');

        if (lastDot < 0 || lastDot == filename.length() - 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File extension is missing");
        }

        return filename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
    }

    private String resolveTitle(String requestedTitle, String filename) {
        if (requestedTitle != null && !requestedTitle.isBlank()) {
            String title = requestedTitle.trim();

            if (title.length() > 180) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Resume title must not exceed 180 characters");
            }

            return title;
        }

        String title = filename.substring(0, filename.lastIndexOf('.'));

        if (title.length() > 180) {
            title = title.substring(0, 180);
        }

        return title;
    }

    private String calculateChecksum(MultipartFile file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];

            try (var inputStream = file.getInputStream()) {
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            return HexFormat.of().formatHex(digest.digest());

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", exception);
        }
    }

    private ResumeUploadResponse toResponse(UserResume resume) {
        return new ResumeUploadResponse(
                resume.getResumeId(),
                resume.getTitle(),
                resume.getOriginalFilename(),
                resume.getFileType(),
                resume.getMimeType(),
                resume.getFileSizeBytes(),
                resume.getChecksumSha256(),
                resume.getStatus(),
                resume.isPrimary(),
                resume.getUploadedAt()
        );
    }

    private ResumeParseResponse toParseResponse(UserResume resume) {
        return new ResumeParseResponse(
                resume.getResumeId(),
                resume.getStatus(),
                resume.getParsedAt(),
                resume.getParsedData());
    }

    private void ensurePdf(UserResume resume) {
        if (!"PDF".equalsIgnoreCase(resume.getFileType())) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Parser access is available for PDF resumes only");
        }
    }

    private void ensureStoredFileExists(UserResume resume) {
        try {
            storageService.load(resume.getStorageKey());
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Stored resume file not found", exception);
        }
    }

    private StoredResumeFile loadStoredFile(UserResume resume) {
        try {
            return new StoredResumeFile(resume, storageService.load(resume.getStorageKey()));
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Stored resume file not found", exception);
        }
    }

    public record StoredResumeFile(UserResume resume, Path path) {}
}
