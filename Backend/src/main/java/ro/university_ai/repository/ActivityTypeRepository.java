package ro.university_ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.university_ai.model.entity.ActivityType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ActivityTypeRepository extends JpaRepository<ActivityType, UUID> {

    List<ActivityType> findAllByOrderByNameAsc();

    List<ActivityType> findAllByIsActiveTrueOrderByNameAsc();

    boolean existsByName(String name);

    Optional<ActivityType> findByName(String name);
}

