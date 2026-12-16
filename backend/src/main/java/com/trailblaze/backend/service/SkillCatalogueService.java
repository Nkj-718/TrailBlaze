
package com.trailblaze.backend.service;

import com.trailblaze.backend.dto.catalogue.*;
import com.trailblaze.backend.entity.Skill;
import com.trailblaze.backend.repository.CareerSkillRepository;
import com.trailblaze.backend.repository.SkillRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SkillCatalogueService {

    private final SkillRepository skillRepository;
    private final CareerSkillRepository careerSkillRepository;

    public SkillCatalogueService(
            SkillRepository skillRepository,
            CareerSkillRepository careerSkillRepository) {
        this.skillRepository = skillRepository;
        this.careerSkillRepository = careerSkillRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<SkillResponse> getSkills(
            String search, String category, int page, int size) {

        Page<Skill> result = skillRepository.searchActive(
                clean(search),
                clean(category),
                PageRequest.of(
                        Math.max(0, page),
                        Math.min(Math.max(1, size), 100),
                        Sort.by(Sort.Direction.ASC, "name")
                )
        );

        return PageResponse.from(result.map(this::toSkillResponse));
    }

    @Transactional(readOnly = true)
    public SkillDetailResponse getSkill(String slug) {

        Skill skill = skillRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Skill not found"
                ));

        List<CareerResponse> relatedCareers =
                careerSkillRepository.findBySkillSkillId(skill.getSkillId())
                        .stream()
                        .map(mapping -> mapping.getCareerRole())
                        .filter(career -> career.isActive())
                        .distinct()
                        .sorted((a, b) ->
                                a.getName().compareToIgnoreCase(b.getName()))
                        .map(career -> new CareerResponse(
                                career.getCareerRoleId(),
                                career.getName(),
                                career.getSlug(),
                                career.getCategory(),
                                career.getDescription()
                        ))
                        .toList();

        return new SkillDetailResponse(
                skill.getSkillId(),
                skill.getName(),
                skill.getSlug(),
                skill.getCategory(),
                skill.getDescription(),
                relatedCareers
        );
    }

    private SkillResponse toSkillResponse(Skill skill) {
        return new SkillResponse(
                skill.getSkillId(),
                skill.getName(),
                skill.getSlug(),
                skill.getCategory(),
                skill.getDescription()
        );
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
