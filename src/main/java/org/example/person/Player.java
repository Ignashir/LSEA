package org.example.person;

import java.util.Objects;

public class Player extends Person implements Comparable<Player>, Cloneable {

    private int number;
    private String position;

    public Player(String name, int age, int number, String position) {
        super(name, age);
        this.number = number;
        this.position = position;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    @Override
    public void displayRole() {
        System.out.println("Player position: " + position + ", number " + number);
    }

    @Override
    public String toString() {
        return "Player{" +
                "name='" + name + '\'' +
                ", age=" + getAge() +
                ", number=" + number +
                ", position='" + position + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return number == player.number &&
                getAge() == player.getAge() &&
                Objects.equals(name, player.name) &&
                Objects.equals(position, player.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, getAge(), number, position);
    }

    @Override
    public int compareTo(Player other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public Player clone() {
        try {
            return (Player) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone error", e);
        }
    }
}