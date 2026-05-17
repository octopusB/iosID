package com.iosid.backend.dto;

import java.time.LocalDateTime;

public class AppleAccountResponse {

    private Long id;
    private String emailMasked;
    private String region;
    private String status;
    private String tag;
    private LocalDateTime lastCheckedAt;

    public AppleAccountResponse(Long id, String emailMasked, String region, String status, String tag, LocalDateTime lastCheckedAt) {
        this.id = id;
        this.emailMasked = emailMasked;
        this.region = region;
        this.status = status;
        this.tag = tag;
        this.lastCheckedAt = lastCheckedAt;
    }

    public Long getId() {
        return id;
    }

    public String getEmailMasked() {
        return emailMasked;
    }

    public String getRegion() {
        return region;
    }

    public String getStatus() {
        return status;
    }

    public String getTag() {
        return tag;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }
}
