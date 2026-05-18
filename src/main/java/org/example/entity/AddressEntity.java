package org.example.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA value object representing a physical address.
 */
@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressEntity {

    /**
     * Name of the city where the building is located.
     */
    private String city;

    /**
     * Street name (and optional number) of the building.
     */
    private String street;
}
