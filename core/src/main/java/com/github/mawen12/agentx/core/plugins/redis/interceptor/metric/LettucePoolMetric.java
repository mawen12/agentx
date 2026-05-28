package com.github.mawen12.agentx.core.plugins.redis.interceptor.metric;

import com.github.mawen12.agentx.api.Agent;
import com.github.mawen12.agentx.api.logging.Logger;
import com.github.mawen12.agentx.api.metric.MetricRegistry;
import com.github.mawen12.agentx.api.metric.NameFactory;
import com.github.mawen12.agentx.api.metric.ServiceMetric;
import com.github.mawen12.agentx.api.utils.ScheduleHelper;
import com.github.mawen12.agentx.core.plugins.druid.interceptor.metric.DruidDataSourceGaugeMetricModel;
import org.apache.commons.pool2.impl.GenericObjectPool;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

import static com.github.mawen12.agentx.api.metric.Metric.SubType.DEFAULT;
import static com.github.mawen12.agentx.api.metric.Metric.SubType.ERROR;

public class LettucePoolMetric extends ServiceMetric implements Runnable {

    private static final Logger LOGGER = Agent.getLogger(LettucePoolMetric.class);

    public static final NameFactory LETTUCE_NAME_FACTORY = LettuceNameFactory.INSTANCE.nameFactory();

    private final ConcurrentMap<Integer, WeakReference<GenericObjectPool<?>>> instances = new ConcurrentHashMap<>();

    private AtomicInteger counter = new AtomicInteger(0);
    private volatile boolean started;

    public LettucePoolMetric(MetricRegistry metricRegistry, NameFactory nameFactory) {
        super(metricRegistry, nameFactory);
    }

    public void registerAndRun(GenericObjectPool<?> pool) {
        LOGGER.info("register lettuce pool instance");
        instances.put(counter.incrementAndGet(), new WeakReference<>(pool));

        if (!started) {
            synchronized (this) {
                if (!started) {
                    ScheduleHelper.INSTANCE.execute(5, 5, this);
                    started = true;
                }
            }
        }

    }

    @Override
    public void run() {
        Iterator<Map.Entry<Integer, WeakReference<GenericObjectPool<?>>>> iter = instances.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<Integer, WeakReference<GenericObjectPool<?>>> entry = iter.next();
            WeakReference<GenericObjectPool<?>> value = entry.getValue();
            GenericObjectPool<?> pool = value.get();
            if (pool == null) {
                LOGGER.info("registered lettuce pool instance {} was gc.", entry.getKey());
                iter.remove();
            } else if (pool.isClosed()) {
                LOGGER.info("registered lettuce pool instance {} was closed.", entry.getKey());
                iter.remove();
            } else {
                gauge("generic-pool", DEFAULT, () -> () -> new DruidDataSourceGaugeMetricModel(
                        pool.getNumActive(),
                        pool.getNumIdle(),
                        pool.getMaxTotal(),
                        pool.getNumWaiters()
                ));
            }
        }
    }

    enum LettuceNameFactory implements NameFactory.Supplier {
        INSTANCE;

        @Override
        public NameFactory nameFactory() {
            return NameFactory.createBuilder()
                    .gauge(DEFAULT, Collections.emptySet())
                    .build();
        }
    }
}
