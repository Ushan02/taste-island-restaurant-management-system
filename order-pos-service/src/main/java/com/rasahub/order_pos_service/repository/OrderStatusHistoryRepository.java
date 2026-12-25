package com.rasahub.order_pos_service.repository;

import com.rasahub.order_pos_service.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, Long> {
}