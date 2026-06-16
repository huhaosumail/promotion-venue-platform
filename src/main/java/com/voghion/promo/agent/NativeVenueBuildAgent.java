package com.voghion.promo.agent;

import com.voghion.promo.model.FloorTemplate;
import com.voghion.promo.model.request.SmartBuildRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class NativeVenueBuildAgent {

    public NativeBuildIntent parseIntent(SmartBuildRequest request) {
        String prompt = normalize(request.getPrompt());
        NativeBuildIntent intent = new NativeBuildIntent();
        intent.setPrompt(request.getPrompt());
        intent.setCategory(notBlank(request.getCategory(), inferCategory(prompt)));
        intent.setTheme(notBlank(request.getTheme(), inferTheme(prompt)));
        intent.setFestival(notBlank(request.getFestival(), inferFestival(prompt)));
        intent.setAudience(notBlank(request.getAudience(), inferAudience(prompt)));
        intent.setTargetConversionRate(request.getTargetConversionRate() == null ? 0.08d : request.getTargetConversionRate());
        return intent;
    }

    public List<FloorPlanItem> planFloors(NativeBuildIntent intent, List<FloorTemplate> templates) {
        Set<String> availableTypes = templates.stream()
                .map(t -> t.getComponentType().name())
                .collect(Collectors.toSet());
        List<FloorPlanItem> plan = new ArrayList<>();
        plan.add(item("hero_banner", pick(availableTypes, "IMAGE_HOTZONE_FLOOR", "RICH_TEXT_FLOOR"),
                mapOf("title", buildHeroTitle(intent), "theme", intent.getTheme())));
        plan.add(item("hot_products", pick(availableTypes, "PRODUCT_FLOOR", "FEED_STREAM_FLOOR"),
                mapOf("title", "主推" + intent.getCategory(), "sort", "ctr")));
        if (intent.getTargetConversionRate() >= 0.1d) {
            plan.add(item("coupon_boost", pick(availableTypes, "COUPON_FLOOR", "RICH_TEXT_FLOOR"),
                    mapOf("title", "高转化券包", "couponIntensity", "strong")));
            plan.add(item("countdown_peak", pick(availableTypes, "COUNTDOWN_FLOOR", "RICH_TEXT_FLOOR"),
                    mapOf("title", "限时抢购", "urgency", "high")));
        } else {
            plan.add(item("content_feed", pick(availableTypes, "FEED_STREAM_FLOOR", "MULTI_TAB_FLOOR"),
                    mapOf("title", "逛逛发现", "focus", "engagement")));
        }
        plan.add(item("rich_story", pick(availableTypes, "RICH_TEXT_FLOOR", "IMAGE_HOTZONE_FLOOR"),
                mapOf("title", intent.getTheme() + "主题故事", "audience", intent.getAudience())));
        return plan;
    }

    public Map<String, Object> buildDsl(NativeBuildIntent intent, List<FloorPlanItem> plan) {
        List<Map<String, Object>> floors = new ArrayList<>();
        for (FloorPlanItem item : plan) {
            Map<String, Object> floor = new LinkedHashMap<>();
            floor.put("floorId", item.getFloorId());
            floor.put("type", item.getType());
            floor.put("config", item.getConfig());
            floors.add(floor);
        }
        Map<String, Object> dsl = new LinkedHashMap<>();
        dsl.put("schemaVersion", "1.0.0");
        dsl.put("meta", mapOf(
                "theme", intent.getTheme(),
                "festival", intent.getFestival(),
                "category", intent.getCategory(),
                "targetConversionRate", intent.getTargetConversionRate()));
        dsl.put("floors", floors);
        return dsl;
    }

    public String buildSummary(NativeBuildIntent intent, List<FloorPlanItem> plan) {
        return "基于主题[" + intent.getTheme() + "]与品类[" + intent.getCategory() + "]生成 " + plan.size() +
                " 个楼层，目标转化率 " + String.format(Locale.US, "%.2f%%", intent.getTargetConversionRate() * 100);
    }

    private FloorPlanItem item(String floorId, String type, Map<String, Object> config) {
        FloorPlanItem item = new FloorPlanItem();
        item.setFloorId(floorId);
        item.setType(type);
        item.setConfig(config);
        return item;
    }

    private String pick(Set<String> availableTypes, String preferred, String fallback) {
        if (availableTypes.contains(preferred)) {
            return preferred;
        }
        return availableTypes.contains(fallback) ? fallback : "RICH_TEXT_FLOOR";
    }

    private String inferCategory(String prompt) {
        if (prompt.contains("男装") || prompt.contains("服饰")) {
            return "服饰";
        }
        if (prompt.contains("数码") || prompt.contains("3c")) {
            return "3C";
        }
        if (prompt.contains("美妆")) {
            return "美妆";
        }
        return "综合";
    }

    private String inferTheme(String prompt) {
        if (prompt.contains("父亲节")) {
            return "父亲节";
        }
        if (prompt.contains("夏日")) {
            return "夏日清凉";
        }
        if (prompt.contains("开学")) {
            return "开学季";
        }
        return "大促主题";
    }

    private String inferFestival(String prompt) {
        if (prompt.contains("父亲节")) {
            return "父亲节";
        }
        if (prompt.contains("618")) {
            return "618";
        }
        if (prompt.contains("双11")) {
            return "双11";
        }
        return "常规活动";
    }

    private String inferAudience(String prompt) {
        if (prompt.contains("男性") || prompt.contains("爸爸")) {
            return "男性用户";
        }
        if (prompt.contains("新客")) {
            return "拉新用户";
        }
        return "全量用户";
    }

    private String buildHeroTitle(NativeBuildIntent intent) {
        return intent.getFestival() + " " + intent.getTheme() + " 专场";
    }

    private String notBlank(String v, String fallback) {
        return (v == null || v.trim().isEmpty()) ? fallback : v.trim();
    }

    private String normalize(String v) {
        return v == null ? "" : v.trim().toLowerCase(Locale.ROOT);
    }

    private Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return m;
    }
}
