package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.handler;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BaseException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfraErrorCode;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ServiceUnavailableException;
import feign.Request;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static br.com.bradesco.util.test.BDDMockitoFacade.givenMock;
import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.Mockito.mock;

class FeignErrorHandlerTest {

    @Nested
    @DisplayName("Testes do construtor")
    class Constructor {

        @Test
        @DisplayName("Deve criar uma instância do FeignErrorHandler com o construtor padrão")
        void shouldCreateInstanceWithDefaultConstructor() {
            FeignErrorHandler handler = new FeignErrorHandler();

            then(handler)
                .isNotNull()
                .extracting("innerErrorDecoder")
                .isInstanceOf(ErrorDecoder.Default.class);
        }

        @Test
        @DisplayName("Deve criar uma instância do FeignErrorHandler com o construtor personalizado")
        void shouldCreateInstanceWithCustomConstructor() {
            ErrorDecoder customDecoder = new ErrorDecoder.Default();
            FeignErrorHandler handler = new FeignErrorHandler(customDecoder);

            then(handler)
                .isNotNull()
                .extracting("innerErrorDecoder")
                .isSameAs(customDecoder);
        }
    }

    @Nested
    @DisplayName("Testes do método decode para exceções conhecidas")
    class DecodeKnownExceptionsTests {
        Request request;
        Response response;
        ErrorDecoder inner;
        FeignErrorHandler handler;

        @BeforeEach
        void setUp() {
            request = mock(Request.class);
            response = mock(Response.class);
            inner = mock(ErrorDecoder.class);
            handler = new FeignErrorHandler(inner);
        }

        @Test
        @DisplayName("Deve retornar a mesma exceção se for RetryableException")
        void shouldReturnSameExceptionIfRetryableException() {
            // Given
            var methodKey = "foo.bar.FooFeignClient#get(java.lang.String)";
            var expectedEx = new feign.RetryableException(503, "", Request.HttpMethod.GET, new NullPointerException(), 100L, request);
            givenMock(inner.decode(methodKey, response)).willReturn(expectedEx);

            // When
            var ex = handler.decode(methodKey, response);

            // Then
            then(ex).isSameAs(expectedEx);
        }

        @Test
        @DisplayName("Deve retornar a mesma exceção se for BaseException")
        void shouldReturnSameExceptionIfBaseException() {
            // Given
            var methodKey = "foo.bar.FooFeignClient#get(java.lang.String)";
            var expectedEx = new BusinessException("CODE", "Message");
            givenMock(inner.decode(methodKey, response)).willReturn(expectedEx);

            // When
            var ex = handler.decode(methodKey, response);

            // Then
            then(ex).isSameAs(expectedEx);
        }

        @Test
        @DisplayName("Deve retornar o erro como causa para erro de servidor")
        void shouldReturnTheExceptionAsCauseForServerError() {
            // Given
            var methodKey = "foo.bar.FooFeignClient#get(java.lang.String)";
            var expectedCause = new NullPointerException("Server error");
            givenMock(inner.decode(methodKey, response)).willReturn(expectedCause);
            givenMock(response.status()).willReturn(500);

            // When
            var ex = handler.decode(methodKey, response);

            // Then
            then(ex).hasCause(expectedCause);
        }

        @Test
        @DisplayName("Deve retornar o erro como causa para erro de cliente")
        void shouldReturnTheExceptionAsCauseForClientError() {
            // Given
            var methodKey = "foo.bar.FooFeignClient#get(java.lang.String)";
            var expectedCause = new IllegalArgumentException("Invalid argument");
            givenMock(inner.decode(methodKey, response)).willReturn(expectedCause);
            givenMock(response.status()).willReturn(400);

            // When
            var ex = handler.decode(methodKey, response);

            // Then
            then(ex).hasCause(expectedCause);
        }
    }

    @Nested
    class DecodeStatusDtoCodeTests {


        Request request;
        Response response;
        ErrorDecoder inner;
        FeignErrorHandler handler;

        @BeforeEach
        void setUp() {
            request = mock(Request.class);
            response = mock(Response.class);
            inner = mock(ErrorDecoder.class);
            handler = new FeignErrorHandler(inner);
        }

        @ParameterizedTest
        @DisplayName("Deve decodificar o HTTP Code corretamente em uma exceção específica")
        @MethodSource("provideStatusCodes")
        void shouldDecodeStatusCodeCorrectlyIntoSpecificException(
            int status,
            Class<? extends BaseException> expectedExceptionClass,
            InfraErrorCode expectedInfraErrorCode
        ) {
            var methodKey = "foo.bar.FooFeignClient#get(java.lang.String)";
            givenMock(inner.decode(methodKey, response)).willReturn(new RuntimeException("generic error"));
            givenMock(response.status()).willReturn(status);

            var ex = handler.decode(methodKey, response);

            then(ex).isInstanceOf(expectedExceptionClass);
            then(((BaseException) ex).getErrorCode()).endsWith(expectedInfraErrorCode.getCode());
            then(((BaseException) ex).getErrorMessage()).isEqualTo(expectedInfraErrorCode.getMessage());
        }

        static java.util.stream.Stream<Arguments> provideStatusCodes() {
            return java.util.stream.Stream.of(
                Arguments.of(400, BusinessException.class, InfraErrorCode.EXTERNAL_SERVICE_4XX),
                Arguments.of(503, ServiceUnavailableException.class, InfraErrorCode.SERVICE_UNAVAILABLE),
                Arguments.of(500, InfrastructureException.class, InfraErrorCode.EXTERNAL_SERVICE_5XX),
                Arguments.of(100, InfrastructureException.class, InfraErrorCode.EXTERNAL_SERVICE_5XX),
                Arguments.of(200, InfrastructureException.class, InfraErrorCode.EXTERNAL_SERVICE_5XX),
                Arguments.of(300, InfrastructureException.class, InfraErrorCode.EXTERNAL_SERVICE_5XX)
            );
        }
    }

    @Nested
    class DecodeInfraErrorCodeTests {
        Request request;
        Response response;
        ErrorDecoder inner;
        FeignErrorHandler handler;

        @BeforeEach
        void setUp() {
            request = mock(Request.class);
            response = mock(Response.class);
            inner = mock(ErrorDecoder.class);
            handler = new FeignErrorHandler(inner);
        }

        @Test
        @DisplayName("Deve parsear o código de erro corretamente quando methodKey contém '#' e '('")
        void shouldParseErrorCodeWithHashAndParentheses() {
            var methodKey = "foo.bar.FooFeignClient#get(java.lang.String)";
            givenMock(inner.decode(methodKey, response))
                .willReturn(new IllegalArgumentException("Invalid argument"));
            givenMock(response.status())
                .willReturn(400);

            var ex = handler.decode(methodKey, response);

            then(ex).isInstanceOf(BusinessException.class);
            then(((BusinessException) ex).getErrorCode())
                .isEqualTo("foo.bar.FooFeignClient.get.EXTERNAL_SERVICE_4XX");
        }

        @Test
        @DisplayName("Deve parsear o código de erro corretamente quando methodKey contém apenas '#'")
        void shouldParseErrorCodeWithOnlyHash() {
            var methodKey = "foo.bar.FooFeignClient#get";
            givenMock(inner.decode(methodKey, response))
                .willReturn(new IllegalArgumentException("Invalid argument"));
            givenMock(response.status())
                .willReturn(400);

            var ex = handler.decode(methodKey, response);

            then(ex).isInstanceOf(BusinessException.class);
            then(((BusinessException) ex).getErrorCode())
                .isEqualTo("foo.bar.FooFeignClient.get.EXTERNAL_SERVICE_4XX");
        }

        @Test
        @DisplayName("Deve retornar o código de erro original quando methodKey não contém '#'")
        void shouldReturnOriginalErrorCodeWhenNoHash() {
            String methodKey = "foo.bar.FooFeignClientGet";
            givenMock(inner.decode(methodKey, response))
                .willReturn(new IllegalArgumentException("Invalid argument"));
            givenMock(response.status())
                .willReturn(400);

            var ex = handler.decode(methodKey, response);

            then(ex).isInstanceOf(BusinessException.class);
            then(((BusinessException) ex).getErrorCode())
                .isEqualTo("EXTERNAL_SERVICE_4XX");
        }
    }
}
