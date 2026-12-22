package com.nextstep.api.opportunity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "opportunities")
public class OpportunityEntity {

    @Id
    @Column(length = 64, nullable = false)
    private String id;

    @Column(name = "company_id", nullable = false, length = 64)
    private String companyId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "responsibilities_text", nullable = false, columnDefinition = "TEXT")
    private String responsibilitiesText;

    @Column(name = "required_skills_text", nullable = false, columnDefinition = "TEXT")
    private String requiredSkillsText;

    @Column(name = "readiness_checklist_text", nullable = false, columnDefinition = "TEXT")
    private String readinessChecklistText;

    @Column(name = "opportunity_type", nullable = false, length = 40)
    private String type;

    @Column(name = "experience_level", nullable = false, length = 40)
    private String experienceLevel;

    @Column(nullable = false, length = 120)
    private String location;

    @Column(name = "work_mode", nullable = false, length = 40)
    private String workMode;

    @Column(name = "salary_range", nullable = false, length = 120)
    private String salaryRange;

    @Column(name = "salary_min", nullable = false)
    private int salaryMin;

    @Column(name = "salary_max", nullable = false)
    private int salaryMax;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OpportunityStatus status = OpportunityStatus.PUBLISHED;

    @Column(nullable = false, length = 120)
    private String deadline;

    @Column(name = "telegram_url", length = 255)
    private String telegramUrl;

    @Column(name = "map_url", length = 500)
    private String mapUrl;

    @Column(name = "posted_label", nullable = false, length = 80)
    private String postedLabel;

    @Column(nullable = false)
    private boolean featured;

    @Column(name = "is_sample", nullable = false)
    private boolean isSample;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getResponsibilitiesText() {
        return responsibilitiesText;
    }

    public void setResponsibilitiesText(String responsibilitiesText) {
        this.responsibilitiesText = responsibilitiesText;
    }

    public String getRequiredSkillsText() {
        return requiredSkillsText;
    }

    public void setRequiredSkillsText(String requiredSkillsText) {
        this.requiredSkillsText = requiredSkillsText;
    }

    public String getReadinessChecklistText() {
        return readinessChecklistText;
    }

    public void setReadinessChecklistText(String readinessChecklistText) {
        this.readinessChecklistText = readinessChecklistText;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getWorkMode() {
        return workMode;
    }

    public void setWorkMode(String workMode) {
        this.workMode = workMode;
    }

    public String getSalaryRange() {
        return salaryRange;
    }

    public void setSalaryRange(String salaryRange) {
        this.salaryRange = salaryRange;
    }

    public int getSalaryMin() {
        return salaryMin;
    }

    public void setSalaryMin(int salaryMin) {
        this.salaryMin = salaryMin;
    }

    public int getSalaryMax() {
        return salaryMax;
    }

    public void setSalaryMax(int salaryMax) {
        this.salaryMax = salaryMax;
    }

    public OpportunityStatus getStatus() {
        return status;
    }

    public void setStatus(OpportunityStatus status) {
        this.status = status;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String getTelegramUrl() {
        return telegramUrl;
    }

    public void setTelegramUrl(String telegramUrl) {
        this.telegramUrl = telegramUrl;
    }

    public String getMapUrl() {
        return mapUrl;
    }

    public void setMapUrl(String mapUrl) {
        this.mapUrl = mapUrl;
    }

    public String getPostedLabel() {
        return postedLabel;
    }

    public void setPostedLabel(String postedLabel) {
        this.postedLabel = postedLabel;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isSample() {
        return isSample;
    }

    public void setSample(boolean sample) {
        isSample = sample;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
