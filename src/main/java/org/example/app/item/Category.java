package org.example.app.item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Category")
public record Category(
    @Id Integer categoryID,
    String categoryName
) {
    public static Category of(String categoryName) {
        return new Category(null, categoryName);
    }

    public Category withDetails(String categoryName) {
        return new Category(categoryID, categoryName);
    }
}