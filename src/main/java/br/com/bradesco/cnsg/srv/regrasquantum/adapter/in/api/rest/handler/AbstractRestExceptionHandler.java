package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.handler;

import br.com.bradesco.cnsg.lib.log.estruturado.log.EventoLogger;
import br.com.bradesco.cnsg.srv.regrasquantum.util.LogConstants;
import jakarta.validation.ConstraintViolationException;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.*;
import org.springframework.util.StringUtils;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.stream.Stream;

import static java.util.Objects.requireNonNull;
import static java.util.Optional.ofNullable;

public abstract class AbstractRestExceptionHandler extends ResponseEntityExceptionHandler {

    public static final String LIST_OF_ERRORS_KEY = "errors";
    public static final String ERROR_OBJECT_NAME_KEY = "object";
    public static final String ERROR_FIELD_NAME_KEY = "field";
    public static final String ERROR_MESSAGE_KEY = "message";

    protected final EventoLogger logService;

    protected AbstractRestExceptionHandler() {
        super();
        this.logService = EventoLogger.of(LoggerFactory.getLogger(getClass()), "abstract-rest-exception-handler");
    }

    protected AbstractRestExceptionHandler(Logger logService) {
        super();
        var logger = logService != null ? logService : LoggerFactory.getLogger(getClass());
        this.logService = EventoLogger.of(logger, "abstract-rest-exception-handler");
    }

    /**
     * Trata exceções quando nenhum handler é encontrado para a requisição.
     *
     * @param ex      a exceção de handler não encontrado
     * @param headers os headers HTTP da requisição
     * @param status  o status HTTP
     * @param request a requisição web
     * @return ResponseEntity com ProblemDetail e status BAD_REQUEST
     */
    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(
        @NonNull NoHandlerFoundException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        final var args = new Object[]{ex.getHttpMethod(), ex.getRequestURL()};
        final var body = createProblemDetail(ex, status, ex.getMessage(), null, args, request);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        @NonNull MethodArgumentNotValidException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        var globalErrors = ex.getBindingResult().getGlobalErrors().stream()
            .map(objectError -> Map.of(
                ERROR_OBJECT_NAME_KEY, objectError.getObjectName(),
                ERROR_MESSAGE_KEY, requireNonNull(objectError.getDefaultMessage())
            ));
        var fieldErrors = ex.getBindingResult().getFieldErrors().stream()
            .map(fieldError -> Map.of(
                ERROR_FIELD_NAME_KEY, fieldError.getField(),
                ERROR_MESSAGE_KEY, requireNonNull(fieldError.getDefaultMessage())
            ));
        var errors = Stream.concat(globalErrors, fieldErrors).toList();
        final var body = createProblemDetail(ex, status, ex.getMessage(), null, null, request);
        if (!errors.isEmpty())
            body.setProperty(LIST_OF_ERRORS_KEY, errors);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(
        @NonNull ConstraintViolationException ex,
        @NonNull WebRequest request
    ) {
        final var status = HttpStatus.BAD_REQUEST;
        final var body = createProblemDetail(ex, status, ex.getMessage(), null, null, request);
        final var errors = ex.getConstraintViolations().stream()
            .map(constraintViolation -> Map.of(
                ERROR_FIELD_NAME_KEY, constraintViolation.getPropertyPath().toString(),
                ERROR_MESSAGE_KEY, constraintViolation.getMessage()
            ))
            .toList();
        if (!errors.isEmpty())
            body.setProperty(LIST_OF_ERRORS_KEY, errors);
        return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
    }

    /**
     * Trata exceções de incompatibilidade de tipo de argumento de método.
     *
     * @param ex      a exceção de incompatibilidade de tipo
     * @param request a requisição web
     * @return ResponseEntity com ProblemDetail e status BAD_REQUEST
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Object> handleMethodArgumentTypeMismatch(
        @NonNull MethodArgumentTypeMismatchException ex,
        @NonNull WebRequest request
    ) {
        final var status = HttpStatus.BAD_REQUEST;
        final var args = new Object[]{
            ex.getName(),
            ofNullable(ex.getValue())
                .map(Object::getClass)
                .map(Class::getSimpleName)
                .orElse("null"),
            ofNullable(ex.getRequiredType())
                .map(Class::getSimpleName)
                .orElse("null")
        };
        final var body = createProblemDetail(ex, status, ex.getMessage(), null, args, request);
        return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
    }

    /**
     * Trata exceções genéricas não capturadas por handlers específicos.
     *
     * <p>Este método atua como um "catch-all" para qualquer exceção que não seja
     * tratada pelos handlers mais específicos. É o último recurso para garantir
     * que nenhuma exceção não tratada chegue ao cliente como erro 500 sem
     * estrutura adequada.</p>
     *
     * <p>Importante: Este handler tem a menor precedência e só será acionado
     * quando nenhum outro handler mais específico puder tratar a exceção.
     * Retorna sempre status INTERNAL_SERVER_ERROR (500) indicando erro no servidor.</p>
     *
     * @param ex      a exceção genérica não tratada por outros handlers
     * @param request a requisição web
     * @return ResponseEntity com ProblemDetail contendo detalhes da exceção e status INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGenericException(
        @NonNull Exception ex,
        @NonNull WebRequest request
    ) {
        if (ex instanceof ErrorResponse errorResponse) {
            return handleExceptionInternal(ex, null, new HttpHeaders(), errorResponse.getStatusCode(), request);
        }
        final var status = HttpStatus.INTERNAL_SERVER_ERROR;
        final var body = createProblemDetail(ex, status, ex.getMessage(), null, null, request);
        return handleExceptionInternal(ex, body, new HttpHeaders(), status, request);
    }

    /**
     * Implementação personalizada adicionada para logging centralizado de exceções HTTP.
     * <hr/>
     * <p>
     * {@inheritDoc}
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
        @NonNull Exception ex,
        @Nullable Object body,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode statusCode,
        @NonNull WebRequest request
    ) {
        final var statusAnnotation = AnnotatedElementUtils.findMergedAnnotation(ex.getClass(), ResponseStatus.class);
        if (statusAnnotation != null) {
            statusCode = statusAnnotation.code();
            final var reason = StringUtils.hasText(statusAnnotation.reason())
                ? statusAnnotation.reason()
                : ex.getMessage();
            final var newBody = createProblemDetail(ex, statusCode, reason, null, null, request);

            if (body instanceof ProblemDetail problemDetail) {
                problemDetail.setStatus(newBody.getStatus());
                problemDetail.setTitle(newBody.getTitle());
                ofNullable(newBody.getDetail())
                    .filter(StringUtils::hasText)
                    .ifPresent(problemDetail::setDetail);
            } else {
                body = newBody;
            }
        }

        logHttpError(statusCode, ex);
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    /**
     * Logging centralizado de exceções HTTP capturadas.
     *
     * @param statusCode o código de status HTTP associado à exceção
     * @param ex         a exceção capturada
     */
    protected void logHttpError(HttpStatusCode statusCode, Exception ex) {
        if (statusCode.is5xxServerError()) {
            logService.errorRastreado("http-exception-captured", "exception-handling",
                "abstract-rest-exception-handler", ex,
                LogConstants.HTTP_STATUS, statusCode.value(),
                LogConstants.MENSAGEM, ex.getMessage());
        } else {
            logService.infoRastreado("http-exception-captured", "exception-handling",
                "abstract-rest-exception-handler",
                LogConstants.HTTP_STATUS, statusCode.value(),
                LogConstants.TIPO_EXCECAO, ex.getClass().getName(),
                LogConstants.MENSAGEM, ex.getMessage());
        }
    }
}
