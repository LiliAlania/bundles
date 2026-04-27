package org.example.app.item;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

public interface TouristBundleRepository extends CrudRepository<TouristBundle, Integer> {

    @Query("SELECT * FROM TouristBundle WHERE available_slots > 0")
    List<TouristBundle> findAvailableBundles();

    @Query("""
        SELECT
            COALESCE(AVG(base_price), 0.00) AS average_price,
            COALESCE(MAX(base_price), 0.00) AS max_price,
            COALESCE(MIN(base_price), 0.00) AS min_price
        FROM TouristBundle
        """)
    PriceSummaryRow pricingSummary();

    record PriceSummaryRow(
        BigDecimal averagePrice,
        BigDecimal maxPrice,
        BigDecimal minPrice
    ) {
    }
}
