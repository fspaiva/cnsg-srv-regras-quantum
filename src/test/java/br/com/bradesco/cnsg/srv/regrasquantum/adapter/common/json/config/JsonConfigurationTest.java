package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.json.config;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.jackson.autoconfigure.JacksonProperties;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import static br.com.bradesco.util.test.BDDMockitoFacade.thenMock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JsonConfigurationTest {
    JacksonProperties jacksonProperties;
    JsonMapper.Builder builder;
    JsonConfiguration configuration;

    @AfterAll
    static void afterAll() {
        Assertions.setAllowExtractingPrivateFields(true);
    }

    @BeforeEach
    void setUp() {
        configuration = new JsonConfiguration();
        builder = mock(JsonMapper.Builder.class);
        when(builder.addModule(any())).thenReturn(builder);
    }

    @Nested
    class WhenDateTimeFormatterIsNull {
        @BeforeEach
        void setUp() {
            jacksonProperties = new JacksonProperties();
            jacksonProperties.setDateFormat(null);
        }

        @Test
        void shouldCreateJsonDateTimeCustomizerWithDefaultSerializers() {
            var customizer = configuration.jsonDateTimeCustomizer(jacksonProperties);
            customizer.customize(builder);
            thenMock(builder)
                .should()
                .addModule(any(SimpleModule.class));
        }
    }

    @Nested
    class WhenDateTimeFormatterIsNotNull {
        @BeforeEach
        void setUp() {
            jacksonProperties = new JacksonProperties();
            jacksonProperties.setDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        }

        @Test
        void shouldCreateJsonDateTimeCustomizerWithCustomSerializers() {
            var customizer = configuration.jsonDateTimeCustomizer(jacksonProperties);
            customizer.customize(builder);
            thenMock(builder)
                .should()
                .addModule(any(SimpleModule.class));
        }
    }
}
