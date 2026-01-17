package com.example.investment.controller;

import com.example.investment.model.Stock;
import com.example.investment.service.MarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 * This controller handles background data requests.
 * Instead of returning HTML pages (like "market.html"), 
 * it returns raw data (JSON) that JavaScript can read.
 */
@RestController
@RequestMapping("/api")
public class MarketRestController {

    @Autowired
    private MarketService marketService;

    // Endpoint: /api/prices
    // Returns: [{"ticker":"AAPL", "price":175.20}, ...]
    @GetMapping("/prices")
    public List<Stock> getLivePrices() {
        return marketService.getAllStocks();
    }
}