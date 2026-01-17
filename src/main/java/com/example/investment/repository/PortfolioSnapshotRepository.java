package com.example.investment.repository;

import com.example.investment.model.PortfolioSnapshot;
import com.example.investment.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {
    // Fetch history from oldest to newest for the chart
    List<PortfolioSnapshot> findByUserOrderByTimestampAsc(User user);
}