package org.sg01.example.fs.fcs.repository;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.sg01.example.fs.fcs.entity.OutboxMessage;
import org.sg01.example.fs.fcs.enums.OutboxMessageStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, Long> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({
            // это подсказка для PostgreSQL, пропускает строки, занятые другими потоками
            @QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2")
    })
    List<OutboxMessage> findByStatus(OutboxMessageStatus status, Pageable pageable);

    List<OutboxMessage> findByStatusAndUpdatedAtBefore(OutboxMessageStatus status, Instant threshold, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE OutboxMessage t
           SET t.status = :next,
               t.attempts = t.attempts + 1,
               t.lastError = :reason,
               t.updatedAt = CURRENT_TIMESTAMP
         WHERE t.id = :id
           AND t.status = :expected
        """)
    int restartStale(
            @Param("id") Long id,
            @Param("expected") OutboxMessageStatus expected,
            @Param("next") OutboxMessageStatus next,
            @Param("reason") String reason
    );

}
