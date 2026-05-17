package com.iosid.backend.service;

import com.iosid.backend.common.BusinessException;
import com.iosid.backend.dto.AlipayConfigRequest;
import com.iosid.backend.dto.AlipayConfigResponse;
import com.iosid.backend.model.AlipayConfig;
import com.iosid.backend.repository.AlipayConfigRepository;
import com.iosid.backend.security.AesCredentialCipher;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AlipayConfigService {

    public static final String PROD_GATEWAY = "https://openapi.alipay.com/gateway.do";
    public static final String SANDBOX_GATEWAY = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";

    private final AlipayConfigRepository alipayConfigRepository;
    private final AesCredentialCipher credentialCipher;

    public AlipayConfigService(AlipayConfigRepository alipayConfigRepository, AesCredentialCipher credentialCipher) {
        this.alipayConfigRepository = alipayConfigRepository;
        this.credentialCipher = credentialCipher;
    }

    public AlipayConfigResponse currentResponse() {
        return toResponse(getOrCreate());
    }

    public AlipayConfig currentRequired() {
        AlipayConfig config = getOrCreate();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new BusinessException("支付宝当面付未启用");
        }
        if (!StringUtils.hasText(config.getAppId())
                || !StringUtils.hasText(config.getAppPrivateKeyEncrypted())
                || !StringUtils.hasText(config.getAlipayPublicKey())) {
            throw new BusinessException("支付宝配置不完整");
        }
        return config;
    }

    public String decryptPrivateKey(AlipayConfig config) {
        return credentialCipher.decrypt(config.getAppPrivateKeyEncrypted());
    }

    @Transactional
    public AlipayConfigResponse save(AlipayConfigRequest request) {
        AlipayConfig config = getOrCreate();
        LocalDateTime now = LocalDateTime.now();

        config.setAppId(trimToNull(request.getAppId()));
        if (StringUtils.hasText(request.getAppPrivateKey())) {
            config.setAppPrivateKeyEncrypted(credentialCipher.encrypt(normalizeKey(request.getAppPrivateKey())));
        }
        if (StringUtils.hasText(request.getAlipayPublicKey())) {
            config.setAlipayPublicKey(trimToNull(normalizeKey(request.getAlipayPublicKey())));
        }
        config.setSandbox(Boolean.TRUE.equals(request.getSandbox()));
        config.setGatewayUrl(defaultGateway(request));
        config.setNotifyUrl(trimToNull(request.getNotifyUrl()));
        config.setSignType(StringUtils.hasText(request.getSignType()) ? request.getSignType().trim() : "RSA2");
        config.setEnabled(Boolean.TRUE.equals(request.getEnabled()));
        config.setUpdatedAt(now);
        if (config.getCreatedAt() == null) {
            config.setCreatedAt(now);
        }
        return toResponse(alipayConfigRepository.save(config));
    }

    private AlipayConfig getOrCreate() {
        return alipayConfigRepository.findFirstByOrderByIdAsc().orElseGet(() -> {
            LocalDateTime now = LocalDateTime.now();
            AlipayConfig config = new AlipayConfig();
            config.setGatewayUrl(PROD_GATEWAY);
            config.setSignType("RSA2");
            config.setEnabled(false);
            config.setSandbox(false);
            config.setCreatedAt(now);
            config.setUpdatedAt(now);
            return alipayConfigRepository.save(config);
        });
    }

    private String defaultGateway(AlipayConfigRequest request) {
        if (StringUtils.hasText(request.getGatewayUrl())) {
            return request.getGatewayUrl().trim();
        }
        return Boolean.TRUE.equals(request.getSandbox()) ? SANDBOX_GATEWAY : PROD_GATEWAY;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String normalizeKey(String value) {
        if (value == null) {
            return null;
        }
        return value.trim()
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replace("\r", "")
                .replace("\n", "")
                .trim();
    }

    private AlipayConfigResponse toResponse(AlipayConfig config) {
        return new AlipayConfigResponse(
                config.getAppId(),
                StringUtils.hasText(config.getAppPrivateKeyEncrypted()),
                StringUtils.hasText(config.getAlipayPublicKey()),
                config.getGatewayUrl(),
                config.getNotifyUrl(),
                config.getSignType(),
                config.getEnabled(),
                config.getSandbox(),
                config.getUpdatedAt()
        );
    }
}
