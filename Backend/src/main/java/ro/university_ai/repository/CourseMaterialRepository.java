package ro.university_ai.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.CourseMaterial;
import java.util.List;
import java.util.UUID;
public interface CourseMaterialRepository extends JpaRepository<CourseMaterial, UUID> {
    List<CourseMaterial> findAllByCourseOrderByCreatedAtDesc(Course course);
}
