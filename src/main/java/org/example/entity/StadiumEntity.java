package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a football stadium.
 */
@Entity
@Table(name = "STADIUMS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StadiumEntity {

    /**
     * Auto-generated primary key.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Official name of the stadium (e.g. "Camp Nou").
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * Name of the home team that primarily uses this stadium.
     */
    @Column(name = "home_team", nullable = false)
    private String homeTeam;

    /**
     * Maximum spectator capacity.
     */
    @Column(nullable = false)
    private int capacity;

    /**
     * Physical address of the stadium, stored as embedded columns.
     */
    @Embedded
    private AddressEntity address;

    /**
     * All matches that have been played (or are scheduled) at this stadium.
     */
    @OneToMany(mappedBy = "stadium", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    private List<MatchEntity> matches = new ArrayList<>();

    /**
     * Convenience method that wires both sides of the bidirectional relation.
     *
     * @param match the match to associate with this stadium
     */
    public void addMatch(MatchEntity match) {
        matches.add(match);
        match.setStadium(this);
    }

    /**
     * Convenience method that removes a match from both sides of the relation.
     *
     * @param match the match to dissociate from this stadium
     */
    public void removeMatch(MatchEntity match) {
        matches.remove(match);
        match.setStadium(null);
    }
}
