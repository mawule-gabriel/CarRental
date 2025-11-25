-- liquibase formatted sql

-- changeset MubarekMohammed:1753725642546-1
ALTER TABLE vehicle_bookings
    ADD vehicle_id BIGINT,
    ADD company_id BIGINT;

