package distributed.task.scheduler.app.repository;

import distributed.task.scheduler.app.model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkflowRepository extends JpaRepository<Workflow, String> {

    // Method to find a workflow by its name
    Optional<Workflow> findByName(String name);
}
