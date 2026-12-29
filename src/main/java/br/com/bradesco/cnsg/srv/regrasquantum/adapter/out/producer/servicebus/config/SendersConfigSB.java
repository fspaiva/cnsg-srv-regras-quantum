package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.servicebus.config;

import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SendersConfigSB {
    @Value("${servicebus.connection-string}")
    private String connectionString;

    @Value("${servicebus.fila-resposta}")
    private String filaRespostaAverb;

    @Bean
    public ServiceBusClientBuilder serviceBusClientBuilder() {
        return new ServiceBusClientBuilder()
                .connectionString(connectionString);
    }

    @Bean
    public ServiceBusSenderClient senderRespostaAverb(ServiceBusClientBuilder serviceBusClientBuilder) {
        return serviceBusClientBuilder.connectionString(connectionString)
            .sender()
            .queueName(filaRespostaAverb)
            .buildClient();
    }

}
