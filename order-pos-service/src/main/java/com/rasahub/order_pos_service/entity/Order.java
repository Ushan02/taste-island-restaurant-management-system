package com.rasahub.order_pos_service.entity;

import com.rasahub.order_pos_service.enums.CustomerType;
import com.rasahub.order_pos_service.enums.OrderChannel;
import com.rasahub.order_pos_service.enums.OrderStatus;
import com.rasahub.order_pos_service.enums.OrderType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "orders",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_orders_branch_date_number",
                        columnNames = {
                                "branch_id",
                                "order_date",
                                "order_number"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "order_number", nullable = false)
    private Integer orderNumber;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 10)
    private OrderChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false, length = 20)
    private CustomerType customerType;

    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Column(name = "customer_phone", nullable = false, length = 12)
    private String customerPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(
            name = "subtotal",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(
            name = "discount_total",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal discountTotal = BigDecimal.ZERO;

    @Column(
            name = "delivery_fee",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Column(
            name = "grand_total",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(name = "created_by")
    private Long createdBy;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @Column(name = "not_completed_reason", length = 500)
    private String notCompletedReason;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
