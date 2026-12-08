
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.ProjectRequest;
import com.trailblaze.backend.repository.ProjectLinkRepository;
import com.trailblaze.backend.repository.UserProjectRepository;
import com.trailblaze.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserProjectServiceTest {

    @Mock
    private UserProjectRepository projectRepository;

    @Mock
    private ProjectLinkRepository linkRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserProjectService service;

    @Test
    void shouldRejectEndDateBeforeStartDate() {
        ProjectRequest request = new ProjectRequest(
                "TrailBlaze",
                "Career guidance platform",
                "Developer",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2024, 1, 1),
                null
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.create(UUID.randomUUID(), request)
        );
    }

    @Test
    void shouldNotAllowAccessToAnotherUsersProject() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        when(projectRepository.findByProjectIdAndUserUserId(
                projectId, userId
        )).thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.getById(userId, projectId)
        );
    }
}
