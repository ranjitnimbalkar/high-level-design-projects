package distributed.task.scheduler.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TaskExecutionRequest {
    private String taskId;
    private String workflowId;
    private int attempt;
    private String idempotencyKey; // e.g. taskId + "-" + attempt or unique token
    private Map<String, Object> payload; // task-specific data

    // getters/setters, constructors
}


