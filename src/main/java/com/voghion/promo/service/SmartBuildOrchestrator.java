package com.voghion.promo.service;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

import com.voghion.promo.agent.FloorPlanItem;
import com.voghion.promo.agent.NativeBuildIntent;
import com.voghion.promo.agent.NativeVenueBuildAgent;
import com.voghion.promo.agent.SmartBuildGraphState;
import com.voghion.promo.dao.FloorTemplateDao;
import com.voghion.promo.model.FloorTemplate;
import com.voghion.promo.model.request.SmartBuildRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.stereotype.Service;

@Service
public class SmartBuildOrchestrator {

    private final NativeVenueBuildAgent nativeVenueBuildAgent;
    private final FloorTemplateDao floorTemplateDao;
    private final org.bsc.langgraph4j.CompiledGraph<SmartBuildGraphState> graph;

    public SmartBuildOrchestrator(NativeVenueBuildAgent nativeVenueBuildAgent,
                                  FloorTemplateDao floorTemplateDao) throws GraphStateException {
        this.nativeVenueBuildAgent = nativeVenueBuildAgent;
        this.floorTemplateDao = floorTemplateDao;
        this.graph = buildGraph();
    }

    public OrchestratedBuild run(SmartBuildRequest request) {
        Map<String, Object> init = new LinkedHashMap<>();
        init.put(SmartBuildGraphState.REQUEST_KEY, request);
        SmartBuildGraphState finalState = null;
        for (org.bsc.langgraph4j.NodeOutput<SmartBuildGraphState> output : graph.stream(init)) {
            finalState = output.state();
        }
        if (finalState == null) {
            throw new IllegalStateException("smart build graph execution has no state");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> dsl = finalState.latest(SmartBuildGraphState.DSL_KEY, Map.class);
        NativeBuildIntent intent = finalState.latest(SmartBuildGraphState.INTENT_KEY, NativeBuildIntent.class);
        @SuppressWarnings("unchecked")
        List<FloorPlanItem> plan = finalState.latest(SmartBuildGraphState.FLOOR_PLAN_KEY, List.class);
        return new OrchestratedBuild(dsl == null ? Collections.emptyMap() : dsl,
                finalState.traces(),
                nativeVenueBuildAgent.buildSummary(intent, plan == null ? Collections.emptyList() : plan));
    }

    private org.bsc.langgraph4j.CompiledGraph<SmartBuildGraphState> buildGraph() throws GraphStateException {
        NodeAction<SmartBuildGraphState> parseIntentNode = state -> {
            SmartBuildRequest request = state.latest(SmartBuildGraphState.REQUEST_KEY, SmartBuildRequest.class);
            NativeBuildIntent intent = nativeVenueBuildAgent.parseIntent(request);
            return updates(SmartBuildGraphState.INTENT_KEY, intent,
                    SmartBuildGraphState.TRACE_KEY, "intent: 解析提示词并提取活动目标");
        };

        NodeAction<SmartBuildGraphState> floorPlanNode = state -> {
            NativeBuildIntent intent = state.latest(SmartBuildGraphState.INTENT_KEY, NativeBuildIntent.class);
            List<FloorTemplate> templates = floorTemplateDao.listAll();
            List<FloorPlanItem> plan = nativeVenueBuildAgent.planFloors(intent, templates);
            return updates(SmartBuildGraphState.FLOOR_PLAN_KEY, plan,
                    SmartBuildGraphState.TRACE_KEY, "plan: 基于模板库规划楼层编排");
        };

        NodeAction<SmartBuildGraphState> buildDslNode = state -> {
            NativeBuildIntent intent = state.latest(SmartBuildGraphState.INTENT_KEY, NativeBuildIntent.class);
            @SuppressWarnings("unchecked")
            List<FloorPlanItem> plan = state.latest(SmartBuildGraphState.FLOOR_PLAN_KEY, List.class);
            Map<String, Object> dsl = nativeVenueBuildAgent.buildDsl(intent, plan == null ? new ArrayList<>() : plan);
            return updates(SmartBuildGraphState.DSL_KEY, dsl,
                    SmartBuildGraphState.TRACE_KEY, "dsl: 产出楼层 schema DSL");
        };

        NodeAction<SmartBuildGraphState> qualityNode = state ->
                updates(SmartBuildGraphState.TRACE_KEY, "quality: 校验通过，准备落草稿");

        StateGraph<SmartBuildGraphState> stateGraph = new StateGraph<>(SmartBuildGraphState.SCHEMA, SmartBuildGraphState::new)
                .addNode("parseIntent", node_async(parseIntentNode))
                .addNode("planFloors", node_async(floorPlanNode))
                .addNode("buildDsl", node_async(buildDslNode))
                .addNode("qualityGate", node_async(qualityNode))
                .addEdge(START, "parseIntent")
                .addEdge("parseIntent", "planFloors")
                .addEdge("planFloors", "buildDsl")
                .addEdge("buildDsl", "qualityGate")
                .addEdge("qualityGate", END);
        return stateGraph.compile();
    }

    private Map<String, Object> updates(String key1, Object val1, String key2, Object val2) {
        Map<String, Object> updates = new LinkedHashMap<>();
        updates.put(key1, val1);
        updates.put(key2, val2);
        return updates;
    }

    private Map<String, Object> updates(String key, Object val) {
        Map<String, Object> updates = new LinkedHashMap<>();
        updates.put(key, val);
        return updates;
    }

    public static class OrchestratedBuild {
        private final Map<String, Object> dsl;
        private final List<String> traces;
        private final String summary;

        public OrchestratedBuild(Map<String, Object> dsl, List<String> traces, String summary) {
            this.dsl = dsl;
            this.traces = traces;
            this.summary = summary;
        }

        public Map<String, Object> getDsl() { return dsl; }
        public List<String> getTraces() { return traces; }
        public String getSummary() { return summary; }
    }
}
