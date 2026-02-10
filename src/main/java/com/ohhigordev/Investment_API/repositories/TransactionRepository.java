package com.ohhigordev.Investment_API.repositories;

import com.ohhigordev.Investment_API.domain.models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByTicker(String upperCase);
}
