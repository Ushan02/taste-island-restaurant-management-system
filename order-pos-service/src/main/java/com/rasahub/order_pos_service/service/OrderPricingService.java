
package com.rasahub.order_pos_service.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class OrderPricingService {

    public BigDecimal calculateLineTotal(
            BigDecimal unitPrice,
            BigDecimal discountPerUnit,
            int quantity
    ) {
        requireNonNegative(unitPrice, "Unit price");
        requireNonNegative(discountPerUnit, "Discount");

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive"
            );
        }

        if (discountPerUnit.compareTo(unitPrice) > 0) {
            throw new IllegalArgumentException(
                    "Discount cannot exceed unit price"
            );
        }

        return unitPrice
                .subtract(discountPerUnit)
                .multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal calculateSubtotal(
            List<BigDecimal> originalLineTotals
    ) {
        Objects.requireNonNull(
                originalLineTotals,
                "Line totals are required"
        );

        return originalLineTotals.stream()
                .peek(amount ->
                        requireNonNegative(amount, "Line total")
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateGrandTotal(
            BigDecimal subtotal,
            BigDecimal discountTotal,
            BigDecimal deliveryFee
    ) {
        requireNonNegative(subtotal, "Subtotal");
        requireNonNegative(discountTotal, "Discount total");
        requireNonNegative(deliveryFee, "Delivery fee");

        if (discountTotal.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException(
                    "Discount cannot exceed subtotal"
            );
        }

        return subtotal
                .subtract(discountTotal)
                .add(deliveryFee);
    }

    private void requireNonNegative(
            BigDecimal amount,
            String fieldName
    ) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be non-negative"
            );
        }
    }
}
