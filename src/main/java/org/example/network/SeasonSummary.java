package org.example.network;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
public record SeasonSummary(
        String season,
        Map<String, Integer> teamPoints,
        Map<String, Integer> teamGoals,
        Map<String, Integer> teamFouls
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}