package com.iosid.backend.dto;

import java.time.LocalDateTime;

public class AccessResponse {

    private boolean hasValidAccess;
    private LocalDateTime expiresAt;
    private Long remainingSeconds;

    public AccessResponse(boolean hasValidAccess, LocalDateTime expiresAt, Long remainingSeconds) {
        this.hasValidAccess = hasValidAccess;
        this.expiresAt = expiresAt;
        this.remainingSeconds = remainingSeconds;
    }

    public boolean isHasValidAccess() {
        return hasValidAccess;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public Long getRemainingSeconds() {
        return remainingSeconds;
    }
}
