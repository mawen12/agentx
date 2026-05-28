package com.github.mawen12.agentx.core.plugins.redis;

import com.github.mawen12.agentx.api.interceptor.Interceptor;
import com.github.mawen12.agentx.api.plugins.Plugin;
import com.github.mawen12.agentx.api.utils.Sets;
import com.github.mawen12.agentx.core.agent.AbstractPlugin;
import com.github.mawen12.agentx.core.agent.MethodMatcherWrapper;
import com.github.mawen12.agentx.core.plugins.redis.interceptor.metric.LettuceConnectionMetricInterceptor;
import com.google.auto.service.AutoService;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.github.mawen12.agentx.core.agent.MethodMatcherWrapper.ofMethod;
import static net.bytebuddy.matcher.ElementMatchers.*;

@AutoService(Plugin.class)
public class LettucePoolPlugin extends AbstractPlugin {

    @Override
    public Domain domain() {
        return Domain.LETTUCE_REDIS;
    }

    @Override
    public Component component() {
        return Component.POOL;
    }

    @Override
    protected List<Interceptor> getInterceptors() {
        return Collections.singletonList(LettuceConnectionMetricInterceptor.INSTANCE);
    }

    @Override
    public ElementMatcher.Junction<TypeDescription> getClassMatcher() {
//        return named("org.springframework.data.redis.core.RedisConnectionUtils");
        return named("io.lettuce.core.support.ConnectionPoolSupport");
    }

    @Override
    public Set<MethodMatcherWrapper> getMethodMatchers() {
//        return Sets.of(
//                ofMethod(
//                        named("getConnection")
//                                .and(takesArguments(2))
//                                .and(isStatic())
//                ),
//                ofMethod(
//                        named("releaseConnection")
//                                .and(takesArguments(2))
//                                .and(isStatic())
//                )
//
//        );
        return Sets.of(
                ofMethod(
                        named("createGenericObjectPool").and(takesArguments(3))
                )
        );
    }
}
