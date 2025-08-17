package distributed.task.scheduler.app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Workflow {

    @Id
    private String workflowId = UUID.randomUUID().toString();

    private String name;

    @Enumerated(EnumType.STRING)
    private WorkflowStatus workflowStatus = WorkflowStatus.PENDING;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("scheduledTime ASC")
    private List<Task> tasks;

}
