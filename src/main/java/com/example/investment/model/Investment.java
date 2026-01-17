package com.example.investment.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "investments")
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticker; // e.g. "AAPL", "TSLA"
    private int quantity;  // e.g. 10
    private BigDecimal price; // Price paid per share

    // RELATIONSIP: Many investments belong to ONE User.
    // We join this table to the 'users' table using the 'user_id' column.
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}