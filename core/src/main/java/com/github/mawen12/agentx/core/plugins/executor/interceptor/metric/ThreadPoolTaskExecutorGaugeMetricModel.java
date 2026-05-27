package com.github.mawen12.agentx.core.plugins.executor.interceptor.metric;

import com.github.mawen12.agentx.api.metric.GaugeMetricModel;
import lombok.AllArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
public class ThreadPoolTaskExecutorGaugeMetricModel implements GaugeMetricModel {
    private final Integer corePoolSize;
    private final Integer activeCount;
    private final Integer poolSize;
    private final Integer maxPoolSize;
    private final Integer queueSize;
    private final Integer queueCapacity;

    @Override
    public Map<String, Object> toHashMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("core-pool-size", corePoolSize);
        map.put("active-count", activeCount);
        map.put("pooling-size", poolSize);
        map.put("max-pool-size", maxPoolSize);
        map.put("queue-size", queueSize);
        map.put("queue-capacity", queueCapacity);
        return map;
    }
}