package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.handler;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.springframework.context.MessageSource;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.handler.AbstractRestExceptionHandler.*;
import static br.com.bradesco.util.test.BDDMockitoFacade.givenMock;
import static br.com.bradesco.util.test.BDDMockitoFacade.thenMock;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssumptions.given;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AbstractRestExceptionHandlerTest {

    Logger logger;
    MessageSource messageSource;

    WebRequest request;
    AbstractRestExceptionHandler handler;

    @BeforeEach
    void setUp() {
        logger = mock(Logger.class, withSettings().defaultAnswer(RETURNS_DEEP_STUBS));
        when(logger.isInfoEnabled()).thenReturn(true);
        when(logger.isErrorEnabled()).thenReturn(true);
        messageSource = mock(MessageSource.class);

        request = mock(WebRequest.class);

        handler = new AbstractRestExceptionHandler(logger) {
        };
        handler.setMessageSource(messageSource);
    }

    @Test
    void shouldCreateNewHandlerWithDefaultLoggerWhenLoggerIsNull() {
        // When
        var handlerWithDefaultLogger = new AbstractRestExceptionHandler(null) {
        };

        // Then
        then(handlerWithDefaultLogger).isNotNull();
    }

    @Nested
    class HandleNoHandlerFoundExceptionTests {

        String httpMethod;
        String requestURL;
        HttpHeaders httpHeaders;
        NoHandlerFoundException exception;

        @BeforeEach
        void setUp() {
            httpMethod = HttpMethod.GET.toString();
            requestURL = "/non-existent-endpoint";
            httpHeaders = new HttpHeaders();
            exception = new NoHandlerFoundException(httpMethod, requestURL, httpHeaders);
        }

        @Test
        void shouldHandleNoHandlerFoundExceptionCorrectly() {
            // When
            var response = handler.handleNoHandlerFoundException(exception, exception.getHeaders(), exception.getStatusCode(), request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(exception.getStatusCode());
            then(response.getHeaders()).isEqualTo(exception.getHeaders());
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);
        }

        @Test
        void shouldFormatsTheDetailsWithoutArgumentsWhenMessageNotFound() {
            // Given
            givenMock(messageSource.getMessage(anyString(), notNull(), isNull(), any(Locale.class)))
                .will(invocation -> {
                    var args = invocation.getArgument(1, Object[].class);
                    return "%s %s".formatted(args);
                });

            // When
            var response = handler.handleNoHandlerFoundException(exception, exception.getHeaders(), exception.getStatusCode(), request);

            // Then
            then(response).isNotNull();
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            then(problemDetail.getDetail()).isEqualTo("%s %s".formatted(httpMethod, requestURL));
            then(problemDetail.getStatus()).isEqualTo(exception.getStatusCode().value());
        }

        @Test
        void shouldLogsAtInfoLevelWhenStatusIs4xxClientError() {
            // Given
            given(exception.getStatusCode().is4xxClientError()).isTrue();

            // When
            handler.handleNoHandlerFoundException(exception, exception.getHeaders(), exception.getStatusCode(), request);

            // Then
            thenMock(logger)
                .should(atLeastOnce())
                .info(anyString());
        }
    }

    @Nested
    class HandleMethodArgumentNotValidTests {

        MethodParameter parameter;
        BindingResult bindingResult;
        MethodArgumentNotValidException exception;

        @BeforeEach
        void setUp() {
            parameter = mock(MethodParameter.class);
            bindingResult = mock(BindingResult.class);
            exception = new MethodArgumentNotValidException(parameter, bindingResult);
            lenient().when(parameter.getExecutable()).thenReturn(getClass().getMethods()[0]);
        }

        @Test
        void shouldHandleMethodArgumentNotValidCorrectly() {
            // When
            var response = handler.handleMethodArgumentNotValid(exception, exception.getHeaders(), exception.getStatusCode(), request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(exception.getStatusCode());
            then(response.getHeaders()).isEqualTo(exception.getHeaders());
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);
        }

        @Test
        @SuppressWarnings({"unchecked"})
        void shouldIncludesFieldAndObjectErrorsInProblemDetailProperties() {
            // Given
            var field1 = new FieldError("object", "field1", "object.field1");
            var field2 = new FieldError("object", "field2", "object.field2");
            var object1 = new ObjectError("object1", "object1");
            var object2 = new ObjectError("object2", "object2");
            givenMock(bindingResult.getFieldErrors()).willReturn(List.of(field1, field2));
            givenMock(bindingResult.getGlobalErrors()).willReturn(List.of(object1, object2));

            // When
            var response = handler.handleMethodArgumentNotValid(exception, exception.getHeaders(), exception.getStatusCode(), request);

            // Then
            then(response).isNotNull();
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            then(problemDetail.getStatus()).isEqualTo(exception.getStatusCode().value());
            then(problemDetail.getProperties())
                .isNotNull()
                .isNotEmpty()
                .containsKey(LIST_OF_ERRORS_KEY)
                .extracting(map -> ((List<Map<String, String>>) map.get(LIST_OF_ERRORS_KEY)))
                .asInstanceOf(InstanceOfAssertFactories.LIST)
                .hasSize(4)
                .containsExactlyInAnyOrder(
                    Map.of(ERROR_FIELD_NAME_KEY, "field1", ERROR_MESSAGE_KEY, "object.field1"),
                    Map.of(ERROR_FIELD_NAME_KEY, "field2", ERROR_MESSAGE_KEY, "object.field2"),
                    Map.of(ERROR_OBJECT_NAME_KEY, "object1", ERROR_MESSAGE_KEY, "object1"),
                    Map.of(ERROR_OBJECT_NAME_KEY, "object2", ERROR_MESSAGE_KEY, "object2")
                );
        }

        @Test
        void shouldNotIncludesListOfErrorsPropertyWhenNoErrorsPresent() {
            // Given
            givenMock(bindingResult.getFieldErrors()).willReturn(List.of());
            givenMock(bindingResult.getGlobalErrors()).willReturn(List.of());

            // When
            var response = handler.handleMethodArgumentNotValid(exception, exception.getHeaders(), exception.getStatusCode(), request);

            // Then
            then(response).isNotNull();
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            then(problemDetail.getStatus()).isEqualTo(exception.getStatusCode().value());
            then(problemDetail.getProperties()).isNullOrEmpty();
        }

        @Test
        void shouldLogsAtInfoLevelWhenStatusIs4xxClientError() {
            // Given
            given(exception.getStatusCode().is4xxClientError()).isTrue();

            // When
            handler.handleMethodArgumentNotValid(exception, exception.getHeaders(), exception.getStatusCode(), request);

            // Then
            thenMock(logger)
                .should(atLeastOnce())
                .info(anyString());
        }
    }

    @Nested
    class HandleConstraintViolationTests {

        ConstraintViolationException exception;

        @BeforeEach
        void setUp() {
            exception = new ConstraintViolationException("constraintViolations", new HashSet<>());
        }

        @Test
        void shouldHandleConstraintViolationExceptionCorrectly() {
            // When
            var response = handler.handleConstraintViolation(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);
        }

        @SuppressWarnings("unchecked")
        @Test
        void shouldIncludesConstraintViolationsInProblemDetailProperties() {
            // Given
            var violation1 = mock(ConstraintViolation.class, withSettings().defaultAnswer(RETURNS_DEEP_STUBS));
            when(violation1.getPropertyPath().toString()).thenReturn("field1");
            when(violation1.getMessage()).thenReturn("field1 violation message");

            var violation2 = mock(ConstraintViolation.class, withSettings().defaultAnswer(RETURNS_DEEP_STUBS));
            when(violation2.getPropertyPath().toString()).thenReturn("field2");
            when(violation2.getMessage()).thenReturn("field2 violation message");

            exception.getConstraintViolations().add(violation1);
            exception.getConstraintViolations().add(violation2);

            // When
            var response = handler.handleConstraintViolation(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            then(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            then(problemDetail.getProperties())
                .isNotNull()
                .isNotEmpty()
                .containsKey(LIST_OF_ERRORS_KEY)
                .extracting(map -> ((List<Map<String, String>>) map.get(LIST_OF_ERRORS_KEY)))
                .asInstanceOf(InstanceOfAssertFactories.LIST)
                .hasSize(2)
                .containsExactlyInAnyOrder(
                    Map.of(ERROR_FIELD_NAME_KEY, "field1", ERROR_MESSAGE_KEY, "field1 violation message"),
                    Map.of(ERROR_FIELD_NAME_KEY, "field2", ERROR_MESSAGE_KEY, "field2 violation message")
                );
        }

        @Test
        void shouldNotIncludesListOfErrorsPropertyWhenNoConstraintViolationsPresent() {
            // When
            var response = handler.handleConstraintViolation(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            then(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
            then(problemDetail.getProperties()).isNullOrEmpty();
        }

        @Test
        void shouldLogsAtInfoLevelWhenStatusIs4xxClientError() {
            // When
            handler.handleConstraintViolation(exception, request);

            // Then
            thenMock(logger)
                .should(atLeastOnce())
                .info(anyString());
        }
    }

    @Nested
    class HandleMethodArgumentTypeMismatchTests {

        MethodParameter methodParameter;
        MethodArgumentTypeMismatchException exception;

        @BeforeEach
        void setUp() {
            methodParameter = mock(MethodParameter.class);
            exception = new MethodArgumentTypeMismatchException(this, getClass(), "methodParameter", methodParameter, new IllegalArgumentException());
        }

        @Test
        void shouldHandleMethodArgumentTypeMismatchExceptionCorrectly() {
            // When
            var response = handler.handleMethodArgumentTypeMismatch(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);
        }

        @Test
        void shouldFormatsTheDetailsWithoutArgumentsWhenMessageNotFound() {
            // Given
            givenMock(messageSource.getMessage(anyString(), notNull(), isNull(), any(Locale.class)))
                .will(invocation -> {
                    var args = invocation.getArgument(1, Object[].class);
                    return "%s %s %s".formatted(args);
                });

            // When
            var response = handler.handleMethodArgumentTypeMismatch(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            then(problemDetail.getDetail())
                .isEqualTo("%s %s %s".formatted(
                    exception.getName(),
                    exception.getValue().getClass().getSimpleName(),
                    exception.getRequiredType().getSimpleName()));
            then(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        }

        @Test
        void shouldFormatsTheDetailsWithPlaceholderArgumentsWhenMessageFound() {
            // Given
            givenMock(messageSource.getMessage(anyString(), notNull(), isNull(), any(Locale.class)))
                .will(invocation -> {
                    var args = invocation.getArgument(1, Object[].class);
                    return "%s %s %s".formatted(args);
                });

            // When
            exception = new MethodArgumentTypeMismatchException(null, null, "methodParameter", methodParameter, new IllegalArgumentException());
            var response = handler.handleMethodArgumentTypeMismatch(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);

            ProblemDetail problemDetail = (ProblemDetail) response.getBody();
            then(problemDetail.getDetail())
                .isEqualTo("%s %s %s".formatted(
                    exception.getName(),
                    "null",
                    "null"));
            then(problemDetail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        }

        @Test
        void shouldLogsAtInfoLevelWhenStatusIs4xxClientError() {
            // When
            handler.handleMethodArgumentTypeMismatch(exception, request);

            // Then
            thenMock(logger)
                .should(atLeastOnce())
                .info(anyString());
        }
    }

    @Nested
    class HandleAnnotationResponseStatusTests {
        @Test
        void shouldHandleAnnotatedExceptionCorrectlyWithStatusAndReason() {
            // Given
            var exception = new AnnotatedBadRequestWithReasonException();
            var problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Foobar");

            // When
            var response = handler.handleExceptionInternal(exception, problemDetails, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            then(response.getBody()).isNotNull()
                .isInstanceOf(ProblemDetail.class).extracting(ProblemDetail.class::cast)
                .matches(problemDetail -> {
                    assert problemDetail.getDetail() != null;
                    return problemDetail.getDetail().equals("Foo bar!");
                });
        }

        @Test
        void shouldHandleAnnotatedExceptionCorrectlyWithStatusWithoutReason() {
            // Given
            var exception = new AnnotatedBadRequestWithoutReasonException();
            var problemDetails = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Foobar");

            // When
            var response = handler.handleExceptionInternal(exception, problemDetails, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class)
                .extracting(ProblemDetail.class::cast)
                .matches(problemDetail -> {
                    assert problemDetail.getDetail() != null;
                    return problemDetail.getDetail().equals("Foobar");
                });
        }

        @Test
        void shouldHandleAnnotatedExceptionCorrectlyWithStatusWithoutReasonEvenWhenProblemDetailIsNull() {
            // Given
            var exception = new AnnotatedBadRequestWithoutReasonException();

            // When
            var response = handler.handleExceptionInternal(exception, null, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class)
                .extracting(ProblemDetail.class::cast)
                .matches(problemDetail -> problemDetail.getDetail() == null);
        }

        @ResponseStatus(code = HttpStatus.BAD_REQUEST, reason = "Foo bar!")
        static class AnnotatedBadRequestWithReasonException extends RuntimeException {
        }

        @ResponseStatus(code = HttpStatus.BAD_REQUEST)
        static class AnnotatedBadRequestWithoutReasonException extends RuntimeException {
        }
    }

    @Nested
    class HandleGenericExceptionTests {

        @Test
        void shouldHandleGenericExceptionCorrectly() {
            // Given
            var exception = new Exception("generic exception");

            // When
            var response = handler.handleGenericException(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class);
        }

        @Test
        void shouldHandleExceptionThatIsInstanceOfErrorResponseWithoutCreatingANewProblemDetail() {
            // Given
            var exception = new ErrorResponseException(HttpStatus.I_AM_A_TEAPOT);

            // When
            var response = handler.handleGenericException(exception, request);

            // Then
            then(response).isNotNull();
            then(response.getStatusCode()).isEqualTo(HttpStatus.I_AM_A_TEAPOT);
            then(response.getBody())
                .isNotNull()
                .isInstanceOf(ProblemDetail.class)
                .isSameAs(exception.getBody());
        }

        @Test
        void shouldLogsAtErrorLevelForGenericExceptions() {
            // Given
            var exception = new Exception("generic exception");

            // When
            handler.handleGenericException(exception, request);

            // Then
            thenMock(logger)
                .should(atLeastOnce())
                .error(anyString(), any(Throwable.class));
        }
    }
}
