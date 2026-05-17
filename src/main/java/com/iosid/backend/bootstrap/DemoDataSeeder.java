package com.iosid.backend.bootstrap;

import com.iosid.backend.model.AppleAccount;
import com.iosid.backend.model.AppleAccountStatus;
import com.iosid.backend.repository.AppleAccountRepository;
import com.iosid.backend.security.AesCredentialCipher;
import java.time.LocalDateTime;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDataSeeder implements ApplicationRunner {

    private final AppleAccountRepository appleAccountRepository;
    private final AesCredentialCipher credentialCipher;

    public DemoDataSeeder(AppleAccountRepository appleAccountRepository, AesCredentialCipher credentialCipher) {
        this.appleAccountRepository = appleAccountRepository;
        this.credentialCipher = credentialCipher;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (appleAccountRepository.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        create("demo-us-store01@example.com", "Aa001166", "美区", AppleAccountStatus.NORMAL, "推荐", now, 1);
        create("demo-jp-store02@example.com", "Jp778899", "日区", AppleAccountStatus.NORMAL, "稳定", now.minusMinutes(20), 2);
        create("demo-hk-store03@example.com", "Hk226688", "港区", AppleAccountStatus.BUSY, "备用", now.minusMinutes(35), 3);
        create("demo-kr-store04@example.com", "Kr990011", "韩区", AppleAccountStatus.ERROR, "待恢复", now.minusHours(2), 4);
    }

    private void create(String email, String password, String region, AppleAccountStatus status, String tag, LocalDateTime checkedAt, int sortOrder) {
        LocalDateTime now = LocalDateTime.now();
        AppleAccount account = new AppleAccount();
        account.setEmail(email);
        account.setPasswordEncrypted(credentialCipher.encrypt(password));
        account.setRegion(region);
        account.setStatus(status);
        account.setTag(tag);
        account.setLastCheckedAt(checkedAt);
        account.setSortOrder(sortOrder);
        account.setCreatedAt(now);
        account.setUpdatedAt(now);
        appleAccountRepository.save(account);
    }
}
