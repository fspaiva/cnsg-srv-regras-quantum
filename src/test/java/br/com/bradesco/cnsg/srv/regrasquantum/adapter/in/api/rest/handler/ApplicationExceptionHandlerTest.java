package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.handler;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.web.ErrorResponse;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("ApplicationExceptionHandler - Target Methods Unit Tests")
class ApplicationExceptionHandlerTest {

    private TestableApplicationExceptionHandler handler;
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        handler = new TestableApplicationExceptionHandler();
        webRequest = mock(WebRequest.class);
        when(webRequest.getDescription(false)).thenReturn("uri=/test");
    }

    /**
     * Wrapper class to expose protected methods for testing
     */
    static class TestableApplicationExceptionHandler extends ApplicationExceptionHandler {
        @Override
        public ResponseEntity<Object> handleNoHandlerFoundException(
            @NonNull NoHandlerFoundException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
        ) {
            return super.handleNoHandlerFoundException(ex, headers, status, request);
        }
    }

    @Nested
    @DisplayName("handleNoHandlerFoundException Tests")
    class HandleNoHandlerFoundExceptionTests {

        @Test
        @DisplayName("Should handle NoHandlerFoundException with GET method")
        void shouldHandleNoHandlerFoundExceptionWithGetMethod() {
            // Given
            String httpMethod = "GET";
            String requestUrl = "/api/v1/users";
            NoHandlerFoundException exception = new NoHandlerFoundException(
                httpMethod,
                requestUrl,
                new HttpHeaders()
            );

            // When
            ResponseEntity<Object> response = handler.handleNoHandlerFoundException(
                exception,
                new HttpHeaders(),
                HttpStatus.NOT_FOUND,
                webRequest
            );

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            assertThat(problemDetail).isNotNull();
            assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        }

        @Test
        @DisplayName("Should handle NoHandlerFoundException with POST method")
        void shouldHandleNoHandlerFoundExceptionWithPostMethod() {
            // Given
            String httpMethod = "POST";
            String requestUrl = "/api/v1/accounts/12345";
            NoHandlerFoundException exception = new NoHandlerFoundException(
                httpMethod,
                requestUrl,
                new HttpHeaders()
            );

            // When
            ResponseEntity<Object> response = handler.handleNoHandlerFoundException(
                exception,
                new HttpHeaders(),
                HttpStatus.NOT_FOUND,
                webRequest
            );

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        @DisplayName("Should handle NoHandlerFoundException with custom headers")
        void shouldHandleNoHandlerFoundExceptionWithCustomHeaders() {
            // Given
            String httpMethod = "DELETE";
            String requestUrl = "/api/v1/resource";
            HttpHeaders headers = new HttpHeaders();
            headers.add("X-Custom-Header", "test-value");

            NoHandlerFoundException exception = new NoHandlerFoundException(
                httpMethod,
                requestUrl,
                headers
            );

            // When
            ResponseEntity<Object> response = handler.handleNoHandlerFoundException(
                exception,
                headers,
                HttpStatus.NOT_FOUND,
                webRequest
            );

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
        }

        @Test
        @DisplayName("Should handle NoHandlerFoundException with long URL")
        void shouldHandleNoHandlerFoundExceptionWithLongUrl() {
            // Given
            String httpMethod = "GET";
            String requestUrl = "/api/v1/very/long/path/that/goes/on/and/on/with/many/segments";
            NoHandlerFoundException exception = new NoHandlerFoundException(
                httpMethod,
                requestUrl,
                new HttpHeaders()
            );

            // When
            ResponseEntity<Object> response = handler.handleNoHandlerFoundException(
                exception,
                new HttpHeaders(),
                HttpStatus.NOT_FOUND,
                webRequest
            );

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
        }

        @Test
        @DisplayName("Should handle NoHandlerFoundException with PUT method")
        void shouldHandleNoHandlerFoundExceptionWithPutMethod() {
            // Given
            NoHandlerFoundException exception = new NoHandlerFoundException(
                "PUT",
                "/api/v1/update",
                new HttpHeaders()
            );

            // When
            ResponseEntity<Object> response = handler.handleNoHandlerFoundException(
                exception,
                new HttpHeaders(),
                HttpStatus.NOT_FOUND,
                webRequest
            );

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        @DisplayName("Should handle NoHandlerFoundException with PATCH method")
        void shouldHandleNoHandlerFoundExceptionWithPatchMethod() {
            // Given
            NoHandlerFoundException exception = new NoHandlerFoundException(
                "PATCH",
                "/api/v1/partial-update",
                new HttpHeaders()
            );

            // When
            ResponseEntity<Object> response = handler.handleNoHandlerFoundException(
                exception,
                new HttpHeaders(),
                HttpStatus.NOT_FOUND,
                webRequest
            );

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("handleConstraintViolation Tests")
    class HandleConstraintViolationTests {

        @Test
        @DisplayName("Should handle ConstraintViolationException with single violation")
        void shouldHandleConstraintViolationExceptionWithSingleViolation() {
            // Given
            Set<ConstraintViolation<?>> violations = new HashSet<>();
            ConstraintViolation<?> violation = createMockConstraintViolation("email", "Email is invalid");
            violations.add(violation);

            ConstraintViolationException exception = new ConstraintViolationException(
                "Validation failed",
                violations
            );

            // When
            ResponseEntity<Object> response = handler.handleConstraintViolation(exception, webRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            assertThat(problemDetail).isNotNull();
            assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            assertThat(problemDetail.getProperties()).isNotNull().containsKey("errors");

            @SuppressWarnings("unchecked")
            List<Map<String, String>> errors = (List<Map<String, String>>) problemDetail.getProperties().get("errors");
            assertThat(errors).isNotNull().hasSize(1);
            assertThat(errors.getFirst()).containsEntry("field", "email");
            assertThat(errors.getFirst()).containsEntry("message", "Email is invalid");
        }

        @Test
        @DisplayName("Should handle ConstraintViolationException with multiple violations")
        void shouldHandleConstraintViolationExceptionWithMultipleViolations() {
            // Given
            Set<ConstraintViolation<?>> violations = new HashSet<>();
            violations.add(createMockConstraintViolation("name", "Name must not be blank"));
            violations.add(createMockConstraintViolation("age", "Age must be positive"));
            violations.add(createMockConstraintViolation("email", "Email format is invalid"));

            ConstraintViolationException exception = new ConstraintViolationException(violations);

            // When
            ResponseEntity<Object> response = handler.handleConstraintViolation(exception, webRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            assertThat(problemDetail).isNotNull();


            List<Map<String, String>> errors = (List<Map<String, String>>) problemDetail.getProperties().get("errors");
            assertThat(errors).isNotNull().hasSize(3);
        }

        @Test
        @DisplayName("Should handle ConstraintViolationException with nested property path")
        void shouldHandleConstraintViolationExceptionWithNestedPropertyPath() {
            // Given
            Set<ConstraintViolation<?>> violations = new HashSet<>();
            violations.add(createMockConstraintViolation("account.number", "Account number is required"));

            ConstraintViolationException exception = new ConstraintViolationException(violations);

            // When
            ResponseEntity<Object> response = handler.handleConstraintViolation(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            assertThat(problemDetail).isNotNull();
            assertThat(problemDetail.getProperties()).isNotNull();

            List<Map<String, String>> errors = (List<Map<String, String>>) problemDetail.getProperties().get("errors");
            assertThat(errors).isNotNull().hasSize(1);
            assertThat(errors.getFirst()).containsEntry("field", "account.number");
        }

        @Test
        @DisplayName("Should handle ConstraintViolationException with long error message")
        void shouldHandleConstraintViolationExceptionWithLongErrorMessage() {
            // Given
            Set<ConstraintViolation<?>> violations = new HashSet<>();
            String longMessage = "This is a very long error message that describes in detail what went wrong with the validation. ".repeat(5);
            violations.add(createMockConstraintViolation("field", longMessage));

            ConstraintViolationException exception = new ConstraintViolationException(violations);

            // When
            ResponseEntity<Object> response = handler.handleConstraintViolation(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            assertThat(problemDetail).isNotNull();
            assertThat(problemDetail.getProperties()).isNotNull();

            List<Map<String, String>> errors = (List<Map<String, String>>) problemDetail.getProperties().get("errors");
            assertThat(errors).isNotNull();
            assertThat(errors.getFirst().get("message")).hasSize(longMessage.length());
        }

        @Test
        @DisplayName("Should handle ConstraintViolationException with special characters in field name")
        void shouldHandleConstraintViolationExceptionWithSpecialCharactersInFieldName() {
            // Given
            Set<ConstraintViolation<?>> violations = new HashSet<>();
            violations.add(createMockConstraintViolation("user_name", "Username is invalid"));

            ConstraintViolationException exception = new ConstraintViolationException(violations);

            // When
            ResponseEntity<Object> response = handler.handleConstraintViolation(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        private ConstraintViolation<?> createMockConstraintViolation(String propertyPath, String message) {
            @SuppressWarnings("unchecked")
            ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
            Path path = mock(Path.class);
            when(path.toString()).thenReturn(propertyPath);
            when(violation.getPropertyPath()).thenReturn(path);
            when(violation.getMessage()).thenReturn(message);
            return violation;
        }
    }

    @Nested
    @DisplayName("handleMethodArgumentTypeMismatch Tests")
    class HandleMethodArgumentTypeMismatchTests {

        @Test
        @DisplayName("Should handle MethodArgumentTypeMismatchException with String to Integer conversion")
        void shouldHandleMethodArgumentTypeMismatchStringToInteger() {
            // Given
            MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                "abc",              // value
                Integer.class,      // required type
                "userId",           // name
                mock(org.springframework.core.MethodParameter.class),
                new NumberFormatException("For input string: \"abc\"")
            );

            // When
            ResponseEntity<Object> response = handler.handleMethodArgumentTypeMismatch(exception, webRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            assertThat(problemDetail).isNotNull();
            assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        }

        @Test
        @DisplayName("Should handle MethodArgumentTypeMismatchException with null value")
        void shouldHandleMethodArgumentTypeMismatchWithNullValue() {
            // Given
            MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                null,
                Long.class,
                "accountId",
                mock(org.springframework.core.MethodParameter.class),
                new IllegalArgumentException("Cannot convert null")
            );

            // When
            ResponseEntity<Object> response = handler.handleMethodArgumentTypeMismatch(exception, webRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should handle MethodArgumentTypeMismatchException with UUID conversion")
        void shouldHandleMethodArgumentTypeMismatchUuidConversion() {
            // Given
            MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                "invalid-uuid",
                java.util.UUID.class,
                "id",
                mock(org.springframework.core.MethodParameter.class),
                new IllegalArgumentException("Invalid UUID format")
            );

            // When
            ResponseEntity<Object> response = handler.handleMethodArgumentTypeMismatch(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should handle MethodArgumentTypeMismatchException with Boolean conversion")
        void shouldHandleMethodArgumentTypeMismatchBooleanConversion() {
            // Given
            MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                "yes",
                Boolean.class,
                "isActive",
                mock(org.springframework.core.MethodParameter.class),
                new IllegalArgumentException("Cannot convert to boolean")
            );

            // When
            ResponseEntity<Object> response = handler.handleMethodArgumentTypeMismatch(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should handle MethodArgumentTypeMismatchException with Date conversion")
        void shouldHandleMethodArgumentTypeMismatchDateConversion() {
            // Given
            MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                "not-a-date",
                java.time.LocalDate.class,
                "birthDate",
                mock(org.springframework.core.MethodParameter.class),
                new IllegalArgumentException("Cannot parse date")
            );

            // When
            ResponseEntity<Object> response = handler.handleMethodArgumentTypeMismatch(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should handle MethodArgumentTypeMismatchException with Enum conversion")
        void shouldHandleMethodArgumentTypeMismatchEnumConversion() {
            // Given
            MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                "INVALID_STATUS",
                TestEnum.class,
                "status",
                mock(org.springframework.core.MethodParameter.class),
                new IllegalArgumentException("Invalid enum value")
            );

            // When
            ResponseEntity<Object> response = handler.handleMethodArgumentTypeMismatch(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should handle MethodArgumentTypeMismatchException with complex type")
        void shouldHandleMethodArgumentTypeMismatchComplexType() {
            // Given
            MethodArgumentTypeMismatchException exception = new MethodArgumentTypeMismatchException(
                "{invalid json}",
                Map.class,
                "data",
                mock(org.springframework.core.MethodParameter.class),
                new IllegalArgumentException("Cannot parse JSON")
            );

            // When
            ResponseEntity<Object> response = handler.handleMethodArgumentTypeMismatch(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        enum TestEnum {
            ACTIVE, INACTIVE
        }
    }

    @Nested
    @DisplayName("handleGenericException Tests")
    class HandleGenericExceptionTests {

        @Test
        @DisplayName("Should handle generic RuntimeException")
        void shouldHandleGenericRuntimeException() {
            // Given
            RuntimeException exception = new RuntimeException("Unexpected error occurred");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            assertThat(problemDetail).isNotNull();
            assertThat(problemDetail.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

        @Test
        @DisplayName("Should handle generic NullPointerException")
        void shouldHandleGenericNullPointerException() {
            // Given
            NullPointerException exception = new NullPointerException("Null value encountered");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle generic IllegalArgumentException")
        void shouldHandleGenericIllegalArgumentException() {
            // Given
            IllegalArgumentException exception = new IllegalArgumentException("Invalid argument provided");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle generic IllegalStateException")
        void shouldHandleGenericIllegalStateException() {
            // Given
            IllegalStateException exception = new IllegalStateException("System is in invalid state");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle ErrorResponse instance")
        void shouldHandleErrorResponseInstance() {
            // Given - Creating a concrete class that implements ErrorResponse
            TestErrorResponseException exception = new TestErrorResponseException(
                HttpStatus.BAD_REQUEST,
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Test error")
            );

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Should handle generic Exception with long message")
        void shouldHandleGenericExceptionWithLongMessage() {
            // Given
            String longMessage = "This is a very long error message. ".repeat(100);
            Exception exception = new Exception(longMessage);

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle generic Exception with null message")
        void shouldHandleGenericExceptionWithNullMessage() {
            // Given
            Exception exception = new Exception((String) null);

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle generic Exception with cause")
        void shouldHandleGenericExceptionWithCause() {
            // Given
            Throwable cause = new RuntimeException("Root cause");
            Exception exception = new Exception("Wrapper exception", cause);

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle generic Exception with special characters")
        void shouldHandleGenericExceptionWithSpecialCharacters() {
            // Given
            Exception exception = new Exception("Error: @#$%^&*()_+-=[]{}|;:',.<>?/");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle generic Exception with Unicode characters")
        void shouldHandleGenericExceptionWithUnicodeCharacters() {
            // Given
            Exception exception = new Exception("Erro: ç, á, é, í, ó, ú, ã, õ, ñ, ü");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle ArithmeticException")
        void shouldHandleArithmeticException() {
            // Given
            ArithmeticException exception = new ArithmeticException("Division by zero");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle ArrayIndexOutOfBoundsException")
        void shouldHandleArrayIndexOutOfBoundsException() {
            // Given
            ArrayIndexOutOfBoundsException exception = new ArrayIndexOutOfBoundsException("Index 5 out of bounds");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @Test
        @DisplayName("Should handle ClassCastException")
        void shouldHandleClassCastException() {
            // Given
            ClassCastException exception = new ClassCastException("Cannot cast String to Integer");

            // When
            ResponseEntity<Object> response = handler.handleGenericException(exception, webRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Helper class that implements ErrorResponse for testing purposes
     */
    static class TestErrorResponseException extends Exception implements ErrorResponse {
        private final HttpStatusCode statusCode;
        private final ProblemDetail body;

        TestErrorResponseException(HttpStatusCode statusCode, ProblemDetail body) {
            super(body.getDetail());
            this.statusCode = statusCode;
            this.body = body;
        }

        @Override
        @NonNull
        public HttpStatusCode getStatusCode() {
            return statusCode;
        }

        @Override
        @NonNull
        public ProblemDetail getBody() {
            return body;
        }
    }
}
