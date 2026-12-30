package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.resume.ResumeUploadResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.resume.UserResumeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/me/resumes")
public class ResumeController {

    private final UserResumeService userResumeService;

    public ResumeController(UserResumeService userResumeService) {
        this.userResumeService = userResumeService;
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

    @DeleteMapping("/{resumeId}")
    public ResponseEntity<Void> deleteResume(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID resumeId) {

        userResumeService.deleteResume(principal.userId(), resumeId);

        return ResponseEntity.noContent().build();
    }
}