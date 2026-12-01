#!/bin/sh
# ======================================================================================
# Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
# Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
# Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
#                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
#                      verbatim in PA3/.ai_logs/pa3-session-log.md)
# AI Contribution    : 100% AI generated / 0% human refactored (new in PA3: T3: least-privileged application database role; append-only audit table)
# Human Modifications: None
# Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
#                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
# Confidence         : Medium
# ======================================================================================
# T3 (CWE-250): create the least-privileged role the application connects as. Runs once, as the database owner,
# when the PostgreSQL volume is first initialised (after 10-schema.sql has created the tables).
#  - no superuser, no CREATE on the schema, no DDL: the app can only read and write rows
#  - ticket_event (audit history) is append-only for the app: SELECT and INSERT, no UPDATE or DELETE (M6)
#  - allocation rows are never deleted by the app
set -eu
: "${DB_APP_USER:?DB_APP_USER must be set}"
: "${DB_APP_PASSWORD:?DB_APP_PASSWORD must be set}"

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
     -v app_user="$DB_APP_USER" -v app_password="$DB_APP_PASSWORD" -v db_name="$POSTGRES_DB" <<'EOSQL'
CREATE ROLE :"app_user" LOGIN PASSWORD :'app_password'
    NOSUPERUSER NOCREATEDB NOCREATEROLE NOREPLICATION NOBYPASSRLS;
REVOKE ALL ON DATABASE :"db_name" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"db_name" TO :"app_user";
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO :"app_user";
GRANT SELECT, INSERT, UPDATE, DELETE ON asset, ticket, ticket_item TO :"app_user";
GRANT SELECT, INSERT, UPDATE ON allocation TO :"app_user";
GRANT SELECT, INSERT ON ticket_event TO :"app_user";
EOSQL
