package org.example.network;

import java.io.Serial;
import java.io.Serializable;

public record MatchResult(
        String season,
        String host,
        String guest,
        int hostGoals,
        int guestGoals
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public String toString() {
        return season + " | " + host + " " + hostGoals + "-" + guestGoals + " " + guest;
    }
}