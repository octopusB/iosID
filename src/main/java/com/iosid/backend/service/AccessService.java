package com.iosid.backend.service;

import com.iosid.backend.config.AppProperties;
import com.iosid.backend.dto.AccessResponse;
import com.iosid.backend.model.AccessGrant;
import com.iosid.backend.model.AccessGrantStatus;
import com.iosid.backend.model.Order;
import com.iosid.backend.repository.AccessGrantRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessService {

    private final AccessGrantRepository accessGrantRepository;
    private final AppProperties appProperties;

    public AccessService(AccessGrantRepository accessGrantRepository, AppProperties appProperties) {
        this.accessGrantRepository = accessGrantRepository;
        this.appProperties = appProperties;
    }

    public AccessResponse currentAccess(Long userId) {
        Optional<AccessGrant> grant = findValidGrant(userId);
        if (!grant.isPresent()) {
            return new AccessResponse(false, null, 0L);
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = grant.get().getExpiresAt();
        long remainingSeconds = Math.max(0L, Duration.between(now, expiresAt).getSeconds());
        return new AccessResponse(true, expiresAt, remainingSeconds);
    }

    public boolean hasValidAccess(Long userId) {
        return findValidGrant(userId).isPresent();
    }

    @Transactional
    public AccessGrant grantForPaidOrder(Order order) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startsAt = now;
        Optional<AccessGrant> current = findValidGrant(order.getUserId());
        if (current.isPresent() && current.get().getExpiresAt().isAfter(now)) {
            startsAt = current.get().getExpiresAt();
        }

        AccessGrant grant = new AccessGrant();
        grant.setUserId(order.getUserId());
        grant.setOrderId(order.getId());
        grant.setStartsAt(startsAt);
        grant.setExpiresAt(startsAt.plusHours(appProperties.getAccess().getDurationHours()));
        grant.setStatus(AccessGrantStatus.ACTIVE);
        grant.setCreatedAt(now);
        return accessGrantRepository.save(grant);
    }

    private Optional<AccessGrant> findValidGrant(Long userId) {
        return accessGrantRepository.findFirstByUserIdAndStatusAndExpiresAtAfterOrderByExpiresAtDesc(
                userId,
                AccessGrantStatus.ACTIVE,
                LocalDateTime.now()
        );
    }
}
