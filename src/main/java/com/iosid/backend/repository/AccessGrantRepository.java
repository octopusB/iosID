package com.iosid.backend.repository;

import com.iosid.backend.model.AccessGrant;
import com.iosid.backend.model.AccessGrantStatus;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessGrantRepository extends JpaRepository<AccessGrant, Long> {

    Optional<AccessGrant> findFirstByUserIdAndStatusAndExpiresAtAfterOrderByExpiresAtDesc(
            Long userId,
            AccessGrantStatus status,
            LocalDateTime now
    );
}
