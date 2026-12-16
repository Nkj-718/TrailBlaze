
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.catalogue.PageResponse;
import com.trailblaze.backend.dto.catalogue.SkillDetailResponse;
import com.trailblaze.backend.dto.catalogue.SkillResponse;
import com.trailblaze.backend.service.SkillCatalogueService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillCatalogueService skillService;

    public SkillController(SkillCatalogueService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<SkillResponse>> getSkills(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        return ResponseEntity.ok(
                skillService.getSkills(search, category, page, size)
        );
    }

    @GetMapping("/{slug}")
    public ResponseEntity<SkillDetailResponse> getSkill(
            @PathVariable String slug) {

        return ResponseEntity.ok(skillService.getSkill(slug));
    }
}
