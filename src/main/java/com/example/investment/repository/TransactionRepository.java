package com.example.investment.repository;

import com.example.investment.model.Transaction;
import com.example.investment.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Finds all transactions for a specific user, ordered by time descending (most recent first)
    List<Transaction> findByUserOrderByTimestampDesc(User user);
}