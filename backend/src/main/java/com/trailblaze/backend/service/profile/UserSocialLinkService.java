
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.SocialLinkRequest;
import com.trailblaze.backend.dto.profile.SocialLinkResponse;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserSocialLink;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.repository.UserSocialLinkRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class UserSocialLinkService {

    private final UserSocialLinkRepository socialLinkRepository;
    private final UserRepository userRepository;

    public UserSocialLinkService(
            UserSocialLinkRepository socialLinkRepository,
            UserRepository userRepository) {
        this.socialLinkRepository = socialLinkRepository;
        this.userRepository = userRepository;
    }

    public SocialLinkResponse create(UUID userId, SocialLinkRequest request) {
        String platform = normalizePlatform(request.platform());
        ensurePlatformAvailable(userId, platform);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        UserSocialLink socialLink = new UserSocialLink();
        socialLink.setUser(user);
        socialLink.setPlatform(platform);
        socialLink.setProfileUrl(request.profileUrl().trim());

        try {
            return toResponse(socialLinkRepository.saveAndFlush(socialLink));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A profile for this platform already exists");
        }
    }

    @Transactional(readOnly = true)
    public List<SocialLinkResponse> getAll(UUID userId) {
        return socialLinkRepository
                .findAllByUserUserIdOrderByPlatformAsc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SocialLinkResponse update(
            UUID userId, UUID linkId, SocialLinkRequest request) {

        String platform = normalizePlatform(request.platform());

        UserSocialLink socialLink = socialLinkRepository
                .findBySocialLinkIdAndUserUserId(linkId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Social link not found"));

        if (socialLinkRepository
                .existsByUserUserIdAndPlatformAndSocialLinkIdNot(
                        userId, platform, linkId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A profile for this platform already exists");
        }

        socialLink.setPlatform(platform);
        socialLink.setProfileUrl(request.profileUrl().trim());

        try {
            return toResponse(socialLinkRepository.saveAndFlush(socialLink));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A profile for this platform already exists");
        }
    }

    public void delete(UUID userId, UUID linkId) {
        UserSocialLink socialLink = socialLinkRepository
                .findBySocialLinkIdAndUserUserId(linkId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Social link not found"));

        socialLinkRepository.delete(socialLink);
    }

    private void ensurePlatformAvailable(UUID userId, String platform) {
        if (socialLinkRepository.existsByUserUserIdAndPlatform(
                userId, platform)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A profile for this platform already exists");
        }
    }

    private String normalizePlatform(String platform) {
        return platform.trim().toUpperCase(Locale.ROOT);
    }

    private SocialLinkResponse toResponse(UserSocialLink socialLink) {
        return new SocialLinkResponse(
                socialLink.getSocialLinkId(),
                socialLink.getPlatform(),
                socialLink.getProfileUrl(),
                socialLink.getCreatedAt(),
                socialLink.getUpdatedAt()
        );
    }
}
