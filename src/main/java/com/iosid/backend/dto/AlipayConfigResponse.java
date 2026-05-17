package com.iosid.backend.dto;

import java.time.LocalDateTime;

public class AlipayConfigResponse {

    private String appId;
    private boolean hasAppPrivateKey;
    private boolean hasAlipayPublicKey;
    private String gatewayUrl;
    private String notifyUrl;
    private String signType;
    private Boolean enabled;
    private Boolean sandbox;
    private LocalDateTime updatedAt;

    public AlipayConfigResponse(String appId, boolean hasAppPrivateKey, boolean hasAlipayPublicKey, String gatewayUrl, String notifyUrl, String signType, Boolean enabled, Boolean sandbox, LocalDateTime updatedAt) {
        this.appId = appId;
        this.hasAppPrivateKey = hasAppPrivateKey;
        this.hasAlipayPublicKey = hasAlipayPublicKey;
        this.gatewayUrl = gatewayUrl;
        this.notifyUrl = notifyUrl;
        this.signType = signType;
        this.enabled = enabled;
        this.sandbox = sandbox;
        this.updatedAt = updatedAt;
    }

    public String getAppId() {
        return appId;
    }

    public boolean isHasAppPrivateKey() {
        return hasAppPrivateKey;
    }

    public boolean isHasAlipayPublicKey() {
        return hasAlipayPublicKey;
    }

    public String getGatewayUrl() {
        return gatewayUrl;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public String getSignType() {
        return signType;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public Boolean getSandbox() {
        return sandbox;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
