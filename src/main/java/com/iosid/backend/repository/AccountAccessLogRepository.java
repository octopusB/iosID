package com.iosid.backend.repository;

import com.iosid.backend.model.AccountAccessLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountAccessLogRepository extends JpaRepository<AccountAccessLog, Long> {
}
