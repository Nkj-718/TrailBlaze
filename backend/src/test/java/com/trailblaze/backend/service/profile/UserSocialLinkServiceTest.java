
package com.trailblaze.backend.service.profile;

import com.trailblaze.backend.dto.profile.SocialLinkRequest;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.repository.UserSocialLinkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserSocialLinkServiceTest {

    @Mock
    private UserSocialLinkRepository socialLinkRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserSocialLinkService service;

    @Test
    void shouldRejectDuplicatePlatform() {
        UUID userId = UUID.randomUUID();

        SocialLinkRequest request = new SocialLinkRequest(
                "GITHUB",
                "https://github.com/example"
        );

        when(socialLinkRepository.existsByUserUserIdAndPlatform(
                userId, "GITHUB"
        )).thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> service.create(userId, request)
        );
    }

    @Test
    void shouldRejectUpdateOfAnotherUsersSocialLink() {
        UUID userId = UUID.randomUUID();
        UUID linkId = UUID.randomUUID();

        SocialLinkRequest request = new SocialLinkRequest(
                "LINKEDIN",
                "https://linkedin.com/in/example"
        );

        when(socialLinkRepository.findBySocialLinkIdAndUserUserId(
                linkId, userId
        )).thenReturn(java.util.Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.update(userId, linkId, request)
        );
    }
}
