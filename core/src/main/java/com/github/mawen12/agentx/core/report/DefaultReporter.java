package com.github.mawen12.agentx.core.report;

import com.github.mawen12.agentx.api.Agent;
import com.github.mawen12.agentx.api.config.Config;
import com.github.mawen12.agentx.api.log.AppLogData;
import com.github.mawen12.agentx.api.logging.Logger;
import com.github.mawen12.agentx.api.report.Reporter;
import com.github.mawen12.agentx.core.utils.JsonUtils;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import zipkin2.reporter.AsyncReporter;
import zipkin2.reporter.CheckResult;
import zipkin2.reporter.Encoding;
import zipkin2.reporter.kafka.KafkaSender;

import java.util.Collections;
import java.util.Objects;

import static com.github.mawen12.agentx.api.config.Constants.*;

public class DefaultReporter implements Reporter {
    private static final Logger LOGGER = Agent.getLogger(DefaultReporter.class);

    private boolean enabled;
    private String topic;
    private KafkaProducer<byte[], byte[]> producer;
    private KafkaSender sender;
    private AsyncReporter reporter;

    @Override
    public void init(Config config) {
        Boolean reporterEnabled = config.getBoolean(CONFIG_REPORTER_ENABLED);
        enabled = Objects.equals(reporterEnabled, true);

        String bootstrapServers = config.getString(CONFIG_REPORTER_BOOTSTRAP_SERVERS);
        topic = config.getString(CONFIG_REPORTER_TOPIC);
        Integer maxBytes = config.getInt(CONFIG_REPORTER_MAX_BYTES);

        if (!enabled) {
            LOGGER.warn("reporter is disabled");
            return;
        }

        try {
            Thread.currentThread().getContextClassLoader().loadClass(ByteArraySerializer.class.getName());
        } catch (ClassNotFoundException e) {
            LOGGER.warn("class not found", e);
        }
        LOGGER.info("class {} found", ByteArraySerializer.class.getName());

        sender = KafkaSender.newBuilder()
                .bootstrapServers(bootstrapServers)
                .topic(topic)
                .encoding(Encoding.JSON)
                .messageMaxBytes(maxBytes)
                .build();

        CheckResult check = sender.check();
        LOGGER.info("sender check is {}", check);

        reporter = AsyncReporter.builder(sender).messageMaxBytes(maxBytes).build();
    }

    public void report(AppLogData log) {
        if (!enabled) {
            return;
        }

        ClassLoader appClassLoader = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(Agent.getAgentClassLoader());
        try {
            log.setAttributes(Agent.additionalAttributes);
//            sender.send(Collections.singletonList(JsonUtils.encode(log)));
            reporter.report(log);
//            producer.send(new ProducerRecord<>(topic, JsonUtils.encode(log)));
        } catch (Throwable e) {
            LOGGER.warn("reporter log failed", e);
        } finally {
            Thread.currentThread().setContextClassLoader(appClassLoader);
        }
    }
}
