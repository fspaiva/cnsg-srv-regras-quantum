package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.config;


import br.com.bradesco.cnsg.srv.regrasquantum.Application;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.handler.FeignErrorHandler;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import feign.QueryMapEncoder;
import feign.RequestInterceptor;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

/**
 * Configuração do Feign Client aplicando personalizações globais (default).
 *
 * <p>Personalizações:</p>
 * <ul>
 * <li><strong>Propagação de Cabeçalhos Customizados:</strong> Um interceptor que propaga cabeçalhos HTTP específicos
 * (como Authorization) das requisições recebidas para as requisições feitas pelos clientes Feign.
 * Isso é útil para manter informações de contexto entre serviços em chamadas distribuídas.</li>
 * <li><strong>Decodificador de Erros Personalizado:</strong> Um decodificador de erros que trata respostas de erro dos
 * serviços externos. Ele converte erros de infraestrutura em exceções específicas ({@link InfrastructureException})
 * enquanto permite que erros de cliente (4xx) sejam tratados normalmente.</li>
 * </ul>
 *
 * <p>Para sobrescrever essas configurações em um cliente específico, crie uma classe de configuração
 * personalizada e utilize a anotação @FeignClient com o atributo 'configuration' apontando para
 * essa classe:</p>
 *
 * <pre>{@code
 * @FeignClient(name = "meuCliente", configuration = MinhaConfiguracaoPersonalizada.class)
 * public interface MeuClienteFeign {
 *     // métodos do cliente Feign
 * }
 * }</pre>
 */
@EnableFeignClients(basePackageClasses = Application.class)
@Configuration(proxyBeanMethods = false)
public class FeignConfiguration {

    public static final List<String> DEFAULT_HEADERS_TO_PROPAGATE = List.of(
        HttpHeaders.AUTHORIZATION
        // Adicione outros cabeçalhos que deseja propagar aqui...
    );

    @Bean
    public Retryer retryer(
        @Value("${spring.cloud.openfeign.retry.period:100}") long period,
        @Value("${spring.cloud.openfeign.retry.max-period:2000}") long maxPeriod,
        @Value("${spring.cloud.openfeign.retry.max-attempts:3}") int maxAttempts) {
        return new Retryer.Default(period, maxPeriod, maxAttempts);
    }

    @Bean
    public RequestInterceptor customHeaderPropagationRequestInterceptor() {
        return requestTemplate -> {
            if (isNull(RequestContextHolder.getRequestAttributes())) {
                return;
            }
            if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
                return;
            }
            var request = attributes.getRequest();
            for (String headerName : DEFAULT_HEADERS_TO_PROPAGATE) {
                var headerValue = request.getHeader(headerName);
                if (nonNull(headerValue) && !headerValue.isBlank()) {
                    requestTemplate.header(headerName, headerValue);
                }
            }
        };
    }

    @Bean
    public QueryMapEncoder queryMapEncoder() {
        return new RecordAwareQueryMapEncoder();
    }

    @Bean
    public ErrorDecoder customErrorDecoder() {
        return new FeignErrorHandler();
    }
}
