package distributed.task.scheduler.app.scheduler;

import distributed.task.scheduler.app.service.TaskProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PendingTaskScheduler {

    private final TaskProducer taskProducer;

    @Scheduled(fixedDelay = 20000, initialDelay = 5) // every 20 seconds, starting after 5 seconds
    public void dispatchPendingTasks() {
        System.out.println("Dispatching pending tasks...");
        taskProducer.claimAndPublishPendingTasks();
    }

}
