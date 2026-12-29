package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.config;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BaseException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static br.com.bradesco.util.test.BDDMockitoFacade.thenMock;
import static org.assertj.core.api.BDDAssertions.then;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@org.springframework.boot.test.context.SpringBootTest(classes = {FeignConfiguration.class})
class FeignConfigurationTest {

    @Nested
    class CustomHeaderPropagationRequestInterceptorTest {
        static final String[] headersToPropagate =
            FeignConfiguration.DEFAULT_HEADERS_TO_PROPAGATE.toArray(String[]::new);

        @Autowired
        feign.RequestInterceptor requestInterceptor;

        feign.RequestTemplate clientRequest;

        @org.junit.jupiter.api.BeforeEach
        void setUp() {
            RequestContextHolder.resetRequestAttributes();
            clientRequest = mock(feign.RequestTemplate.class);
        }

        @ParameterizedTest
        @FieldSource("headersToPropagate")
        void shouldPropagateAuthorizationHeader(String headerName) {
            // Given
            var request = new MockHttpServletRequest();
            request.addHeader(headerName, "foobar");
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

            // When
            requestInterceptor.apply(clientRequest);

            // Then
            thenMock(clientRequest)
                .should(times(1))
                .header(headerName, "foobar");
        }

        @org.junit.jupiter.api.Test
        void shouldNotPropagateHeaderWhenNotPresentInRequest() {
            // Given
            var request = new MockHttpServletRequest();
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

            // When
            requestInterceptor.apply(clientRequest);

            // Then
            thenMock(clientRequest)
                .should(never())
                .header(anyString(), anyString());
        }

        @org.junit.jupiter.api.Test
        void shouldNotPropagateHeaderWhenBlankInRequest() {
            // Given
            var request = new MockHttpServletRequest();
            java.util.Arrays.stream(headersToPropagate).forEach(h -> request.addHeader(h, "  "));
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

            // When
            requestInterceptor.apply(clientRequest);

            // Then
            thenMock(clientRequest)
                .should(never())
                .header(anyString(), anyString());
        }

        @org.junit.jupiter.api.Test
        void shouldNotPropagateHeadersWhenNoRequestAttributes() {
            // Given
            RequestContextHolder.setRequestAttributes(null);

            // When
            requestInterceptor.apply(clientRequest);

            // Then
            assertDoesNotThrow(() -> requestInterceptor.apply(clientRequest));
            thenMock(clientRequest)
                .should(never())
                .header(anyString(), anyString());
        }

        @org.junit.jupiter.api.Test
        void shouldNotPropagateHeadersWhenNonServletRequestAttributes() {
            // Given
            RequestContextHolder.setRequestAttributes(mock(RequestAttributes.class));

            // When
            requestInterceptor.apply(clientRequest);

            // Then
            thenMock(clientRequest)
                .should(never())
                .header(anyString(), anyString());
        }
    }

    @Nested
    class ErrorDecoderTest {
        @Autowired
        @Qualifier("customErrorDecoder")
        feign.codec.ErrorDecoder errorDecoder;

        @ParameterizedTest
        @ValueSource(ints = {500, 501, 502, 503, 504, 505})
        void shouldDecodeInfrastructureExceptionOn5xxStatus() {
            // Given
            var response = Response.builder()
                .status(503)
                .request(mock(Request.class))
                .build();

            // When
            var exception = errorDecoder.decode("someMethod", response);

            // Then
            then(exception)
                .isNotNull()
                .isInstanceOf(BaseException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {400, 401, 403, 404, 409, 412})
        void shouldNotDecodeInfrastructureExceptionOn4xxStatus(int status) {
            // Given
            var response = Response.builder()
                .status(status)
                .request(mock(Request.class))
                .build();

            // When
            var exception = errorDecoder.decode("someMethod", response);

            // Then
            then(exception)
                .isNotNull()
                .isInstanceOf(BaseException.class);
        }
    }
}
