package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class ResultadoContratoRefinTest {
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void shouldSerializeAvailableContractOutcomeFields() {
        var outcome = new ResultadoContratoRefin("CTR-1", new BigDecimal("12345"), "NEGADO",
            "SituacaoOperacao nao elegivel", "I");

        String payload = json.writeValueAsString(outcome);

        assertTrue(payload.contains("\"nrContrato\":\"CTR-1\""));
        assertTrue(payload.contains("\"nroTec\":12345"));
        assertTrue(payload.contains("\"resultado\":\"NEGADO\""));
        assertTrue(payload.contains("\"motivo\":\"SituacaoOperacao nao elegivel\""));
        assertTrue(payload.contains("\"situacaoOperacao\":\"I\""));
    }

    @Test
    void shouldOmitUnavailableOptionalContractFields() {
        var outcome = new ResultadoContratoRefin("CTR-2", null, "NEGADO", "Contrato nao encontrado", null);

        String payload = json.writeValueAsString(outcome);

        assertTrue(payload.contains("\"nrContrato\":\"CTR-2\""));
        assertTrue(payload.contains("\"resultado\":\"NEGADO\""));
        assertTrue(payload.contains("\"motivo\":\"Contrato nao encontrado\""));
        assertFalse(payload.contains("\"nroTec\""));
        assertFalse(payload.contains("\"situacaoOperacao\""));
    }
}
