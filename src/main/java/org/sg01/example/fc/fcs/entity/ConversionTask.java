package org.sg01.example.fc.fcs.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sg01.example.fc.fcs.enums.FileType;
import org.sg01.example.fc.fcs.enums.TaskStatus;

import java.time.Instant;

@Table(name = "conversion_task")
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ConversionTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TaskStatus status;

    @Column(name = "attempts", nullable = false)
    private int attempts = 0;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // для трассировки и разбора инцидентов
    @Column(name = "inbox_message_id")
    private Long inboxMessageId;

    @Column(name = "source_path", nullable = false)
    private String sourcePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false)
    private FileType targetFileType;

    @Column(name = "last_error", length = 2000)
    private String lastError;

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
        if (!(o instanceof ConversionTask other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

}
