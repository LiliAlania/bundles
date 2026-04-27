package org.example.app.item;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("Provider")
public record Provider(
    @Id Integer providerID,
    String providerName,
    Integer parentProviderID
) {
    public static Provider of(String providerName, Integer parentProviderID) {
        return new Provider(null, providerName, parentProviderID);
    }

    public Provider withDetails(String providerName, Integer parentProviderID) {
        return new Provider(providerID, providerName, parentProviderID);
    }
}