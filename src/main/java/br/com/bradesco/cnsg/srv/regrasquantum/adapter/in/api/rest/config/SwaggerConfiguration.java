package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.config;

import br.com.bradesco.cnsg.srv.regrasquantum.Application;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.info.Info;
import org.jspecify.annotations.NonNull;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configuração do Swagger/OpenAPI para a aplicação, definindo grupos de APIs e personalizações
 * das informações exibidas na documentação gerada.
 *
 * <p>Se necessário adicionar novos grupos de API, basta criar novos beans do tipo {@link GroupedOpenApi}
 * similares ao já existente.</p>
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(value = "springdoc.swagger-ui.enabled", havingValue = "true", matchIfMissing = true)
public class SwaggerConfiguration implements WebMvcConfigurer {

    static final String SWAGGER_UI_BASE_PATH = "/swagger-ui/";
    static final String SWAGGER_UI_FORWARD = "/swagger-ui/index.html";
    static final String CONTROLLER_PACKAGE_NAME = Application.class.getPackageName() + ".adapter.in";

    static final String BRADESCO_DOCS_TITLE = "Bradescode Documentation";
    static final String BRADESCO_DOCS_URL = "https://confluence.bradesco.com.br:8443/pages/viewpage.action?pageId=244976149";

    @Override
    public void addViewControllers(@NonNull ViewControllerRegistry registry) {
        registry
            .addViewController(SWAGGER_UI_BASE_PATH)
            .setViewName("forward:" + SWAGGER_UI_FORWARD);
    }

    @Bean
    public GroupedOpenApi apiV1(List<OpenApiCustomizer> appInfoCustomizers) {
        final var builder = GroupedOpenApi.builder()
            .displayName("API Versão 1")
            .group("v1")
            .pathsToMatch("/v1/**")
            .packagesToScan(CONTROLLER_PACKAGE_NAME);

        appInfoCustomizers.forEach(builder::addOpenApiCustomizer);

        return builder.build();
    }

    @Bean
    protected OpenApiCustomizer appInfoCustomizer(
        @Value("${info.app.version:unknown}") String appVersion,
        @Value("${info.app.description:unknown}") String appDescription,
        @Value("${info.api.title:unknown}") String title
    ) {
        return openApi ->
            openApi.info(new Info()
                    .title(title)
                    .description(appDescription)
                    .version(appVersion))
                .externalDocs(new ExternalDocumentation()
                    .description(BRADESCO_DOCS_TITLE)
                    .url(BRADESCO_DOCS_URL));
    }
}
