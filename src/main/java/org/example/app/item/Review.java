package org.example.app.item;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Review")
public record Review(
    @Id Integer reviewID,
    BigDecimal rating,
    String comment,
    Integer customerID,
    Integer bundleID
) {
    public static Review of(BigDecimal rating, String comment, Integer customerID, Integer bundleID) {
        return new Review(null, rating, comment, customerID, bundleID);
    }

    public Review withDetails(BigDecimal rating, String comment, Integer customerID, Integer bundleID) {
        return new Review(reviewID, rating, comment, customerID, bundleID);
    }
}