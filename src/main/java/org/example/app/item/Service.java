package org.example.app.item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Service")
public record Service(
    @Id Integer serviceID,
    String serviceType
) {
    public static Service of(String serviceType) {
        return new Service(null, serviceType);
    }

    public Service withDetails(String serviceType) {
        return new Service(serviceID, serviceType);
    }
}