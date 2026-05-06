-- DDL for the `quotes` table (MySQL 8.0.46+)
-- Generated from your SingleQuote JPA entity using Spring Boot 3.1 defaults
-- (SpringPhysicalNamingStrategy → camelCase → snake_case, MySQL8Dialect, LocalDateTime → DATETIME(6))

CREATE TABLE `quotes` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,    
    `symbol` VARCHAR(255) NOT NULL,
    `name` VARCHAR(255) DEFAULT NULL,
    `currency` VARCHAR(255) DEFAULT NULL,
    `exchange` VARCHAR(255) DEFAULT NULL,
    `mic_code` VARCHAR(255) DEFAULT NULL,
    `country` VARCHAR(255) DEFAULT NULL,
    `type` VARCHAR(255) DEFAULT NULL,
    `figi_code` VARCHAR(255) DEFAULT NULL,
    `cfi_code` VARCHAR(255) DEFAULT NULL,
    `isin` VARCHAR(255) DEFAULT NULL,
    `cusip` VARCHAR(255) DEFAULT NULL,
    
    `created_at` DATETIME(6) NOT NULL,
    `updated_at` DATETIME(6) NOT NULL,
    
    `first_symbol` VARCHAR(255) DEFAULT NULL,
    `last_symbol` VARCHAR(255) DEFAULT NULL,
    `group_index` INT DEFAULT NULL,
    `quote_index` INT DEFAULT NULL,
    
    PRIMARY KEY (`id`),
    
    -- Indexes exactly as defined in @Table(indexes = ...)
    UNIQUE KEY idx_symbol_mic (`symbol`, `mic_code`),
    KEY `idx_country` (`country`),
    KEY `idx_type` (`type`),
    KEY `idx_country_type` (`country`, `type`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;