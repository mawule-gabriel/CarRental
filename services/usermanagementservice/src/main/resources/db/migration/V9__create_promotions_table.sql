CREATE TABLE IF NOT EXISTS promotions (
    promotion_id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    discount_type VARCHAR(50) NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    minimum_booking_amount DECIMAL(10,2),
    maximum_discount_amount DECIMAL(10,2),
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_promotion_company FOREIGN KEY (company_id) REFERENCES company(companyid)
);

CREATE INDEX IF NOT EXISTS idx_promotions_company_id ON promotions(company_id);