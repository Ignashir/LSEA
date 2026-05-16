package org.example.person;

public class Coach extends Person {

    private int yearsOfExperience;
    private String preferredFormation;

    public Coach(String name, int age, int yearsOfExperience, String preferredFormation) {
        super(name, age);
        this.yearsOfExperience = yearsOfExperience;
        this.preferredFormation = preferredFormation;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getPreferredFormation() {
        return preferredFormation;
    }

    public void setPreferredFormation(String preferredFormation) {
        this.preferredFormation = preferredFormation;
    }

    @Override
    public void displayRole() {
        System.out.println("Coach prefferd formation: " + preferredFormation +
                ". Years of experience " + yearsOfExperience);
    }

    @Override
    public String toString() {
        return "Coach{" +
                "name='" + name + '\'' +
                ", age=" + getAge() +
                ", yearsOfExperience=" + yearsOfExperience +
                ", preferredFormation='" + preferredFormation + '\'' +
                '}';
    }
}