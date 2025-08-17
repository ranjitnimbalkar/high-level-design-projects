package distributed.task.scheduler.app.controller;

import distributed.task.scheduler.app.dto.TaskRequest;
import distributed.task.scheduler.app.dto.TaskResponse;
import distributed.task.scheduler.app.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/submit")
    public TaskResponse submitTask(@RequestBody TaskRequest request) {
        return taskService.submitTask(request);
    }

}
