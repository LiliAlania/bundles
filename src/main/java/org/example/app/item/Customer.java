package org.example.app.item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Customer")
public record Customer(
    @Id Integer customerID,
    String name,
    String email,
    Integer referredByID
) {
    public static Customer of(String name, String email, Integer referredByID) {
        return new Customer(null, name, email, referredByID);
    }

    public Customer withDetails(String name, String email, Integer referredByID) {
        return new Customer(customerID, name, email, referredByID);
    }
}