package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.logging.logcloud.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Logbook 3.9.0 depende de um {@link ObjectMapper} do Jackson 2, que o Spring Boot 4 (Jackson 3)
 * não registra mais. Este bean atende apenas ao Logbook; o restante da aplicação segue usando o
 * {@code tools.jackson.databind.json.JsonMapper} auto-configurado.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(name = "org.zalando.logbook.autoconfigure.LogbookAutoConfiguration")
public class LogbookJacksonConfiguration {

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper logbookObjectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }
}
