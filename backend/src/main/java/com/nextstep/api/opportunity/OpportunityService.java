package com.nextstep.api.opportunity;

import com.nextstep.api.common.ApiException;
import com.nextstep.api.company.CompanyEntity;
import com.nextstep.api.company.CompanyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final CompanyRepository companyRepository;

    public OpportunityService(
            OpportunityRepository opportunityRepository,
            CompanyRepository companyRepository
    ) {
        this.opportunityRepository = opportunityRepository;
        this.companyRepository = companyRepository;
    }

    public record PagedResult<T>(
            List<T> items,
            int page,
            int size,
            long totalItems,
            int totalPages
    ) {
    }

    public PagedResult<OpportunityDto> searchPublished(
            String query,
            String location,
            String type,
            String level,
            String sortBy,
            int page,
            int size
    ) {
        Map<String, CompanyEntity> companies = companyRepository.findAll().stream()
                .collect(Collectors.toMap(CompanyEntity::getId, Function.identity()));

        String q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        String loc = location != null ? location.trim() : "";
        String oppType = type != null ? type.trim() : "";
        String expLevel = level != null ? level.trim() : "";

        List<OpportunityDto> filtered = opportunityRepository
                .findByStatusOrderByCreatedAtDesc(OpportunityStatus.PUBLISHED)
                .stream()
                .map(entity -> OpportunityDto.from(entity, companies.get(entity.getCompanyId())))
                .filter(dto -> q.isEmpty() || matchesQuery(dto, q))
                .filter(dto -> loc.isEmpty() || "All locations".equalsIgnoreCase(loc)
                        || dto.location().equalsIgnoreCase(loc)
                        || dto.workMode().equalsIgnoreCase(loc))
                .filter(dto -> oppType.isEmpty() || "All".equalsIgnoreCase(oppType)
                        || dto.type().equalsIgnoreCase(oppType))
                .filter(dto -> expLevel.isEmpty() || "All".equalsIgnoreCase(expLevel)
                        || dto.experienceLevel().equalsIgnoreCase(expLevel))
                .sorted(buildComparator(sortBy))
                .toList();

        int safeSize = Math.max(1, Math.min(size, 50));
        int safePage = Math.max(0, page);
        int fromIndex = Math.min(safePage * safeSize, filtered.size());
        int toIndex = Math.min(fromIndex + safeSize, filtered.size());
        int totalPages = filtered.isEmpty() ? 0 : (int) Math.ceil((double) filtered.size() / safeSize);

        return new PagedResult<>(
                filtered.subList(fromIndex, toIndex),
                safePage,
                safeSize,
                filtered.size(),
                totalPages
        );
    }

    public OpportunityDto getPublishedById(String id) {
        OpportunityEntity entity = opportunityRepository.findById(id)
                .filter(item -> item.getStatus() == OpportunityStatus.PUBLISHED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OPPORTUNITY_NOT_FOUND", "Opportunity not found."));
        CompanyEntity company = companyRepository.findById(entity.getCompanyId()).orElse(null);
        return OpportunityDto.from(entity, company);
    }

    private static boolean matchesQuery(OpportunityDto dto, String q) {
        if (dto.title().toLowerCase(Locale.ROOT).contains(q)) return true;
        if (dto.companyName().toLowerCase(Locale.ROOT).contains(q)) return true;
        if (dto.companyIndustry().toLowerCase(Locale.ROOT).contains(q)) return true;
        if (dto.location().toLowerCase(Locale.ROOT).contains(q)) return true;
        return dto.requiredSkills().stream().anyMatch(skill -> skill.toLowerCase(Locale.ROOT).contains(q));
    }

    private static Comparator<OpportunityDto> buildComparator(String sortBy) {
        if ("company-asc".equalsIgnoreCase(sortBy)) {
            return Comparator.comparing(OpportunityDto::companyName, String.CASE_INSENSITIVE_ORDER);
        }
        if ("salary-desc".equalsIgnoreCase(sortBy)) {
            return Comparator.comparingInt(OpportunityDto::salaryMax).reversed();
        }
        return Comparator.comparing(OpportunityDto::featured).reversed();
    }
}
