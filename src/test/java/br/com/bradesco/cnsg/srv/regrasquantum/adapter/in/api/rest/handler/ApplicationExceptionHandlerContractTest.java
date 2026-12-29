package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.handler;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InvalidInputException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.NotFoundException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.QuantidadeVinculosInvalidaException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.WebRequest;

import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.Mockito.mock;

class ApplicationExceptionHandlerContractTest {

    private final ApplicationExceptionHandler handler = new ApplicationExceptionHandler();
    private final WebRequest request = mock(WebRequest.class);

    @Test
    void mapsDomainExceptionsToTheirHttpStatuses() {
        then(handler.handleException(new BusinessException("BUSINESS", "business"), request).getStatusCode())
            .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        then(handler.handleException(
                new QuantidadeVinculosInvalidaException("ERRO_QUANTIDADE_VINCULOS", "invalida", 0, 5), request)
            .getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        then(handler.handleException(new NotFoundException("origin", "method", "missing", null), request)
            .getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        then(handler.handleException(new InvalidInputException("origin", "method", "invalid"), request)
            .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        then(handler.handleException(new InfrastructureException("INFRA", "failure"), request).getStatusCode())
            .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        then(handler.handleException(new ServiceUnavailableException("UNAVAILABLE", "offline"), request)
            .getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void includesAdditionalMessageArgumentsAndNotFoundInformation() {
        var detailed = new BusinessException("BUSINESS", "business", new Object[]{"detail"});
        var detailedResponse = handler.handleException(detailed, request);
        then(detailedResponse.getBody()).isNotNull();

        var notFound = new NotFoundException("origin", "method", "missing", null);
        var notFoundResponse = handler.handleException(notFound, request);
        then(notFoundResponse.getBody()).isNotNull();
    }
}
