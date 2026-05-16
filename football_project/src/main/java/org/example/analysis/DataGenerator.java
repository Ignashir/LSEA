package org.example.analysis;

import org.example.match.Match;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Generates randomised {@link Match} data without storing all matches in memory at once.
 * Each season is identified by a seed so its matches can be reproduced on demand
 * inside {@link SeasonAnalyzer} without ever holding a large collection in the heap.
 */
public class DataGenerator {

    /** Pool of team names used when generating fixtures. */
    private static final String[] TEAMS = {
            "Arsenal", "Chelsea", "Liverpool", "Manchester City", "Manchester United",
            "Tottenham", "Newcastle", "Aston Villa", "West Ham", "Everton",
            "Leicester", "Brighton", "Wolves", "Brentford", "Fulham",
            "Crystal Palace", "Bournemouth", "Nottingham Forest", "Burnley", "Sheffield United"
    };

    /**
     * Builds a map of season label to random seed.
     * No {@link Match} objects are created here — they are generated on demand by {@link SeasonAnalyzer}.
     *
     * @param numberOfSeasons how many seasons to register
     * @return map of season label to random seed
     */
    public static Map<String, Long> generateSeasonSeeds(int numberOfSeasons) {
        Map<String, Long> seeds = new HashMap<>();
        int startYear = 2000;
        Random seeder = new Random(42);

        for (int s = 0; s < numberOfSeasons; s++) {
            String label = (startYear + s) + "/" + (startYear + s + 1);
            seeds.put(label, seeder.nextLong());
        }

        return seeds;
    }

    /**
     * Generates one match using the provided random instance.
     * Called per-match inside {@link SeasonAnalyzer} so no large list is held in memory.
     *
     * @param rng   random instance seeded per season
     * @param index match index within the season
     * @return a fully populated {@link Match}
     */
    public static Match generateMatch(Random rng, int index) {
        int hi = rng.nextInt(TEAMS.length);
        int gi = rng.nextInt(TEAMS.length);
        while (gi == hi) gi = rng.nextInt(TEAMS.length);

        String host = TEAMS[hi];
        String guest = TEAMS[gi];
        String matchday = "MD" + (index + 1);
        String date = (2000 + index % 30) + "-" + String.format("%02d", (index % 12) + 1) + "-01";

        Match m = new Match(matchday, date, host + " Stadium", host, guest);
        m.setHostPoints(rng.nextInt(7));
        m.setGuestPoints(rng.nextInt(7));
        m.setHostYellowCards(rng.nextInt(6));
        m.setGuestYellowCards(rng.nextInt(6));
        m.setHostRedCards(rng.nextInt(3));
        m.setGuestRedCards(rng.nextInt(3));
        m.setHostFouls(rng.nextInt(20) + 5);
        m.setGuestFouls(rng.nextInt(20) + 5);
        m.setHostCorners(rng.nextInt(12));
        m.setGuestCorners(rng.nextInt(12));
        return m;
    }
}