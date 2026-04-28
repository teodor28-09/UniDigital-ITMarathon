package ro.university_ai.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.Submission;
import ro.university_ai.model.entity.User;
import java.util.List;
import java.util.UUID;
public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    List<Submission> findAllByStudentAndCourseOrderByCreatedAtDesc(User student, Course course);
}
