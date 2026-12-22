package com.nextstep.api.opportunity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/opportunities")
public class OpportunityController {

    private final OpportunityService opportunityService;

    public OpportunityController(OpportunityService opportunityService) {
        this.opportunityService = opportunityService;
    }

    @GetMapping
    public OpportunityService.PagedResult<OpportunityDto> listOpportunities(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "level", required = false) String level,
            @RequestParam(name = "sort", defaultValue = "featured") String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        return opportunityService.searchPublished(query, location, type, level, sort, page, size);
    }

    @GetMapping("/{id}")
    public OpportunityDto getOpportunity(@PathVariable String id) {
        return opportunityService.getPublishedById(id);
    }
}
