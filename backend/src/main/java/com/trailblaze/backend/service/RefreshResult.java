package com.trailblaze.backend.service;

import com.trailblaze.backend.entity.User;

public record RefreshResult(
        Status status,
        User user,
        String refreshToken
) {
    public enum Status {
        SUCCESS,
        INVALID,
        REUSE_DETECTED
    }

    public static RefreshResult success(User user, String refreshToken) {
        return new RefreshResult(Status.SUCCESS, user, refreshToken);
    }

    public static RefreshResult invalid() {
        return new RefreshResult(Status.INVALID, null, null);
    }

    public static RefreshResult reuseDetected() {
        return new RefreshResult(Status.REUSE_DETECTED, null, null);
    }
}