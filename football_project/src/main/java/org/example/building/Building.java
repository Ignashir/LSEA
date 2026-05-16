package org.example.building;

abstract class Building implements Comparable<Building>, Cloneable {
    protected String name;
    protected Address address;

    // Static property (shared across all instances)
    private static int totalBuildings = 0;

    public Building(String name, Address address) {
        this.name = name;
        this.address = address;
        totalBuildings++;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public static int getTotalBuildings() { return totalBuildings; }

    public abstract void hostEvent();

    @Override
    public int compareTo(Building other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public Building clone() throws CloneNotSupportedException {
        return (Building) super.clone();
    }
}
