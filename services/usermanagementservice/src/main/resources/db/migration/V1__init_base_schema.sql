
CREATE TABLE IF NOT EXISTS users (
                                     userid BIGINT PRIMARY KEY,
                                     email VARCHAR(255) NOT NULL UNIQUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE
    );

CREATE TABLE IF NOT EXISTS company (
                                       companyid BIGSERIAL PRIMARY KEY,
                                       name VARCHAR(255) NOT NULL,
    location_name VARCHAR(255),
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    contact_info VARCHAR(255),
    business_reg_document_url VARCHAR(255),
    logo_url VARCHAR(255),
    verified BOOLEAN NOT NULL,
    adminid BIGINT NOT NULL,
    admin_email VARCHAR(255),
    email_verified BOOLEAN NOT NULL DEFAULT FALSE
    );


CREATE TABLE IF NOT EXISTS outlet (
                                      outletid BIGSERIAL PRIMARY KEY,
                                      company_id BIGINT NOT NULL,
                                      name VARCHAR(255) NOT NULL,
    location_name VARCHAR(255),
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    CONSTRAINT fk_outlet_company FOREIGN KEY (company_id) REFERENCES company(companyid)
    );



CREATE TABLE IF NOT EXISTS businessverification (
                                                    businessverificationid BIGSERIAL PRIMARY KEY,
                                                    companyid BIGINT NOT NULL UNIQUE,
                                                    status VARCHAR(255) NOT NULL,
    CONSTRAINT businessverification_status_check CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT fk_businessverification_company FOREIGN KEY (companyid) REFERENCES company(companyid)
    );


CREATE TABLE IF NOT EXISTS customerlicense (
                                               customerlicenseid BIGSERIAL PRIMARY KEY,
                                               userid BIGINT NOT NULL UNIQUE,
                                               license_number VARCHAR(255) NOT NULL,
    country_of_issue VARCHAR(255) NOT NULL,
    license_file_url VARCHAR(255),
    status VARCHAR(255) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT customerlicense_status_check CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
    );

CREATE INDEX IF NOT EXISTS idx_outlet_company_id ON outlet(company_id);