package com.github.mawen12.agentx.core.plugins.executor.interceptor.metric;

import com.github.mawen12.agentx.api.Agent;
import com.github.mawen12.agentx.api.logging.Logger;
import com.github.mawen12.agentx.api.metric.MetricRegistry;
import com.github.mawen12.agentx.api.metric.NameFactory;
import com.github.mawen12.agentx.api.metric.ServiceMetric;
import com.github.mawen12.agentx.api.utils.ScheduleHelper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static com.github.mawen12.agentx.api.metric.Metric.SubType.DEFAULT;

public class ThreadPoolTaskExecutorMetric extends ServiceMetric implements Runnable {
    public static final NameFactory EXECUTOR_NAME_FACTORY = ExecutorNameFactory.INSTANCE.nameFactory();

    private static final Logger LOGGER = Agent.getLogger(ThreadPoolTaskExecutorMetric.class);

    private final ConcurrentMap<String, WeakReference<ThreadPoolTaskExecutor>> instances = new ConcurrentHashMap<>();

    private volatile boolean started;

    public ThreadPoolTaskExecutorMetric(MetricRegistry metricRegistry, NameFactory nameFactory) {
        super(metricRegistry, nameFactory);
    }

    public void registerAndRun(ThreadPoolTaskExecutor executor) {
        String key = executor.getThreadNamePrefix();
        if (!instances.containsKey(key)) {
            LOGGER.info("register thread task pool executor(spring) instance for {}", key);
            instances.put(key, new WeakReference<>(executor));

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
        Iterator<Map.Entry<String, WeakReference<ThreadPoolTaskExecutor>>> iter = instances.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<String, WeakReference<ThreadPoolTaskExecutor>> entry = iter.next();
            WeakReference<ThreadPoolTaskExecutor> value = entry.getValue();
            ThreadPoolTaskExecutor executor = value.get();
            if (executor == null) {
                LOGGER.info("registered thread task pool executor(spring) instance {} was gc.", entry.getKey());
                iter.remove();
            } else {
                gauge(entry.getKey(), DEFAULT, () -> () -> new ThreadPoolTaskExecutorGaugeMetricModel(
                        executor.getCorePoolSize(),
                        executor.getActiveCount(),
                        executor.getPoolSize(),
                        executor.getMaxPoolSize(),
                        executor.getQueueSize(),
                        executor.getQueueCapacity()
                ));
            }
        }
    }

    enum ExecutorNameFactory implements NameFactory.Supplier {
        INSTANCE;

        @Override
        public NameFactory nameFactory() {
            return NameFactory.createBuilder()
                    .gauge(DEFAULT, Collections.emptySet())
                    .build();
        }
    }
}
