package com.github.mawen12.agentx.core.plugins.redis.interceptor.metric;

import com.github.mawen12.agentx.api.Agent;
import com.github.mawen12.agentx.api.context.Context;
import com.github.mawen12.agentx.api.interceptor.Interceptor;
import com.github.mawen12.agentx.api.interceptor.MethodInfo;
import com.github.mawen12.agentx.api.logging.Logger;
import com.github.mawen12.agentx.api.metric.ServiceMetricRegistry;
import com.github.mawen12.agentx.api.metric.Tags;
import org.apache.commons.pool2.impl.GenericObjectPool;

public class LettuceConnectionMetricInterceptor implements Interceptor {
    public static LettuceConnectionMetricInterceptor INSTANCE = new LettuceConnectionMetricInterceptor();

    private static final Logger LOGGER = Agent.getLogger(LettuceConnectionMetricInterceptor.class);

    private LettucePoolMetric metric;

    @Override
    public void init() {
        Tags tags = new Tags("app", "lettuce-pool", "resource");
        metric = ServiceMetricRegistry.getOrCreate(tags, LettucePoolMetric.LETTUCE_NAME_FACTORY, LettucePoolMetric::new);
    }

    @Override
    public void before(MethodInfo methodInfo, Context ctx) {
        // NOP
    }

    @Override
    public void after(MethodInfo methodInfo, Context ctx) {
        if (methodInfo.getRetValue() instanceof GenericObjectPool) {
            metric.registerAndRun((GenericObjectPool<?>) methodInfo.getRetValue());
        } else {
            LOGGER.warn("{}#{} return value is not GenericObjectPool", methodInfo.getInvoker().getClass().getName());
        }
    }

    @Override
    public Signal signal() {
        return Signal.METRIC;
    }
}
