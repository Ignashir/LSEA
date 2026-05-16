package org.example.person;

import java.util.Comparator;

public class PlayerNumberComparator implements Comparator<Player> {
    @Override
    public int compare(Player p1, Player p2) {
        return Integer.compare(p1.getNumber(), p2.getNumber());
    }
}