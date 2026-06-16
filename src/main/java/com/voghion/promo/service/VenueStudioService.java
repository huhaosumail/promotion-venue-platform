package com.voghion.promo.service;

import com.voghion.promo.dao.*;
import com.voghion.promo.model.*;
import com.voghion.promo.model.request.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VenueStudioService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ActivityDao activityDao;
    private final StagePageDao stagePageDao;
    private final PageVersionDao pageVersionDao;
    private final GrayRuleDao grayRuleDao;
    private final FloorTemplateDao floorTemplateDao;
    private final PublishApprovalDao publishApprovalDao;
    private final AbMetricDao abMetricDao;
    private final PageDslValidator pageDslValidator;
    private final SmartBuildOrchestrator smartBuildOrchestrator;

    private final AtomicLong activitySeq = new AtomicLong(1000);
    private final AtomicLong pageSeq = new AtomicLong(2000);
    private final AtomicLong versionSeq = new AtomicLong(3000);
    private final AtomicLong grayRuleSeq = new AtomicLong(4000);
    private final AtomicLong approvalSeq = new AtomicLong(5000);

    public VenueStudioService(ActivityDao activityDao,
                              StagePageDao stagePageDao,
                              PageVersionDao pageVersionDao,
                              GrayRuleDao grayRuleDao,
                              FloorTemplateDao floorTemplateDao,
                              PublishApprovalDao publishApprovalDao,
                              AbMetricDao abMetricDao,
                              PageDslValidator pageDslValidator,
                              SmartBuildOrchestrator smartBuildOrchestrator) {
        this.activityDao = activityDao;
        this.stagePageDao = stagePageDao;
        this.pageVersionDao = pageVersionDao;
        this.grayRuleDao = grayRuleDao;
        this.floorTemplateDao = floorTemplateDao;
        this.publishApprovalDao = publishApprovalDao;
        this.abMetricDao = abMetricDao;
        this.pageDslValidator = pageDslValidator;
        this.smartBuildOrchestrator = smartBuildOrchestrator;
        initTemplates();
    }

    public Activity createActivity(CreateActivityRequest req) {
        Activity item = new Activity();
        item.setActivityId(nextId("ACT", activitySeq));
        item.setName(req.getName());
        item.setBizLine(req.getBizLine());
        item.setStartTime(parseTime(req.getStartTime()));
        item.setEndTime(parseTime(req.getEndTime()));
        try {
            activityDao.insert(item);
        } catch (DuplicateKeyException e) {
            item.setActivityId(nextId("ACT", activitySeq));
            activityDao.insert(item);
        }
        return item;
    }

    public Activity getActivity(String activityId) {
        Optional<Activity> item = activityDao.findById(activityId);
        if (!item.isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "activity not found");
        }
        return item.get();
    }

    public StagePage createPage(CreateStagePageRequest req) {
        if (!activityDao.findById(req.getActivityId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "activity not exists");
        }
        StagePage page = new StagePage();
        page.setPageId(nextId("PAGE", pageSeq));
        page.setActivityId(req.getActivityId());
        page.setPageName(req.getPageName());
        PageStage stage = new PageStage();
        stage.setStageCode(req.getStageCode());
        stage.setStageName(req.getStageName());
        stage.setStartTime(parseTime(req.getStartTime()));
        stage.setEndTime(parseTime(req.getEndTime()));
        page.setStage(stage);
        page.setUpdateTime(LocalDateTime.now());
        try {
            stagePageDao.insert(page);
        } catch (DuplicateKeyException e) {
            page.setPageId(nextId("PAGE", pageSeq));
            stagePageDao.insert(page);
        }
        return page;
    }

    public PageVersion saveDraft(String pageId, SaveDraftRequest req) {
        getPage(pageId);
        pageDslValidator.validate(req.getPageDsl());

        PageVersion v = new PageVersion();
        v.setVersionId(nextId("VER", versionSeq));
        v.setPageId(pageId);
        v.setVersionNo(pageVersionDao.nextVersionNo(pageId));
        v.setStatus(PageVersionStatus.DRAFT);
        v.setPageDsl(new HashMap<String, Object>(req.getPageDsl()));
        v.setOperator(req.getOperator());
        v.setUpdateTime(LocalDateTime.now());
        try {
            pageVersionDao.insert(v);
        } catch (DuplicateKeyException e) {
            v.setVersionId(nextId("VER", versionSeq));
            pageVersionDao.insert(v);
        }
        return v;
    }

    public PublishApproval submitPublishApproval(String pageId, PublishPageRequest req) {
        getPage(pageId);
        PageVersion draft = chooseTargetVersion(pageId, req.getTargetVersionId());
        if (draft == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "no draft to publish");
        }
        pageVersionDao.updateStatus(draft.getVersionId(), PageVersionStatus.APPROVAL_PENDING, req.getOperator());
        PublishApproval approval = new PublishApproval();
        approval.setApprovalId(nextId("APV", approvalSeq));
        approval.setPageId(pageId);
        approval.setTargetVersionId(draft.getVersionId());
        approval.setActionType(PublishActionType.PUBLISH);
        approval.setStatus(PublishApprovalStatus.PENDING);
        approval.setSubmitter(req.getOperator());
        approval.setComment(req.getComment());
        approval.setUpdateTime(LocalDateTime.now());
        try {
            publishApprovalDao.insert(approval);
        } catch (DuplicateKeyException e) {
            approval.setApprovalId(nextId("APV", approvalSeq));
            publishApprovalDao.insert(approval);
        }
        return approval;
    }

    public PublishApproval approvePublish(String pageId, String approvalId, ApprovePublishRequest req) {
        getPage(pageId);
        PublishApproval approval = mustApproval(approvalId);
        if (!pageId.equals(approval.getPageId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "approval not belongs to page");
        }
        if (approval.getStatus() != PublishApprovalStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "approval already processed");
        }
        PageVersion targetVersion = mustVersion(approval.getTargetVersionId());
        if (req.isApproved()) {
            StagePage page = getPage(pageId);
            if (page.getPublishedVersionId() != null && !page.getPublishedVersionId().equals(targetVersion.getVersionId())) {
                pageVersionDao.updateStatus(page.getPublishedVersionId(), PageVersionStatus.ROLLED_BACK, req.getApprover());
            }
            pageVersionDao.updateStatus(targetVersion.getVersionId(), PageVersionStatus.PUBLISHED, req.getApprover());
            stagePageDao.updatePublishedVersion(pageId, targetVersion.getVersionId());
            publishApprovalDao.updateStatus(approvalId, PublishApprovalStatus.APPROVED, req.getApprover(), req.getComment());
            approval.setStatus(PublishApprovalStatus.APPROVED);
        } else {
            pageVersionDao.updateStatus(targetVersion.getVersionId(), PageVersionStatus.DRAFT, req.getApprover());
            publishApprovalDao.updateStatus(approvalId, PublishApprovalStatus.REJECTED, req.getApprover(), req.getComment());
            approval.setStatus(PublishApprovalStatus.REJECTED);
        }
        approval.setApprover(req.getApprover());
        approval.setComment(req.getComment());
        approval.setUpdateTime(LocalDateTime.now());
        return approval;
    }

    public PublishApproval submitRollback(String pageId, RollbackPageRequest req) {
        StagePage page = getPage(pageId);
        if (page.getPublishedVersionId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "no published version to rollback from");
        }
        PageVersion target = mustVersion(req.getTargetVersionId());
        if (!pageId.equals(target.getPageId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "target version not belongs to page");
        }
        PublishApproval approval = new PublishApproval();
        approval.setApprovalId(nextId("APV", approvalSeq));
        approval.setPageId(pageId);
        approval.setTargetVersionId(target.getVersionId());
        approval.setActionType(PublishActionType.ROLLBACK);
        approval.setStatus(PublishApprovalStatus.PENDING);
        approval.setSubmitter(req.getOperator());
        approval.setComment(req.getComment());
        approval.setUpdateTime(LocalDateTime.now());
        publishApprovalDao.insert(approval);
        return approval;
    }

    public GrayRule saveGrayRule(String pageId, SaveGrayRuleRequest req) {
        getPage(pageId);
        Optional<PageVersion> v = pageVersionDao.findById(req.getVersionId());
        if (!v.isPresent() || !pageId.equals(v.get().getPageId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "version not belongs to page");
        }

        GrayRule rule = new GrayRule();
        rule.setRuleId(nextId("GRAY", grayRuleSeq));
        rule.setVersionId(req.getVersionId());
        rule.setTrafficPercent(req.getTrafficPercent());
        rule.setChannels(req.getChannels());
        rule.setMinAppVersion(req.getMinAppVersion());
        rule.setEnabled(req.isEnabled());
        grayRuleDao.insert(pageId, rule);
        return rule;
    }

    public Collection<FloorTemplate> listTemplates() {
        return floorTemplateDao.listAll();
    }

    public Map<String, Object> renderPage(String pageId, String userId, String channel, String appVersion) {
        StagePage page = getPage(pageId);
        String chosen = chooseVersion(page, userId, channel, appVersion);
        PageVersion version = mustVersion(chosen);
        trackAbEvent(pageId, chosen, AbEventType.IMPRESSION);

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("pageId", page.getPageId());
        result.put("activityId", page.getActivityId());
        result.put("pageName", page.getPageName());
        result.put("versionId", version.getVersionId());
        result.put("versionNo", version.getVersionNo());
        result.put("stageCode", page.getStage().getStageCode());
        result.put("dsl", version.getPageDsl());
        return result;
    }

    public void trackClientAbEvent(String pageId, TrackAbEventRequest req) {
        getPage(pageId);
        PageVersion version = mustVersion(req.getVersionId());
        if (!pageId.equals(version.getPageId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "version not belongs to page");
        }
        trackAbEvent(pageId, req.getVersionId(), req.getEventType());
    }

    public List<AbVersionReportRow> reportAbMetrics(String pageId, LocalDate startDate, LocalDate endDate) {
        getPage(pageId);
        Map<String, AbVersionReportRow> result = new LinkedHashMap<String, AbVersionReportRow>();
        for (AbMetricDao.MetricAggregateRow row : abMetricDao.aggregate(pageId, startDate, endDate)) {
            AbVersionReportRow report = result.get(row.getVersionId());
            if (report == null) {
                report = new AbVersionReportRow();
                report.setVersionId(row.getVersionId());
                result.put(report.getVersionId(), report);
            }
            if (row.getEventType() == AbEventType.IMPRESSION) {
                report.setImpression(row.getTotalCount());
            } else if (row.getEventType() == AbEventType.CLICK) {
                report.setClick(row.getTotalCount());
            } else if (row.getEventType() == AbEventType.CONVERSION) {
                report.setConversion(row.getTotalCount());
            }
        }
        for (AbVersionReportRow row : result.values()) {
            if (row.getImpression() > 0) {
                row.setCtr(round((double) row.getClick() / row.getImpression()));
                row.setConversionRate(round((double) row.getConversion() / row.getImpression()));
            }
        }
        return new ArrayList<AbVersionReportRow>(result.values());
    }

    public SmartBuildResult smartBuild(String pageId, SmartBuildRequest req) {
        getPage(pageId);
        SmartBuildOrchestrator.OrchestratedBuild orchestratedBuild = smartBuildOrchestrator.run(req);
        Map<String, Object> generatedDsl = orchestratedBuild.getDsl();
        if (generatedDsl == null || generatedDsl.isEmpty() || hasNoFloors(generatedDsl)) {
            generatedDsl = fallbackDsl(req);
        }
        try {
            pageDslValidator.validate(generatedDsl);
        } catch (ResponseStatusException e) {
            generatedDsl = fallbackDsl(req);
            pageDslValidator.validate(generatedDsl);
        }
        SmartBuildResult result = new SmartBuildResult();
        result.setMode("LANGGRAPH4J_NATIVE_AGENT");
        result.setSummary(orchestratedBuild.getSummary());
        result.setWorkflowTrace(orchestratedBuild.getTraces());
        result.setGeneratedDsl(generatedDsl);
        if (req.isSaveAsDraft()) {
            SaveDraftRequest draftRequest = new SaveDraftRequest();
            draftRequest.setOperator(req.getOperator());
            draftRequest.setPageDsl(generatedDsl);
            result.setSavedDraftVersion(saveDraft(pageId, draftRequest));
        }
        return result;
    }

    public SmartBuildResult tuneFloor(String pageId, FloorTuneRequest req) {
        getPage(pageId);
        PageVersion sourceVersion = mustVersion(req.getSourceVersionId());
        if (!pageId.equals(sourceVersion.getPageId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "source version not belongs to page");
        }
        Map<String, Object> tunedDsl = deepCopyDsl(sourceVersion.getPageDsl());
        boolean tuned = patchFloor(tunedDsl, req);
        if (!tuned) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "floorId not found in source dsl");
        }
        pageDslValidator.validate(tunedDsl);
        SaveDraftRequest draftRequest = new SaveDraftRequest();
        draftRequest.setOperator(req.getOperator());
        draftRequest.setPageDsl(tunedDsl);
        PageVersion draftVersion = saveDraft(pageId, draftRequest);

        SmartBuildResult result = new SmartBuildResult();
        result.setMode("FLOOR_TUNE_AGENT");
        result.setSummary("已基于版本 " + req.getSourceVersionId() + " 微调楼层 " + req.getFloorId());
        result.setWorkflowTrace(Collections.singletonList("tune: merge config patch and save as new draft"));
        result.setGeneratedDsl(tunedDsl);
        result.setSavedDraftVersion(draftVersion);
        return result;
    }

    private String chooseVersion(StagePage page, String userId, String channel, String appVersion) {
        for (GrayRule rule : grayRuleDao.listByPageId(page.getPageId())) {
            if (!rule.isEnabled()) {
                continue;
            }
            if (rule.getChannels() == null || !rule.getChannels().contains(channel)) {
                continue;
            }
            if (compareVersion(appVersion, rule.getMinAppVersion()) < 0) {
                continue;
            }
            if (!inTraffic(userId, rule.getTrafficPercent())) {
                continue;
            }
            return rule.getVersionId();
        }

        if (page.getPublishedVersionId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page has no published version");
        }
        return page.getPublishedVersionId();
    }

    private StagePage getPage(String pageId) {
        Optional<StagePage> page = stagePageDao.findById(pageId);
        if (!page.isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "page not found");
        }
        return page.get();
    }

    private PageVersion chooseTargetVersion(String pageId, String targetVersionId) {
        if (targetVersionId != null && !targetVersionId.trim().isEmpty()) {
            PageVersion target = mustVersion(targetVersionId);
            if (!pageId.equals(target.getPageId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "target version not belongs to page");
            }
            if (target.getStatus() != PageVersionStatus.DRAFT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "only draft version can submit approval");
            }
            return target;
        }
        Optional<PageVersion> latestDraft = pageVersionDao.findLatestDraft(pageId);
        return latestDraft.orElse(null);
    }

    private PageVersion mustVersion(String versionId) {
        Optional<PageVersion> version = pageVersionDao.findById(versionId);
        if (!version.isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "version not found");
        }
        return version.get();
    }

    private PublishApproval mustApproval(String approvalId) {
        Optional<PublishApproval> approval = publishApprovalDao.findById(approvalId);
        if (!approval.isPresent()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "approval not found");
        }
        return approval.get();
    }

    private void trackAbEvent(String pageId, String versionId, AbEventType eventType) {
        abMetricDao.addEvent(LocalDate.now(), pageId, versionId, eventType, 1);
    }

    private Map<String, Object> deepCopyDsl(Map<String, Object> source) {
        Map<String, Object> copy = new LinkedHashMap<String, Object>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            copy.put(entry.getKey(), copyValue(entry.getValue()));
        }
        return copy;
    }

    private Object copyValue(Object value) {
        if (value instanceof Map) {
            Map<?, ?> source = (Map<?, ?>) value;
            Map<String, Object> copy = new LinkedHashMap<String, Object>();
            for (Map.Entry<?, ?> entry : source.entrySet()) {
                copy.put(String.valueOf(entry.getKey()), copyValue(entry.getValue()));
            }
            return copy;
        }
        if (value instanceof List) {
            List<?> source = (List<?>) value;
            List<Object> copy = new ArrayList<Object>();
            for (Object item : source) {
                copy.add(copyValue(item));
            }
            return copy;
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    private boolean patchFloor(Map<String, Object> dsl, FloorTuneRequest req) {
        Object floorsObj = dsl.get("floors");
        if (!(floorsObj instanceof List)) {
            return false;
        }
        List<Object> floors = (List<Object>) floorsObj;
        for (Object floorObj : floors) {
            if (!(floorObj instanceof Map)) {
                continue;
            }
            Map<String, Object> floor = (Map<String, Object>) floorObj;
            if (!req.getFloorId().equals(String.valueOf(floor.get("floorId")))) {
                continue;
            }
            if (req.getFloorType() != null && !req.getFloorType().trim().isEmpty()) {
                floor.put("type", req.getFloorType().trim());
            }
            Object configObj = floor.get("config");
            Map<String, Object> config;
            if (configObj instanceof Map) {
                config = (Map<String, Object>) configObj;
            } else {
                config = new LinkedHashMap<String, Object>();
                floor.put("config", config);
            }
            config.putAll(req.getConfigPatch());
            if (req.getFloorTitle() != null && !req.getFloorTitle().trim().isEmpty()) {
                config.put("title", req.getFloorTitle().trim());
            }
            return true;
        }
        return false;
    }

    private Map<String, Object> fallbackDsl(SmartBuildRequest req) {
        Map<String, Object> dsl = new LinkedHashMap<String, Object>();
        dsl.put("schemaVersion", "2.0.0");
        Map<String, Object> pageMeta = new LinkedHashMap<String, Object>();
        pageMeta.put("title", title(req, "主题会场"));
        pageMeta.put("themeColor", "#ff2d55");
        dsl.put("pageMeta", pageMeta);
        List<Map<String, Object>> floors = new ArrayList<Map<String, Object>>();
        floors.add(heroFloor(req));
        floors.add(tabFloor(req));
        floors.add(couponFloor(req));
        floors.add(productFloor(req));
        dsl.put("floors", floors);
        return dsl;
    }

    private Map<String, Object> heroFloor(SmartBuildRequest req) {
        Map<String, Object> floor = new LinkedHashMap<String, Object>();
        floor.put("floorId", "hero_banner");
        floor.put("type", "IMAGE_HOTZONE_FLOOR");
        Map<String, Object> config = new LinkedHashMap<String, Object>();
        config.put("title", title(req, "主题会场"));
        config.put("subTitle", title(req, "限时精选"));
        config.put("visible", true);
        config.put("style", defaultStyle());
        config.put("tags", Arrays.asList("低至5折", "爆款直降", "父亲节专场"));
        floor.put("config", config);
        return floor;
    }

    private Map<String, Object> tabFloor(SmartBuildRequest req) {
        Map<String, Object> floor = new LinkedHashMap<String, Object>();
        floor.put("floorId", "category_quick");
        floor.put("type", "MULTI_TAB_FLOOR");
        Map<String, Object> config = new LinkedHashMap<String, Object>();
        config.put("title", title(req, "精选会场"));
        config.put("visible", true);
        config.put("style", defaultStyle());
        List<Map<String, Object>> tabs = new ArrayList<Map<String, Object>>();
        tabs.add(tab("服饰", Arrays.asList("男装", "衬衫", "T恤", "鞋靴")));
        tabs.add(tab("数码", Arrays.asList("耳机", "手机", "平板", "配件")));
        tabs.add(tab("日百", Arrays.asList("纸品", "家清", "粮油", "零食")));
        config.put("tabs", tabs);
        floor.put("config", config);
        return floor;
    }

    private Map<String, Object> couponFloor(SmartBuildRequest req) {
        Map<String, Object> floor = new LinkedHashMap<String, Object>();
        floor.put("floorId", "coupon_boost");
        floor.put("type", "COUPON_FLOOR");
        Map<String, Object> config = new LinkedHashMap<String, Object>();
        config.put("title", title(req, "优惠好券"));
        config.put("visible", true);
        config.put("style", defaultStyle());
        List<Map<String, Object>> coupons = new ArrayList<Map<String, Object>>();
        coupons.add(coupon("满99减20", 99, 20, "2026-06-16 00:00:00", "2026-06-30 23:59:59", "全场通用"));
        coupons.add(coupon("满199减30", 199, 30, "2026-06-16 00:00:00", "2026-06-30 23:59:59", "父亲节专享"));
        coupons.add(coupon("满299减60", 299, 60, "2026-06-16 00:00:00", "2026-06-30 23:59:59", "品牌爆品"));
        config.put("coupons", coupons);
        floor.put("config", config);
        return floor;
    }

    private Map<String, Object> productFloor(SmartBuildRequest req) {
        Map<String, Object> floor = new LinkedHashMap<String, Object>();
        floor.put("floorId", "hot_products");
        floor.put("type", "PRODUCT_FLOOR");
        Map<String, Object> config = new LinkedHashMap<String, Object>();
        config.put("title", title(req, "主推商品"));
        config.put("visible", true);
        config.put("style", defaultStyle());
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        items.add(product("SKU10001", "父亲节礼盒", "https://dummyimage.com/240x240/ffd6de/111827&text=Gift", "https://example.com/p/sku10001", "节日礼赠", "￥88.8"));
        items.add(product("SKU10002", "男士T恤", "https://dummyimage.com/240x240/dbeafe/111827&text=Tee", "https://example.com/p/sku10002", "热销", "￥129"));
        items.add(product("SKU10003", "无线耳机", "https://dummyimage.com/240x240/e2e8f0/111827&text=Audio", "https://example.com/p/sku10003", "新品", "￥299"));
        items.add(product("SKU10004", "剃须刀", "https://dummyimage.com/240x240/fef3c7/111827&text=Shaver", "https://example.com/p/sku10004", "品牌爆款", "￥199"));
        config.put("items", items);
        floor.put("config", config);
        return floor;
    }

    private Map<String, Object> tab(String name, List<String> items) {
        Map<String, Object> tab = new LinkedHashMap<String, Object>();
        tab.put("name", name);
        tab.put("items", items);
        return tab;
    }

    private Map<String, Object> coupon(String label, int threshold, int discount, String startTime, String endTime, String desc) {
        Map<String, Object> coupon = new LinkedHashMap<String, Object>();
        coupon.put("label", label);
        coupon.put("threshold", threshold);
        coupon.put("discount", discount);
        coupon.put("startTime", startTime);
        coupon.put("endTime", endTime);
        coupon.put("desc", desc);
        return coupon;
    }

    private Map<String, Object> product(String skuId, String name, String imageUrl, String jumpUrl, String tag, String price) {
        Map<String, Object> item = new LinkedHashMap<String, Object>();
        item.put("skuId", skuId);
        item.put("name", name);
        item.put("imageUrl", imageUrl);
        item.put("jumpUrl", jumpUrl);
        item.put("tag", tag);
        item.put("price", price);
        return item;
    }

    private Map<String, Object> defaultStyle() {
        Map<String, Object> style = new LinkedHashMap<String, Object>();
        style.put("bgColor", "");
        style.put("textColor", "");
        style.put("padding", 10);
        style.put("radius", 12);
        style.put("bgImage", "");
        return style;
    }

    @SuppressWarnings("unchecked")
    private boolean hasNoFloors(Map<String, Object> dsl) {
        Object floorsObj = dsl.get("floors");
        if (!(floorsObj instanceof List)) {
            return true;
        }
        return ((List<Object>) floorsObj).isEmpty();
    }

    private String title(SmartBuildRequest req, String suffix) {
        String theme = req.getTheme() == null || req.getTheme().trim().isEmpty() ? "智能搭建" : req.getTheme().trim();
        return theme + "-" + suffix;
    }

    private String nextId(String prefix, AtomicLong seq) {
        long value = seq.incrementAndGet();
        return prefix + value + Math.abs(UUID.randomUUID().hashCode() % 1000);
    }

    private double round(double v) {
        return Math.round(v * 10000.0d) / 10000.0d;
    }

    private boolean inTraffic(String userId, int trafficPercent) {
        if (trafficPercent <= 0 || userId == null || userId.isEmpty()) {
            return false;
        }
        if (trafficPercent >= 100) {
            return true;
        }
        int bucket = Math.abs(userId.hashCode()) % 100;
        return bucket < trafficPercent;
    }

    private int compareVersion(String left, String right) {
        String[] l = normalize(left).split("\\.");
        String[] r = normalize(right).split("\\.");
        int len = Math.max(l.length, r.length);
        for (int i = 0; i < len; i++) {
            int lv = i < l.length ? parseInt(l[i]) : 0;
            int rv = i < r.length ? parseInt(r[i]) : 0;
            if (lv != rv) {
                return lv - rv;
            }
        }
        return 0;
    }

    private String normalize(String text) {
        return text == null || text.trim().isEmpty() ? "0" : text.trim();
    }

    private int parseInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (Exception e) {
            return 0;
        }
    }

    private LocalDateTime parseTime(String value) {
        try {
            return LocalDateTime.parse(value, FMT);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "time format should be yyyy-MM-dd HH:mm:ss");
        }
    }

    private void initTemplates() {
        if (floorTemplateDao.count() > 0) {
            return;
        }
        addTemplate("PRODUCT_FLOOR", "商品楼层", FloorTemplateType.SYSTEM, FloorComponentType.PRODUCT_FLOOR, "voghion-system");
        addTemplate("COUPON_FLOOR", "优惠券楼层", FloorTemplateType.SYSTEM, FloorComponentType.COUPON_FLOOR, "voghion-system");
        addTemplate("IMAGE_HOTZONE_FLOOR", "图片热区楼层", FloorTemplateType.SYSTEM, FloorComponentType.IMAGE_HOTZONE_FLOOR, "voghion-system");
        addTemplate("FEED_STREAM_FLOOR", "Feed流无限下拉", FloorTemplateType.SYSTEM, FloorComponentType.FEED_STREAM_FLOOR, "voghion-system");
        addTemplate("MULTI_TAB_FLOOR", "多Tab楼层", FloorTemplateType.SYSTEM, FloorComponentType.MULTI_TAB_FLOOR, "voghion-system");
        addTemplate("COUNTDOWN_FLOOR", "倒计时楼层", FloorTemplateType.SYSTEM, FloorComponentType.COUNTDOWN_FLOOR, "voghion-system");
        addTemplate("RICH_TEXT_FLOOR", "富文本楼层", FloorTemplateType.SYSTEM, FloorComponentType.RICH_TEXT_FLOOR, "voghion-system");
        addTemplate("CO_BUILD_BRAND_BLOCK", "共建品牌区", FloorTemplateType.CO_BUILD, FloorComponentType.CUSTOM_THIRD_PARTY_FLOOR, "third-party");
        addTemplate("FLEXIBLE_CANVAS_BASE", "灵活画布", FloorTemplateType.FLEXIBLE_CANVAS, FloorComponentType.CANVAS_LAYOUT_FLOOR, "builder-studio");
    }

    private void addTemplate(String code, String name, FloorTemplateType type, FloorComponentType comp, String provider) {
        FloorTemplate tpl = new FloorTemplate();
        tpl.setTemplateCode(code);
        tpl.setTemplateName(name);
        tpl.setTemplateType(type);
        tpl.setComponentType(comp);
        tpl.setSchemaVersion("1.0.0");
        tpl.setProvider(provider);

        Map<String, Object> cfg = new HashMap<String, Object>();
        cfg.put("code", code);
        cfg.put("title", "default title");
        cfg.put("styleToken", "default");
        tpl.setDefaultConfig(cfg);

        floorTemplateDao.insert(tpl);
    }
}
