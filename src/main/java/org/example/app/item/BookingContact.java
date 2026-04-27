package org.example.app.item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("BookingContact")
public record BookingContact(
    @Id Integer contactID,
    String phone,
    String email,
    Integer bundleID
) {
    public static BookingContact of(String phone, String email, Integer bundleID) {
        return new BookingContact(null, phone, email, bundleID);
    }

    public BookingContact withDetails(String phone, String email, Integer bundleID) {
        return new BookingContact(contactID, phone, email, bundleID);
    }
}