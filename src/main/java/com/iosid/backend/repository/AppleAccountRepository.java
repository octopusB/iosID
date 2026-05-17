package com.iosid.backend.repository;

import com.iosid.backend.model.AppleAccount;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppleAccountRepository extends JpaRepository<AppleAccount, Long> {

    List<AppleAccount> findAllByOrderBySortOrderAscIdAsc();
}
