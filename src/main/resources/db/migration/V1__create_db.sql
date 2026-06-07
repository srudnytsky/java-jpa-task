-- V1__create_db.sql
-- Creates the full database schema for SpaceTravel

CREATE TABLE client (
                        id   BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(200) NOT NULL,
                        CONSTRAINT chk_client_name_length CHECK (CHAR_LENGTH(name) >= 3)
);

CREATE TABLE planet (
                        id   VARCHAR(50)  NOT NULL PRIMARY KEY,
                        name VARCHAR(500) NOT NULL,
                        CONSTRAINT chk_planet_id_format CHECK (REGEXP_LIKE(id, '^[A-Z0-9]+$')),
                        CONSTRAINT chk_planet_name_length CHECK (CHAR_LENGTH(name) >= 1)
);

CREATE TABLE ticket (
                        id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                        created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        client_id      BIGINT       NOT NULL,
                        from_planet_id VARCHAR(50)  NOT NULL,
                        to_planet_id   VARCHAR(50)  NOT NULL,
                        CONSTRAINT fk_ticket_client      FOREIGN KEY (client_id)      REFERENCES client(id) ON DELETE CASCADE,
                        CONSTRAINT fk_ticket_from_planet FOREIGN KEY (from_planet_id) REFERENCES planet(id) ON DELETE RESTRICT,
                        CONSTRAINT fk_ticket_to_planet   FOREIGN KEY (to_planet_id)   REFERENCES planet(id) ON DELETE RESTRICT
);
