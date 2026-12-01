package com.mandiwise.scheme.dto;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SchemeDto {

    private UUID id;
    private String slug;
    private String name;
    private String shortSummary;
    private String category;
    private String administeringDepartment;
    private String level;
    private String state;
    private String benefitsSummary;
    private String eligibilitySummary;
    private String officialSourceLabel;
    private String applicationUrl;
    private OffsetDateTime lastVerifiedAt;
    private String deadlineText;
    private String schemeStatus;
    private boolean outdated;
    private String verificationNotice;
    private String eligibilityMatch;
    private List<String> matchReasons = new ArrayList<>();
    private List<String> missingContextFields = new ArrayList<>();
    private List<String> unmetCriteria = new ArrayList<>();
    private List<String> additionalConditionsToVerify = new ArrayList<>();
    private String advisoryDisclaimer;

    public SchemeDto() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getShortSummary() { return shortSummary; }
    public void setShortSummary(String shortSummary) { this.shortSummary = shortSummary; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAdministeringDepartment() { return administeringDepartment; }
    public void setAdministeringDepartment(String administeringDepartment) { this.administeringDepartment = administeringDepartment; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getBenefitsSummary() { return benefitsSummary; }
    public void setBenefitsSummary(String benefitsSummary) { this.benefitsSummary = benefitsSummary; }

    public String getEligibilitySummary() { return eligibilitySummary; }
    public void setEligibilitySummary(String eligibilitySummary) { this.eligibilitySummary = eligibilitySummary; }

    public String getOfficialSourceLabel() { return officialSourceLabel; }
    public void setOfficialSourceLabel(String officialSourceLabel) { this.officialSourceLabel = officialSourceLabel; }

    public String getApplicationUrl() { return applicationUrl; }
    public void setApplicationUrl(String applicationUrl) { this.applicationUrl = applicationUrl; }

    public OffsetDateTime getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(OffsetDateTime lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }

    public String getDeadlineText() { return deadlineText; }
    public void setDeadlineText(String deadlineText) { this.deadlineText = deadlineText; }

    public String getSchemeStatus() { return schemeStatus; }
    public void setSchemeStatus(String schemeStatus) { this.schemeStatus = schemeStatus; }

    public boolean isOutdated() { return outdated; }
    public void setOutdated(boolean outdated) { this.outdated = outdated; }

    public String getVerificationNotice() { return verificationNotice; }
    public void setVerificationNotice(String verificationNotice) { this.verificationNotice = verificationNotice; }

    public String getEligibilityMatch() { return eligibilityMatch; }
    public void setEligibilityMatch(String eligibilityMatch) { this.eligibilityMatch = eligibilityMatch; }

    public List<String> getMatchReasons() { return matchReasons; }
    public void setMatchReasons(List<String> matchReasons) { this.matchReasons = matchReasons; }

    public List<String> getMissingContextFields() { return missingContextFields; }
    public void setMissingContextFields(List<String> missingContextFields) { this.missingContextFields = missingContextFields; }

    public List<String> getUnmetCriteria() { return unmetCriteria; }
    public void setUnmetCriteria(List<String> unmetCriteria) { this.unmetCriteria = unmetCriteria; }

    public List<String> getAdditionalConditionsToVerify() { return additionalConditionsToVerify; }
    public void setAdditionalConditionsToVerify(List<String> additionalConditionsToVerify) { this.additionalConditionsToVerify = additionalConditionsToVerify; }

    public String getAdvisoryDisclaimer() { return advisoryDisclaimer; }
    public void setAdvisoryDisclaimer(String advisoryDisclaimer) { this.advisoryDisclaimer = advisoryDisclaimer; }
}
