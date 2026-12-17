
package com.rasahub.order_pos_service.service;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DailyOrderNumberService {

    private final JdbcTemplate jdbcTemplate;

    @Transactional(propagation = Propagation.MANDATORY)
    public int generateNextOrderNumber(
            Long branchId,
            LocalDate businessDate
    ) {

        if (branchId == null || branchId <= 0) {
            throw new IllegalArgumentException(
                    "Valid branch ID is required"
            );
        }

        if (businessDate == null) {
            throw new IllegalArgumentException(
                    "Business date is required"
            );
        }

        String sql = """
                INSERT INTO daily_order_sequences (
                    branch_id,
                    business_date,
                    last_number,
                    created_at,
                    updated_at,
                    version
                )
                VALUES (
                    ?, ?, 1,
                    CURRENT_TIMESTAMP,
                    CURRENT_TIMESTAMP,
                    0
                )
                ON CONFLICT (branch_id, business_date)
                DO UPDATE SET
                    last_number =
                        daily_order_sequences.last_number + 1,
                    updated_at = CURRENT_TIMESTAMP,
                    version =
                        daily_order_sequences.version + 1
                RETURNING last_number
                """;

        Integer nextNumber = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                branchId,
                businessDate
        );

        if (nextNumber == null) {
            throw new IllegalStateException(
                    "Could not generate order number"
            );
        }

        return nextNumber;
    }
}
