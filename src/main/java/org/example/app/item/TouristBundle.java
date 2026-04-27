package org.example.app.item;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("TouristBundle")
public record TouristBundle(
    @Id @Column("bundle_id") Integer bundleID,
    @Column("bundle_name") String bundleName,
    @Column("available_slots") Integer availableSlots,
    @Column("validity_period") Integer validityPeriod,
    @Column("start_date") LocalDate startDate,
    @Column("end_date") LocalDate endDate,
    @Column("duration") Integer duration,
    @Column("base_price") BigDecimal basePrice,
    @Column("max_capacity") Integer maxCapacity,
    @Column("average_rating") BigDecimal averageRating,
    @Column("review_count") Integer reviewCount,
    @Column("provider_id") Integer providerID
) {
    public static TouristBundle of(String bundleName, Integer availableSlots, Integer validityPeriod, LocalDate startDate, LocalDate endDate, Integer duration, BigDecimal basePrice, Integer maxCapacity, BigDecimal averageRating, Integer reviewCount, Integer providerID) {
        return new TouristBundle(null, bundleName, availableSlots, validityPeriod, startDate, endDate, duration, basePrice, maxCapacity, averageRating, reviewCount, providerID);
    }

    public TouristBundle withDetails(String bundleName, Integer availableSlots, Integer validityPeriod, LocalDate startDate, LocalDate endDate, Integer duration, BigDecimal basePrice, Integer maxCapacity, BigDecimal averageRating, Integer reviewCount, Integer providerID) {
        return new TouristBundle(bundleID, bundleName, availableSlots, validityPeriod, startDate, endDate, duration, basePrice, maxCapacity, averageRating, reviewCount, providerID);
    }
}
