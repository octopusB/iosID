package com.iosid.backend.service;

import com.iosid.backend.common.BusinessException;
import com.iosid.backend.dto.AppleAccountListResponse;
import com.iosid.backend.dto.AppleAccountResponse;
import com.iosid.backend.dto.CredentialResponse;
import com.iosid.backend.model.AccountAccessLog;
import com.iosid.backend.model.AppleAccount;
import com.iosid.backend.model.AppleAccountStatus;
import com.iosid.backend.repository.AccountAccessLogRepository;
import com.iosid.backend.repository.AppleAccountRepository;
import com.iosid.backend.security.AesCredentialCipher;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppleAccountService {

    private final AppleAccountRepository appleAccountRepository;
    private final AccountAccessLogRepository accountAccessLogRepository;
    private final AesCredentialCipher credentialCipher;
    private final AccessService accessService;

    public AppleAccountService(
            AppleAccountRepository appleAccountRepository,
            AccountAccessLogRepository accountAccessLogRepository,
            AesCredentialCipher credentialCipher,
            AccessService accessService
    ) {
        this.appleAccountRepository = appleAccountRepository;
        this.accountAccessLogRepository = accountAccessLogRepository;
        this.credentialCipher = credentialCipher;
        this.accessService = accessService;
    }

    public AppleAccountListResponse list(Long userId) {
        List<AppleAccount> accounts = appleAccountRepository.findAllByOrderBySortOrderAscIdAsc();
        List<AppleAccountResponse> items = new ArrayList<AppleAccountResponse>();
        long normalCount = 0;
        for (AppleAccount account : accounts) {
            if (account.getStatus() == AppleAccountStatus.NORMAL) {
                normalCount++;
            }
            items.add(new AppleAccountResponse(
                    account.getId(),
                    maskEmail(account.getEmail()),
                    account.getRegion(),
                    toFrontStatus(account.getStatus()),
                    account.getTag(),
                    account.getLastCheckedAt()
            ));
        }
        return new AppleAccountListResponse(items, accessService.currentAccess(userId), accounts.size(), normalCount);
    }

    @Transactional
    public CredentialResponse credential(Long userId, Long accountId, HttpServletRequest request) {
        if (!accessService.hasValidAccess(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "访问权限已过期，请先支付开通");
        }
        AppleAccount account = appleAccountRepository.findById(accountId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "账号不存在"));
        writeAccessLog(userId, accountId, request);
        return new CredentialResponse(
                account.getId(),
                account.getEmail(),
                credentialCipher.decrypt(account.getPasswordEncrypted())
        );
    }

    private void writeAccessLog(Long userId, Long accountId, HttpServletRequest request) {
        AccountAccessLog log = new AccountAccessLog();
        log.setUserId(userId);
        log.setAppleAccountId(accountId);
        log.setAction("VIEW_CREDENTIAL");
        log.setIp(clientIp(request));
        log.setUserAgent(request.getHeader("User-Agent"));
        log.setCreatedAt(LocalDateTime.now());
        accountAccessLogRepository.save(log);
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && forwardedFor.length() > 0) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        String name = email.substring(0, at);
        String domain = email.substring(at + 1);
        String prefix = name.length() <= 3 ? name : name.substring(0, 3);
        return prefix + "*****@" + domain;
    }

    private String toFrontStatus(AppleAccountStatus status) {
        if (status == AppleAccountStatus.NORMAL) {
            return "normal";
        }
        if (status == AppleAccountStatus.BUSY) {
            return "busy";
        }
        return "error";
    }
}
