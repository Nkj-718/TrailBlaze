package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.resume.ResumeUploadResponse;
import com.trailblaze.backend.dto.resume.ResumeParserAccessResponse;
import com.trailblaze.backend.dto.resume.ResumeParseResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.resume.UserResumeService;
import com.trailblaze.backend.service.resume.ResumeParsingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/users/me/resumes")
public class ResumeController {

    private final UserResumeService userResumeService;
    private final ResumeParsingService resumeParsingService;

    public ResumeController(
            UserResumeService userResumeService,
            ResumeParsingService resumeParsingService) {
        this.userResumeService = userResumeService;
        this.resumeParsingService = resumeParsingService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ResumeUploadResponse> uploadResume(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "false") boolean makePrimary) {

        ResumeUploadResponse response = userResumeService.upload(
                principal.userId(), file, title, makePrimary);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ResumeUploadResponse>> getAllResumes(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                userResumeService.getAllResumes(principal.userId()));
    }

    @PostMapping("/{resumeId}/parser-access")
    public ResponseEntity<ResumeParserAccessResponse> createParserAccess(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID resumeId) {

        return ResponseEntity.ok(
                userResumeService.createParserAccess(principal.userId(), resumeId));
    }

    @PostMapping("/{resumeId}/parse")
    public ResponseEntity<ResumeParseResponse> parseResume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID resumeId) {

        return ResponseEntity.ok(
                resumeParsingService.parse(principal.userId(), resumeId));
    }

    @GetMapping("/{resumeId}/file")
    public ResponseEntity<Resource> getResumeFile(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID resumeId) {

        UserResumeService.StoredResumeFile storedFile =
                userResumeService.getResumeFile(principal.userId(), resumeId);
        var resume = storedFile.resume();
        boolean inline = "PDF".equalsIgnoreCase(resume.getFileType());
        ContentDisposition disposition = ContentDisposition
                .builder(inline ? "inline" : "attachment")
                .filename(resume.getOriginalFilename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(resume.getMimeType()))
                .contentLength(resume.getFileSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .body(new FileSystemResource(storedFile.path()));
    }

    @PutMapping("/{resumeId}/primary")
    public ResponseEntity<ResumeUploadResponse> makePrimary(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID resumeId) {

        return ResponseEntity.ok(
                userResumeService.makePrimary(principal.userId(), resumeId));
    }

    @DeleteMapping("/{resumeId}")
    public ResponseEntity<Void> deleteResume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID resumeId) {

        userResumeService.deleteResume(principal.userId(), resumeId);

        return ResponseEntity.noContent().build();
    }
}
