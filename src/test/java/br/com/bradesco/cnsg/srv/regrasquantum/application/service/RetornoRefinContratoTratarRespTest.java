package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.DocumentoConversorJacksonAdapter;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.ItgErrorMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.ItgQuantumAdapter;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.ItgQuantumFeign;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.enumarator.HistoricoEstadoJornadaEnum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.MensagemRetornoAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes.Operacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.RespostaQuantumPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import com.fasterxml.jackson.annotation.JsonInclude;
import feign.FeignException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

class RetornoRefinContratoTratarRespTest {
    private static final String PROTOCOLO = "P-REFIN-1";
    private static final JsonMapper MAPPER_APLICACAO = JsonMapper.builder()
        .changeDefaultPropertyInclusion(incl -> JsonInclude.Value.construct(
            JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
        .build();
    private static final JsonMapper MAPPER_PADRAO = JsonMapper.builder().build();

    private static final String REQUISICAO = """
        {"codConvenio":"000741","produto":"PUBLICO","jornada":"REFIN","codProtocolo":"%s",
         "dadosNegocio":{"nrContrato":"NOVO1","nrCpf":"44400000000","cdMatricula":"10",
          "contratosRefinanciados":[{"nrContrato":"A1"},{"nrContrato":"B1"}]}}
        """.formatted(PROTOCOLO);

    private static final String RESPOSTA_ITG = """
        {"RefinanciamentoResponse":{"RefinanciamentoResult":{"CodigoRetorno":"SU00001","IsSuccess":true,
         "Mensagem":"Operação realizada com sucesso.","NroTEC":2936260000179,"Servidor":null}}}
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
            null, 0, "PUBLICO", "REFIN",
            List.of(new HistoricoStatusModel(LocalDateTime.now(),
                HistoricoEstadoJornadaEnum.INICIO_PROCESSO.estado(), null))));
        when(itg.consultarOperacoes(any(), any(), any(), any())).thenReturn(new ResultadoConsultaOperacoes(
            "00", true, "ok", List.of(
                new Operacao("A1", new BigDecimal("44400000000"), "10", "R", new BigDecimal("111.00")),
                new Operacao("B1", new BigDecimal("44400000000"), "10", "I", new BigDecimal("222")))));
    }

    @Test
    void devePublicarRetornoDoItgSemAlteracaoNoFormatoEsperadoPeloTratarResp() {
        when(itg.refinanciar(any())).thenReturn(MAPPER_APLICACAO.readTree(RESPOSTA_ITG));

        service.refinanciar(MAPPER_APLICACAO.readValue(REQUISICAO, MensagemRefin.class));

        JsonNode publicada = mensagemPublicada();
        assertEquals(PROTOCOLO, publicada.get("codProtocolo").asString());
        assertEquals(MAPPER_PADRAO.readTree(RESPOSTA_ITG), publicada.get("retJornada"));
    }

    @Test
    void deveGravarNoMongoUmaUnicaVezOBlocoPublicadoEOResumoComContratosRenovados() {
        when(itg.refinanciar(any())).thenReturn(MAPPER_APLICACAO.readTree(RESPOSTA_ITG));

        service.refinanciar(MAPPER_APLICACAO.readValue(REQUISICAO, MensagemRefin.class));

        JornadaConsignadoModel gravada = jornadaGravada();
        assertSame(requisicaoGravadaPeloPub, gravada.sContdRquisJornd());
        assertEquals(mensagemPublicada().get("retJornada"), comoArvore(gravada.sContdTransPrincRespt()));
        assertEquals("SU00001", gravada.cRetorJornd());
        assertEquals(HistoricoEstadoJornadaEnum.FIM_PROCESSO.estado(), gravada.aHistEstJornd().getLast().rEstJornd());

        JsonNode respostaApi = comoArvore(gravada.sContdResptJornd());
        assertEquals("REFIN", respostaApi.get("operacao").asString());
        assertEquals("NOVO1", respostaApi.get("nrContrato").asString());
        assertEquals("2936260000179", respostaApi.get("seqContrato").asString());
        assertEquals("SU00001", respostaApi.get("cdRetCode").asString());
        assertEquals(PROTOCOLO, respostaApi.get("codProtocolo").asString());
        assertEquals(MAPPER_PADRAO.readTree("[{\"nrContrato\":\"A1\",\"nroTec\":\"111\"}]"),
            respostaApi.get("contratosRenovados"));
    }

    @Test
    void devePublicarFalhaDoItgComoRespostaSemSucessoNoEnvelopeDeRefinanciamento() {
        FeignException falha = mock(FeignException.class);
        when(falha.status()).thenReturn(503);
        when(itg.refinanciar(any())).thenThrow(falha);

        service.refinanciar(MAPPER_APLICACAO.readValue(REQUISICAO, MensagemRefin.class));

        JsonNode retJornada = mensagemPublicada().get("retJornada");
        JsonNode resultado = retJornada.get("RefinanciamentoResponse").get("RefinanciamentoResult");
        assertEquals("ERR_CONSULTA_ITG", resultado.get("CodigoRetorno").asString());
        assertFalse(resultado.get("IsSuccess").asBoolean());
        var historico = ArgumentCaptor.forClass(HistoricoStatusModel.class);
        verify(mongo, times(2)).adicionarHistorico(any(), historico.capture());
        verify(mongo, never()).persistirDadosConsulta(any());
        assertTrue(historico.getValue().rErroJornd().contains("ERR_CONSULTA_ITG"));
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
}
