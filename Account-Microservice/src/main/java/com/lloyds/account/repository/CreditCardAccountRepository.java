package com.lloyds.account.repository;

import com.lloyds.account.entity.CreditCardAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CreditCardAccountRepository extends JpaRepository<CreditCardAccount, Long> {
    Optional<CreditCardAccount> findByAccountId(Long accountId);
}
