package distributed.task.scheduler.app.service;

import distributed.task.scheduler.app.dto.TaskExecutionRequest;
import distributed.task.scheduler.app.model.Task;
import distributed.task.scheduler.app.model.TaskStatus;
import distributed.task.scheduler.app.repository.TaskRepository;
import distributed.task.scheduler.app.scheduler.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaskExecutionConsumer {

    private final TaskService taskService;
    private final TaskRepository taskRepository;
    private final IdempotencyService idempotencyService;

    @KafkaListener(topics = "task-execute-v1", containerFactory = "kafkaListenerContainerFactory")
    public void listen(TaskExecutionRequest request, Acknowledgment ack) {

        if (!idempotencyService.tryRegister(request.getIdempotencyKey())) {
            log.info("Skipping duplicate message with key: {}", request.getIdempotencyKey());
            return;
        }

        String taskId = request.getTaskId();

        try {
            Task task = taskRepository.findById(taskId).orElse(null);
            if (task == null) {
                ack.acknowledge();
                return; // task not in DB, skip
            }

            if (task.isCompleted()) {
                ack.acknowledge();
                return; // already processed
            }

            taskService.markRunning(taskId);

            taskService.executeTask(request.getPayload());

            taskService.markCompleted(taskId, TaskStatus.SUCCESS);

            ack.acknowledge();

        } catch (Exception ex) {
            handleRetryOrFailure(request);
            throw new RuntimeException(ex); // let DefaultErrorHandler retry/DLQ
        }
    }

    private void handleRetryOrFailure(TaskExecutionRequest request) {
        Task task = taskRepository.findById(request.getTaskId()).orElse(null);
        if (task == null) return;

        int retries = task.getRetryCount() + 1;
        task.setRetryCount(retries);
        task.setUpdatedAt(Instant.now());

        if (retries >= task.getMaxRetries()) {
            task.setTaskStatus(TaskStatus.FAILED);
        } else {
            task.setTaskStatus(TaskStatus.PENDING); // ready for retry
        }

        taskRepository.save(task);
    }
}


