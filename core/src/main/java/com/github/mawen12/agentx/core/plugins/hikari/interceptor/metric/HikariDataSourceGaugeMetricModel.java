package com.github.mawen12.agentx.core.plugins.hikari.interceptor.metric;

import com.github.mawen12.agentx.api.metric.GaugeMetricModel;
import lombok.AllArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
public class HikariDataSourceGaugeMetricModel implements GaugeMetricModel {
    private final Integer active;
    private final Integer idle;
    private final Integer max;
    private final Integer waitThread;

    @Override
    public Map<String, Object> toHashMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("active", active);
        map.put("idle", idle);
        map.put("max", max);
        map.put("wait-thread", waitThread);
        return map;
    }
}