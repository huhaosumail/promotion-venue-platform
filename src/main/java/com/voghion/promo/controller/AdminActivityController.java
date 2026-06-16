package com.voghion.promo.controller;

import com.voghion.promo.model.Activity;
import com.voghion.promo.model.request.CreateActivityRequest;
import com.voghion.promo.service.VenueStudioService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/activities")
public class AdminActivityController {

    private final VenueStudioService venueStudioService;

    public AdminActivityController(VenueStudioService venueStudioService) {
        this.venueStudioService = venueStudioService;
    }

    @PostMapping
    public Activity create(@Valid @RequestBody CreateActivityRequest req) {
        return venueStudioService.createActivity(req);
    }

    @GetMapping("/{activityId}")
    public Activity get(@PathVariable String activityId) {
        return venueStudioService.getActivity(activityId);
    }
}
