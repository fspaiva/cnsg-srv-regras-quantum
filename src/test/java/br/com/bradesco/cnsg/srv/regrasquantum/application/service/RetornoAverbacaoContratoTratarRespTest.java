package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.DocumentoConversorJacksonAdapter;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.ItgErrorMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.ItgQuantumAdapter;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.ItgQuantumFeign;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.enumarator.HistoricoEstadoJornadaEnum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.MensagemRetornoAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.RespostaQuantumPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import com.fasterxml.jackson.annotation.JsonInclude;
import feign.FeignException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RetornoAverbacaoContratoTratarRespTest {
    private static final String PROTOCOLO = "45da85dbb41ffdb317385c04028fc4e2a90a3f8fa643c8175a04cfdd9da3caf1";
    private static final JsonMapper MAPPER_APLICACAO = JsonMapper.builder()
        .changeDefaultPropertyInclusion(incl -> JsonInclude.Value.construct(
            JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
        .build();
    private static final JsonMapper MAPPER_PADRAO = JsonMapper.builder().build();

    private static final String MENSAGEM_TRATAR_RESP = """
        {"codProtocolo":"%s","retJornada":{"CodigoRetorno":"SU00001","IsSuccess":"true",
          "Mensagem":"Operação realizada com sucesso.","NroTEC":"2936260000179",
          "Servidor":{"CPF":"3659608610","CodAutarquia":"1009","CodOrgao":"10","Matricula":"BRA001",
          "MatriculaInstituidor":"0","Vinculo":"0"}}}
        """.formatted(PROTOCOLO);

    private static final String REQUISICAO = """
        {"codConvenio":"000741","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"%s",
         "dadosNegocio":{"nrContrato":"0123456144295","nmCliente":"NOME","nrAgencia":"0002","nrConta":"0106",
          "nrDigConta":"1","meioLiberacao":"CONTA_CORRENTE","txJurosMensal":1.8,"nrCpf":"44400000000",
          "cdMatricula":"10","dtContrato":"04.12.2026","qtParcelas":9,"vlPrimeiraParcela":23.69,
          "dtVencPrimeiraParcela":"28.12.2026","vlUltimaParcela":23.69,"dtVencUltimaParcela":"30.08.2027",
          "canal":66,"vlTotalDevido":189.99,"vlLiberado":192.62,"vlTributo":3.14,"vlSeguro":2.63,
          "txCet":2.48,"txCetAno":34.14,"cdOrgao":"1","orgMatInst":"Governo do Estado do Rio de Janeiro",
          "cnpjConvenio":"04000000000071"}}
        """.formatted(PROTOCOLO);

    private static final String RESPOSTA_API_TRATAR_RESP = """
        {"operacao":"AVERBACAO","nrContrato":"0123456144295","seqContrato":"2936260000223",
         "dtOperacao":"2026-12-07 13:09:32","cdRetCode":"SU00001","dsRetCode":"Operação realizada com sucesso.",
         "contratosRenovados":[]}
        """;

    private static final String TRANSACAO_PRINCIPAL_SUCESSO_TRATAR_RESP = """
        {"CodigoRetorno":"SU00001","IsSuccess":"true","Mensagem":"Operação realizada com sucesso.",
         "NroTEC":"2936260000179","Servidor":{"CPF":"3659608610","CodAutarquia":"1009","CodOrgao":"10",
         "Matricula":"BRA001","MatriculaInstituidor":"0","Vinculo":"0"}}
        """;

    private static final String TRANSACAO_PRINCIPAL_FALHA_TRATAR_RESP = """
        {"ReservarMargemResponse":{"ReservarMargemResult":{"CodigoRetorno":"IN00236","IsSuccess":true,
         "Mensagem":"Folha anterior à atual.","NroTEC":0,"Servidor":null}}}
        """;

    private static final String RESPOSTA_ITG = """
        {"CodigoRetorno":"SU00001","IsSuccess":"true","Mensagem":"Operação realizada com sucesso.",
         "NroTEC":"2936260000179","Servidor":{"CPF":"3659608610","CodAutarquia":"1009","CodOrgao":"10",
         "Matricula":"BRA001","MatriculaInstituidor":"0","Vinculo":"0"}}
        """;

    private final ItgQuantumFeign itg = mock(ItgQuantumFeign.class);
    private final MongoRepositoryPort mongo = mock(MongoRepositoryPort.class);
    private final RespostaQuantumPort producer = mock(RespostaQuantumPort.class);
    private final ProcessarQuantumService service = criarServico();
    private final Map<String, Object> requisicaoGravadaPeloPub =
        MAPPER_PADRAO.readValue(REQUISICAO, new TypeReference<Map<String, Object>>() { });

    @BeforeEach
    void jornadaGravadaPeloPub() {
        when(mongo.buscarPorProtocolo(PROTOCOLO)).thenReturn(new JornadaConsignadoModel(
            new ObjectId(), requisicaoGravadaPeloPub, Map.of(), Map.of(), "", "", PROTOCOLO,
            null, 0, "PUBLICO", "NOVO",
            List.of(new HistoricoStatusModel(LocalDateTime.now(),
                HistoricoEstadoJornadaEnum.INICIO_PROCESSO.estado(), null))));
    }

    @Test
    void devePublicarRetornoNoFormatoEsperadoPeloTratarResp() {
        when(itg.averbar(any())).thenReturn(MAPPER_APLICACAO.readTree(RESPOSTA_ITG));

        service.averbar(MAPPER_APLICACAO.readValue(REQUISICAO, MensagemAverbacao.class));

        JsonNode esperada = MAPPER_PADRAO.readTree(MENSAGEM_TRATAR_RESP);
        JsonNode publicada = mensagemPublicada();
        assertEquals(nomes(esperada), nomes(publicada));
        assertEquals(PROTOCOLO, publicada.get("codProtocolo").asString());
        assertEquals(nomes(esperada.get("retJornada")), nomes(publicada.get("retJornada")));
        assertEquals(nomes(envelope(esperada.get("retJornada"))), nomes(envelope(publicada.get("retJornada"))));

        JsonNode resultadoEsperado = resultado(esperada.get("retJornada"));
        JsonNode resultadoPublicado = resultado(publicada.get("retJornada"));
        assertEquals(nomes(resultadoEsperado), nomes(resultadoPublicado));
        for (String campo : Set.of("CodigoRetorno", "IsSuccess", "Mensagem", "NroTEC")) {
            assertEquals(resultadoEsperado.get(campo), resultadoPublicado.get(campo), campo);
        }
        assertServidorCompativel(resultadoEsperado.get("Servidor"), resultadoPublicado.get("Servidor"));
    }

    @Test
    void deveGravarNoMongoOMesmoBlocoPublicadoEOResumoDaJornada() {
        when(itg.averbar(any())).thenReturn(MAPPER_APLICACAO.readTree(RESPOSTA_ITG));

        service.averbar(MAPPER_APLICACAO.readValue(REQUISICAO, MensagemAverbacao.class));

        JornadaConsignadoModel gravada = jornadaGravada();
        assertSame(requisicaoGravadaPeloPub, gravada.sContdRquisJornd());
        assertEquals(mensagemPublicada().get("retJornada"), comoArvore(gravada.sContdTransPrincRespt()));
        assertEquals(nomes(MAPPER_PADRAO.readTree(TRANSACAO_PRINCIPAL_SUCESSO_TRATAR_RESP)),
            nomes(comoArvore(gravada.sContdTransPrincRespt())));

        JsonNode respostaApi = comoArvore(gravada.sContdResptJornd());
        assertTrue(nomes(respostaApi).containsAll(nomes(MAPPER_PADRAO.readTree(RESPOSTA_API_TRATAR_RESP))));
        assertEquals("AVERBACAO", respostaApi.get("operacao").asString());
        assertEquals("0123456144295", respostaApi.get("nrContrato").asString());
        assertEquals("2936260000179", respostaApi.get("seqContrato").asString());
        assertTrue(respostaApi.get("dtOperacao").asString().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        assertEquals("SU00001", respostaApi.get("cdRetCode").asString());
        assertEquals("Operação realizada com sucesso.", respostaApi.get("dsRetCode").asString());
        assertTrue(respostaApi.get("contratosRenovados").isArray());
        assertTrue(respostaApi.get("contratosRenovados").isEmpty());
        assertEquals(PROTOCOLO, respostaApi.get("codProtocolo").asString());
        assertEquals(0, gravada.sTentvJornd().qTentvRstteJornd());
    }

    @Test
    void devePublicarFalhaDoItgComoRespostaSemSucessoNoMesmoFormato() {
        FeignException falha = mock(FeignException.class);
        when(falha.status()).thenReturn(503);
        when(itg.averbar(any())).thenThrow(falha);

        service.averbar(MAPPER_APLICACAO.readValue(REQUISICAO, MensagemAverbacao.class));

        JsonNode retJornada = mensagemPublicada().get("retJornada");
        JsonNode resultado = resultado(retJornada);
        assertEquals(nomes(MAPPER_PADRAO.readTree(TRANSACAO_PRINCIPAL_FALHA_TRATAR_RESP)), nomes(retJornada));
        assertEquals(nomes(resultado(MAPPER_PADRAO.readTree(TRANSACAO_PRINCIPAL_FALHA_TRATAR_RESP))), nomes(resultado));
        assertEquals("ERR_CONSULTA_ITG", resultado.get("CodigoRetorno").asString());
        assertTrue(resultado.get("IsSuccess").isBoolean());
        assertFalse(resultado.get("IsSuccess").asBoolean());
        assertTrue(resultado.get("NroTEC").isNull());
        assertTrue(resultado.get("Servidor").isNull());
        var historico = ArgumentCaptor.forClass(HistoricoStatusModel.class);
        verify(mongo, times(2)).adicionarHistorico(any(), historico.capture());
        verify(mongo, never()).persistirDadosConsulta(any());
        assertTrue(historico.getValue().rErroJornd().contains("ERR_CONSULTA_ITG"));
    }

    @Test
    void devePreservarRespostaAnteriorQuandoReentradaNaoTemDadosDeNegocio() {
        var retornoAnterior = Map.of("cdRetCode", "SU00001");
        var transacaoAnterior = Map.of("CodigoRetorno", "SU00001", "IsSuccess", true);
        when(mongo.buscarPorProtocolo(PROTOCOLO)).thenReturn(new JornadaConsignadoModel(
            new ObjectId(), requisicaoGravadaPeloPub, retornoAnterior, transacaoAnterior,
            "SU00001", "sucesso", PROTOCOLO, null, 0, "PUBLICO", "NOVO", List.of()));

        service.averbar(new MensagemAverbacao("000741", "PUBLICO", "NOVO", PROTOCOLO, null));

        verifyNoInteractions(itg);
        verify(mongo, never()).persistirDadosConsulta(any());
        var historico = ArgumentCaptor.forClass(HistoricoStatusModel.class);
        verify(mongo, times(2)).adicionarHistorico(any(), historico.capture());
        assertTrue(historico.getValue().rErroJornd().contains("E0001"));
        assertEquals("E0001", resultado(mensagemPublicada().get("retJornada")).get("CodigoRetorno").asString());
    }

    private ProcessarQuantumService criarServico() {
        var adapter = new ItgQuantumAdapter(itg, new ItgErrorMapper(MAPPER_APLICACAO));
        var averbacao = new AverbacaoService(adapter);
        var jornada = new JornadaProcessamentoService(Optional.of(mongo),
            new DocumentoConversorJacksonAdapter(MAPPER_APLICACAO));
        return new ProcessarQuantumService(averbacao, new RefinService(adapter), producer, jornada);
    }

    private JsonNode mensagemPublicada() {
        var captor = ArgumentCaptor.forClass(MensagemRetornoAverbacao.class);
        verify(producer).enviarRetornoAverbacao(captor.capture());
        return MAPPER_PADRAO.readTree(MAPPER_APLICACAO.writeValueAsString(captor.getValue()));
    }

    private JornadaConsignadoModel jornadaGravada() {
        var captor = ArgumentCaptor.forClass(JornadaConsignadoModel.class);
        verify(mongo).persistirDadosConsulta(captor.capture());
        verify(mongo, never()).inserirJornada(any());
        return captor.getValue();
    }

    private static JsonNode comoArvore(Object documento) {
        return MAPPER_PADRAO.readTree(MAPPER_PADRAO.writeValueAsString(documento));
    }

    private static void assertServidorCompativel(JsonNode esperado, JsonNode publicado) {
        assertTrue(publicado.isObject());
        assertTrue(nomes(publicado).containsAll(nomes(esperado)), "Servidor sem campos esperados pelo tratar-resp");
        for (String campo : nomes(esperado)) {
            if (esperado.get(campo).isNull()) {
                assertTrue(publicado.get(campo).isNull(), campo);
            } else {
                assertEquals(esperado.get(campo).asString(), publicado.get(campo).asString(), campo);
            }
        }
    }

    private static JsonNode envelope(JsonNode retJornada) {
        return retJornada.has("ReservarMargemResponse") ? retJornada.get("ReservarMargemResponse") : retJornada;
    }

    private static JsonNode resultado(JsonNode retJornada) {
        JsonNode envelope = envelope(retJornada);
        return envelope.has("ReservarMargemResult") ? envelope.get("ReservarMargemResult") : envelope;
    }

    private static Set<String> nomes(JsonNode no) {
        Set<String> nomes = new HashSet<>();
        no.properties().forEach(campo -> nomes.add(campo.getKey()));
        return nomes;
    }
}
