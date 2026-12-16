
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.profile.AddUserSkillRequest;
import com.trailblaze.backend.dto.profile.UpdateUserSkillRequest;
import com.trailblaze.backend.dto.profile.UserSkillResponse;
import com.trailblaze.backend.security.UserPrincipal;
import com.trailblaze.backend.service.profile.UserSkillService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/me/skills")
public class UserSkillController {

    private final UserSkillService userSkillService;

    public UserSkillController(UserSkillService userSkillService) {
        this.userSkillService = userSkillService;
    }

    @GetMapping
    public ResponseEntity<List<UserSkillResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                userSkillService.getAll(principal.userId())
        );
    }

    @PostMapping
    public ResponseEntity<UserSkillResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddUserSkillRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userSkillService.create(principal.userId(), request));
    }

    @PutMapping("/{userSkillId}")
    public ResponseEntity<UserSkillResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID userSkillId,
            @Valid @RequestBody UpdateUserSkillRequest request) {

        return ResponseEntity.ok(
                userSkillService.update(
                        principal.userId(),
                        userSkillId,
                        request
                )
        );
    }

    @DeleteMapping("/{userSkillId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID userSkillId) {

        userSkillService.delete(principal.userId(), userSkillId);

        return ResponseEntity.noContent().build();
    }
}
