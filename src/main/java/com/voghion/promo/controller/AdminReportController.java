package com.voghion.promo.controller;

import com.voghion.promo.model.AbVersionReportRow;
import com.voghion.promo.service.VenueStudioService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final VenueStudioService venueStudioService;

    public AdminReportController(VenueStudioService venueStudioService) {
        this.venueStudioService = venueStudioService;
    }

    @GetMapping("/ab")
    public List<AbVersionReportRow> ab(@RequestParam String pageId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return venueStudioService.reportAbMetrics(pageId, startDate, endDate);
    }
}
