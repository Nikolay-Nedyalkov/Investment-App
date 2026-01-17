package com.example.investment.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * This is a DTO (Data Transfer Object).
 * It is NOT a database table. It is just used to package data 
 * to send to the HTML view.
 */
public class PortfolioItem {
    private String ticker;
    private int quantity;
    private BigDecimal avgCost;
    private BigDecimal currentPrice;
    private BigDecimal currentValue;
    private BigDecimal profitLoss;
    private BigDecimal profitLossPercent;

    public PortfolioItem(String ticker, int quantity, BigDecimal avgCost, BigDecimal currentPrice) {
        this.ticker = ticker;
        this.quantity = quantity;
        this.avgCost = avgCost;
        this.currentPrice = currentPrice;

        // Calculate Values immediately
        this.currentValue = currentPrice.multiply(new BigDecimal(quantity));
        
        BigDecimal totalCost = avgCost.multiply(new BigDecimal(quantity));
        this.profitLoss = currentValue.subtract(totalCost);

        if (totalCost.compareTo(BigDecimal.ZERO) > 0) {
            // UPDATED: Multiply by 100 first, then divide and set scale to 2 decimal places
            this.profitLossPercent = profitLoss.multiply(new BigDecimal(100))
                                               .divide(totalCost, 2, RoundingMode.HALF_UP);
        } else {
            this.profitLossPercent = BigDecimal.ZERO;
        }
    }

    // Getters
    public String getTicker() { return ticker; }
    public int getQuantity() { return quantity; }
    public BigDecimal getAvgCost() { return avgCost; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public BigDecimal getCurrentValue() { return currentValue; }
    public BigDecimal getProfitLoss() { return profitLoss; }
    public BigDecimal getProfitLossPercent() { return profitLossPercent; }
}