package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.config;

import br.com.bradesco.cnsg.lib.log.estruturado.tracing.ServiceBusTracingHelper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.validator.DtoValidator;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.RespostaQuantumProducerImpl;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.mapper.MensagemQuantumMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.servicebus.RespostaQuantumProducer;
import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configuração do producer (sender) da fila de resposta de margem Quantum
 * ({@code sb-cnsg-eav-resp-marg-quantum}).
 *
 * <p>O sender e o respectivo adapter só são criados quando o Service Bus está
 * habilitado e a connection string da fila foi efetivamente informada, evitando
 * falha na inicialização do contexto quando a integração não está configurada.</p>
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnExpression(
    "'${app.servicebus.enabled:true}' == 'true' "
        + "and !'${app.servicebus.resposta-quantum.connection-string:}'.isBlank()")
public class RespostaQuantumProducerConfiguration {

    private static final Logger LOG = LoggerFactory.getLogger(RespostaQuantumProducerConfiguration.class);

    @Value("${app.servicebus.resposta-quantum.connection-string:}")
    private String respostaQuantumConnectionString;

    @Value("${app.servicebus.resposta-quantum.queue-name:}")
    private String respostaQuantumQueueName;

    @Bean(name = "respostaQuantumSenderClient", destroyMethod = "close")
    public ServiceBusSenderClient respostaQuantumSenderClient() {
        LOG.info("servicebus-sender-client-inicializado: queue-name={}", respostaQuantumQueueName);
        return new ServiceBusClientBuilder()
                .connectionString(respostaQuantumConnectionString)
                .sender()
                .queueName(respostaQuantumQueueName)
                .buildClient();
    }

    @Bean
    public RespostaQuantumProducer respostaQuantumProducer(
            @Qualifier("respostaQuantumSenderClient") ServiceBusSenderClient senderClient,
            JsonMapper objectMapper,
            DtoValidator dtoValidator,
            ServiceBusTracingHelper tracingHelper,
            MensagemQuantumMapper mensagemMapper) {
        return new RespostaQuantumProducerImpl(senderClient, objectMapper, dtoValidator, tracingHelper, mensagemMapper);
    }
}
