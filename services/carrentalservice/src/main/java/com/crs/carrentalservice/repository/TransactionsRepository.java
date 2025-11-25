package com.crs.carrentalservice.repository;

import com.crs.carrentalservice.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionsRepository extends JpaRepository<Transaction, Long> {
}
