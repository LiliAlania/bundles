SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS TouristBundle_Language;
DROP TABLE IF EXISTS TouristBundle_Category;
DROP TABLE IF EXISTS TouristBundle_Service;
DROP TABLE IF EXISTS TouristBundle_Attraction;
DROP TABLE IF EXISTS Review;
DROP TABLE IF EXISTS Booking;
DROP TABLE IF EXISTS BookingContact;
DROP TABLE IF EXISTS BundleDiscount;
DROP TABLE IF EXISTS WishList;
DROP TABLE IF EXISTS TouristBundle;
DROP TABLE IF EXISTS Customer;
DROP TABLE IF EXISTS Category;
DROP TABLE IF EXISTS Service;
DROP TABLE IF EXISTS Attraction;
DROP TABLE IF EXISTS Language;
DROP TABLE IF EXISTS Provider;
SET FOREIGN_KEY_CHECKS = 1;

-- ─────────────────────────────────────────────
-- Base tables (no FK dependencies)
-- ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS Provider (
    provider_id      INT             NOT NULL AUTO_INCREMENT,
    provider_name    VARCHAR(255)    NOT NULL,
    parent_provider_id INT            DEFAULT NULL,
    PRIMARY KEY (provider_id)
);

CREATE TABLE IF NOT EXISTS Language (
    language_id      INT             NOT NULL AUTO_INCREMENT,
    language_name    VARCHAR(100)    NOT NULL,
    PRIMARY KEY (language_id)
);

CREATE TABLE IF NOT EXISTS Attraction (
    attraction_id    INT             NOT NULL AUTO_INCREMENT,
    attraction_name  VARCHAR(255)    NOT NULL,
    PRIMARY KEY (attraction_id)
);

CREATE TABLE IF NOT EXISTS Service (
    service_id       INT             NOT NULL AUTO_INCREMENT,
    service_type     VARCHAR(100)    NOT NULL,
    PRIMARY KEY (service_id)
);

CREATE TABLE IF NOT EXISTS Category (
    category_id      INT             NOT NULL AUTO_INCREMENT,
    category_name    VARCHAR(100)    NOT NULL,
    PRIMARY KEY (category_id)
);

CREATE TABLE IF NOT EXISTS Customer (
    customer_id      INT             NOT NULL AUTO_INCREMENT,
    name            VARCHAR(255)    NOT NULL,
    email           VARCHAR(255)    NOT NULL UNIQUE,
    referred_by_id    INT             DEFAULT NULL,
    PRIMARY KEY (customer_id)
);

-- ─────────────────────────────────────────────
-- TouristBundle (depends on Provider via provides 1:N)
-- ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS TouristBundle (
    bundle_id            INT             NOT NULL AUTO_INCREMENT,
    bundle_name          VARCHAR(255)    NOT NULL,
    available_slots      INT             NOT NULL DEFAULT 0,
    validity_period      INT             COMMENT 'Number of days the bundle is valid',
    start_date           DATE            DEFAULT NULL,
    end_date             DATE            DEFAULT NULL,
    duration            INT             COMMENT 'Duration in days',
    base_price           DECIMAL(10, 2)  NOT NULL,
    max_capacity         INT             NOT NULL,
    average_rating       DECIMAL(3, 2)   DEFAULT NULL,
    review_count         INT             NOT NULL DEFAULT 0,
    provider_id          INT             NOT NULL,
    PRIMARY KEY (bundle_id),
    CONSTRAINT fk_bundle_provider
        FOREIGN KEY (provider_id) REFERENCES Provider(provider_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ─────────────────────────────────────────────
-- BookingContact (depends on TouristBundle via has 1:1)
-- ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS BookingContact (
    contact_id       INT             NOT NULL AUTO_INCREMENT,
    phone           VARCHAR(30)     DEFAULT NULL,
    email           VARCHAR(255)    DEFAULT NULL,
    bundle_id        INT             NOT NULL UNIQUE,
    PRIMARY KEY (contact_id),
    CONSTRAINT fk_bookingcontact_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- ─────────────────────────────────────────────
-- Booking (depends on Customer and TouristBundle)
-- ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS Booking (
    booking_id       INT             NOT NULL AUTO_INCREMENT,
    booking_date     DATE            NOT NULL,
    total_price      DECIMAL(10, 2)  NOT NULL,
    customer_id      INT             NOT NULL,
    bundle_id        INT             NOT NULL,
    PRIMARY KEY (booking_id),
    CONSTRAINT fk_booking_customer
        FOREIGN KEY (customer_id) REFERENCES Customer(customer_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_booking_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ─────────────────────────────────────────────
-- Review (depends on Customer and TouristBundle)
-- ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS Review (
    review_id        INT             NOT NULL AUTO_INCREMENT,
    rating          DECIMAL(3, 2)   NOT NULL,
    comment         TEXT            DEFAULT NULL,
    customer_id      INT             NOT NULL,
    bundle_id        INT             NOT NULL,
    PRIMARY KEY (review_id),
    CONSTRAINT fk_review_customer
        FOREIGN KEY (customer_id) REFERENCES Customer(customer_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_review_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ─────────────────────────────────────────────
-- Bridge tables (M:N relationships)
-- ─────────────────────────────────────────────

-- includes (TouristBundle - Attraction)
CREATE TABLE IF NOT EXISTS TouristBundle_Attraction (
    bundle_id        INT             NOT NULL,
    attraction_id    INT             NOT NULL,
    PRIMARY KEY (bundle_id, attraction_id),
    CONSTRAINT fk_tba_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tba_attraction
        FOREIGN KEY (attraction_id) REFERENCES Attraction(attraction_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- includes (TouristBundle - Service)
CREATE TABLE IF NOT EXISTS TouristBundle_Service (
    bundle_id        INT             NOT NULL,
    service_id       INT             NOT NULL,
    PRIMARY KEY (bundle_id, service_id),
    CONSTRAINT fk_tbs_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tbs_service
        FOREIGN KEY (service_id) REFERENCES Service(service_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- classifiedAs (TouristBundle - Category)
CREATE TABLE IF NOT EXISTS TouristBundle_Category (
    bundle_id        INT             NOT NULL,
    category_id      INT             NOT NULL,
    PRIMARY KEY (bundle_id, category_id),
    CONSTRAINT fk_tbc_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tbc_category
        FOREIGN KEY (category_id) REFERENCES Category(category_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- offeredIn (TouristBundle - Language)
CREATE TABLE IF NOT EXISTS TouristBundle_Language (
    bundle_id        INT             NOT NULL,
    language_id      INT             NOT NULL,
    PRIMARY KEY (bundle_id, language_id),
    CONSTRAINT fk_tbl_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tbl_language
        FOREIGN KEY (language_id) REFERENCES Language(language_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- ─────────────────────────────────────────────
-- Self-referencing FK constraints (added last)
-- ─────────────────────────────────────────────

ALTER TABLE Provider
    ADD CONSTRAINT fk_provider_parent
        FOREIGN KEY (parent_provider_id) REFERENCES Provider(provider_id)
        ON DELETE SET NULL ON UPDATE CASCADE;

CREATE TABLE IF NOT EXISTS BundleDiscount (
    discount_id       INT             NOT NULL AUTO_INCREMENT,
    discount_type     VARCHAR(100)    NOT NULL,
    discount_value    DECIMAL(10, 2)  NOT NULL,
    min_quantity      INT             NOT NULL DEFAULT 1,
    start_date        DATE            NOT NULL,
    end_date          DATE            NOT NULL,
    bundle_id         INT             NOT NULL,
    PRIMARY KEY (discount_id),
    CONSTRAINT fk_discount_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS WishList (
    customer_id       INT             NOT NULL,
    bundle_id         INT             NOT NULL,
    added_date        DATE            NOT NULL,
    PRIMARY KEY (customer_id, bundle_id),
    CONSTRAINT fk_wishlist_customer
        FOREIGN KEY (customer_id) REFERENCES Customer(customer_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_wishlist_bundle
        FOREIGN KEY (bundle_id) REFERENCES TouristBundle(bundle_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

DROP VIEW IF EXISTS vw_BundleListing;
DROP VIEW IF EXISTS vw_BundlePopularity;
DROP VIEW IF EXISTS vw_BundleDiscounts;
DROP VIEW IF EXISTS vw_BookingConfirmation;

CREATE VIEW vw_BundleListing AS
SELECT
    b.bundle_id AS bundleID,
    b.bundle_name AS bundleName,
    b.base_price AS basePrice,
    b.available_slots AS availableSlots,
    b.average_rating AS averageRating,
    b.review_count AS reviewCount,
    p.provider_name AS providerName,
    GROUP_CONCAT(DISTINCT c.category_name ORDER BY c.category_name SEPARATOR ', ') AS categories,
    b.duration AS duration
FROM TouristBundle b
JOIN Provider p ON b.provider_id = p.provider_id
LEFT JOIN TouristBundle_Category bc ON b.bundle_id = bc.bundle_id
LEFT JOIN Category c ON bc.category_id = c.category_id
GROUP BY b.bundle_id, b.bundle_name, b.base_price, b.available_slots, b.average_rating, b.review_count, p.provider_name, b.duration;

CREATE VIEW vw_BundlePopularity AS
SELECT
    b.bundle_id AS bundleID,
    b.bundle_name AS bundleName,
    p.provider_name AS providerName,
    COALESCE(COUNT(r.review_id), 0) AS reviewCount,
    b.average_rating AS averageRating,
    COUNT(DISTINCT bo.booking_id) AS totalBookings,
    COALESCE(SUM(bo.total_price), 0.00) AS totalRevenue
FROM TouristBundle b
JOIN Provider p ON b.provider_id = p.provider_id
LEFT JOIN Review r ON b.bundle_id = r.bundle_id
LEFT JOIN Booking bo ON b.bundle_id = bo.bundle_id
GROUP BY b.bundle_id, b.bundle_name, p.provider_name, b.average_rating
ORDER BY reviewCount DESC, totalBookings DESC;

CREATE VIEW vw_BundleDiscounts AS
SELECT
    d.discount_id AS discountID,
    d.discount_type AS discountType,
    d.discount_value AS discountValue,
    d.min_quantity AS minQuantity,
    d.start_date AS startDate,
    d.end_date AS endDate,
    d.bundle_id AS bundleID,
    tb.bundle_name AS bundleName,
    p.provider_name AS providerName
FROM BundleDiscount d
JOIN TouristBundle tb ON d.bundle_id = tb.bundle_id
JOIN Provider p ON tb.provider_id = p.provider_id;

CREATE VIEW vw_BookingConfirmation AS
SELECT
    b.booking_id AS bookingID,
    b.booking_date AS bookingDate,
    b.total_price AS totalPrice,
    c.customer_id AS customerID,
    c.name AS customerName,
    c.email AS customerEmail,
    p.provider_id AS providerID,
    p.provider_name AS providerName,
    tb.bundle_id AS bundleID,
    tb.bundle_name AS bundleName,
    tb.start_date AS bundleStartDate,
    tb.end_date AS bundleEndDate,
    bc.phone AS contactPhone,
    bc.email AS contactEmail
FROM Booking b
JOIN Customer c ON b.customer_id = c.customer_id
JOIN TouristBundle tb ON b.bundle_id = tb.bundle_id
JOIN Provider p ON tb.provider_id = p.provider_id
LEFT JOIN BookingContact bc ON tb.bundle_id = bc.bundle_id;

ALTER TABLE Customer
    ADD CONSTRAINT fk_customer_referrer
        FOREIGN KEY (referred_by_id) REFERENCES Customer(customer_id)
        ON DELETE SET NULL ON UPDATE CASCADE;
