package ro.university_ai.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.User;
import ro.university_ai.model.enums.CourseStatus;
import java.util.List;
import java.util.UUID;
public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findAllByProfessorOrderByCreatedAtDesc(User professor);
    List<Course> findAllByOrderByCreatedAtDesc();
    List<Course> findAllByStatusOrderByCreatedAtDesc(CourseStatus status);
}
