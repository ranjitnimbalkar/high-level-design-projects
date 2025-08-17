package distributed.task.scheduler.app.repository;

import distributed.task.scheduler.app.model.Task;
import distributed.task.scheduler.app.model.TaskStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t FROM Task t
        WHERE t.taskStatus = 'PENDING'
        ORDER BY t.scheduledTime ASC
    """)
    List<Task> findPendingTasks(Pageable pageable);

    @Modifying
    @Query("""
        UPDATE Task t SET t.taskStatus = :status, t.updatedAt = :now
        WHERE t.taskId = :taskId
    """)
    int updateStatus(@Param("taskId") String taskId,
                     @Param("status") TaskStatus status,
                     @Param("now") Instant now);

    @Modifying
    @Query("""
        UPDATE Task t SET t.retryCount = t.retryCount + 1, t.taskStatus = :status, t.updatedAt = :now
        WHERE t.taskId = :taskId
    """)
    int bumpRetryAndSetStatus(@Param("taskId") String taskId,
                              @Param("status") TaskStatus status,
                              @Param("now") Instant now);

}
