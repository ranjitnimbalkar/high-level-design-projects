package distributed.task.scheduler.app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Task {

    @Id
    private String taskId = UUID.randomUUID().toString();

    private String name;

    @Enumerated(EnumType.STRING)
    private TaskStatus taskStatus = TaskStatus.PENDING;

    @Lob
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> payload;

    private Instant scheduledTime = Instant.now();
    private int retryCount = 0;
    private int maxRetries = 3;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    public boolean isCompleted() {
        return taskStatus == TaskStatus.SUCCESS || taskStatus == TaskStatus.FAILED;
    }
}
