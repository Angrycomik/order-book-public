package com.ab.orderservice.service;

import com.ab.orderservice.model.OrderBookUser;
import com.ab.orderservice.repository.OrderBookUserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final OrderBookUserRepository userRepository;

    public UserService(OrderBookUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public OrderBookUser findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}

