package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;

import java.util.List;
import java.util.stream.Stream;

import static br.com.bradesco.util.test.BDDMockitoFacade.thenMock;
import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

class SwaggerConfigurationTest {

    public static final String CENTRO_DE_CUSTO  = "ensw";
    SwaggerConfiguration swaggerConfiguration;

    @BeforeEach
    void setUp() {
        swaggerConfiguration = new SwaggerConfiguration();
    }

    @Test
    void shouldCreateSwaggerConfigurationInstance() {
        then(swaggerConfiguration).isNotNull();
    }

    @Nested
    class AddViewControllersTests {
        ViewControllerRegistry viewControllerRegistry;

        @BeforeEach
        void setUp() {
            viewControllerRegistry = mock(ViewControllerRegistry.class, RETURNS_DEEP_STUBS);
        }

        @Test
        void shouldAddSwaggerUiViewController() {
            swaggerConfiguration.addViewControllers(viewControllerRegistry);

            thenMock(viewControllerRegistry).should().addViewController(SwaggerConfiguration.SWAGGER_UI_BASE_PATH);
        }

        @Test
        void shouldSetCorrectViewNameForSwaggerUi() {
            swaggerConfiguration.addViewControllers(viewControllerRegistry);

            thenMock(viewControllerRegistry.addViewController(any())).should().setViewName("forward:" + SwaggerConfiguration.SWAGGER_UI_FORWARD);
        }
    }

    @Nested
    class ApiV1Tests {
        OpenApiCustomizer customizer;
        GroupedOpenApi groupedOpenApi;

        @BeforeEach
        void setUp() {
            customizer = mock(OpenApiCustomizer.class);
            groupedOpenApi = swaggerConfiguration.apiV1(List.of(customizer));
        }

        @Test
        void shouldCreateApiV1GroupedOpenApi() {
            then(groupedOpenApi).isNotNull();
        }

        @Test
        void shouldHaveCorrectDisplayName() {
            then(groupedOpenApi.getDisplayName()).isEqualTo("API Versão 1");
        }

        @Test
        void shouldHaveCorrectGroup() {
            then(groupedOpenApi.getGroup()).isEqualTo("v1");
        }

        @Test
        void shouldHaveCorrectPathsToMatch() {
            then(groupedOpenApi.getPathsToMatch())
                .isNotEmpty()
                .containsExactlyInAnyOrder("/v1/**");
        }

        @Test
        void shouldHaveCorrectPackagesToScan() {
            then(groupedOpenApi.getPackagesToScan())
                .isNotEmpty()
                .containsExactlyInAnyOrder(SwaggerConfiguration.CONTROLLER_PACKAGE_NAME);
        }

        @Test
        void shouldHaveOpenApiCustomizers() {
            then(groupedOpenApi.getOpenApiCustomizers())
                .isNotEmpty()
                .containsExactlyInAnyOrder(customizer);
        }
    }

    @Nested
    class AppInfoCustomizerTests {

        @ParameterizedTest
        @MethodSource("provideValidAppInfo")
        @MethodSource("provideInvalidAppInfo")
        void shouldCreateAppInfoCustomizerInstance(String appVersion, String appDescription, String title) {
            var customizer = swaggerConfiguration.appInfoCustomizer(appVersion, appDescription, title);
            then(customizer).isNotNull();
        }

        @ParameterizedTest
        @MethodSource("provideValidAppInfo")
        @MethodSource("provideInvalidAppInfo")
        void shouldSetAppInfoCorrectly(String appVersion, String appDescription, String title) {
            // Given
            OpenAPI openAPI = new OpenAPI();
            var customizer = swaggerConfiguration.appInfoCustomizer(appVersion, appDescription, title);

            // When
            customizer.customise(openAPI);

            // Then
            then(openAPI.getInfo()).isNotNull();
            then(openAPI.getInfo().getTitle()).isEqualTo(title);
            then(openAPI.getInfo().getVersion()).isEqualTo(appVersion);
            then(openAPI.getInfo().getDescription()).isEqualTo(appDescription);
        }

        @ParameterizedTest
        @MethodSource("provideValidAppInfo")
        @MethodSource("provideInvalidAppInfo")
        void shouldHandleNullOpenAPIInfo(String appVersion, String appDescription, String title) {
            // Given
            OpenAPI openAPI = new OpenAPI();
            openAPI.setInfo(null);
            var customizer = swaggerConfiguration.appInfoCustomizer(appVersion, appDescription, title);

            // When
            customizer.customise(openAPI);

            // Then
            then(openAPI.getInfo()).isNotNull();
            then(openAPI.getInfo().getTitle()).isEqualTo(title);
            then(openAPI.getInfo().getVersion()).isEqualTo(appVersion);
            then(openAPI.getInfo().getDescription()).isEqualTo(appDescription);
        }

        @ParameterizedTest
        @MethodSource("provideValidAppInfo")
        @MethodSource("provideInvalidAppInfo")
        void shouldReplaceExistingInfo(String appVersion, String appDescription, String title) {
            // Given
            OpenAPI openAPI = new OpenAPI();
            openAPI.setInfo(new Info()
                .title("Old Title")
                .version("0.0.1")
                .description("Old Description"));
            var customizer = swaggerConfiguration.appInfoCustomizer(appVersion, appDescription, title);

            // When
            customizer.customise(openAPI);

            // Then
            then(openAPI.getInfo()).isNotNull();
            then(openAPI.getInfo().getTitle()).isEqualTo(title);
            then(openAPI.getInfo().getVersion()).isEqualTo(appVersion);
            then(openAPI.getInfo().getDescription()).isEqualTo(appDescription);
        }

        @ParameterizedTest
        @MethodSource("provideValidAppInfo")
        @MethodSource("provideInvalidAppInfo")
        void shouldAddExternalDocumentation(String appVersion, String appDescription, String title) {
            // Given
            OpenAPI openAPI = new OpenAPI();
            var customizer = swaggerConfiguration.appInfoCustomizer(appVersion, appDescription, title);

            // When
            customizer.customise(openAPI);

            // Then
            then(openAPI.getExternalDocs()).isNotNull();
            then(openAPI.getExternalDocs().getDescription()).isEqualTo(SwaggerConfiguration.BRADESCO_DOCS_TITLE);
            then(openAPI.getExternalDocs().getUrl()).isEqualTo(SwaggerConfiguration.BRADESCO_DOCS_URL);
        }

        @ParameterizedTest
        @MethodSource("provideValidAppInfo")
        @MethodSource("provideInvalidAppInfo")
        void shouldHandleNullExternalDocumentation(String appVersion, String appDescription, String title) {
            // Given
            OpenAPI openAPI = new OpenAPI();
            openAPI.setExternalDocs(null);
            var customizer = swaggerConfiguration.appInfoCustomizer(appVersion, appDescription, title);

            // When
            customizer.customise(openAPI);

            // Then
            then(openAPI.getExternalDocs()).isNotNull();
            then(openAPI.getExternalDocs().getDescription()).isEqualTo(SwaggerConfiguration.BRADESCO_DOCS_TITLE);
            then(openAPI.getExternalDocs().getUrl()).isEqualTo(SwaggerConfiguration.BRADESCO_DOCS_URL);
        }

        @ParameterizedTest
        @MethodSource("provideValidAppInfo")
        @MethodSource("provideInvalidAppInfo")
        void shouldReplaceExistingExternalDocumentation(String appVersion, String appDescription, String title) {
            // Given
            OpenAPI openAPI = new OpenAPI();
            openAPI.setExternalDocs(new io.swagger.v3.oas.models.ExternalDocumentation()
                .description("Old Docs")
                .url("http://old-url.com"));
            var customizer = swaggerConfiguration.appInfoCustomizer(appVersion, appDescription, title);

            // When
            customizer.customise(openAPI);

            // Then
            then(openAPI.getExternalDocs()).isNotNull();
            then(openAPI.getExternalDocs().getDescription()).isEqualTo(SwaggerConfiguration.BRADESCO_DOCS_TITLE);
            then(openAPI.getExternalDocs().getUrl()).isEqualTo(SwaggerConfiguration.BRADESCO_DOCS_URL);
        }


        static Stream<Arguments> provideValidAppInfo() {
            return Stream.of(
                Arguments.of("1.0.0", "Test Application", "Test App"),
                Arguments.of("2.1.3", "My Application Description", "My App"),
                Arguments.of("0.9.5", "Sample Application for Testing", "Sample App")
            );
        }

        static Stream<Arguments> provideInvalidAppInfo() {
            return Stream.of(
                Arguments.of(null, "Test Application", "Test App"),
                Arguments.of("1.0.0", null, "Test App"),
                Arguments.of("1.0.0", "Test Application", null)
            );
        }
    }


}
