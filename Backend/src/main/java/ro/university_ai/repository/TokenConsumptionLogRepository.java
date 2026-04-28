package ro.university_ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.TokenConsumptionLog;
import ro.university_ai.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface TokenConsumptionLogRepository extends JpaRepository<TokenConsumptionLog, UUID> {
    List<TokenConsumptionLog> findAllByStudentAndCourseOrderByCreatedAtDesc(User student, Course course);

    @Query("SELECT COALESCE(SUM(t.tokensConsumed), 0) FROM TokenConsumptionLog t WHERE t.course = :course")
    long sumTokensConsumedByCourse(@Param("course") Course course);

    @Query("SELECT COALESCE(SUM(t.tokensConsumed), 0) FROM TokenConsumptionLog t WHERE t.student = :student AND t.course = :course")
    long sumTokensConsumedByStudentAndCourse(@Param("student") User student, @Param("course") Course course);

    @Query("SELECT COALESCE(SUM(t.tokensConsumed), 0) FROM TokenConsumptionLog t")
    long sumAllTokensConsumed();
}
