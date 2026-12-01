# ======================================================================================
# Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
# Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
# Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
#                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
#                      verbatim in PA3/.ai_logs/pa3-session-log.md)
# AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: S4: runs as an unprivileged user; read-only jar)
# Human Modifications: None
# Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
#                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
# Confidence         : Medium
# ======================================================================================
# ---------- Stage 1: build ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Stage 2: runtime ----------
FROM eclipse-temurin:21-jre-alpine AS runtime
# PA3 post-measured hardening (AI): pull patched Alpine packages (libexpat, zlib CVEs reported by Trivy)
RUN apk upgrade --no-cache
# S4 (CWE-250): run as an unprivileged user, never as root
RUN addgroup -S app && adduser -S -G app -H -s /sbin/nologin app
WORKDIR /app
COPY --from=build --chown=root:root --chmod=0444 /workspace/target/helpdesk-hub-secure-*.jar app.jar
USER app
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
