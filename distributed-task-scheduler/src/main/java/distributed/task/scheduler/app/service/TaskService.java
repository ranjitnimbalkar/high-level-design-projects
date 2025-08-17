package distributed.task.scheduler.app.service;

import distributed.task.scheduler.app.dto.TaskRequest;
import distributed.task.scheduler.app.dto.TaskResponse;
import distributed.task.scheduler.app.model.Task;
import distributed.task.scheduler.app.model.TaskStatus;
import distributed.task.scheduler.app.model.Workflow;
import distributed.task.scheduler.app.model.WorkflowStatus;
import distributed.task.scheduler.app.repository.TaskRepository;
import distributed.task.scheduler.app.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final WorkflowRepository workflowRepository;

    // Executor map to maintain sequential execution per workflow
    private final ConcurrentHashMap<String, ExecutorService> workflowExecutors = new ConcurrentHashMap<>();

    public TaskResponse submitTask(TaskRequest taskRequest) {
        // Validate the task request
        if (taskRequest.getWorkflowName() == null || taskRequest.getTaskName() == null) {
            throw new IllegalArgumentException("Workflow name and task name must not be null");
        }

        // Find or create workflow
        Workflow workflow = workflowRepository.findByName(taskRequest.getWorkflowName())
                .orElseGet(() -> {
                    Workflow newWorkflow = new Workflow();
                    newWorkflow.setName(taskRequest.getWorkflowName());
                    newWorkflow.setWorkflowStatus(WorkflowStatus.PENDING);
                    return workflowRepository.save(newWorkflow);
                });

        // Create and save the task
        Task task = new Task();
        task.setName(taskRequest.getTaskName());
        task.setPayload(taskRequest.getPayload());
        task.setScheduledTime(taskRequest.getScheduledTime() != null ? taskRequest.getScheduledTime() : Instant.now());
        task.setWorkflow(workflow);
        task.setTaskStatus(TaskStatus.PENDING);
        task = taskRepository.save(task);

        /*workflowExecutors.computeIfAbsent(workflow.getWorkflowId(), id -> Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r);
            thread.setName("Workflow-" + workflow.getWorkflowId() + "-Executor");
            return thread;
        })).submit(() -> executeTask(task));*/

        return new TaskResponse(task.getTaskId(), workflow.getWorkflowId(), task.getTaskStatus().name());
    }

    @Transactional
    public void markRunning(String taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        task.setTaskStatus(TaskStatus.RUNNING);
        task.setUpdatedAt(Instant.now());
        taskRepository.save(task);
    }

    @Transactional
    public void markCompleted(String taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        task.setTaskStatus(status);
        task.setUpdatedAt(Instant.now());
        taskRepository.save(task);
    }


    @Transactional
    public void markRunning1(String taskId) {
        taskRepository.updateStatus(taskId, TaskStatus.RUNNING, Instant.now());
    }

    @Transactional
    public void markSuccess1(String taskId) {
        taskRepository.updateStatus(taskId, TaskStatus.SUCCESS, Instant.now());
    }

    @Transactional
    public void markFailedOrRetry(Task task) {
        if (task.getRetryCount() + 1 >= task.getMaxRetries()) {
            taskRepository.updateStatus(task.getTaskId(), TaskStatus.FAILED, Instant.now());
        } else {
            taskRepository.bumpRetryAndSetStatus(task.getTaskId(), TaskStatus.PENDING, Instant.now());
        }
    }

    public void executeTask(Map<String, Object> payload) throws Exception {
        // TODO: Implement actual execution logic
        System.out.println("Executing task with payload: " + payload);

        // Example: simulate failure
        if (payload.containsKey("fail") && Boolean.TRUE.equals(payload.get("fail"))) {
            throw new RuntimeException("Simulated task failure");
        }
    }
}
