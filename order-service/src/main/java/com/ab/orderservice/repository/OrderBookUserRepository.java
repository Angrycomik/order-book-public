package com.ab.orderservice.repository;

import com.ab.orderservice.model.OrderBookUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderBookUserRepository extends JpaRepository<OrderBookUser, Long> {
    Optional<OrderBookUser> findByUsername(String username);
    boolean existsByUsernameIgnoreCase(String username);
}