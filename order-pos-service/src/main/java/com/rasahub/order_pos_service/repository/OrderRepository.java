
package com.rasahub.order_pos_service.repository;

import com.rasahub.order_pos_service.entity.Order;
import com.rasahub.order_pos_service.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    Optional<Order> findByBranchIdAndOrderDateAndOrderNumber(
            Long branchId,
            LocalDate orderDate,
            Integer orderNumber
    );

    Page<Order> findByBranchId(
            Long branchId,
            Pageable pageable
    );

    Page<Order> findByBranchIdAndStatus(
            Long branchId,
            OrderStatus status,
            Pageable pageable
    );

    Page<Order> findByCustomerId(
            Long customerId,
            Pageable pageable
    );

    Optional<Order> findByIdAndBranchId(
            Long id,
            Long branchId
    );
}
