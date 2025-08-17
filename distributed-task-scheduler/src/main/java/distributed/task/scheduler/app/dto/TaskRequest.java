package distributed.task.scheduler.app.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
public class TaskRequest {

    private String workflowName;
    private String taskName;
    private Map<String, Object> payload;
    private Instant scheduledTime;

}
