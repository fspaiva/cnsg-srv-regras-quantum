package br.com.bradesco.cnsg.srv.regrasquantum.application.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class RespostaAverbadoraTest {
    private static final JsonMapper MAPPER_NON_NULL = JsonMapper.builder()
        .changeDefaultPropertyInclusion(incl -> JsonInclude.Value.construct(
            JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
        .build();

    @Test
    void deveLerRespostaDoItgComValoresEmTextoNosTiposDoWsdl() {
        var resultado = MAPPER_NON_NULL.readValue("""
            {"CodigoRetorno":"SU00001","IsSuccess":"true","Mensagem":"Ok","NroTEC":"2936260000179",
             "Servidor":{"CPF":"3659608610","CodAutarquia":"1009","CodOrgao":"10","Matricula":"BRA001",
             "MatriculaInstituidor":"0","Vinculo":"0","CampoNovo":"x"},"CampoNovo":"y"}
            """, RespostaAverbadora.Resultado.class);

        assertEquals("SU00001", resultado.codigoRetorno());
        assertEquals(Boolean.TRUE, resultado.sucesso());
        assertEquals(new BigDecimal("2936260000179"), resultado.nroTec());
        assertEquals("2936260000179", resultado.nroTecTexto());
        assertEquals(1009L, resultado.servidor().codAutarquia());
        assertEquals("10", resultado.servidor().codOrgao());
        assertNull(resultado.servidor().cargo());
    }

    @Test
    void deveSerializarErroNoEnvelopeRefinanciamentoELerResultado() {
        var resposta = RespostaAverbadora.erro(RespostaAverbadora.Envelope.REFINANCIAMENTO, "NEGADO_REFIN", "Negado");
        JsonNode json = MAPPER_NON_NULL.valueToTree(resposta);

        JsonNode resultado = json.get("RefinanciamentoResponse").get("RefinanciamentoResult");
        assertEquals(1, json.size());
        assertEquals("NEGADO_REFIN", resultado.get("CodigoRetorno").asString());
        assertEquals("NEGADO_REFIN", resposta.resultado().codigoRetorno());
        assertEquals(Boolean.FALSE, resposta.resultado().sucesso());
    }

    @Test
    void deveLerResultadoDoRefinanciamentoRecebidoDoItg() {
        var resposta = new RespostaAverbadora(MAPPER_NON_NULL.readTree("""
            {"RefinanciamentoResponse":{"RefinanciamentoResult":{"CodigoRetorno":"IN00236","IsSuccess":true,
             "Mensagem":"Refin efetuado","NroTEC":2936260000179}}}
            """));

        assertTrue(resposta.temCodigoRetorno());
        assertEquals("IN00236", resposta.resultado().codigoRetorno());
        assertEquals("2936260000179", resposta.resultado().nroTecTexto());
    }

    @Test
    void deveSerializarNoFormatoReservarMargemResponseMantendoChavesNulas() {
        JsonNode json = MAPPER_NON_NULL.valueToTree(RespostaAverbadora.erro("ERR_CONSULTA_ITG", "Falha"));

        JsonNode resultado = json.get("ReservarMargemResponse").get("ReservarMargemResult");
        assertEquals(1, json.size());
        assertEquals(5, resultado.size());
        assertEquals("ERR_CONSULTA_ITG", resultado.get("CodigoRetorno").asString());
        assertFalse(resultado.get("IsSuccess").asBoolean());
        assertEquals("Falha", resultado.get("Mensagem").asString());
        assertTrue(resultado.get("NroTEC").isNull());
        assertTrue(resultado.get("Servidor").isNull());
    }

    @Test
    void deveSerializarServidorComTodasAsChavesDoWsdl() {
        var servidor = new RespostaAverbadora.Servidor("1", null, 1009L, null, "10", null, null, "M", "0", null,
            null, "0");
        JsonNode json = MAPPER_NON_NULL.valueToTree(servidor);

        assertEquals(12, json.size());
        assertTrue(json.get("CodAutarquia").isNumber());
        assertTrue(json.get("Cargo").isNull());
    }

    @Test
    void deveIndicarAusenciaDeCodigoRetorno() {
        assertFalse(new RespostaAverbadora(null).temCodigoRetorno());
        assertFalse(RespostaAverbadora.de(null).temCodigoRetorno());
        assertFalse(RespostaAverbadora.erro(" ", "M").temCodigoRetorno());
        assertNull(new RespostaAverbadora(null).resultado());
        assertTrue(RespostaAverbadora.erro("E", "M").temCodigoRetorno());
    }

    @Test
    void deveRepresentarNroTecAusenteComoTextoVazio() {
        assertEquals("", RespostaAverbadora.erro("E", "M").resultado().nroTecTexto());
    }
}
