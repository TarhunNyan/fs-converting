package org.sg01.example.fs.fcs.repository;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.sg01.example.fs.fcs.entity.ConversionTask;
import org.sg01.example.fs.fcs.enums.TaskStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ConversionTaskRepository extends JpaRepository<ConversionTask, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({
            // это подсказка для PostgreSQL, пропускает строки, занятые другими потоками
            @QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2")
    })
    List<ConversionTask> findByStatus(TaskStatus status, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
    UPDATE ConversionTask t
       SET t.status = :next,
           t.updatedAt = CURRENT_TIMESTAMP
     WHERE t.id = :id
       AND t.status = :expected
    """)
    int updateStatus(
            @Param("id") Long id,
            @Param("expected") TaskStatus expected,
            @Param("next") TaskStatus next
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
    UPDATE ConversionTask t
       SET t.status = :next,
           t.attempts = :attempts,
           t.lastError = :lastError,
           t.updatedAt = CURRENT_TIMESTAMP
     WHERE t.id = :id
       AND t.status = :expected
    """)
    int updateStatusWithAttempts(
            @Param("id") Long id,
            @Param("expected") TaskStatus expected,
            @Param("next") TaskStatus next,
            @Param("attempts") int attempts,
            @Param("lastError") String lastError
    );

    List<ConversionTask> findByStatusAndUpdatedAtBefore(TaskStatus status, Instant threshold, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE ConversionTask t
           SET t.status = :next,
               t.attempts = t.attempts + 1,
               t.lastError = :reason,
               t.updatedAt = CURRENT_TIMESTAMP
         WHERE t.id = :id
           AND t.status = :expected
        """)
    int restartStale(
            @Param("id") Long id,
            @Param("expected") TaskStatus expected,
            @Param("next") TaskStatus next,
            @Param("reason") String reason
    );

}
