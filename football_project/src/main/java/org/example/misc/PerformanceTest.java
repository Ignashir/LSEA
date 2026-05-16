package org.example.performance;

import org.example.entity.*;
import org.example.repository.*;
import org.example.util.JPAUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Performance and efficiency tests for the Football JPA application.
 */
public class PerformanceTest {
    /** Repository instances used throughout the tests. */
    private final PlayerRepository playerRepo = new PlayerRepository();
    private final TeamRepository teamRepo = new TeamRepository();
    private final StadiumRepository stadiumRepo = new StadiumRepository();
    private final MatchRepository matchRepo = new MatchRepository();

    // Entry point

    /**
     * Runs all performance tests in sequence and prints a summary report.
     */
    public void runAll() {
        System.out.println("PERFORMANCE TESTS");

        testBulkPlayerInsert(100);
        testBulkPlayerInsert(500);
        testBulkPlayerInsert(1000);

        testBulkReadAll();
        testParameterisedQuery();
        testCascadingStadiumInsert(50);
        testMemoryUsage(1000);

        System.out.println("\n── All tests completed. ──\n");
    }

    // Individual test methods

    /**
     * Measures the time required to insert {@code count} {@link PlayerEntity} records
     * one-by-one (individual transactions per record).
     *
     * @param count number of players to insert
     */
    public void testBulkPlayerInsert(int count) {
        System.out.printf("%n[TEST] Bulk insert — %d players (individual transactions)%n", count);
        List<Long> ids = new ArrayList<>();
        long start = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            PlayerEntity p = PlayerEntity.builder()
                .name("PerfPlayer_" + i)
                .age(18 + (i % 20))
                .number(i + 1)
                .position(pickPosition(i))
                .nationality("TestNation")
                .build();
            PlayerEntity saved = playerRepo.save(p);
            ids.add(saved.getId());
        }

        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("  Inserted %d records in %d ms  (%.2f ms/record)%n",
            count, elapsed, (double) elapsed / count);

        // Clean up inserted records
        ids.forEach(playerRepo::delete);
        System.out.printf("  Cleanup done.%n");
    }

    /**
     * Measures the time needed to load all players from the database in a single query.
     */
    public void testBulkReadAll() {
        System.out.println("\n[TEST] Bulk read — findAll() players");
        long start = System.currentTimeMillis();
        List<PlayerEntity> players = playerRepo.findAll();
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("  Read %d records in %d ms%n", players.size(), elapsed);
    }

    /**
     * Measures the time for a parameterised query filtering players by position.
     */
    public void testParameterisedQuery() {
        System.out.println("\n[TEST] Parameterised query — findByPosition('Forward')");

        // Insert a small fixture data set
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            PlayerEntity p = PlayerEntity.builder()
                .name("QPlayer_" + i).age(22).number(200 + i)
                .position(i % 3 == 0 ? "Forward" : "Midfielder")
                .nationality("Nation").build();
            ids.add(playerRepo.save(p).getId());
        }

        long start = System.currentTimeMillis();
        List<PlayerEntity> forwards = playerRepo.findByPosition("Forward");
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("  Found %d forwards in %d ms%n", forwards.size(), elapsed);

        ids.forEach(playerRepo::delete);
    }

    /**
     * Tests cascaded insert of stadiums each containing {@code matchesPerStadium} matches.
     *
     * @param matchesPerStadium number of matches to attach to each stadium
     */
    public void testCascadingStadiumInsert(int matchesPerStadium) {
        System.out.printf("%n[TEST] Cascading insert — 5 stadiums × %d matches each%n", matchesPerStadium);
        List<Long> stadiumIds = new ArrayList<>();
        long start = System.currentTimeMillis();

        for (int s = 0; s < 5; s++) {
            StadiumEntity stadium = StadiumEntity.builder()
                .name("PerfStadium_" + s)
                .homeTeam("PerfTeam_" + s)
                .capacity(30_000 + s * 1000)
                .address(AddressEntity.builder().city("TestCity").street("Perf St " + s).build())
                .build();

            for (int m = 0; m < matchesPerStadium; m++) {
                MatchEntity match = MatchEntity.builder()
                    .name("Round " + m)
                    .date("2024-0" + (m % 9 + 1) + "-01")
                    .host("Home " + m)
                    .guest("Away " + m)
                    .hostPoints(m % 4)
                    .guestPoints((m + 1) % 4)
                    .build();
                stadium.addMatch(match);
            }

            StadiumEntity saved = stadiumRepo.save(stadium);
            stadiumIds.add(saved.getId());
        }

        long elapsed = System.currentTimeMillis() - start;
        int total = 5 * matchesPerStadium;
        System.out.printf("  Inserted 5 stadiums + %d matches in %d ms (%.2f ms/record)%n", total, elapsed, (double) elapsed / (5 + total));

        stadiumIds.forEach(stadiumRepo::delete);
        System.out.println("  Cleanup done.");
    }

    /**
     * Measures heap memory usage before and after inserting {@code count} players.
     *
     * @param count number of players to insert for the memory stress test
     */
    public void testMemoryUsage(int count) {
        System.out.printf("%n[TEST] Memory usage — inserting and loading %d players%n", count);
        Runtime rt = Runtime.getRuntime();

        System.gc();
        long memBefore = rt.totalMemory() - rt.freeMemory();

        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            PlayerEntity p = PlayerEntity.builder()
                .name("MemPlayer_" + i).age(20 + i % 15)
                .number(3000 + i).position("Midfielder").nationality("N").build();
            ids.add(playerRepo.save(p).getId());
        }

        // Read back all records into memory
        playerRepo.findAll();

        long memAfter = rt.totalMemory() - rt.freeMemory();
        System.out.printf("  Heap before: %6d KB%n", memBefore / 1024);
        System.out.printf("  Heap after:  %6d KB%n", memAfter  / 1024);
        System.out.printf("  Delta:       %6d KB%n", (memAfter - memBefore) / 1024);

        ids.forEach(playerRepo::delete);
        System.gc();
        long memAfterCleanup = rt.totalMemory() - rt.freeMemory();
        System.out.printf("  Heap after cleanup: %6d KB%n", memAfterCleanup / 1024);
    }

    /**
     * Returns a position name based on an index to distribute positions evenly.
     *
     * @param i the loop index
     * @return a position string
     */
    private static String pickPosition(int i) {
        return switch (i % 4) {
            case 0  -> "Goalkeeper";
            case 1  -> "Defender";
            case 2  -> "Midfielder";
            default -> "Forward";
        };
    }
}
