package com.voghion.promo.controller;

import com.voghion.promo.model.FloorTemplate;
import com.voghion.promo.model.GrayRule;
import com.voghion.promo.model.PageVersion;
import com.voghion.promo.model.PublishApproval;
import com.voghion.promo.model.SmartBuildResult;
import com.voghion.promo.model.StagePage;
import com.voghion.promo.model.request.*;
import com.voghion.promo.service.VenueStudioService;
import java.util.Collection;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminPageController {

    private final VenueStudioService venueStudioService;

    public AdminPageController(VenueStudioService venueStudioService) {
        this.venueStudioService = venueStudioService;
    }

    @PostMapping("/pages")
    public StagePage createPage(@Valid @RequestBody CreateStagePageRequest req) {
        return venueStudioService.createPage(req);
    }

    @PostMapping("/pages/{pageId}/draft")
    public PageVersion saveDraft(@PathVariable String pageId, @Valid @RequestBody SaveDraftRequest req) {
        return venueStudioService.saveDraft(pageId, req);
    }

    @PostMapping("/pages/{pageId}/publish")
    public PublishApproval publish(@PathVariable String pageId, @Valid @RequestBody PublishPageRequest req) {
        return venueStudioService.submitPublishApproval(pageId, req);
    }

    @PostMapping("/pages/{pageId}/publish/{approvalId}/decision")
    public PublishApproval approvePublish(@PathVariable String pageId,
                                          @PathVariable String approvalId,
                                          @Valid @RequestBody ApprovePublishRequest req) {
        return venueStudioService.approvePublish(pageId, approvalId, req);
    }

    @PostMapping("/pages/{pageId}/rollback")
    public PublishApproval rollback(@PathVariable String pageId, @Valid @RequestBody RollbackPageRequest req) {
        return venueStudioService.submitRollback(pageId, req);
    }

    @PostMapping("/pages/{pageId}/gray-rules")
    public GrayRule grayRule(@PathVariable String pageId, @Valid @RequestBody SaveGrayRuleRequest req) {
        return venueStudioService.saveGrayRule(pageId, req);
    }

    @PostMapping("/pages/{pageId}/ai-build")
    public SmartBuildResult smartBuild(@PathVariable String pageId, @Valid @RequestBody SmartBuildRequest req) {
        return venueStudioService.smartBuild(pageId, req);
    }

    @PostMapping("/pages/{pageId}/ai-build/floor-tune")
    public SmartBuildResult tuneFloor(@PathVariable String pageId, @Valid @RequestBody FloorTuneRequest req) {
        return venueStudioService.tuneFloor(pageId, req);
    }

    @GetMapping("/templates")
    public Collection<FloorTemplate> templates() {
        return venueStudioService.listTemplates();
    }
}
