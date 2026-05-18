package org.example;

import org.example.entity.*;
import org.example.performance.PerformanceTest;
import org.example.repository.*;
import org.example.seed.DatabaseSeeder;
import org.example.util.JPAUtil;

import java.util.List;

/**
 * Application entry point.
 *
 * <p>Demonstrates all required database operations in sequence:</p>
 * <ol>
 *   <li>Seed realistic data (ADD)</li>
 *   <li>Read with parameterised queries (OBTAIN)</li>
 *   <li>Update records (UPDATE)</li>
 *   <li>Delete records (DELETE)</li>
 *   <li>Run performance / efficiency tests</li>
 * </ol>
 *
 * <p>All operations use transactions (enforced in the repository layer).</p>
 */
public class JPAMain {
    // ── Repository singletons (stateless, thread-safe) ───────────────────────
    private static final PlayerRepository  playerRepo  = new PlayerRepository();
    private static final TeamRepository    teamRepo    = new TeamRepository();
    private static final StadiumRepository stadiumRepo = new StadiumRepository();
    private static final MatchRepository   matchRepo   = new MatchRepository();

    /**
     * Main method — runs the full demo then the performance tests.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            System.out.println("1. SEEDING DATA");
            new DatabaseSeeder().seed();
            System.out.println("Seed complete.");

            System.out.println("2. READING DATA (parameterised queries)");
            demoRead();

            System.out.println("3. UPDATING DATA");
            demoUpdate();

            System.out.println("4. DELETING DATA");
            demoDelete();

            System.out.println("5. PERFORMANCE TESTS");
            new PerformanceTest().runAll();

        } finally {
            JPAUtil.close();
        }
    }

    /**
     * Demonstrates reading data with several parameterised queries.
     */
    private static void demoRead() {

        // All stadiums
        System.out.println("All stadiums:");
        stadiumRepo.findAll().forEach(s ->
            System.out.printf("  id=%d name=%s  cap=%d  city=%s%n", s.getId(), s.getName(), s.getCapacity(), s.getAddress().getCity()));

        // Stadiums with capacity >= 80 000
        System.out.println("\nStadiums with capacity >= 80,000:");
        stadiumRepo.findByMinCapacity(80_000).forEach(s -> System.out.printf("  id=%d name=%s  cap=%d%n", s.getId(), s.getName(), s.getCapacity()));

        // All players
        System.out.println("\nAll players:");
        playerRepo.findAll().forEach(p ->
            System.out.printf("  id=%d number=%d name=%s position=%s nationality=%s%n",
                p.getId(), p.getNumber(), p.getName(), p.getPosition(), p.getNationality()));

        // Players by position — parameterised query
        System.out.println("\nForwards:");
        playerRepo.findByPosition("Forward").forEach(p ->
            System.out.printf("  id=%d name=%s  age=%d%n", p.getId(), p.getName(), p.getAge()));

        // Players in age range — multi-parameter query
        System.out.println("\nPlayers aged 22-30:");
        playerRepo.findByAgeRange(22, 30).forEach(p ->
            System.out.printf("  id=%d name=%s  age=%d%n", p.getId(), p.getName(), p.getAge()));

        // Matches involving FC Barcelona
        System.out.println("\nMatches involving FC Barcelona:");
        matchRepo.findByTeam("FC Barcelona").forEach(m ->
            System.out.printf("  id=%d date=%s  host=%s  hostPoints=%d  guestPoints=%d  guest=%s%n",
                m.getId(), m.getDate(), m.getHost(),
                m.getHostPoints(), m.getGuestPoints(), m.getGuest()));

        // High-scoring matches (>= 4 total goals)
        System.out.println("\nHigh-scoring matches (>= 4 goals total):");
        matchRepo.findHighScoringMatches(4).forEach(m ->
            System.out.printf("  id=%d name=%s  hostPoints=%d  guestPoints=%d%n",
                m.getId(), m.getName(), m.getHostPoints(), m.getGuestPoints()));

        // Teams
        System.out.println("\nAll teams:");
        teamRepo.findAll().forEach(t ->
            System.out.printf("  id=%d name=%s  founded=%d  coach=%s%n",
                t.getId(), t.getName(), t.getFoundedYear(),
                t.getCoach() != null ? t.getCoach().getName() : "none"));
    }

    /**
     * Demonstrates updating a stadium's capacity, a player's number,
     * a match score, and a coach's preferred formation.
     */
    private static void demoUpdate() {

        // Update stadium capacity
        stadiumRepo.findAll().stream().findFirst().ifPresent(s -> {
            int newCap = s.getCapacity() + 5000;
            stadiumRepo.updateCapacity(s.getId(), newCap).ifPresent(updated ->
                System.out.printf("Updated stadium '%s' capacity → %d%n",
                    updated.getName(), updated.getCapacity()));
        });

        // Update player jersey number
        playerRepo.findByPosition("Goalkeeper").stream().findFirst().ifPresent(gk -> {
            playerRepo.updateNumber(gk.getId(), 99).ifPresent(updated ->
                System.out.printf("Updated goalkeeper '%s' number → %d%n",
                    updated.getName(), updated.getNumber()));
        });

        // Update match score
        matchRepo.findAll().stream().findFirst().ifPresent(m -> {
            matchRepo.updateScore(m.getId(), 3, 1).ifPresent(updated ->
                System.out.printf("Updated match '%s' score → %d-%d%n",
                    updated.getName(), updated.getHostPoints(), updated.getGuestPoints()));
        });

        // Update coach formation
        teamRepo.findAll().stream().findFirst().ifPresent(t -> {
            teamRepo.updateCoachFormation(t.getId(), "3-4-3").ifPresent(updated ->
                System.out.printf("Updated %s coach formation → %s%n",
                    updated.getName(), updated.getCoach().getPreferredFormation()));
        });
    }

    /**
     * Demonstrates deleting a player from the database (and its many-to-many links).
     * Also adds and then removes a transient match to show cascade delete.
     */
    private static void demoDelete() {

        // Delete one player
        List<PlayerEntity> allPlayers = playerRepo.findAll();
        if (!allPlayers.isEmpty()) {
            PlayerEntity toDelete = allPlayers.get(allPlayers.size() - 1);
            boolean deleted = playerRepo.delete(toDelete.getId());
            System.out.printf("Deleted player '%s': %b%n", toDelete.getName(), deleted);
        }

        // Add a transient match, then delete it
        List<StadiumEntity> stadiums = stadiumRepo.findAll();
        if (!stadiums.isEmpty()) {
            StadiumEntity s = stadiums.get(0);
            MatchEntity tempMatch = MatchEntity.builder()
                .name("Friendly Test Match").date("2025-01-01")
                .host("Team Alpha").guest("Team Beta")
                .hostPoints(2).guestPoints(2)
                .stadium(s).build();
            MatchEntity saved = matchRepo.save(tempMatch);
            System.out.printf("Created transient match id=%d%n", saved.getId());

            boolean matchDeleted = matchRepo.delete(saved.getId());
            System.out.printf("Deleted transient match id=%d: %b%n", saved.getId(), matchDeleted);
        }
    }
}
