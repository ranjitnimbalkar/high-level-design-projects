package distributed.task.scheduler.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name="task_idempotency")
@Getter
@Setter
public class IdempotencyRecord {
    @Id
    @Column(name = "idempotency_key", nullable = false, length = 255)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected IdempotencyRecord() { }

    public IdempotencyRecord(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}



