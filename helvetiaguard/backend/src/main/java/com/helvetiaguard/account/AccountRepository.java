package com.helvetiaguard.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByIbanLikeReference(String ibanLikeReference);
    boolean existsByIbanLikeReference(String ibanLikeReference);
    List<Account> findByCustomerId(Long customerId);
}
