package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.logging.logcloud.config;

import br.com.bradesco.enge.logcloud.spring.EnableLogCloud;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import static java.util.Objects.nonNull;

/**
 * Configuração de logging para a aplicação, integrando com a biblioteca corporativa LogCloud.
 *
 * <p>Esta configuração fornece beans de logger que podem ser injetados em qualquer componente Spring,
 * permitindo a criação de loggers específicos para a classe onde são utilizados.</p>
 *
 * <p>Vale ressaltar que é recomendado o uso de instâncias estáticas para evitar problemas de desempenho
 * em injeções fora de singletons ou beans controlados em escopo global, uma vez que os beans de logger estão em
 * escopo "prototype".</p>
 *
 * <pre>{@code
 * public class MinhaClasse {
 *   private static final Logger logger = LoggerFactory.getLogger(MinhaClasse.class);
 *   // Uso do logger...
 * }
 * }</pre>
 *
 * <p>Exemplo de uso por injeção:</p>
 *
 * <pre>{@code
 * @Service
 * public class MeuServico {
 *    private final Logger logger;
 *
 *    public MeuServico(Logger logger) {
 *        this.logger = logger;
 *        this.logger.info("Serviço iniciado.");
 *    }
 * }
 * }</pre>
 *
 * @see LoggerFactory
 * @see Logger
 * @see EnableLogCloud
 */
@EnableLogCloud
@Configuration(proxyBeanMethods = false)
public class LoggingConfiguration {

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public Logger logger(InjectionPoint injectionPoint) {
        return LoggerFactory.getLogger(instrumentationScope(injectionPoint));
    }

    private Class<?> instrumentationScope(InjectionPoint injectionPoint) {
        var mp = injectionPoint.getMethodParameter();
        if (nonNull(mp)) {
            return mp.getContainingClass();
        }
        var field = injectionPoint.getField();
        if (nonNull(field)) {
            return field.getDeclaringClass();
        }
        return getClass();
    }
}
