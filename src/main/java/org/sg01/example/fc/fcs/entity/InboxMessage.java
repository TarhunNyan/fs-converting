package org.sg01.example.fc.fcs.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.sg01.example.fc.fcs.enums.InboxMessageStatus;
import tools.jackson.databind.JsonNode;

import java.time.Instant;

@Table(name = "inbox_message")
@Entity
@Getter
@Setter
@NoArgsConstructor
public class InboxMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kafka_message_id", nullable = false)
    private String messageId;

    @Column(name = "kafka_partition", nullable = false)
    private int partition;

    @Column(name = "kafka_offset", nullable = false)
    private long offset;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InboxMessageStatus status;

    // для трассировки и разбора инцидентов
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", columnDefinition = "jsonb")
    private JsonNode payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InboxMessage other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

}
