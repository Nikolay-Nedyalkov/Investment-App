package com.example.investment.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

// @Entity казва на Spring, че този клас съответства на таблица в базата данни
@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @Column(length = 10)
    private String ticker; // Тикерът (напр. AAPL) е уникален идентификатор (Primary Key)

    private String name;
    private BigDecimal price;
    private String sector;
    
    @Column(length = 1000) // Позволява по-дълго описание от стандартните 255 символа
    private String description;

    // Празен конструктор (задължителен за JPA/Hibernate)
    public Stock() {}

    public Stock(String ticker, String name, BigDecimal price, String sector, String description) {
        this.ticker = ticker;
        this.name = name;
        this.price = price;
        this.sector = sector;
        this.description = description;
    }

    // --- Getters & Setters ---
    public String getTicker() { 
        return ticker; 
    }
    
    public void setTicker(String ticker) { 
        this.ticker = ticker; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String name) { 
        this.name = name; 
    }
    
    public BigDecimal getPrice() { 
        return price; 
    }
    
    public void setPrice(BigDecimal price) { 
        this.price = price; 
    }
    
    public String getSector() { 
        return sector; 
    }
    
    public void setSector(String sector) { 
        this.sector = sector; 
    }
    
    public String getDescription() { 
        return description; 
    }
    
    public void setDescription(String description) { 
        this.description = description; 
    }
}