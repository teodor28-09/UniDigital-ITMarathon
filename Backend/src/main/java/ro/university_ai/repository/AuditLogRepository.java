package ro.university_ai.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.university_ai.model.entity.AuditLog;
import ro.university_ai.model.enums.AuditAction;
import java.time.LocalDateTime;
import java.util.UUID;
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    Page<AuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<AuditLog> findAllByUserEmailContainingIgnoreCaseOrderByCreatedAtDesc(String email, Pageable pageable);
    Page<AuditLog> findAllByActionOrderByCreatedAtDesc(AuditAction action, Pageable pageable);
    Page<AuditLog> findAllByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime from, LocalDateTime to, Pageable pageable);
}
