package com.ab.orderservice.repository;

import com.ab.orderservice.model.Order;
import com.ab.shared.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;


@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserIdAndOrderStatusInOrderByIdDesc(Long userId, Set<OrderStatus> statuses, Pageable pageable);
}
