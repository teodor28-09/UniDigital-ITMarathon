package ro.university_ai.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import ro.university_ai.model.enums.CourseStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id", nullable = false)
    private User professor;

    @Column(name = "max_students", nullable = false)
    private int maxStudents;

    @Column(name = "tokens_per_student", nullable = false)
    private long tokensPerStudent;

    @Column(name = "vps_per_student", nullable = false)
    private long vpsPerStudent;

    // Set by admin when allocating resources (10% of course total)
    @Column(name = "professor_extra_tokens", nullable = false)
    private long professorExtraTokens;

    @Column(name = "professor_extra_vps", nullable = false)
    private long professorExtraVps;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CourseStatus status = CourseStatus.PENDING_RESOURCES;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

