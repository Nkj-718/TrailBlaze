
package com.trailblaze.backend.service;

import com.trailblaze.backend.dto.RegisterRequest;
import com.trailblaze.backend.dto.RegisterResponse;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserProfile;
import com.trailblaze.backend.repository.UserProfileRepository;
import com.trailblaze.backend.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            UserProfileRepository userProfileRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "An account with this email already exists"
            );
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(
            passwordEncoder.encode(request.password())
        );

        User savedUser = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(savedUser);
        profile.setFullName(request.fullName().trim());

        userProfileRepository.save(profile);

        return new RegisterResponse(
            savedUser.getUserId(),
            savedUser.getEmail(),
            profile.getFullName(),
            savedUser.getCreatedAt()
        );
    }
}
