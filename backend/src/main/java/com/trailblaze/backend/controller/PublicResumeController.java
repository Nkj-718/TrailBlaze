package com.trailblaze.backend.controller;

import com.trailblaze.backend.service.resume.UserResumeService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/resumes")
public class PublicResumeController {

    private final UserResumeService userResumeService;

    public PublicResumeController(UserResumeService userResumeService) {
        this.userResumeService = userResumeService;
    }

    @GetMapping("/{resumeId}/file")
    public ResponseEntity<Resource> getSignedResumeFile(
            @PathVariable UUID resumeId,
            @RequestParam(required = false) String token) {

        UserResumeService.StoredResumeFile storedFile =
                userResumeService.getParserResumeFile(resumeId, token);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(storedFile.resume().getFileSizeBytes())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(storedFile.resume().getOriginalFilename(),
                                        StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .body(new FileSystemResource(storedFile.path()));
    }
}
