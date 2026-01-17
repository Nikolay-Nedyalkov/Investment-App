package com.example.investment.service;

import com.example.investment.model.*;
import com.example.investment.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled; 
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Set;

@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private InvestmentRepository investmentRepository;
    @Autowired private MarketService marketService; 
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private PortfolioSnapshotRepository snapshotRepository; 
    @Autowired private PasswordEncoder passwordEncoder;

    // --- WATCHLIST LOGIC (UPDATED FOR MANY-TO-MANY) ---
    @Transactional
    public void toggleWatchlist(Long userId, String ticker) {
        User user = getUserById(userId);
        Stock stock = marketService.getStockByTicker(ticker); // Взимаме Entity от базата
        
        // Проверяваме дали акцията вече е в списъка
        boolean exists = user.getWatchlist().stream()
                             .anyMatch(s -> s.getTicker().equals(ticker));
        
        if (exists) {
            // Премахваме, ако съществува
            user.getWatchlist().removeIf(s -> s.getTicker().equals(ticker));
        } else {
            // Добавяме обекта Stock
            user.getWatchlist().add(stock);
        }
        
        userRepository.save(user);
    }

    // --- SCHEDULED SNAPSHOTS (Runs every 5 seconds) ---
    @Scheduled(fixedRate = 5000) 
    public void takePortfolioSnapshots() {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            BigDecimal totalStockValue = BigDecimal.ZERO;
            List<Investment> investments = investmentRepository.findByUser(user);
            for (Investment inv : investments) {
                BigDecimal currentPrice = marketService.getStockByTicker(inv.getTicker()).getPrice();
                totalStockValue = totalStockValue.add(currentPrice.multiply(new BigDecimal(inv.getQuantity())));
            }
            BigDecimal netWorth = user.getCashBalance().add(totalStockValue);
            snapshotRepository.save(new PortfolioSnapshot(user, netWorth));
        }
    }

    public List<PortfolioSnapshot> getPortfolioHistory(Long userId) {
        List<PortfolioSnapshot> history = snapshotRepository.findByUserOrderByTimestampAsc(getUserById(userId));
        if (history.isEmpty()) { // Ако няма история, създай начална точка веднага
             User user = getUserById(userId);
             PortfolioSnapshot initial = new PortfolioSnapshot(user, user.getCashBalance());
             snapshotRepository.save(initial);
             history.add(initial);
        }
        return history;
    }

    // --- USER MANAGEMENT ---
    public User registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCashBalance(BigDecimal.ZERO);
        return userRepository.save(user);
    }
    
    public User getUserByEmail(String email) { return userRepository.findByEmail(email).orElse(null); }
    public User getUserById(Long id) { return userRepository.findById(id).orElse(null); }
    public List<User> getAllUsers() { return userRepository.findAll(); }
    public List<Investment> getUserInvestments(Long userId) { return investmentRepository.findByUser(getUserById(userId)); }
    public List<Transaction> getUserTransactions(Long userId) { return transactionRepository.findByUserOrderByTimestampDesc(getUserById(userId)); }

    // --- REPORTING ---
    public List<PortfolioItem> getPortfolioReport(Long userId) {
        User user = getUserById(userId);
        List<Investment> investments = investmentRepository.findByUser(user);
        return investments.stream().map(inv -> {
            BigDecimal currentPrice = marketService.getStockByTicker(inv.getTicker()).getPrice();
            return new PortfolioItem(inv.getTicker(), inv.getQuantity(), inv.getPrice(), currentPrice);
        }).collect(Collectors.toList());
    }

    public List<LeaderboardEntry> getLeaderboard() {
        List<User> users = userRepository.findAll();
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        for (User user : users) {
            BigDecimal totalStockValue = BigDecimal.ZERO;
            List<Investment> investments = investmentRepository.findByUser(user);
            for (Investment inv : investments) {
                BigDecimal currentPrice = marketService.getStockByTicker(inv.getTicker()).getPrice();
                totalStockValue = totalStockValue.add(currentPrice.multiply(new BigDecimal(inv.getQuantity())));
            }
            BigDecimal netWorth = user.getCashBalance().add(totalStockValue);
            leaderboard.add(new LeaderboardEntry(user.getFullName(), netWorth));
        }
        leaderboard.sort(Comparator.comparing(LeaderboardEntry::getNetWorth).reversed());
        return leaderboard;
    }

    // --- BANKING ---
    @Transactional
    public void deposit(Long userId, BigDecimal amount) {
        User user = getUserById(userId);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("Amount must be positive");
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setType("DEPOSIT");
        transaction.setTicker("USD");
        transaction.setQuantity(1);
        transaction.setPrice(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
        user.setCashBalance(user.getCashBalance().add(amount));
        userRepository.save(user);
    }

    @Transactional
    public void withdraw(Long userId, BigDecimal amount) {
        User user = getUserById(userId);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("Amount must be positive");
        if (user.getCashBalance().compareTo(amount) < 0) throw new RuntimeException("Insufficient funds for withdrawal");
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setType("WITHDRAW");
        transaction.setTicker("USD");
        transaction.setQuantity(1);
        transaction.setPrice(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
        user.setCashBalance(user.getCashBalance().subtract(amount));
        userRepository.save(user);
    }

    // --- TRADING ---
    @Transactional
    public void buyStock(Long userId, String ticker, int quantity) {
        User user = getUserById(userId);
        BigDecimal price = marketService.getStockByTicker(ticker).getPrice(); 
        BigDecimal totalCost = price.multiply(new BigDecimal(quantity));
        if (user.getCashBalance().compareTo(totalCost) < 0) {
            throw new RuntimeException("Insufficient funds! Required: $" + totalCost.setScale(2, RoundingMode.HALF_UP));
        }
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setType("BUY");
        transaction.setTicker(ticker);
        transaction.setQuantity(quantity);
        transaction.setPrice(price);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
        user.setCashBalance(user.getCashBalance().subtract(totalCost));
        userRepository.save(user);
        Investment existingInv = investmentRepository.findByUserAndTicker(user, ticker);
        if (existingInv != null) {
            BigDecimal currentTotalValue = existingInv.getPrice().multiply(new BigDecimal(existingInv.getQuantity()));
            BigDecimal newTotalValue = currentTotalValue.add(totalCost);
            int newQuantity = existingInv.getQuantity() + quantity;
            BigDecimal newAvgPrice = newTotalValue.divide(new BigDecimal(newQuantity), 2, RoundingMode.HALF_UP);
            existingInv.setQuantity(newQuantity);
            existingInv.setPrice(newAvgPrice);
            investmentRepository.save(existingInv);
        } else {
            Investment newInv = new Investment();
            newInv.setTicker(ticker);
            newInv.setQuantity(quantity);
            newInv.setPrice(price);
            newInv.setUser(user);
            investmentRepository.save(newInv);
        }
    }

    @Transactional
    public void sellStock(Long userId, String ticker, int quantity) {
        User user = getUserById(userId);
        Investment investment = investmentRepository.findByUserAndTicker(user, ticker);
        if (investment == null || investment.getQuantity() < quantity) {
            throw new RuntimeException("Not enough shares of " + ticker + " to sell!");
        }
        BigDecimal price = marketService.getStockByTicker(ticker).getPrice();
        BigDecimal saleValue = price.multiply(new BigDecimal(quantity));
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setType("SELL");
        transaction.setTicker(ticker);
        transaction.setQuantity(quantity);
        transaction.setPrice(price);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
        user.setCashBalance(user.getCashBalance().add(saleValue));
        userRepository.save(user);
        int remainingQty = investment.getQuantity() - quantity;
        if (remainingQty == 0) {
            investmentRepository.delete(investment);
        } else {
            investment.setQuantity(remainingQty);
            investmentRepository.save(investment);
        }
    }
}