package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.config.ResumeSignedUrlProperties;
import com.trailblaze.backend.config.ResumeStorageProperties;
import com.trailblaze.backend.entity.UserResume;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.repository.UserResumeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResumeParserAccessServiceTest {

    private static final String SECRET = "test-only-signing-secret-at-least-32-bytes";

    @TempDir
    Path storageDirectory;

    @Test
    void signedAccessReturnsOnlyTheRequestedPdf() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID resumeId = UUID.randomUUID();
        byte[] pdfBytes = "%PDF-1.7 test".getBytes();
        Files.write(storageDirectory.resolve("selected.pdf"), pdfBytes);

        UserResume resume = resume("selected.pdf", "PDF");
        UserResumeRepository repository = mock(UserResumeRepository.class);
        when(repository.findByResumeIdAndUserUserId(resumeId, userId))
                .thenReturn(Optional.of(resume));
        when(repository.findById(resumeId)).thenReturn(Optional.of(resume));

        UserResumeService service = service(repository);
        String url = service.createParserAccess(userId, resumeId).url();
        String token = URI.create(url).getRawQuery().substring("token=".length());
        UserResumeService.StoredResumeFile result =
                service.getParserResumeFile(resumeId, token);

        assertArrayEquals(pdfBytes, Files.readAllBytes(result.path()));
    }

    @Test
    void nonPdfCannotReceiveParserAccess() {
        UUID userId = UUID.randomUUID();
        UUID resumeId = UUID.randomUUID();
        UserResume resume = resume("selected.docx", "DOCX");
        UserResumeRepository repository = mock(UserResumeRepository.class);
        when(repository.findByResumeIdAndUserUserId(resumeId, userId))
                .thenReturn(Optional.of(resume));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service(repository).createParserAccess(userId, resumeId));

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, exception.getStatusCode());
    }

    @Test
    void anotherUserCannotReceiveParserAccessForResume() {
        UUID resumeId = UUID.randomUUID();
        UserResumeRepository repository = mock(UserResumeRepository.class);
        UUID userId = UUID.randomUUID();
        when(repository.findByResumeIdAndUserUserId(resumeId, userId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service(repository).createParserAccess(userId, resumeId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    private UserResumeService service(UserResumeRepository repository) {
        UserRepository userRepository = mock(UserRepository.class);
        ResumeStorageService storageService = new ResumeStorageService(
                new ResumeStorageProperties(storageDirectory.toString()));
        SignedResumeUrlService signedUrlService = new SignedResumeUrlService(
                new ResumeSignedUrlProperties("https://trailblaze.example", SECRET, 300),
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
        return new UserResumeService(
                repository, userRepository, storageService, signedUrlService);
    }

    private UserResume resume(String storageKey, String fileType) {
        UserResume resume = new UserResume();
        resume.setStorageKey(storageKey);
        resume.setFileType(fileType);
        resume.setMimeType("application/pdf");
        resume.setOriginalFilename(storageKey);
        resume.setFileSizeBytes(13);
        return resume;
    }
}
