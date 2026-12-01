/*
 * ======================================================================================
 * Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
 * Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
 * Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
 *                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
 *                      verbatim in PA3/.ai_logs/pa3-session-log.md)
 * AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: C3/C6: creator sub, license key stored as ciphertext)
 * Human Modifications: None
 * Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
 *                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
 * Confidence         : Medium
 * ======================================================================================
 */
package edu.bu.cs763.helpdesk.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "asset")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    private AssetCategory category;

    private Integer totalStock;

    private Integer availableStock;

    @Enumerated(EnumType.STRING)
    private AssetStatus status;

    private String departmentProgram;

    private String courseId;

    private String labId;

    private BigDecimal voucherBalance;

    /** C6: AES-256-GCM ciphertext of the license key (see FieldEncryptor). Never serialised. */
    @Column(name = "license_key")
    private String licenseKeyCiphertext;

    /** C3: token sub of the admin who created the asset. */
    private String createdBySub;

    private Integer maxCheckoutDays;

    private Instant createdAt;

    private Instant updatedAt;


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetCategory getCategory() {
        return category;
    }

    public void setCategory(AssetCategory category) {
        this.category = category;
    }

    public Integer getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }

    public Integer getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(Integer availableStock) {
        this.availableStock = availableStock;
    }

    public AssetStatus getStatus() {
        return status;
    }

    public void setStatus(AssetStatus status) {
        this.status = status;
    }

    public String getDepartmentProgram() {
        return departmentProgram;
    }

    public void setDepartmentProgram(String departmentProgram) {
        this.departmentProgram = departmentProgram;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getLabId() {
        return labId;
    }

    public void setLabId(String labId) {
        this.labId = labId;
    }

    public BigDecimal getVoucherBalance() {
        return voucherBalance;
    }

    public void setVoucherBalance(BigDecimal voucherBalance) {
        this.voucherBalance = voucherBalance;
    }

    public String getLicenseKeyCiphertext() {
        return licenseKeyCiphertext;
    }

    public void setLicenseKeyCiphertext(String licenseKeyCiphertext) {
        this.licenseKeyCiphertext = licenseKeyCiphertext;
    }

    public String getCreatedBySub() {
        return createdBySub;
    }

    public void setCreatedBySub(String createdBySub) {
        this.createdBySub = createdBySub;
    }

    public Integer getMaxCheckoutDays() {
        return maxCheckoutDays;
    }

    public void setMaxCheckoutDays(Integer maxCheckoutDays) {
        this.maxCheckoutDays = maxCheckoutDays;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

}
