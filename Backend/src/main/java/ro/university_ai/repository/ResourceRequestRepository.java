package ro.university_ai.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.ResourceRequest;
import ro.university_ai.model.enums.RequestStatus;
import ro.university_ai.model.enums.ResourceType;
import java.util.List;
import java.util.UUID;
public interface ResourceRequestRepository extends JpaRepository<ResourceRequest, UUID> {
    List<ResourceRequest> findAllByCourseOrderByCreatedAtDesc(Course course);
    List<ResourceRequest> findAllByStatusOrderByCreatedAtDesc(RequestStatus status);
    @Query("SELECT COALESCE(SUM(r.amountRequested), 0) FROM ResourceRequest r " +
           "WHERE r.course = :course AND r.resourceType = :type AND r.status = :status")
    long sumAmountByCourseAndTypeAndStatus(@Param("course") Course course,
                                           @Param("type") ResourceType type,
                                           @Param("status") RequestStatus status);
}
