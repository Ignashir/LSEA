package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity representing a football coach.
 */
@Entity
@Table(name = "COACHES")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CoachEntity {

    /**
     * Auto-generated primary key.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Full name of the coach.
     */
    @Column(nullable = false)
    private String name;

    /**
     * Age of the coach in years.
     */
    private int age;

    /**
     * Number of full years the coach has been working professionally.
     */
    @Column(name = "years_experience")
    private int yearsOfExperience;

    /**
     * Tactical formation preferred by this coach (e.g. "4-3-3", "3-5-2").
     */
    @Column(name = "preferred_formation")
    private String preferredFormation;

    /**
     * Nationality of the coach.
     */
    private String nationality;
}
