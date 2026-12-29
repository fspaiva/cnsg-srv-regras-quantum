package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer.config;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer.ProcessorFilaSBAverbar;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer.ProcessorFilaSBRefin;
import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusProcessorClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "servicebus.enabled", havingValue = "true")
public class ProcessorsConfigSB {
    @Bean(destroyMethod = "close")
    public ServiceBusProcessorClient processorAverbar(ServiceBusClientBuilder builder, ProcessorFilaSBAverbar consumer,
            @Value("${servicebus.fila-averbar}") String fila,
            @Value("${servicebus.max-auto-lock-renew-duration:5m}") Duration lockRenewal) {
        return builder.processor().queueName(fila).disableAutoComplete().maxConcurrentCalls(1)
            .maxAutoLockRenewDuration(lockRenewal)
            .processMessage(consumer::onMessage).processError(consumer::onError).buildProcessorClient();
    }

    @Bean(destroyMethod = "close")
    public ServiceBusProcessorClient processorRefin(ServiceBusClientBuilder builder, ProcessorFilaSBRefin consumer,
            @Value("${servicebus.fila-refin}") String fila,
            @Value("${servicebus.max-auto-lock-renew-duration:5m}") Duration lockRenewal) {
        return builder.processor().queueName(fila).disableAutoComplete().maxConcurrentCalls(1)
            .maxAutoLockRenewDuration(lockRenewal)
            .processMessage(consumer::onMessage).processError(consumer::onError).buildProcessorClient();
    }
}
