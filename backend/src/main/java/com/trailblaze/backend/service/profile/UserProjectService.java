
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.ProjectLinkRequest;
import com.trailblaze.backend.dto.profile.ProjectLinkResponse;
import com.trailblaze.backend.dto.profile.ProjectRequest;
import com.trailblaze.backend.dto.profile.ProjectResponse;
import com.trailblaze.backend.entity.ProjectLink;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserProject;
import com.trailblaze.backend.repository.ProjectLinkRepository;
import com.trailblaze.backend.repository.UserProjectRepository;
import com.trailblaze.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserProjectService {

    private final UserProjectRepository projectRepository;
    private final ProjectLinkRepository linkRepository;
    private final UserRepository userRepository;

    public UserProjectService(
            UserProjectRepository projectRepository,
            ProjectLinkRepository linkRepository,
            UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.linkRepository = linkRepository;
        this.userRepository = userRepository;
    }

    public ProjectResponse create(UUID userId, ProjectRequest request) {
        validateDates(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        UserProject project = new UserProject();
        project.setUser(user);
        applyRequest(project, request);

        UserProject savedProject = projectRepository.saveAndFlush(project);
        replaceLinks(savedProject, request.links());

        return toResponse(savedProject);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAll(UUID userId) {
        return projectRepository
                .findAllByUserUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getById(UUID userId, UUID projectId) {
        UserProject project = getOwnedProject(userId, projectId);
        return toResponse(project);
    }

    public ProjectResponse update(
            UUID userId, UUID projectId, ProjectRequest request) {

        validateDates(request);

        UserProject project = getOwnedProject(userId, projectId);
        applyRequest(project, request);

        UserProject savedProject = projectRepository.saveAndFlush(project);
        replaceLinks(savedProject, request.links());

        return toResponse(savedProject);
    }

    public void delete(UUID userId, UUID projectId) {
        UserProject project = getOwnedProject(userId, projectId);
        projectRepository.delete(project);
    }

    private UserProject getOwnedProject(UUID userId, UUID projectId) {
        return projectRepository
                .findByProjectIdAndUserUserId(projectId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));
    }

    private void validateDates(ProjectRequest request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project end date cannot be before start date");
        }
    }

    private void applyRequest(
            UserProject project, ProjectRequest request) {

        project.setTitle(request.title().trim());
        project.setDescription(clean(request.description()));
        project.setRole(clean(request.role()));
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
    }

    private void replaceLinks(
            UserProject project, List<ProjectLinkRequest> requests) {

        linkRepository.deleteAllByProjectProjectId(project.getProjectId());

        if (requests == null || requests.isEmpty()) {
            return;
        }

        List<ProjectLink> links = requests.stream()
                .map(request -> {
                    ProjectLink link = new ProjectLink();
                    link.setProject(project);
                    link.setLinkType(request.linkType());
                    link.setLabel(clean(request.label()));
                    link.setUrl(request.url().trim());
                    return link;
                })
                .toList();

        linkRepository.saveAll(links);
    }

    private ProjectResponse toResponse(UserProject project) {
        List<ProjectLinkResponse> links = linkRepository
                .findAllByProjectProjectId(project.getProjectId())
                .stream()
                .map(this::toLinkResponse)
                .toList();

        return new ProjectResponse(
                project.getProjectId(),
                project.getTitle(),
                project.getDescription(),
                project.getRole(),
                project.getStartDate(),
                project.getEndDate(),
                links,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    private ProjectLinkResponse toLinkResponse(ProjectLink link) {
        return new ProjectLinkResponse(
                link.getProjectLinkId(),
                link.getLinkType(),
                link.getLabel(),
                link.getUrl()
        );
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
