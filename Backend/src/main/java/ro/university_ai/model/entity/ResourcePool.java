package ro.university_ai.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import ro.university_ai.model.enums.ResourceType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "resource_pool")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ResourcePool {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private ResourceType type;

    @Column(name = "total_amount", nullable = false)
    private long totalAmount;

    @Column(name = "allocated_amount", nullable = false)
    private long allocatedAmount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public long getAvailableAmount() {
        return totalAmount - allocatedAmount;
    }
}

