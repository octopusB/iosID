package com.iosid.backend.repository;

import com.iosid.backend.model.AlipayConfig;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlipayConfigRepository extends JpaRepository<AlipayConfig, Long> {

    Optional<AlipayConfig> findFirstByOrderByIdAsc();
}
