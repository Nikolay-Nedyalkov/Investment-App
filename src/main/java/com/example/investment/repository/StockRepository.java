package com.example.investment.repository;

import com.example.investment.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, String> {
    
    @Query("SELECT s FROM Stock s WHERE s.sector = ?1 ORDER BY s.price DESC")
    List<Stock> findBySectorSorted(String sector);
}