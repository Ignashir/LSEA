package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity representing a single football match.
 */
@Entity
@Table(name = "MATCHES")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MatchEntity {

    /**
     * Auto-generated primary key.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    /**
     * Human-readable identifier for the match round (e.g. "Round 12").
     */
    @Column(nullable = false)
    private String name;

    /**
     * Date of the match in ISO format (yyyy-MM-dd).
     */
    @Column(nullable = false)
    private String date;

    /**
     * Name of the host (home) team.
     */
    @Column(name = "host_team", nullable = false)
    private String host;

    /**
     * Name of the guest (away) team.
     */
    @Column(name = "guest_team", nullable = false)
    private String guest;

    // ── Match statistics ────────────────────────────────────────────────────

    /** Goals scored by the host team. */
    @Column(name = "host_points")
    private int hostPoints;

    /** Goals scored by the guest team. */
    @Column(name = "guest_points")
    private int guestPoints;

    /** Fouls committed by the host team. */
    @Column(name = "host_fouls")
    private int hostFouls;

    /** Fouls committed by the guest team. */
    @Column(name = "guest_fouls")
    private int guestFouls;

    /** Yellow cards received by the host team. */
    @Column(name = "host_yellow_cards")
    private int hostYellowCards;

    /** Yellow cards received by the guest team. */
    @Column(name = "guest_yellow_cards")
    private int guestYellowCards;

    /** Red cards received by the host team. */
    @Column(name = "host_red_cards")
    private int hostRedCards;

    /** Red cards received by the guest team. */
    @Column(name = "guest_red_cards")
    private int guestRedCards;

    /** Corner kicks awarded to the host team. */
    @Column(name = "host_corners")
    private int hostCorners;

    /** Corner kicks awarded to the guest team. */
    @Column(name = "guest_corners")
    private int guestCorners;

    /**
     * The stadium where this match is played.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stadium_id")
    @ToString.Exclude
    private StadiumEntity stadium;
}
