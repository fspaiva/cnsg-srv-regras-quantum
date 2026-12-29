package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg;

import feign.FeignException;
import feign.Request;
import feign.codec.DecodeException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ItgErrorMapperTest {
    private final ItgErrorMapper mapper = new ItgErrorMapper(JsonMapper.builder().build());

    @Test
    void shouldMapInvalidInputAndPreserveProblemDetailMessage() {
        var error = mapper.converter(400, "{\"detail\":\"Campo invalido\"}", null);
        assertEquals("ERR_VALIDACAO", error.getErrorCode());
        assertEquals("Campo invalido", error.getErrorMessage());
    }

    @Test
    void shouldPreserveItgBusinessCodeAndMessage() {
        var cause = new IllegalStateException("ITG");
        var error = mapper.converter(422, "{\"errorCode\":\"E0002\",\"errorMessage\":\"Negado\"}", cause);
        assertEquals("E0002", error.getErrorCode());
        assertEquals("Negado", error.getErrorMessage());
        assertSame(cause, error.getCause());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 401, 404, 500, 503})
    void shouldMapTransportAndOtherHttpErrorsAsItgFailure(int status) {
        var error = mapper.converter(status, "", null);
        assertEquals("ERR_CONSULTA_ITG", error.getErrorCode());
        assertFalse(error.getErrorMessage().isBlank());
    }

    @Test
    void shouldExplicitlyIdentifyUnknownExecutionResultAfterNetworkFailure() {
        assertTrue(mapper.converter(-1, null, null).getErrorMessage().contains("desconhecido"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"not-json", "null", "{}", "{\"errorCode\":\" \"}"})
    void shouldProduceExplicitHttpErrorForMissingOrMalformedDetails(String body) {
        var error = mapper.converter(422, body, null);
        assertEquals("ERR_CONSULTA_ITG", error.getErrorCode());
        assertEquals("ITG retornou HTTP 422", error.getErrorMessage());
    }

    @Test
    void shouldPreserveCurrentItgProblemDetailCode() {
        var error = mapper.converter(422, "{\"code\":\"E0002\",\"detail\":\"Negado\"}", null);
        assertEquals("E0002", error.getErrorCode());
        assertEquals("Negado", error.getErrorMessage());
    }

    @Test
    void shouldUseProblemTitleWhenDetailIsAbsent() {
        assertEquals("Indisponivel", mapper.converter(503, "{\"title\":\"Indisponivel\"}", null).getErrorMessage());
    }

    @Test
    void shouldMarkAverbacaoWithoutItgResponseAsIndeterminate() {
        FeignException falha = mock(FeignException.class);
        when(falha.status()).thenReturn(-1);
        var error = mapper.converterAverbacao(falha);
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO, error.getErrorCode());
        assertEquals("Sem resposta do ITG; a averbacao pode ter sido efetuada na Quantum", error.getErrorMessage());
        assertSame(falha, error.getCause());
    }

    @Test
    void shouldMarkUnreadableAverbacaoResponseAsIndeterminate() {
        var request = Request.create(Request.HttpMethod.POST, "/api/v1/averbar", Map.of(), null,
            StandardCharsets.UTF_8, null);
        var error = mapper.converterAverbacao(new DecodeException(200, "JSON invalido", request));
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO, error.getErrorCode());
        assertTrue(error.getErrorMessage().startsWith("Resposta do ITG ilegivel"));
    }

    @ParameterizedTest
    @CsvSource({"400, ERR_VALIDACAO", "500, ERR_CONSULTA_ITG", "503, ERR_CONSULTA_ITG"})
    void shouldKeepHttpClassificationForAverbacaoWithItgResponse(int status, String codigo) {
        FeignException falha = mock(FeignException.class);
        when(falha.status()).thenReturn(status);
        when(falha.contentUTF8()).thenReturn("");
        assertEquals(codigo, mapper.converterAverbacao(falha).getErrorCode());
    }
}
