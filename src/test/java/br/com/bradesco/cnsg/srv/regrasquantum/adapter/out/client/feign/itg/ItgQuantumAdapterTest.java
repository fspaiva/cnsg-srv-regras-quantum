package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ItgQuantumException;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ExecucaoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto.ReservaMargemNovoRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ConsultaOperacoes;
import feign.FeignException;
import feign.Request;
import feign.codec.DecodeException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ItgQuantumAdapterTest {
    private static final String RESPOSTA_SUCESSO_ITG = """
        {"CodigoRetorno":"SU00001","IsSuccess":true,"Mensagem":"Reserva efetuada","NroTEC":998877}
        """;
    private final ItgQuantumFeign client = mock(ItgQuantumFeign.class);
    private final ItgQuantumAdapter adapter = new ItgQuantumAdapter(client,
        new ItgErrorMapper(JsonMapper.builder().build()));

    @Test
    void shouldMapAverbacaoRequestAndResponseContracts() {
        var json = JsonMapper.builder().build();
        var request = json.readValue("""
            {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1","dadosNegocio":{
            "nrContrato":"C1","nrAgencia":"1234","nrConta":"56789","nrDigConta":"0","nrCpf":"01234567890",
            "cdMatricula":"M1","dtContrato":"2026-12-04T00:00:00","qtParcelas":"84",
            "vlPrimeiraParcela":"350.00","dtVencPrimeiraParcela":"2027-01-10T00:00:00",
            "meioLiberacao":"CONTA_CORRENTE","vlLiberado":"15000.00","cdOrgao":"ORG01","canal":"66"}}
            """, MensagemAverbacao.class);
        when(client.averbar(any())).thenReturn(json.readTree(RESPOSTA_SUCESSO_ITG));

        RespostaAverbadora response = adapter.averbar(request);

        assertEquals("SU00001", response.resultado().codigoRetorno());

        var captor = ArgumentCaptor.forClass(ReservaMargemNovoRequestDto.class);
        verify(client).averbar(captor.capture());
        assertEquals(json.readTree("""
            {"codProtocolo":"P1",
            "Convenio":{"CodConvenio":"1009","Canal":"0"},
            "Servidor":{"CPF":"01234567890","Matricula":"M1"},
            "Reserva":{"CodigoAgenciaouCorrespondente":"1","CodigoProduto":"1","CodigoTabelaCET":"0",
            "DataContratoCGA":"2026-12-04T00:00:00","DataPrimeiroVencimento":"2027-01-10T00:00:00",
            "DigitoConta":"0","NumeroAgencia":"1234","NumeroConta":"56789","NumeroContrato":"C1",
            "QuantidadeParcelas":"84","TipoAgenciaouCorrespondente":"1","ValorParcela":"350.00",
            "ValorSolicitado":"15000.00"}}
            """), json.valueToTree(captor.getValue()));
    }

    @Test
    void shouldMapTipoAgenciaForNonCurrentAccount() {
        var json = JsonMapper.builder().build();
        var request = json.readValue("""
            {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1","dadosNegocio":{
            "nrContrato":"C1","meioLiberacao":"CARTAO","qtParcelas":"1","vlPrimeiraParcela":"1.00","vlLiberado":"1.00"}}
            """, MensagemAverbacao.class);
        when(client.averbar(any())).thenReturn(json.readTree(RESPOSTA_SUCESSO_ITG));

        adapter.averbar(request);

        var captor = ArgumentCaptor.forClass(ReservaMargemNovoRequestDto.class);
        verify(client).averbar(captor.capture());
        assertEquals("2", captor.getValue().reserva().tipoAgenciaouCorrespondente());
    }

    @Test
    void shouldMapTipoAgenciaForNullReleaseMethodAsOtherType() {
        var json = JsonMapper.builder().build();
        var request = json.readValue("""
            {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1","dadosNegocio":{
            "nrContrato":"C1","qtParcelas":"1","vlPrimeiraParcela":"1.00","vlLiberado":"1.00"}}
            """, MensagemAverbacao.class);
        when(client.averbar(any())).thenReturn(json.readTree(RESPOSTA_SUCESSO_ITG));

        adapter.averbar(request);

        var captor = ArgumentCaptor.forClass(ReservaMargemNovoRequestDto.class);
        verify(client).averbar(captor.capture());
        assertEquals("2", captor.getValue().reserva().tipoAgenciaouCorrespondente());
    }

    @Test
    void shouldBuildAverbacaoRequestWithNullBusinessDataWithoutThrowing() {
        var json = JsonMapper.builder().build();
        var request = new MensagemAverbacao("1009", "PUBLICO", "NOVO", "P1", null);
        when(client.averbar(any())).thenReturn(json.readTree(RESPOSTA_SUCESSO_ITG));

        assertDoesNotThrow(() -> adapter.averbar(request));

        var captor = ArgumentCaptor.forClass(ReservaMargemNovoRequestDto.class);
        verify(client).averbar(captor.capture());
        assertNull(captor.getValue().servidor().cpf());
        assertNull(captor.getValue().servidor().matricula());
        assertNull(captor.getValue().reserva().numeroContrato());
        assertEquals("2", captor.getValue().reserva().tipoAgenciaouCorrespondente());
    }

    @Test
    void shouldPreserveRefinResponse() {
        var json = JsonMapper.builder().build();
        var request = json.readValue("""
            {"codConvenio":"1009","produto":"P","jornada":"J","codProtocolo":"P1","dadosNegocio":{
            "nrContrato":"NOVO","nrsTecRefinanciar":[111],"contratosRefinanciados":[{"nrContrato":"C1"}]}}
            """, MensagemRefin.class);
        var tecs = List.of(new BigDecimal("987654321012345678901"));
        var response = json.readTree("""
            {"RefinanciamentoResponse":{"RefinanciamentoResult":{"CodigoRetorno":"IN00236","IsSuccess":true,
            "Mensagem":"Refin efetuado","NroTEC":123}}}
            """);
        when(client.refinanciar(any())).thenReturn(response);
        var resposta = adapter.refinanciar(request, tecs);
        assertSame(response, resposta.payload());
        assertEquals("IN00236", resposta.resultado().codigoRetorno());
        assertEquals(new BigDecimal("123"), resposta.resultado().nroTec());
        var captor = ArgumentCaptor.forClass(ExecucaoRefin.class);
        verify(client).refinanciar(captor.capture());
        var body = json.readTree(json.writeValueAsString(captor.getValue()));
        assertEquals("1009", body.get("codConvenio").asString());
        var dados = body.get("dadosNegocio");
        assertFalse(dados.has("dados"));
        assertEquals("NOVO", dados.get("nrContrato").asString());
        assertEquals("C1", dados.get("contratosRefinanciados").get(0).get("nrContrato").asString());
        assertEquals(1, dados.get("nrsTecRefinanciar").size());
        assertEquals(tecs.getFirst(), dados.get("nrsTecRefinanciar").get(0).decimalValue());
    }

    @Test
    void shouldTreatAverbacaoWithoutItgResponseAsIndeterminate() {
        FeignException failure = mock(FeignException.class);
        when(failure.status()).thenReturn(-1);
        when(client.averbar(null)).thenThrow(failure);
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO,
            assertThrows(ItgQuantumException.class, () -> adapter.averbar(null)).getErrorCode());
        verify(client, times(1)).averbar(null);
    }

    @Test
    void shouldTreatUnreadableAverbacaoResponseAsIndeterminate() {
        var request = Request.create(Request.HttpMethod.POST, "/api/v1/averbar", Map.of(), null,
            StandardCharsets.UTF_8, null);
        when(client.averbar(any())).thenThrow(new DecodeException(200, "JSON invalido", request));
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO,
            assertThrows(ItgQuantumException.class, () -> adapter.averbar(null)).getErrorCode());
    }

    @Test
    void shouldTreatAverbacaoResponseWithoutCodigoRetornoAsIndeterminate() {
        var json = JsonMapper.builder().build();
        when(client.averbar(any())).thenReturn(null, json.createObjectNode().put("CodigoRetorno", " "));
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO,
            assertThrows(ItgQuantumException.class, () -> adapter.averbar(null)).getErrorCode());
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO,
            assertThrows(ItgQuantumException.class, () -> adapter.averbar(null)).getErrorCode());
    }

    @Test
    void shouldKeepItgBusinessErrorCodeOnAverbacao() {
        FeignException failure = mock(FeignException.class);
        when(failure.status()).thenReturn(422);
        when(failure.contentUTF8()).thenReturn("{\"errorCode\":\"E0002\",\"errorMessage\":\"Negado\"}");
        when(client.averbar(any())).thenThrow(failure);
        var erro = assertThrows(ItgQuantumException.class, () -> adapter.averbar(null));
        assertEquals("E0002", erro.getErrorCode());
        assertEquals("Negado", erro.getErrorMessage());
    }

    @Test
    void shouldTranslateRefinHttpBusinessFailure() {
        FeignException failure = mock(FeignException.class);
        when(failure.status()).thenReturn(422);
        when(failure.contentUTF8()).thenReturn("{\"errorCode\":\"E0002\",\"errorMessage\":\"Negado\"}");
        when(client.refinanciar(any())).thenThrow(failure);
        assertEquals("E0002",
            assertThrows(ItgQuantumException.class, () -> adapter.refinanciar(
                new MensagemRefin("1009", null, null, "P1", null), List.of(BigDecimal.ONE))).getErrorCode());
    }

    @Test
    void shouldTreatRefinResponseWithoutCodigoRetornoAsIndeterminate() {
        var json = JsonMapper.builder().build();
        var refin = new MensagemRefin("1009", null, null, "P1", null);
        when(client.refinanciar(any())).thenReturn(null,
            json.readTree("{\"RefinanciamentoResponse\":{\"RefinanciamentoResult\":{\"IsSuccess\":true}}}"));
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO,
            assertThrows(ItgQuantumException.class, () -> adapter.refinanciar(refin, List.of())).getErrorCode());
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO,
            assertThrows(ItgQuantumException.class, () -> adapter.refinanciar(refin, List.of())).getErrorCode());
    }

    @Test
    void shouldTreatRefinWithoutItgResponseAsIndeterminate() {
        FeignException failure = mock(FeignException.class);
        when(failure.status()).thenReturn(-1);
        when(client.refinanciar(any())).thenThrow(failure);
        assertEquals(ItgErrorMapper.ERR_ITG_RESULTADO_INDETERMINADO,
            assertThrows(ItgQuantumException.class, () -> adapter.refinanciar(
                new MensagemRefin("1009", null, null, "P1", null), List.of(BigDecimal.ONE))).getErrorCode());
    }

    @Test
    void shouldClassifyQueryFailureSeparatelyFromExecution() {
        var consulta = new ConsultaOperacoes("1009", "00123", "M", "P1");
        when(client.consultarOperacoes("1009", "00123", "M", "P1")).thenThrow(mock(FeignException.class));
        assertEquals("ERR_CONSULTA_OPERACOES",
            assertThrows(ItgQuantumException.class, () -> adapter.consultarOperacoes(consulta)).getErrorCode());
        verify(client, never()).refinanciar(any());
    }
}
