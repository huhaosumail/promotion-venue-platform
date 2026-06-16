package com.voghion.promo.agent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

public class SmartBuildGraphState extends AgentState {
    public static final String REQUEST_KEY = "request";
    public static final String INTENT_KEY = "intent";
    public static final String FLOOR_PLAN_KEY = "floorPlan";
    public static final String DSL_KEY = "dsl";
    public static final String TRACE_KEY = "trace";
    public static final Map<String, Channel<?>> SCHEMA = Map.of(
            REQUEST_KEY, Channels.appender(ArrayList::new),
            INTENT_KEY, Channels.appender(ArrayList::new),
            FLOOR_PLAN_KEY, Channels.appender(ArrayList::new),
            DSL_KEY, Channels.appender(ArrayList::new),
            TRACE_KEY, Channels.appender(ArrayList::new)
    );

    public SmartBuildGraphState(Map<String, Object> initData) {
        super(initData);
    }

    @SuppressWarnings("unchecked")
    public <T> T latest(String key, Class<T> type) {
        List<?> items = this.<List<?>>value(key).orElse(Collections.emptyList());
        if (items.isEmpty()) {
            return null;
        }
        Object candidate = items.get(items.size() - 1);
        return type.isInstance(candidate) ? (T) candidate : null;
    }

    @SuppressWarnings("unchecked")
    public List<String> traces() {
        Optional<List<String>> traces = this.value(TRACE_KEY);
        return traces.orElse(Collections.emptyList());
    }
}
