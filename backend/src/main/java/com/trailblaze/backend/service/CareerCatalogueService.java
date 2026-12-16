
package com.trailblaze.backend.service;

import com.trailblaze.backend.dto.catalogue.*;
import com.trailblaze.backend.entity.CareerRole;
import com.trailblaze.backend.entity.CareerSkill;
import com.trailblaze.backend.repository.CareerRoleRepository;
import com.trailblaze.backend.repository.CareerSkillRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class CareerCatalogueService {

    private final CareerRoleRepository careerRepository;
    private final CareerSkillRepository careerSkillRepository;

    public CareerCatalogueService(
            CareerRoleRepository careerRepository,
            CareerSkillRepository careerSkillRepository) {
        this.careerRepository = careerRepository;
        this.careerSkillRepository = careerSkillRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CareerResponse> getCareers(
            String search, String category, int page, int size) {

        Page<CareerRole> result = careerRepository.searchActive(
                clean(search),
                clean(category),
                PageRequest.of(
                        Math.max(0, page),
                        Math.min(Math.max(1, size), 100),
                        Sort.by(Sort.Direction.ASC, "name")
                )
        );

        return PageResponse.from(result.map(this::toCareerResponse));
    }

    @Transactional(readOnly = true)
    public CareerDetailResponse getCareer(String slug) {

        CareerRole career = careerRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Career not found"
                ));

    List<CareerSkillResponse> skills =
            careerSkillRepository
                    .findByCareerRoleCareerRoleId(career.getCareerRoleId())
                    .stream()
                    .filter(cs -> cs.getSkill().isActive())
                    .sorted(
                            Comparator.comparingInt(
                                    (CareerSkill cs) -> importanceOrder(cs.getImportance())
                            ).thenComparing(
                                    cs -> cs.getSkill().getName(),
                                    String.CASE_INSENSITIVE_ORDER
                            )
                    )
                    .map(this::toCareerSkillResponse)
                    .toList();

        return new CareerDetailResponse(
                career.getCareerRoleId(),
                career.getName(),
                career.getSlug(),
                career.getCategory(),
                career.getDescription(),
                skills
        );
    }

    private CareerResponse toCareerResponse(CareerRole career) {
        return new CareerResponse(
                career.getCareerRoleId(),
                career.getName(),
                career.getSlug(),
                career.getCategory(),
                career.getDescription()
        );
    }

    private CareerSkillResponse toCareerSkillResponse(CareerSkill mapping) {
        return new CareerSkillResponse(
                mapping.getSkill().getSkillId(),
                mapping.getSkill().getName(),
                mapping.getSkill().getSlug(),
                mapping.getSkill().getCategory(),
                mapping.getImportance(),
                mapping.getWeight(),
                mapping.getRationale()
        );
    }

    private int importanceOrder(String importance) {
        return switch (importance) {
            case "REQUIRED" -> 0;
            case "IMPORTANT" -> 1;
            default -> 2;
        };
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
