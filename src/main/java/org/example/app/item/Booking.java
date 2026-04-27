package org.example.app.item;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Booking")
public record Booking(
    @Id Integer bookingID,
    LocalDate bookingDate,
    BigDecimal totalPrice,
    Integer customerID,
    Integer bundleID
) {
    public static Booking of(LocalDate bookingDate, BigDecimal totalPrice, Integer customerID, Integer bundleID) {
        return new Booking(null, bookingDate, totalPrice, customerID, bundleID);
    }

    public Booking withDetails(LocalDate bookingDate, BigDecimal totalPrice, Integer customerID, Integer bundleID) {
        return new Booking(bookingID, bookingDate, totalPrice, customerID, bundleID);
    }
}