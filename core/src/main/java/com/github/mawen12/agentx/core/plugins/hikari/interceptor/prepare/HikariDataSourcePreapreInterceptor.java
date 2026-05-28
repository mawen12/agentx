package com.github.mawen12.agentx.core.plugins.hikari.interceptor.prepare;

import com.alibaba.druid.pool.DruidDataSource;
import com.github.mawen12.agentx.api.Agent;
import com.github.mawen12.agentx.api.context.Context;
import com.github.mawen12.agentx.api.interceptor.Interceptor;
import com.github.mawen12.agentx.api.interceptor.MethodInfo;
import com.github.mawen12.agentx.api.logging.Logger;
import com.github.mawen12.agentx.api.metric.ServiceMetricRegistry;
import com.github.mawen12.agentx.api.metric.Tags;
import com.github.mawen12.agentx.core.plugins.druid.interceptor.metric.DruidMetric;
import com.github.mawen12.agentx.core.plugins.hikari.interceptor.metric.HikariMetric;
import com.zaxxer.hikari.pool.HikariPool;

public class HikariDataSourcePreapreInterceptor implements Interceptor {
    public static HikariDataSourcePreapreInterceptor INSTANCE = new HikariDataSourcePreapreInterceptor();

    private static final Logger LOGGER = Agent.getLogger(HikariDataSourcePreapreInterceptor.class);

    private HikariMetric metric;

    @Override
    public void init() {
        Tags tags = new Tags("app", "hikari-pool", "resource");
        metric = ServiceMetricRegistry.getOrCreate(tags, HikariMetric.HIKARI_NAME_FACTORY, HikariMetric::new);
    }

    @Override
    public void before(MethodInfo methodInfo, Context ctx) {
        // NOP
    }

    @Override
    public void after(MethodInfo methodInfo, Context ctx) {
        if (methodInfo.getInvoker() instanceof HikariPool) {
            HikariPool newInstance = (HikariPool) methodInfo.getInvoker();
            metric.registerAndRun(newInstance);
        } else {
            LOGGER.warn("{} is not HikariPool", methodInfo.getInvoker().getClass().getName());
        }
    }

    @Override
    public Signal signal() {
        return Signal.PREPARE;
    }
}
