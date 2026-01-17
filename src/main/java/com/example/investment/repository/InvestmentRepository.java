package com.example.investment.repository;

import com.example.investment.model.Investment;
import com.example.investment.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {
    List<Investment> findByUser(User user);
    
    // NEW: Find a specific stock (e.g., "AAPL") for a specific user
    // This lets us check if they already own it before buying/selling.
    Investment findByUserAndTicker(User user, String ticker);
}