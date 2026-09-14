-- =====================================================================
-- Schema PostgreSQL, execute via spring.sql.init (JDBC pur, sans Hibernate).
-- Recree entierement le schema a chaque demarrage (equivalent du ddl-auto:
-- create-drop utilise auparavant par JPA), puis data.sql le repeuple.
-- =====================================================================

DROP TABLE IF EXISTS attendances CASCADE;
DROP TABLE IF EXISTS activities CASCADE;
DROP TABLE IF EXISTS financial_transactions CASCADE;
DROP TABLE IF EXISTS payments CASCADE;
DROP TABLE IF EXISTS sponsorships CASCADE;
DROP TABLE IF EXISTS financial_accounts CASCADE;
DROP TABLE IF EXISTS membership_fees CASCADE;
DROP TABLE IF EXISTS memberships CASCADE;
DROP TABLE IF EXISTS members CASCADE;
DROP TABLE IF EXISTS collectivities CASCADE;

CREATE TABLE collectivities (
    id            VARCHAR(64) PRIMARY KEY,
    number        INTEGER,
    name          VARCHAR(255),
    city          VARCHAR(255) NOT NULL,
    specialty     VARCHAR(255) NOT NULL,
    creation_date DATE NOT NULL,
    CONSTRAINT uk_collectivities_number UNIQUE (number),
    CONSTRAINT uk_collectivities_name UNIQUE (name)
);

CREATE TABLE members (
    id                    VARCHAR(64) PRIMARY KEY,
    last_name             VARCHAR(255) NOT NULL,
    first_name            VARCHAR(255),
    birth_date            DATE,
    gender                VARCHAR(1),
    address               VARCHAR(255),
    job                   VARCHAR(255),
    phone                 VARCHAR(50),
    email                 VARCHAR(255),
    federation_join_date  DATE NOT NULL,
    CONSTRAINT uk_members_email UNIQUE (email)
);

CREATE TABLE memberships (
    id                VARCHAR(64) PRIMARY KEY,
    member_id         VARCHAR(64) NOT NULL REFERENCES members (id),
    collectivity_id   VARCHAR(64) NOT NULL REFERENCES collectivities (id),
    position          VARCHAR(30) NOT NULL,
    join_date         DATE NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    resignation_date  DATE,
    CONSTRAINT uk_memberships_member_collectivity UNIQUE (member_id, collectivity_id)
);

CREATE TABLE membership_fees (
    id               VARCHAR(64) PRIMARY KEY,
    collectivity_id  VARCHAR(64) NOT NULL REFERENCES collectivities (id),
    label            VARCHAR(255) NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    frequency        VARCHAR(20) NOT NULL,
    eligible_since   DATE NOT NULL,
    amount           NUMERIC(19, 2) NOT NULL
);

CREATE TABLE financial_accounts (
    id                VARCHAR(64) PRIMARY KEY,
    collectivity_id   VARCHAR(64) NOT NULL REFERENCES collectivities (id),
    type              VARCHAR(20) NOT NULL,
    initial_balance   NUMERIC(19, 2) NOT NULL DEFAULT 0,
    holder_name       VARCHAR(255),
    provider          VARCHAR(30),
    phone_number      VARCHAR(30),
    bank_name         VARCHAR(30),
    bank_code         VARCHAR(5),
    branch_code       VARCHAR(5),
    account_number    VARCHAR(11),
    rib_key           VARCHAR(2),
    CONSTRAINT uk_financial_accounts_phone_number UNIQUE (phone_number)
);

CREATE TABLE payments (
    id               VARCHAR(64) PRIMARY KEY,
    member_id        VARCHAR(64) NOT NULL REFERENCES members (id),
    collectivity_id  VARCHAR(64) NOT NULL REFERENCES collectivities (id),
    account_id       VARCHAR(64) NOT NULL REFERENCES financial_accounts (id),
    amount           NUMERIC(19, 2) NOT NULL,
    method           VARCHAR(20) NOT NULL,
    payment_date     DATE NOT NULL
);

CREATE TABLE financial_transactions (
    id               VARCHAR(64) PRIMARY KEY,
    collectivity_id  VARCHAR(64) NOT NULL REFERENCES collectivities (id),
    member_id        VARCHAR(64) REFERENCES members (id),
    account_id       VARCHAR(64) NOT NULL REFERENCES financial_accounts (id),
    payment_id       VARCHAR(64) REFERENCES payments (id),
    amount           NUMERIC(19, 2) NOT NULL,
    type             VARCHAR(10) NOT NULL DEFAULT 'CREDIT',
    method           VARCHAR(20),
    label            VARCHAR(255),
    created_at       DATE NOT NULL,
    CONSTRAINT uk_financial_transactions_payment UNIQUE (payment_id)
);

CREATE TABLE sponsorships (
    id                       VARCHAR(64) PRIMARY KEY,
    sponsored_id             VARCHAR(64) NOT NULL REFERENCES members (id),
    sponsor_id               VARCHAR(64) NOT NULL REFERENCES members (id),
    target_collectivity_id   VARCHAR(64) NOT NULL REFERENCES collectivities (id),
    relationship             VARCHAR(255)
);

CREATE TABLE activities (
    id                     VARCHAR(64) PRIMARY KEY,
    collectivity_id        VARCHAR(64) NOT NULL REFERENCES collectivities (id),
    label                  VARCHAR(255) NOT NULL,
    type                   VARCHAR(30) NOT NULL,
    activity_date          DATE NOT NULL,
    attendance_mandatory   BOOLEAN NOT NULL DEFAULT TRUE,
    target_position        VARCHAR(30)
);

CREATE TABLE attendances (
    id            VARCHAR(64) PRIMARY KEY,
    activity_id   VARCHAR(64) NOT NULL REFERENCES activities (id),
    member_id     VARCHAR(64) NOT NULL REFERENCES members (id),
    status        VARCHAR(20) NOT NULL,
    reason        VARCHAR(255),
    visitor       BOOLEAN NOT NULL DEFAULT FALSE,
    recorded_at   TIMESTAMP NOT NULL,
    CONSTRAINT uk_attendances_activity_member UNIQUE (activity_id, member_id)
);
