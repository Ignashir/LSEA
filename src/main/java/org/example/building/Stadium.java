package org.example.building;

import java.util.Objects;

public class Stadium extends Building{
    private final String homeTeam;
    private int capacity;

    public Stadium(String name, Address address, String homeTeam, int capacity) {
        super(name, address);
        this.homeTeam = homeTeam;
        this.capacity = capacity;
    }

    public String getHomeTeam() { return homeTeam; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    @Override
    public void hostEvent() {
        System.out.println(name + " is hosting a football match for " + homeTeam);
    }

    @Override
    public Stadium clone() {
        try {
            Stadium cloned = (Stadium) super.clone();
            cloned.address = this.address.clone();
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloning failed");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Stadium stadium = (Stadium) o;
        return capacity == stadium.capacity &&
                Objects.equals(name, stadium.name) &&
                Objects.equals(address, stadium.address) &&
                Objects.equals(homeTeam, stadium.homeTeam);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, address, homeTeam, capacity);
    }

    @Override
    public String toString() {
        return String.format("Stadium[\nName: %s\nTeam: %s\nCap: %d\nAddress: %s\n]",
                name, homeTeam, capacity, address.toString());
    }
}
