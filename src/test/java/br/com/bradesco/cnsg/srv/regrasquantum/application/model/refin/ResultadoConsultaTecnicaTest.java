package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class ResultadoConsultaTecnicaTest {
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void shouldSerializeAvailableTechnicalQueryFields() {
        var result = new ResultadoConsultaTecnica("Q00", true, "Consulta concluida");

        String payload = json.writeValueAsString(result);

        assertTrue(payload.contains("\"codigoRetorno\":\"Q00\""));
        assertTrue(payload.contains("\"isSuccess\":true"));
        assertTrue(payload.contains("\"mensagem\":\"Consulta concluida\""));
    }

    @Test
    void shouldOmitTechnicalFieldsNotProvidedByTheItg() {
        var result = new ResultadoConsultaTecnica(null, false, null);

        String payload = json.writeValueAsString(result);

        assertEquals("{\"isSuccess\":false}", payload);
    }
}
