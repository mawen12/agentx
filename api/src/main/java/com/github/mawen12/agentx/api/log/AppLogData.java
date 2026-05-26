package com.github.mawen12.agentx.api.log;

import lombok.Builder;
import lombok.Data;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
public class AppLogData {
    private final String logger;
    private final String threadName;
    private final String level;
    private final long epochMillis;
    private final String message;
    private final Throwable throwable;

    @Setter
    private Map<String, Object> attributes;
}
