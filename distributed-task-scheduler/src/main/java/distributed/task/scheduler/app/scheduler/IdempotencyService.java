package distributed.task.scheduler.app.scheduler;

import distributed.task.scheduler.app.model.IdempotencyRecord;
import distributed.task.scheduler.app.repository.IdempotencyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRecordRepository repository;

    /**
     * Tries to register the idempotency key.
     * @return true if this is the first time seeing this key, false if already processed.
     */
    @Transactional
    public boolean tryRegister(String idempotencyKey) {
        try {
            if(repository.existsById(idempotencyKey))
                return false;
            repository.save(new IdempotencyRecord(idempotencyKey));
            return true; // First time processing
        } catch (DataIntegrityViolationException e) {
            return false; // Duplicate key
        }
    }

}
