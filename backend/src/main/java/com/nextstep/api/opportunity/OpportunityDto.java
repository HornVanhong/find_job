package com.nextstep.api.opportunity;

import com.nextstep.api.common.StringListCodec;
import com.nextstep.api.company.CompanyController;
import com.nextstep.api.company.CompanyEntity;
import com.nextstep.api.company.VerificationStatus;

import java.util.List;

public record OpportunityDto(
        String id,
        String title,
        String companyId,
        String companyName,
        String companyIndustry,
        String companyLogoUrl,
        boolean companyVerified,
        String location,
        String workMode,
        String type,
        String experienceLevel,
        String salaryRange,
        int salaryMin,
        int salaryMax,
        String status,
        String deadline,
        String postedLabel,
        String telegramUrl,
        String mapUrl,
        String summary,
        List<String> responsibilities,
        List<String> requiredSkills,
        List<String> readinessChecklist,
        boolean featured,
        boolean isSample
) {
    public static OpportunityDto from(OpportunityEntity entity, CompanyEntity company) {
        return new OpportunityDto(
                entity.getId(),
                entity.getTitle(),
                entity.getCompanyId(),
                company != null ? company.getName() : "NextStep Partner",
                company != null ? company.getIndustry() : "General",
                CompanyController.resolveLogoUrl(company),
                company != null && company.getVerificationStatus() == VerificationStatus.VERIFIED,
                entity.getLocation(),
                entity.getWorkMode(),
                entity.getType(),
                entity.getExperienceLevel(),
                entity.getSalaryRange(),
                entity.getSalaryMin(),
                entity.getSalaryMax(),
                entity.getStatus().name(),
                entity.getDeadline(),
                entity.getPostedLabel(),
                entity.getTelegramUrl(),
                entity.getMapUrl(),
                entity.getSummary(),
                StringListCodec.decode(entity.getResponsibilitiesText()),
                StringListCodec.decode(entity.getRequiredSkillsText()),
                StringListCodec.decode(entity.getReadinessChecklistText()),
                entity.isFeatured(),
                entity.isSample()
        );
    }
}
