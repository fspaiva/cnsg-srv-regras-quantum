package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer.config;

import com.azure.messaging.servicebus.ServiceBusProcessorClient;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "servicebus.enabled", havingValue = "true")
public class ServiceBusProcessorsLifecycle implements SmartLifecycle {
    private final List<ServiceBusProcessorClient> processors;

    public ServiceBusProcessorsLifecycle(List<ServiceBusProcessorClient> processors) {
        this.processors = processors;
    }

    @Override
    public void start() {
        processors.forEach(ServiceBusProcessorClient::start);
    }

    @Override
    public void stop() {
        processors.forEach(ServiceBusProcessorClient::stop);
    }

    @Override
    public boolean isRunning() {
        return processors.stream().allMatch(ServiceBusProcessorClient::isRunning);
    }
}
