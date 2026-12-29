package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.handler;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BaseException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfraErrorCode;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ServiceUnavailableException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ErrorCode;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;

public class FeignErrorHandler implements ErrorDecoder {

    private final ErrorDecoder innerErrorDecoder;

    public FeignErrorHandler(ErrorDecoder innerErrorDecoder) {
        this.innerErrorDecoder = innerErrorDecoder;
    }

    public FeignErrorHandler() {
        this(new ErrorDecoder.Default());
    }

    @Override
    public Exception decode(String methodKey, feign.Response response) {
        final var ex = innerErrorDecoder.decode(methodKey, response);

        if (ex instanceof RetryableException || ex instanceof BaseException) {
            return ex;
        }
        if (isClientError(response.status())) {
            return decodeClientError(methodKey, response, ex);
        }
        return decodeServerError(methodKey, response, ex);
    }

    private Exception decodeClientError(String methodKey, feign.Response response, Exception ex) {
        return new BusinessException(
            parseErrorCode(InfraErrorCode.EXTERNAL_SERVICE_4XX, methodKey),
            InfraErrorCode.EXTERNAL_SERVICE_4XX.getMessage(),
            ex);
    }

    private Exception decodeServerError(String methodKey, feign.Response response, Exception ex) {
        if (response.status() == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return new ServiceUnavailableException(
                parseErrorCode(InfraErrorCode.SERVICE_UNAVAILABLE, methodKey),
                InfraErrorCode.SERVICE_UNAVAILABLE.getMessage(),
                ex);
        }

        return new InfrastructureException(
            parseErrorCode(InfraErrorCode.EXTERNAL_SERVICE_5XX, methodKey),
            InfraErrorCode.EXTERNAL_SERVICE_5XX.getMessage(),
            ex);
    }

    private static boolean isClientError(int statusCode) {
        return statusCode >= 400 && statusCode < 500;
    }

    private static String parseErrorCode(final ErrorCode errorCode, final String methodKey) {
        if (methodKey.contains("#")) {
            var client = methodKey.substring(0, methodKey.indexOf('#'));
            var method = methodKey.substring(methodKey.indexOf('#') + 1);
            method = method.contains("(") ? method.substring(0, method.indexOf('(')) : method;
            return errorCode.formatSubCode(client, method);
        }
        return errorCode.getCode();
    }
}
