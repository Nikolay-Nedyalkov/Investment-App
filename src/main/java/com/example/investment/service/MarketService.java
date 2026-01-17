package com.example.investment.service;

import com.example.investment.model.Stock;
import com.example.investment.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;

@Service
public class MarketService {

    @Autowired
    private StockRepository stockRepository;

    private final Random random = new Random();

    // Този метод се изпълнява веднъж при стартиране на приложението
    // Зарежда първоначалните данни в базата, ако е празна
    @PostConstruct
    public void initMarket() {
        if (stockRepository.count() == 0) {
            saveStock("AAPL", "Apple Inc.", "175.00", "Technology", "Designs and manufactures smartphones, personal computers, tablets, wearables, and accessories.");
            saveStock("GOOG", "Alphabet Inc.", "135.00", "Technology", "A multinational technology company specializing in Internet-related services and products.");
            saveStock("TSLA", "Tesla Inc.", "240.00", "Automotive", "Designs, develops, manufactures, leases, and sells electric vehicles.");
            saveStock("AMZN", "Amazon.com", "145.00", "E-Commerce", "Focuses on e-commerce, cloud computing, online advertising.");
            saveStock("MSFT", "Microsoft", "330.00", "Technology", "Develops, licenses, and supports software, services, devices.");
            saveStock("NVDA", "NVIDIA", "450.00", "Semiconductors", "Designs graphics processing units (GPUs) for gaming and professional markets.");
            saveStock("META", "Meta", "300.00", "Technology", "Operates social media applications such as Facebook, Instagram, WhatsApp.");
            saveStock("NFLX", "Netflix", "400.00", "Entertainment", "A subscription-based streaming service offering TV shows and movies.");
            saveStock("DIS", "Disney", "85.00", "Entertainment", "A diversified international family entertainment and media enterprise.");
            saveStock("KO", "Coca-Cola", "58.00", "Consumer Goods", "A beverage corporation manufacturing non-alcoholic concentrates.");
            saveStock("JPM", "JPMorgan", "145.00", "Finance", "A multinational investment bank and financial services holding company.");
            saveStock("BA", "Boeing", "190.00", "Aerospace", "Designs, manufactures, and sells airplanes, rotorcraft, rockets.");
        }
    }

    private void saveStock(String ticker, String name, String price, String sector, String desc) {
        stockRepository.save(new Stock(ticker, name, new BigDecimal(price), sector, desc));
    }

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public Stock getStockByTicker(String ticker) {
        return stockRepository.findById(ticker)
                .orElseThrow(() -> new RuntimeException("Stock not found: " + ticker));
    }

    // Обновява цените в базата данни на всеки 2 секунди
    @Scheduled(fixedRate = 2000)
    public void updateMarketPrices() {
        List<Stock> stocks = stockRepository.findAll();
        for (Stock stock : stocks) {
            // Low volatility logic (+/- 0.1%)
            double changePercent = (random.nextDouble() * 0.002) - 0.001;
            
            BigDecimal currentPrice = stock.getPrice();
            BigDecimal changeAmount = currentPrice.multiply(BigDecimal.valueOf(changePercent));
            BigDecimal newPrice = currentPrice.add(changeAmount).setScale(2, RoundingMode.HALF_UP);

            if (newPrice.compareTo(BigDecimal.ONE) < 0) newPrice = BigDecimal.ONE;

            stock.setPrice(newPrice);
            // Важно: Записваме новата цена в базата!
            stockRepository.save(stock);
        }
    }
}