
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.EducationRequest;
import com.trailblaze.backend.repository.UserEducationRepository;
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
class UserEducationServiceTest {

    @Mock
    private UserEducationRepository educationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserEducationService service;

    @Test
    void shouldRejectEndDateBeforeStartDate() {
        EducationRequest request = new EducationRequest(
                "University",
                "Bachelor's Degree",
                "Computer Science",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2024, 1, 1),
                false,
                null,
                null
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.create(UUID.randomUUID(), request)
        );
    }

    @Test
    void shouldRejectEndDateForCurrentEducation() {
        EducationRequest request = new EducationRequest(
                "University",
                "Bachelor's Degree",
                "Computer Science",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                true,
                null,
                null
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.create(UUID.randomUUID(), request)
        );
    }
}
