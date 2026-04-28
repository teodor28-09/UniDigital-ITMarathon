package ro.university_ai.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.Enrollment;
import ro.university_ai.model.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    List<Enrollment> findAllByStudentOrderByEnrolledAtDesc(User student);
    List<Enrollment> findAllByCourseOrderByEnrolledAtDesc(Course course);
    boolean existsByStudentAndCourse(User student, Course course);
    long countByCourse(Course course);
    Optional<Enrollment> findByStudentAndCourse(User student, Course course);
}
