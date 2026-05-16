package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a football player.
 */
@Entity
@Table(name = "PLAYERS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlayerEntity {

    /**
     * Auto-generated surrogate primary key.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Full name of the player.
     */
    @Column(nullable = false)
    private String name;

    /**
     * Age of the player in years.
     */
    private int age;

    /**
     * Jersey number worn by the player.
     */
    @Column(name = "jersey_number", nullable = false)
    private int number;

    /**
     * Playing position (e.g. "Goalkeeper", "Midfielder", "Forward").
     */
    @Column(nullable = false)
    private String position;

    /**
     * Nationality of the player.
     */
    private String nationality;

    /**
     * Teams this player currently belongs to (Many-to-Many, inverse side).
     */
    @ManyToMany(mappedBy = "players", fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    private List<TeamEntity> teams = new ArrayList<>();
}
