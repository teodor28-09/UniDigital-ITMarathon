package ro.university_ai.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.StudentResourceBalance;
import ro.university_ai.model.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface StudentResourceBalanceRepository extends JpaRepository<StudentResourceBalance, UUID> {
    Optional<StudentResourceBalance> findByStudentAndCourse(User student, Course course);
    List<StudentResourceBalance> findAllByCourse(Course course);

    @Query("SELECT COALESCE(SUM(b.tokenBalance), 0) FROM StudentResourceBalance b WHERE b.course = :course")
    long sumTokenBalanceByCourse(@Param("course") Course course);

    @Query("SELECT COALESCE(SUM(b.vpsBalance), 0) FROM StudentResourceBalance b WHERE b.course = :course")
    long sumVpsBalanceByCourse(@Param("course") Course course);

    @Query("SELECT COALESCE(SUM(b.vpsBalance), 0) FROM StudentResourceBalance b")
    long sumAllVpsBalance();
}
