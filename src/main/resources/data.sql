-- Sample data for TouristBundle
INSERT INTO Provider (provider_name, parent_provider_id) VALUES
('Main Provider', NULL),
('City Tours Ltd', NULL),
('Beach Resorts Inc', NULL),
('Heritage Tours Co', NULL),
('Mountain Adventures', NULL);

-- Sample customers
INSERT INTO Customer (name, email, referred_by_id) VALUES
('John Doe', 'john.doe@example.com', NULL),
('Jane Smith', 'jane.smith@example.com', NULL),
('Bob Johnson', 'bob.johnson@example.com', 1),
('Alice Brown', 'alice.brown@example.com', 2),
('Charlie Wilson', 'charlie.wilson@example.com', NULL),
('Diana Davis', 'diana.davis@example.com', 1),
('Edward Miller', 'edward.miller@example.com', 3),
('Fiona Garcia', 'fiona.garcia@example.com', NULL),
('George Rodriguez', 'george.rodriguez@example.com', 2),
('Helen Martinez', 'helen.martinez@example.com', 4);

INSERT INTO TouristBundle (bundle_name, available_slots, validity_period, start_date, end_date, duration, base_price, max_capacity, average_rating, review_count, provider_id)
VALUES
('Carpathian Adventure', 10, 7, '2025-06-01', '2025-06-08', 7, 1200.00, 20, 4.50, 12, 1),
('Lviv City Break', 5, 3, '2025-05-10', '2025-05-13', 3, 450.00, 15, 4.20, 8, 2),
('Black Sea Retreat', 8, 5, '2025-07-15', '2025-07-20', 5, 800.00, 25, 3.80, 5, 3),
('Historic Castles Tour', 12, 4, '2025-08-01', '2025-08-05', 4, 600.00, 18, 4.70, 15, 4),
('Nature & Waterfalls', 6, 6, '2025-09-10', '2025-09-16', 6, 950.00, 12, 4.10, 4, 1),
('Alpine Weekend', 3, 2, '2025-05-24', '2025-05-26', 2, 350.00, 10, NULL, 0, 5);
