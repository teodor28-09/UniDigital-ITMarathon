package ro.university_ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.university_ai.model.entity.ResourcePool;
import ro.university_ai.model.enums.ResourceType;

import java.util.Optional;
import java.util.UUID;

public interface ResourcePoolRepository extends JpaRepository<ResourcePool, UUID> {

    Optional<ResourcePool> findByType(ResourceType type);
}

