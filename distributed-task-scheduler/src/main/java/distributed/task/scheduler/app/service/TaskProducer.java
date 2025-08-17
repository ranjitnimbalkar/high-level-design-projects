package distributed.task.scheduler.app.service;

import distributed.task.scheduler.app.dto.TaskExecutionRequest;
import distributed.task.scheduler.app.model.Task;
import distributed.task.scheduler.app.model.TaskStatus;
import distributed.task.scheduler.app.repository.TaskRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class TaskProducer {

    private static final int BATCH_SIZE = 50;
    private static final String TOPIC = "task-execute-v1";

    private final TaskRepository taskRepository;
    private final KafkaTemplate<String, TaskExecutionRequest> kafkaTemplate;

    public TaskProducer(TaskRepository taskRepository, KafkaTemplate<String, TaskExecutionRequest> kafkaTemplate) {
        this.taskRepository = taskRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public void claimAndPublishPendingTasks() {
        List<Task> tasks = taskRepository.findPendingTasks(PageRequest.of(0, BATCH_SIZE));

        for (Task task : tasks) {
            // Claim task
            task.setTaskStatus(TaskStatus.RUNNING);
            task.setUpdatedAt(Instant.now());

            // Prepare Kafka message
            TaskExecutionRequest request = new TaskExecutionRequest(
                    task.getTaskId(),
                    task.getWorkflow().getWorkflowId(),
                    task.getRetryCount() + 1, // attempt count
                    task.getTaskId() + "-" + (task.getRetryCount() + 1), // idempotency key
                    task.getPayload()
            );

            // Publish asynchronously
            kafkaTemplate.send(TOPIC, task.getWorkflow().getWorkflowId(), request);
        }
        // Transaction commit = DB updated + Kafka sends are flushed
    }
}
