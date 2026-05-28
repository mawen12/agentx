package com.github.mawen12.agentx.core.plugins.executor.interceptor.metric;

import com.github.mawen12.agentx.api.metric.GaugeMetricModel;
import lombok.AllArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
public class ThreadPoolTaskExecutorGaugeMetricModel implements GaugeMetricModel {
    private final Integer core;
    private final Integer active;
    private final Integer idle;
    private final Integer max;
    private final Integer queueSize;
    private final Integer queueCapacity;

    @Override
    public Map<String, Object> toHashMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("core", core);
        map.put("active", active);
        map.put("idle", idle);
        map.put("max", max);
        map.put("queue-size", queueSize);
        map.put("queue-capacity", queueCapacity);
        return map;
    }
}