-- ======================================================================================
-- Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
-- Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
-- Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
--                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
--                      verbatim in PA3/.ai_logs/pa3-session-log.md)
-- AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: M1/C3/C6: CHECK and NOT NULL constraints, owner sub columns, ciphertext-sized key columns)
-- Human Modifications: None
-- Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
--                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
-- Confidence         : Medium
-- ======================================================================================
-- Database schema for the Resource Allocation & Help Desk Hub (Domain 2), PA3 secure version.
-- In docker compose this file is run by PostgreSQL's init (docker-entrypoint-initdb.d) as the database OWNER,
-- not by the application: the application connects as the least-privileged helpdesk_app role
-- (T3, see db/init/20-app-role.sh). Tests (H2) run it through spring.sql.init.
-- CHECK constraints are a second line of defence for M1 (no negative stock, balance or quantity).
-- license_key / issued_token hold AES-256-GCM ciphertext only (C6).

CREATE TABLE IF NOT EXISTS asset (
    id                 UUID PRIMARY KEY,
    name               VARCHAR(200) NOT NULL,
    category           VARCHAR(30)  NOT NULL,
    total_stock        INTEGER      NOT NULL CHECK (total_stock >= 0),
    available_stock    INTEGER      NOT NULL CHECK (available_stock >= 0),
    status             VARCHAR(30)  NOT NULL,
    department_program VARCHAR(100),
    course_id          VARCHAR(50),
    lab_id             VARCHAR(50),
    voucher_balance    NUMERIC(12, 2) CHECK (voucher_balance >= 0),
    license_key        VARCHAR(1024),
    max_checkout_days  INTEGER CHECK (max_checkout_days > 0),
    created_by_sub     VARCHAR(255),
    created_at         TIMESTAMP WITH TIME ZONE,
    updated_at         TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS ticket (
    id             UUID PRIMARY KEY,
    requester_sub  VARCHAR(255) NOT NULL,
    requester_name VARCHAR(200),
    requester_role VARCHAR(50),
    course_id      VARCHAR(50),
    lab_id         VARCHAR(50),
    project_name   VARCHAR(200),
    justification  VARCHAR(2000),
    status         VARCHAR(30) NOT NULL,
    reviewed_by    VARCHAR(255),
    review_note    VARCHAR(2000),
    reviewed_at    TIMESTAMP WITH TIME ZONE,
    allocated_by   VARCHAR(255),
    allocated_at   TIMESTAMP WITH TIME ZONE,
    created_at     TIMESTAMP WITH TIME ZONE,
    updated_at     TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS ix_ticket_requester_sub ON ticket (requester_sub);

CREATE TABLE IF NOT EXISTS ticket_item (
    id             UUID PRIMARY KEY,
    ticket_id      UUID REFERENCES ticket (id),
    asset_id       UUID NOT NULL,
    quantity       INTEGER NOT NULL CHECK (quantity > 0),
    voucher_amount NUMERIC(12, 2) CHECK (voucher_amount > 0)
);

-- Audit history. The application role may only SELECT and INSERT here (append-only, M6).
CREATE TABLE IF NOT EXISTS ticket_event (
    id          UUID PRIMARY KEY,
    ticket_id   UUID,
    from_status VARCHAR(30),
    to_status   VARCHAR(30),
    actor       VARCHAR(255),
    note        VARCHAR(2000),
    occurred_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS allocation (
    id             UUID PRIMARY KEY,
    ticket_id      UUID,
    asset_id       UUID,
    requester_sub  VARCHAR(255),
    asset_name     VARCHAR(200),
    category       VARCHAR(30),
    course_id      VARCHAR(50),
    lab_id         VARCHAR(50),
    quantity       INTEGER NOT NULL CHECK (quantity > 0),
    voucher_amount NUMERIC(12, 2) CHECK (voucher_amount > 0),
    issued_token   VARCHAR(1024),
    status         VARCHAR(30),
    checked_out_at TIMESTAMP WITH TIME ZONE,
    due_at         TIMESTAMP WITH TIME ZONE,
    returned_at    TIMESTAMP WITH TIME ZONE
);
