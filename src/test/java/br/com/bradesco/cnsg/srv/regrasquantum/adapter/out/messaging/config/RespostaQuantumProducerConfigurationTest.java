package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.messaging.config;

import br.com.bradesco.cnsg.lib.log.estruturado.tracing.ServiceBusTracingHelper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.validator.DtoValidator;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.config.RespostaQuantumProducerConfiguration;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.mapper.MensagemQuantumMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.servicebus.RespostaQuantumProducer;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DisplayName("RespostaQuantumProducerConfiguration - Testes de contexto")
class RespostaQuantumProducerConfigurationTest {

    private static final String CONNECTION_STRING =
        "Endpoint=sb://fake.servicebus.windows.net/;SharedAccessKeyName=k;SharedAccessKey=dmFsb3I=";

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(PropertyPlaceholderAutoConfiguration.class))
        .withUserConfiguration(DependenciasStub.class)
        .withUserConfiguration(RespostaQuantumProducerConfiguration.class);

    @Test
    @DisplayName("Não deve registrar sender nem producer quando a connection-string não é informada")
    void naoDeveRegistrarBeansQuandoConnectionStringAusente() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(ServiceBusSenderClient.class);
            assertThat(context).doesNotHaveBean(RespostaQuantumProducer.class);
        });
    }

    @Test
    @DisplayName("Não deve registrar sender nem producer quando o Service Bus está desabilitado")
    void naoDeveRegistrarBeansQuandoServiceBusDesabilitado() {
        contextRunner
            .withPropertyValues(
                "app.servicebus.enabled=false",
                "app.servicebus.resposta-quantum.connection-string=" + CONNECTION_STRING,
                "app.servicebus.resposta-quantum.queue-name=sb-cnsg-eav-resp-marg-quantum")
            .run(context -> {
                assertThat(context).hasNotFailed();
                assertThat(context).doesNotHaveBean(RespostaQuantumProducer.class);
            });
    }

    @Test
    @DisplayName("Deve registrar sender e producer quando a connection-string é informada")
    void deveRegistrarBeansQuandoConnectionStringInformada() {
        contextRunner
            .withPropertyValues(
                "app.servicebus.resposta-quantum.connection-string=" + CONNECTION_STRING,
                "app.servicebus.resposta-quantum.queue-name=sb-cnsg-eav-resp-marg-quantum")
            .run(context -> {
                assertThat(context).hasNotFailed();
                assertThat(context).hasBean("respostaQuantumSenderClient");
                assertThat(context).hasSingleBean(RespostaQuantumProducer.class);
            });
    }

    @Configuration(proxyBeanMethods = false)
    static class DependenciasStub {

        @Bean
        JsonMapper objectMapper() {
            return new JsonMapper();
        }

        @Bean
        DtoValidator dtoValidator() {
            return mock(DtoValidator.class);
        }

        @Bean
        ServiceBusTracingHelper serviceBusTracingHelper() {
            return mock(ServiceBusTracingHelper.class);
        }

        @Bean
        MensagemQuantumMapper mensagemQuantumMapper() {
            return Mappers.getMapper(MensagemQuantumMapper.class);
        }
    }
}
