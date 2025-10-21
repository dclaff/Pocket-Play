package WestmeathEPA.Pocket_Play.model;

import WestmeathEPA.Pocket_Play.enums.CompetitionType;
import WestmeathEPA.Pocket_Play.enums.CompetitionStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "competitions") //Explicitly map to the 'competitions' table
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Competition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Competition name cannot be blank")
    @Size(min = 3, max = 100, message = "Competition name must be between 3 and 100 characters")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Competition type cannot be null")
    @Enumerated(EnumType.STRING) //Map enum to VARCHAR string in Database
    @Column(nullable = false)
    private CompetitionType type;

    @NotNull(message = "Competition status cannot be null")
    @Enumerated(EnumType.STRING) //Map enum to VARCHAR string in Database
    @Column(nullable = false)
    private CompetitionStatus status;

    @FutureOrPresent(message = "Start date must be in the present or future")
    @Column(name = "start_date") //Maps the column name in the Database
    private LocalDateTime startDate;

    @FutureOrPresent(message = "End date must be in the present or future")
    @Column(name = "end_date") //Maps the column name in the Database
    private LocalDateTime endDate;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
