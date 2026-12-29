package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.logging.logcloud.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.core.MethodParameter;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoggingConfigurationTest {

    @Mock
    private InjectionPoint injectionPoint;

    @Mock
    private MethodParameter methodParameter;


    private LoggingConfiguration loggingConfiguration;

    @BeforeEach
    void setUp() {
        loggingConfiguration = new LoggingConfiguration();
    }

    @Test
    void shouldCreateLoggerFromMethodParameter() {
        // Given
        when(injectionPoint.getMethodParameter()).thenReturn(methodParameter);
        when(methodParameter.getContainingClass()).thenAnswer(invocation -> TestClass.class);

        // When
        Logger logger = loggingConfiguration.logger(injectionPoint);

        // Then
        assertNotNull(logger);
        assertEquals(TestClass.class.getName(), logger.getName());
    }

    @Test
    void shouldCreateLoggerFromField() throws NoSuchFieldException {
        // Given
        Field testField = TestClass.class.getDeclaredField("testField");
        when(injectionPoint.getMethodParameter()).thenReturn(null);
        when(injectionPoint.getField()).thenReturn(testField);

        // When
        Logger logger = loggingConfiguration.logger(injectionPoint);

        // Then
        assertNotNull(logger);
        assertEquals(TestClass.class.getName(), logger.getName());
    }

    @Test
    void shouldCreateLoggerFromConfigurationClassWhenNoContext() {
        // Given
        when(injectionPoint.getMethodParameter()).thenReturn(null);
        when(injectionPoint.getField()).thenReturn(null);

        // When
        Logger logger = loggingConfiguration.logger(injectionPoint);

        // Then
        assertNotNull(logger);
        assertEquals(LoggingConfiguration.class.getName(), logger.getName());
    }

    @Test
    void shouldCreateDifferentLoggerInstancesForDifferentClasses() {
        // Logger para TestClass
        when(injectionPoint.getMethodParameter()).thenReturn(methodParameter);
        when(methodParameter.getContainingClass()).thenAnswer(invocation -> TestClass.class);
        Logger logger1 = loggingConfiguration.logger(injectionPoint);

        // Logger para AnotherTestClass
        when(methodParameter.getContainingClass()).thenAnswer(invocation -> AnotherTestClass.class);
        Logger logger2 = loggingConfiguration.logger(injectionPoint);

        assertNotNull(logger1);
        assertNotNull(logger2);
        assertNotEquals(logger1.getName(), logger2.getName());
    }

    @Test
    void shouldHandleNullMethodParameterGracefully() {
        // Given
        when(injectionPoint.getMethodParameter()).thenReturn(null);
        when(injectionPoint.getField()).thenReturn(null);

        // When
        Logger logger = loggingConfiguration.logger(injectionPoint);

        // Then
        assertNotNull(logger);
        assertEquals(LoggingConfiguration.class.getName(), logger.getName());
    }

    @Test
    void shouldHandleNullFieldGracefully() {
        // Given
        when(injectionPoint.getMethodParameter()).thenReturn(null);
        when(injectionPoint.getField()).thenReturn(null);

        // When
        Logger logger = loggingConfiguration.logger(injectionPoint);

        // Then
        assertNotNull(logger);
        assertEquals(LoggingConfiguration.class.getName(), logger.getName());
    }

    @Test
    void shouldCreateLoggerWithCorrectName() {
        // Given
        when(injectionPoint.getMethodParameter()).thenReturn(methodParameter);
        when(methodParameter.getContainingClass()).thenAnswer(invocation -> String.class);

        // When
        Logger logger = loggingConfiguration.logger(injectionPoint);

        // Then
        assertNotNull(logger);
        assertEquals(String.class.getName(), logger.getName());
    }

    @Test
    void shouldCreateMultipleLoggerInstances() {
        // Given
        when(injectionPoint.getMethodParameter()).thenReturn(methodParameter);
        when(methodParameter.getContainingClass()).thenAnswer(invocation -> TestClass.class);

        // When
        Logger logger1 = loggingConfiguration.logger(injectionPoint);
        Logger logger2 = loggingConfiguration.logger(injectionPoint);

        // Then
        assertNotNull(logger1);
        assertNotNull(logger2);
        // Ambos devem ter o mesmo nome mas podem ser instâncias diferentes (prototype scope)
        assertEquals(logger1.getName(), logger2.getName());
    }

    // Classes auxiliares para testes
    static class TestClass {
        @SuppressWarnings("unused")
        private String testField;
    }

    static class AnotherTestClass {
        @SuppressWarnings("unused")
        private String anotherField;
    }
}
