package com.example.investment.controller;

import com.example.investment.model.User;
import com.example.investment.model.Stock;
import com.example.investment.service.UserService;
import com.example.investment.service.MarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class UserController {

    @Autowired private UserService userService;
    @Autowired private MarketService marketService;

    // --- LOGIN & REGISTER ---
    @GetMapping("/login")
    public String showLoginForm() { return "login"; }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("newUser", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("newUser") User user) {
        userService.registerUser(user);
        return "redirect:/login?success";
    }

    // --- DASHBOARD ---
    @GetMapping("/")
    public String showDashboard(Model model, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        
        model.addAttribute("user", user);
        model.addAttribute("investments", userService.getPortfolioReport(user.getId()));
        
        // Convert Set to List for the dashboard view
        model.addAttribute("watchlist", new ArrayList<>(user.getWatchlist()));
        
        model.addAttribute("portfolioHistory", userService.getPortfolioHistory(user.getId()));
        
        return "index";
    }

    // --- MARKET & DETAILS ---
    @GetMapping("/market")
    public String showMarket(Model model, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        model.addAttribute("user", user);
        model.addAttribute("stocks", marketService.getAllStocks());
        
        // IMPORTANT: Create a Set of Ticker Strings for the view to check "contains" easily
        Set<String> watchlistTickers = user.getWatchlist().stream()
            .map(Stock::getTicker)
            .collect(Collectors.toSet());
        model.addAttribute("watchlistTickers", watchlistTickers);
        
        return "market";
    }
    
    // Toggle Watchlist Star
    @PostMapping("/watchlist/toggle")
    public String toggleWatchlist(@RequestParam String ticker, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        userService.toggleWatchlist(user.getId(), ticker);
        return "redirect:/market"; // Reloads the market page to show updated star
    }

    @GetMapping("/market/{ticker}")
    public String showStockDetails(@PathVariable String ticker, Model model, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        model.addAttribute("user", user);
        model.addAttribute("stock", marketService.getStockByTicker(ticker));
        return "stock-details";
    }
    
    // --- HISTORY ---
    @GetMapping("/history")
    public String showHistory(Model model, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        model.addAttribute("user", user);
        model.addAttribute("transactions", userService.getUserTransactions(user.getId()));
        return "history";
    }

    // --- BANKING ---
    @GetMapping("/banking")
    public String showBanking(Model model, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        model.addAttribute("user", user);
        return "banking";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam String amount, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            String email = principal.getName();
            User user = userService.getUserByEmail(email);
            userService.deposit(user.getId(), new BigDecimal(amount));
            redirectAttributes.addFlashAttribute("success", "Deposited $" + amount);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/banking";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam String amount, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            String email = principal.getName();
            User user = userService.getUserByEmail(email);
            userService.withdraw(user.getId(), new BigDecimal(amount));
            redirectAttributes.addFlashAttribute("success", "Withdrew $" + amount);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/banking";
    }
    
    // --- LEADERBOARD ---
    @GetMapping("/leaderboard")
    public String showLeaderboard(Model model, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        model.addAttribute("user", user);
        model.addAttribute("leaderboard", userService.getLeaderboard());
        return "leaderboard";
    }

    // --- ACTIONS (BUY/SELL) ---
    @PostMapping("/buy")
    public String buyStock(@RequestParam String ticker, 
                           @RequestParam int quantity, 
                           Principal principal, 
                           RedirectAttributes redirectAttributes) {
        try {
            String email = principal.getName();
            User user = userService.getUserByEmail(email);
            userService.buyStock(user.getId(), ticker, quantity); 
            redirectAttributes.addFlashAttribute("success", "Bought " + quantity + " " + ticker);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        // Redirect back to dashboard (or you could redirect to 'Referer' if you want to stay on the same page)
        return "redirect:/";
    }

    @PostMapping("/sell")
    public String sellStock(@RequestParam String ticker, 
                            @RequestParam int quantity, 
                            Principal principal, 
                            RedirectAttributes redirectAttributes) {
        try {
            String email = principal.getName();
            User user = userService.getUserByEmail(email);
            userService.sellStock(user.getId(), ticker, quantity);
            redirectAttributes.addFlashAttribute("success", "Sold " + quantity + " " + ticker);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }
}