package com.voghion.promo.controller;

import com.voghion.promo.model.request.TrackAbEventRequest;
import com.voghion.promo.service.VenueStudioService;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/render/pages")
public class RenderPageController {

    private final VenueStudioService venueStudioService;

    public RenderPageController(VenueStudioService venueStudioService) {
        this.venueStudioService = venueStudioService;
    }

    @GetMapping("/{pageId}")
    public Map<String, Object> render(@PathVariable String pageId,
                                      @RequestParam String userId,
                                      @RequestParam String channel,
                                      @RequestParam String appVersion) {
        return venueStudioService.renderPage(pageId, userId, channel, appVersion);
    }

    @PostMapping("/{pageId}/events")
    public void event(@PathVariable String pageId, @Valid @RequestBody TrackAbEventRequest req) {
        venueStudioService.trackClientAbEvent(pageId, req);
    }
}
