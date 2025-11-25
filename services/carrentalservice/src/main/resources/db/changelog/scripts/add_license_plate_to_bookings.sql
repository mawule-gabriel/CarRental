ALTER TABLE vehicle_bookings
    ADD license_plate VARCHAR(255);

ALTER TABLE payment
DROP
COLUMN amount;

ALTER TABLE payment
    ADD amount DECIMAL;

ALTER TABLE payment
    ALTER COLUMN amount DROP NOT NULL;