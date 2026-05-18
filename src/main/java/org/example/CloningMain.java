package org.example;

import org.example.building.Address;
import org.example.building.Stadium;

public class CloningMain {

    public static void main(String[] args) {
        System.out.println("DEEP COPY");

        Address address = new Address("London", "Wembley Way");
        Stadium originalStadium = new Stadium("Wembley Stadium", address, "England National Team", 90000);

        Stadium clonedStadium = originalStadium.clone();

        System.out.println("initial");
        System.out.println("Original city: " + originalStadium.getAddress().getCity());
        System.out.println("Cloned city:   " + clonedStadium.getAddress().getCity());

        System.out.println("\nchanging");
        clonedStadium.getAddress().setCity("Manchester");
        clonedStadium.setName("Old Trafford");

        System.out.println("\nafter");
        System.out.println("Original city: " + originalStadium.getAddress().getCity());
        System.out.println("Cloned city:   " + clonedStadium.getAddress().getCity());
    }
}