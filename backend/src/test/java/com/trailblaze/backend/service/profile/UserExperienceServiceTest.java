
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.ExperienceRequest;
import com.trailblaze.backend.repository.UserExperienceRepository;
import com.trailblaze.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class UserExperienceServiceTest {

    @Mock
    private UserExperienceRepository experienceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserExperienceService service;

    @Test
    void shouldRejectEndDateBeforeStartDate() {
        ExperienceRequest request = new ExperienceRequest(
                "Company",
                "Developer",
                "FULL_TIME",
                "India",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2024, 1, 1),
                false,
                null
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.create(UUID.randomUUID(), request)
        );
    }

    @Test
    void shouldRejectEndDateForCurrentEmployment() {
        ExperienceRequest request = new ExperienceRequest(
                "Company",
                "Developer",
                "FULL_TIME",
                "India",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                true,
                null
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.create(UUID.randomUUID(), request)
        );
    }
}
