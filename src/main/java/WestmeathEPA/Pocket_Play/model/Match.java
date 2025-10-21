package WestmeathEPA.Pocket_Play.model;

import WestmeathEPA.Pocket_Play.enums.MatchStatus;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn; //For foreign key mapping
import jakarta.persistence.ManyToOne; //For many-to-one relationships
import jakarta.persistence.Table;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "matches") //Explicitly map to the 'competitions' table
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Match must be associated with a competition")
    //Many-to-one relationship with Competition
    @ManyToOne
    @JoinColumn(name = "competition_id", nullable = false) //Links to competitions.id, not nullable
    private Competition competition;

    @Min(value = 1, message = "Round number must be at least 1")
    @Column(name = "round_number", nullable = false)
    private int roundNumber; //Primitive int for NOT NULL

    //Many-to-one relationship with User for player_one_id
    @NotNull(message = "Player One cannot be null")
    @ManyToOne
    @JoinColumn(name = "player_one_id", nullable = false) //Links to users.id
    private User playerOne;

    //Many-to-one relationship with User for player_two_id
    @NotNull(message = "Player Two cannot be null")
    @ManyToOne
    @JoinColumn(name = "player_two_id", nullable = false) //Links to users.id
    private User playerTwo;

    //Many-to-one relationship with User for winner_id (can be null)
    @ManyToOne
    @JoinColumn(name = "winner_id") //Links to users.id
    private User winner;

    @Enumerated(EnumType.STRING) //Map enum to VARCHAR string in Database
    @NotNull(message = "Match status cannot be null")
    @Column(nullable = false)
    private MatchStatus status;

    @Column(name = "score_player_one") //Nullable  by default for Integer(
    // wrapper class)
    private Integer scorePlayerOne; // Use Integer (wrapper) to allow null values

    @Column(name = "score_player_two") //Nullable  by default for Integer(wrapper class)
    private Integer scorePlayerTwo; // Use Integer (wrapper) to allow null values

    @FutureOrPresent(message = "Match date and time must be in the present or future")
    @Column(name = "match_date_time")
    private LocalDateTime matchDateTime;

    @CreatedDate //Spring Data JPA annotation: automatically sets creation timestamp
    @Column(name = "created_at", updatable = false) //Maps to created_at, not updatable after creation
    private LocalDateTime createdAt;

    @LastModifiedDate //Spring Data JPA annotation: automatically updates timestamp on modification
    @Column(name = "updated_at") //Maps to updated_at
    private LocalDateTime updatedAt;
}
