package org.example.app.item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Attraction")
public record Attraction(
    @Id Integer attractionID,
    String attractionName
) {
    public static Attraction of(String attractionName) {
        return new Attraction(null, attractionName);
    }

    public Attraction withDetails(String attractionName) {
        return new Attraction(attractionID, attractionName);
    }
}