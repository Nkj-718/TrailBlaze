
package com.trailblaze.backend.controller;

import com.trailblaze.backend.dto.catalogue.CareerDetailResponse;
import com.trailblaze.backend.dto.catalogue.CareerResponse;
import com.trailblaze.backend.dto.catalogue.PageResponse;
import com.trailblaze.backend.service.CareerCatalogueService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/careers")
public class CareerController {

    private final CareerCatalogueService careerService;

    public CareerController(CareerCatalogueService careerService) {
        this.careerService = careerService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<CareerResponse>> getCareers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        return ResponseEntity.ok(
                careerService.getCareers(search, category, page, size)
        );
    }

    @GetMapping("/{slug}")
    public ResponseEntity<CareerDetailResponse> getCareer(
            @PathVariable String slug) {

        return ResponseEntity.ok(careerService.getCareer(slug));
    }
}
