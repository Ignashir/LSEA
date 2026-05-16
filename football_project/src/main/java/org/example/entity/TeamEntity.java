package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a football team.
 */
@Entity
@Table(name = "TEAMS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TeamEntity {

    /**
     * Auto-generated primary key (surrogate key strategy).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Official name of the football club (e.g. "FC Barcelona").
     * Must be unique and not null.
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * The country or city the team represents.
     */
    @Column(nullable = false)
    private String country;

    /**
     * Year the club was founded.
     */
    private int foundedYear;

    /**
     * Head coach of this team.
     * Cascade PERSIST/MERGE so saving a team also saves a new coach.</p>
     */
    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinColumn(name = "coach_id")
    @ToString.Exclude
    private CoachEntity coach;

    /**
     * Players currently registered in this team.
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
        name = "TEAM_PLAYERS",
        joinColumns        = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    @Builder.Default
    @ToString.Exclude
    private List<PlayerEntity> players = new ArrayList<>();

    /**
     * Convenience method — adds a player to both sides of the bidirectional relation.
     *
     * @param player the player to register in this team
     */
    public void addPlayer(PlayerEntity player) {
        players.add(player);
        player.getTeams().add(this);
    }

    /**
     * Convenience method — removes a player from both sides of the bidirectional relation.
     *
     * @param player the player to remove from this team
     */
    public void removePlayer(PlayerEntity player) {
        players.remove(player);
        player.getTeams().remove(this);
    }
}
