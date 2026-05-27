package com.github.mawen12.agentx.core.plugins.executor;

import com.github.mawen12.agentx.api.interceptor.Interceptor;
import com.github.mawen12.agentx.api.plugins.Plugin;
import com.github.mawen12.agentx.api.utils.Sets;
import com.github.mawen12.agentx.core.agent.AbstractPlugin;
import com.github.mawen12.agentx.core.agent.MethodMatcherWrapper;
import com.github.mawen12.agentx.core.plugins.executor.interceptor.prepare.ThreadPoolTaskExecutorPreapreInterceptor;
import com.google.auto.service.AutoService;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.github.mawen12.agentx.core.agent.MethodMatcherWrapper.ofMethod;
import static net.bytebuddy.matcher.ElementMatchers.*;

@AutoService(Plugin.class)
public class ThreadPoolTaskExecutorPlugin extends AbstractPlugin {

    @Override
    public Domain domain() {
        return Domain.EXECUTOR;
    }

    @Override
    public Component component() {
        return Component.POOL;
    }

    @Override
    protected List<Interceptor> getInterceptors() {
        return Collections.singletonList(ThreadPoolTaskExecutorPreapreInterceptor.INSTANCE);
    }

    @Override
    public ElementMatcher.Junction<TypeDescription> getClassMatcher() {
        return hasSuperClass(named("org.springframework.scheduling.concurrent.ExecutorConfigurationSupport"));
    }

    @Override
    public Set<MethodMatcherWrapper> getMethodMatchers() {
        return Sets.of(
                ofMethod(named("initialize").and(takesNoArguments()))
        );
    }
}
