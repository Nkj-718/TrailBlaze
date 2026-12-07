
package com.trailblaze.backend.service;

import com.trailblaze.backend.dto.LoginRequest;
import com.trailblaze.backend.dto.LoginResponse;
import com.trailblaze.backend.dto.RegisterRequest;
import com.trailblaze.backend.dto.RegisterResponse;
import com.trailblaze.backend.entity.User;
import com.trailblaze.backend.entity.UserProfile;
import com.trailblaze.backend.enums.AccountStatus;
import com.trailblaze.backend.repository.UserProfileRepository;
import com.trailblaze.backend.repository.UserRepository;
import com.trailblaze.backend.dto.RefreshTokenResponse;
import com.trailblaze.backend.service.RefreshResult;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            UserRepository userRepository,
            UserProfileRepository userProfileRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {

        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        String fullName = request.fullName().trim();

        if (fullName.length() < 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name must contain at least 2 characters"
            );
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds the maximum supported length"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(savedUser);
        profile.setFullName(fullName);

        userProfileRepository.save(profile);

        return new RegisterResponse(
                savedUser.getUserId(),
                savedUser.getEmail(),
                profile.getFullName(),
                savedUser.getCreatedAt()
        );
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String accessToken = jwtService.generateAccessToken(user.getUserId());

        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new LoginResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                refreshToken,
                refreshTokenService.getRefreshTokenExpirationSeconds()
        );
    }

        @Transactional
        public RefreshTokenResponse refresh(String rawRefreshToken) {

            RefreshResult result =
                    refreshTokenService.rotateRefreshToken(rawRefreshToken);

            if (result.status() == RefreshResult.Status.INVALID) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid or expired refresh token"
                );
            }

            if (result.status() == RefreshResult.Status.REUSE_DETECTED) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Refresh token reuse detected. Please log in again."
                );
            }

            String accessToken = jwtService.generateAccessToken(
                    result.user().getUserId()
            );

            return new RefreshTokenResponse(
                    accessToken,
                    "Bearer",
                    jwtService.getAccessTokenExpirationSeconds(),
                    result.refreshToken(),
                    refreshTokenService.getRefreshTokenExpirationSeconds()
            );
        }

        public void logout(String rawRefreshToken) {
                refreshTokenService.revokeRefreshToken(rawRefreshToken);
        }
}
