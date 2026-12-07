
package com.trailblaze.backend.service;

import com.trailblaze.backend.dto.UserProfileRequest;
import com.trailblaze.backend.dto.UserProfileResponse;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserProfile;
import com.trailblaze.backend.repository.UserProfileRepository;
import com.trailblaze.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class UserProfileService {

    private final UserProfileRepository profileRepository;
    private final UserRepository userRepository;

    public UserProfileService(
            UserProfileRepository profileRepository,
            UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        UserProfile profile = profileRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User profile not found"
                ));

        return toResponse(profile);
    }

    @Transactional
    public UserProfileResponse updateProfile(
            UUID userId,
            UserProfileRequest request) {

        UserProfile profile = profileRepository.findByUserUserId(userId)
                .orElseGet(() -> createProfile(userId));

        profile.setFullName(request.fullName().trim());
        profile.setCurrentEducation(request.currentEducation().trim());
        profile.setFieldOfStudy(request.fieldOfStudy().trim());
        profile.setYearsOfExperience(request.yearsOfExperience());
        profile.setPresentRole(clean(request.presentRole()));
        profile.setTargetCareerRole(request.targetCareerRole().trim());
        profile.setCity(clean(request.city()));
        profile.setCountry(clean(request.country()));
        profile.setBio(clean(request.bio()));

        UserProfile savedProfile = profileRepository.saveAndFlush(profile);

        return toResponse(savedProfile);
    }

    private UserProfile createProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        UserProfile profile = new UserProfile();
        profile.setUser(user);

        return profile;
    }

    private UserProfileResponse toResponse(UserProfile profile) {
        boolean completed =
                hasText(profile.getFullName())
                && hasText(profile.getCurrentEducation())
                && hasText(profile.getFieldOfStudy())
                && profile.getYearsOfExperience() != null
                && hasText(profile.getTargetCareerRole());

        return new UserProfileResponse(
                profile.getProfileId(),
                profile.getUser().getEmail(),
                profile.getFullName(),
                profile.getCurrentEducation(),
                profile.getFieldOfStudy(),
                profile.getYearsOfExperience(),
                profile.getPresentRole(),
                profile.getTargetCareerRole(),
                profile.getCity(),
                profile.getCountry(),
                profile.getBio(),
                completed,
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
