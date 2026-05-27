package com.github.mawen12.agentx.core.plugins.executor.interceptor.prepare;

import com.github.mawen12.agentx.api.Agent;
import com.github.mawen12.agentx.api.context.Context;
import com.github.mawen12.agentx.api.interceptor.Interceptor;
import com.github.mawen12.agentx.api.interceptor.MethodInfo;
import com.github.mawen12.agentx.api.logging.Logger;
import com.github.mawen12.agentx.api.metric.ServiceMetricRegistry;
import com.github.mawen12.agentx.api.metric.Tags;
import com.github.mawen12.agentx.core.plugins.executor.interceptor.metric.ThreadPoolTaskExecutorMetric;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

public class ThreadPoolTaskExecutorPreapreInterceptor implements Interceptor {
    public static ThreadPoolTaskExecutorPreapreInterceptor INSTANCE = new ThreadPoolTaskExecutorPreapreInterceptor();

    private static final Logger LOGGER = Agent.getLogger(ThreadPoolTaskExecutorPreapreInterceptor.class);

    private ThreadPoolTaskExecutorMetric metric;

    @Override
    public void init() {
        Tags tags = new Tags("app", "executor-pool", "resource");
        metric = ServiceMetricRegistry.getOrCreate(tags, ThreadPoolTaskExecutorMetric.EXECUTOR_NAME_FACTORY, ThreadPoolTaskExecutorMetric::new);
    }

    @Override
    public void before(MethodInfo methodInfo, Context ctx) {
        // NOP
    }

    @Override
    public void after(MethodInfo methodInfo, Context ctx) {
        if (methodInfo.getInvoker() instanceof ThreadPoolTaskExecutor) {
            ThreadPoolTaskExecutor newInstance = (ThreadPoolTaskExecutor) methodInfo.getInvoker();
            metric.registerAndRun(newInstance);
        } else {
            LOGGER.warn("{} is not ThreadPoolTaskExecutor", methodInfo.getInvoker().getClass().getName());
        }
    }

    @Override
    public Signal signal() {
        return Signal.PREPARE;
    }
}
