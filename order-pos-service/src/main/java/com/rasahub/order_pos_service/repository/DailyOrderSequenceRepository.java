package com.rasahub.order_pos_service.repository;

import com.rasahub.order_pos_service.entity.DailyOrderSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface DailyOrderSequenceRepository
        extends JpaRepository<DailyOrderSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM DailyOrderSequence s
        WHERE s.branchId = :branchId
          AND s.businessDate = :businessDate
        """)
    Optional<DailyOrderSequence> findForUpdate(
            @Param("branchId") Long branchId,
            @Param("businessDate") LocalDate businessDate
    );
}
