package com.example.investment.controller;

import com.example.investment.model.PortfolioSnapshot;
import com.example.investment.model.User;
import com.example.investment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class PortfolioRestController {

    @Autowired
    private UserService userService;

    @GetMapping("/portfolio/history")
    public List<Map<String, Object>> getPortfolioHistory(Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);
        List<PortfolioSnapshot> history = userService.getPortfolioHistory(user.getId());
        
        // Convert to simple JSON to avoid sending the whole User object recursively
        return history.stream().map(snap -> {
            Map<String, Object> data = new HashMap<>();
            data.put("timestamp", snap.getTimestamp());
            data.put("totalValue", snap.getTotalValue());
            return data;
        }).collect(Collectors.toList());
    }
}