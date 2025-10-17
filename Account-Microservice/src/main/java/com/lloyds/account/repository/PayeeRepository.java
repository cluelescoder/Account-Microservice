package com.lloyds.account.repository;


import com.lloyds.account.entity.Payee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PayeeRepository extends JpaRepository<Payee, Long> {
    List<Payee> findByCustomerId(Long customerId);
}