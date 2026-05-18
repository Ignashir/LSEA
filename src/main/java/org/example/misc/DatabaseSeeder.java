package org.example.seed;

import org.example.entity.*;
import org.example.repository.*;

/**
 * Seeds the database with realistic football data for demonstration and testing.
 */
public class DatabaseSeeder {
    private final CoachEntity coach1, coach2;
    private final TeamEntity teamA, teamB;
    private final PlayerEntity p1, p2, p3, p4, p5, p6;
    private final StadiumEntity stadium1, stadium2;

    private final PlayerRepository playerRepo = new PlayerRepository();
    private final TeamRepository teamRepo = new TeamRepository();
    private final StadiumRepository stadiumRepo = new StadiumRepository();
    private final MatchRepository matchRepo = new MatchRepository();

    /** Constructs all entities in memory before persisting. */
    public DatabaseSeeder() {

        coach1 = CoachEntity.builder().name("Pep Guardiola").age(53).yearsOfExperience(15).preferredFormation("4-3-3").nationality("Spanish").build();

        coach2 = CoachEntity.builder().name("Jürgen Klopp").age(56).yearsOfExperience(18).preferredFormation("4-2-3-1").nationality("German").build();

        teamA = TeamEntity.builder().name("FC Barcelona").country("Spain").foundedYear(1899).coach(coach1).build();

        teamB = TeamEntity.builder().name("Borussia Dortmund").country("Germany").foundedYear(1909).coach(coach2).build();

        p1 = PlayerEntity.builder().name("Marc-André ter Stegen").age(31).number(1).position("Goalkeeper").nationality("German").build();
        p2 = PlayerEntity.builder().name("Ronald Araújo").age(25).number(4).position("Defender").nationality("Uruguayan").build();
        p3 = PlayerEntity.builder().name("Pedri").age(22).number(8).position("Midfielder").nationality("Spanish").build();
        p4 = PlayerEntity.builder().name("Robert Lewandowski").age(35).number(9).position("Forward").nationality("Polish").build();
        p5 = PlayerEntity.builder().name("Emre Can").age(30).number(23).position("Midfielder").nationality("German").build();
        p6 = PlayerEntity.builder().name("Niclas Füllkrug").age(31).number(14).position("Forward").nationality("German").build();


        stadium1 = StadiumEntity.builder()
            .name("Camp Nou").homeTeam("FC Barcelona").capacity(99_354)
            .address(AddressEntity.builder().city("Barcelona").street("Carrer d'Aristides Maillol").build())
            .build();

        stadium2 = StadiumEntity.builder()
            .name("Signal Iduna Park").homeTeam("Borussia Dortmund").capacity(81_365)
            .address(AddressEntity.builder().city("Dortmund").street("Strobelallee 50").build())
            .build();

        // ── Matches (added to stadiums for cascade) ───────────────────────────
        MatchEntity m1 = MatchEntity.builder()
            .name("UCL Group Stage — Round 1").date("2024-09-17")
            .host("FC Barcelona").guest("Borussia Dortmund")
            .hostPoints(5).guestPoints(0).hostFouls(7).guestFouls(10)
            .hostYellowCards(1).guestYellowCards(3).hostCorners(6).guestCorners(4).build();

        MatchEntity m2 = MatchEntity.builder()
            .name("La Liga — Matchday 8").date("2024-10-05")
            .host("FC Barcelona").guest("Real Madrid")
            .hostPoints(4).guestPoints(0).hostFouls(6).guestFouls(12)
            .hostYellowCards(0).guestYellowCards(2).hostCorners(9).guestCorners(3).build();

        MatchEntity m3 = MatchEntity.builder()
            .name("Bundesliga — Matchday 12").date("2024-11-02")
            .host("Borussia Dortmund").guest("Bayern Munich")
            .hostPoints(1).guestPoints(1).hostFouls(9).guestFouls(8)
            .hostYellowCards(2).guestYellowCards(1).hostCorners(5).guestCorners(7).build();

        stadium1.addMatch(m1);
        stadium1.addMatch(m2);
        stadium2.addMatch(m3);
    }

    /**
     * Persists all entities in the correct order to respect foreign key constraints.
     */
    public void seed() {
        // 1. Save standalone players first (no team yet)
        playerRepo.save(p1);
        playerRepo.save(p2);
        playerRepo.save(p3);
        playerRepo.save(p4);
        playerRepo.save(p5);
        playerRepo.save(p6);

        // 2. Save teams (coach is cascaded via CascadeType.PERSIST)
        teamRepo.save(teamA);
        teamRepo.save(teamB);

        // 3. Build Many-to-Many links (both sides maintained)
        teamRepo.addPlayerToTeam(teamA.getId(), p1.getId());
        teamRepo.addPlayerToTeam(teamA.getId(), p2.getId());
        teamRepo.addPlayerToTeam(teamA.getId(), p3.getId());
        teamRepo.addPlayerToTeam(teamA.getId(), p4.getId());
        teamRepo.addPlayerToTeam(teamB.getId(), p5.getId());
        teamRepo.addPlayerToTeam(teamB.getId(), p6.getId());

        // 4. Save stadiums (matches are cascaded via CascadeType.ALL)
        stadiumRepo.save(stadium1);
        stadiumRepo.save(stadium2);
    }
}
