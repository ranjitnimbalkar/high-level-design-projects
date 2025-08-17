package distributed.task.scheduler.app.dto;

import lombok.Getter;

@Getter
public class TaskResponse {

    private String taskId;
    private String workflowId;
    private String status;

    public TaskResponse(String taskId, String workflowId, String status) {
        this.taskId = taskId;
        this.workflowId = workflowId;
        this.status = status;
    }

}
