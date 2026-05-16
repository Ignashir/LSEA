package org.example;

import org.example.building.Address;
import org.example.building.Stadium;
import org.example.person.Coach;
import org.example.person.Player;
import org.example.person.PlayerNumberComparator;

import java.util.*;

public class SimulationMain {

    public static void main(String[] args) {
        System.out.println("simulation");

        Player p1 = new Player("Robert Lewandowski", 35, 9, "Attacker");
        Player p2 = new Player("Leo Messi", 39, 10, "Attacker");
        Player p3 = new Player("Wojciech Szczesny", 33, 1, "Goalkeeper");

        Coach coach1 = new Coach("Pep Guardiola", 51, 20, "3-5-2");
        Coach coach2 = new Coach("Hansi Flick", 58, 25, "4-3-3");

        Address adr1 = new Address("Warszawa", "Narodowa");
        Stadium s1 = new Stadium("PGE Narodowy", adr1, "Polska", 58000);
        Stadium s2 = new Stadium("PGE Narodowy", adr1, "Polska", 58000);


        List<Player> playersList = new ArrayList<>();
        playersList.add(p1);
        playersList.add(p2);
        playersList.add(p3);
        System.out.println("ArrayList:");
        for (Player p : playersList) {
            System.out.println(" - " + p.toString());
        }

        Set<Stadium> stadiumsSet = new HashSet<>();
        stadiumsSet.add(s1);
        stadiumsSet.add(s2);
        System.out.println("\nHashSet:");
        System.out.println(" - size: " + stadiumsSet.size());

        Map<Integer, Player> shirtNumbersMap = new HashMap<>();
        shirtNumbersMap.put(p1.getNumber(), p1);
        shirtNumbersMap.put(p2.getNumber(), p2);
        System.out.println("\nHashMap:");
        System.out.println(" - number 9: " + shirtNumbersMap.get(9).getName());

        Map<String, Coach> coachesTreeMap = new TreeMap<>();
        coachesTreeMap.put(coach1.getName(), coach1);
        coachesTreeMap.put(coach2.getName(), coach2);
        System.out.println("\n4. TreeMap:");
        for (Map.Entry<String, Coach> entry : coachesTreeMap.entrySet()) {
            System.out.println(" - " + entry.getKey() + ": " + entry.getValue().getPreferredFormation());
        }


        System.out.println("A) no sort:");
        for (Player p : playersList) System.out.println(p);

        Collections.sort(playersList);
        System.out.println("\nB) natural:");
        for (Player p : playersList) System.out.println(p);

        playersList.sort(new PlayerNumberComparator());
        System.out.println("\nC) alternative:");
        for (Player p : playersList) System.out.println(p);
    }
}