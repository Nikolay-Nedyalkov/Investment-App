package com.example.investment.model;

import java.math.BigDecimal;

public class LeaderboardEntry {
    private String fullName;
    private BigDecimal netWorth;

    public LeaderboardEntry(String fullName, BigDecimal netWorth) {
        this.fullName = fullName;
        this.netWorth = netWorth;
    }

    public String getFullName() {
        return fullName;
    }

    public BigDecimal getNetWorth() {
        return netWorth;
    }
}