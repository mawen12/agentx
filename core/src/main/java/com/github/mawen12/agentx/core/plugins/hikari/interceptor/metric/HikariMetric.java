package com.github.mawen12.agentx.core.plugins.hikari.interceptor.metric;

import com.github.mawen12.agentx.api.Agent;
import com.github.mawen12.agentx.api.logging.Logger;
import com.github.mawen12.agentx.api.metric.MetricRegistry;
import com.github.mawen12.agentx.api.metric.NameFactory;
import com.github.mawen12.agentx.api.metric.ServiceMetric;
import com.github.mawen12.agentx.api.utils.ScheduleHelper;
import com.github.mawen12.agentx.core.plugins.common.CommonPoolGaugeMetricModel;
import com.zaxxer.hikari.pool.HikariPool;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static com.github.mawen12.agentx.api.metric.Metric.SubType.DEFAULT;

public class HikariMetric extends ServiceMetric implements Runnable {
    public static final NameFactory HIKARI_NAME_FACTORY = HikariNameFactory.INSTANCE.nameFactory();

    private static final Logger LOGGER = Agent.getLogger(HikariMetric.class);

    private final ConcurrentMap<String, WeakReference<HikariPool>> instances = new ConcurrentHashMap<>();

    private volatile boolean started;

    public HikariMetric(MetricRegistry metricRegistry, NameFactory nameFactory) {
        super(metricRegistry, nameFactory);
    }

    public void registerAndRun(HikariPool instance) {
        // get pool name as key
        String key = instance.toString();
        if (!instances.containsKey(key)) {
            LOGGER.info("register hikari datasource instance for {}", key);
            instances.put(key, new WeakReference<>(instance));

            if (!started) {
                synchronized (this) {
                    if (!started) {
                        ScheduleHelper.INSTANCE.execute(5, 5, this);
                        started = true;
                    }
                }
            }
        }
    }

    @Override
    public void run() {
        Iterator<Map.Entry<String, WeakReference<HikariPool>>> iter = instances.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<String, WeakReference<HikariPool>> entry = iter.next();
            WeakReference<HikariPool> value = entry.getValue();
            HikariPool instance = value.get();
            if (instance == null) {
                LOGGER.info("registered hikari datasource instance {} was gc.", entry.getKey());
                iter.remove();
            } else {
                gauge(entry.getKey(), DEFAULT, () -> () -> new CommonPoolGaugeMetricModel(
                        instance.getActiveConnections(),
                        instance.getIdleConnections(),
                        instance.getTotalConnections(),
                        instance.getThreadsAwaitingConnection()
                ));
            }
        }
    }

    enum HikariNameFactory implements NameFactory.Supplier {
        INSTANCE;

        @Override
        public NameFactory nameFactory() {
            return NameFactory.createBuilder()
                    .gauge(DEFAULT, Collections.emptySet())
                    .build();
        }
    }
}
