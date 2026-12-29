package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.DocumentoConversorJacksonAdapter;
import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.lib.model.RetentativaModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.enumarator.HistoricoEstadoJornadaEnum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.JornadaInvalidaException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ContratoRenovado;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JornadaProcessamentoServiceTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Mock
    private MongoRepositoryPort mongoRepository;

    private JornadaProcessamentoService service;

    @BeforeEach
    void setUp() {
        service = new JornadaProcessamentoService(Optional.of(mongoRepository),
            new DocumentoConversorJacksonAdapter(JsonMapper.builder().build()));
    }

    @Test
    void shouldNotControlJourneyWhenProtocolIsMissing() {
        var semProtocolo = new MensagemAverbacao("1009", "PUBLICO", "NOVO", " ", request().dadosNegocio());

        var contexto = service.iniciar("AVERBAR", semProtocolo);

        assertFalse(contexto.controleAtivo());
        assertNull(contexto.jornada());
        verifyNoInteractions(mongoRepository);
    }

    @Test
    void shouldApplyFallbackValuesWhenRecordedJourneyHasNullFields() {
        var semProdutoJornada = new MensagemAverbacao("1009", " ", " ", "P1", request().dadosNegocio());
        var existente = new JornadaConsignadoModel(
            null, Map.of("codProtocolo", "P1"), null, null, null, null, "P1",
            null, null, null, null, null);
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(existente);

        var contexto = service.iniciar("AVERBAR", semProdutoJornada);

        verify(mongoRepository).adicionarHistorico(isNull(), any());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
        JornadaConsignadoModel atualizada = contexto.jornada();
        assertEquals(Map.of(), atualizada.sContdResptJornd());
        assertEquals(Map.of(), atualizada.sContdTransPrincRespt());
        assertEquals("", atualizada.cRetorJornd());
        assertEquals(0, atualizada.sTentvJornd().qTentvRstteJornd());
        assertEquals(0, atualizada.nPriorJornd());
        assertEquals("CONSIGNADO", atualizada.iProdtTrans());
        assertEquals("AVERBAR", atualizada.iJorndTrans());
        assertEquals(1, atualizada.aHistEstJornd().size());
    }
    @Test
    void shouldStartAverbacaoPreservingRequestRecordedByPub() {
        var requisicaoPub = Map.of("codProtocolo", "P1", "codConvenio", "1009",
            "dadosNegocio", Map.of("cdMatricula", "000123", "codConvenioExt", "EXT1"));
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(requisicaoPub));

        var contexto = service.iniciar("AVERBAR", request());

        assertTrue(contexto.controleAtivo());
        verify(mongoRepository).adicionarHistorico(eq(contexto.jornada().id()), any());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
        verify(mongoRepository, never()).inserirJornada(any());
        assertSame(requisicaoPub, contexto.jornada().sContdRquisJornd());
        assertEquals(0, contexto.jornada().sTentvJornd().qTentvRstteJornd());
        assertNotNull(contexto.jornada().sTentvJornd().dProxTentvJornd());
        assertEquals(HistoricoEstadoJornadaEnum.EM_PROCESSO.estado(),
            contexto.jornada().aHistEstJornd().getLast().rEstJornd());
    }

    @Test
    void shouldRejectAverbacaoWhenJourneyWasNotRecordedByPub() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(null);

        var erro = assertThrows(JornadaInvalidaException.class, () -> service.iniciar("AVERBAR", request()));

        assertEquals(JornadaInvalidaException.CODIGO, erro.getErrorCode());
        verify(mongoRepository, never()).inserirJornada(any());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
    }

    @Test
    void shouldRejectAverbacaoWhenRecordedRequestIsEmpty() {
        for (Object vazio : new Object[] {null, Map.of(), " "}) {
            when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(vazio));

            assertThrows(JornadaInvalidaException.class, () -> service.iniciar("AVERBAR", request()));
        }
        verify(mongoRepository, never()).inserirJornada(any());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
    }

    @Test
    void shouldAcceptUnknownRecordedRequestTypeWhenStartingAverbacao() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(123));

        var contexto = service.iniciar("AVERBAR", request());

        assertTrue(contexto.controleAtivo());
        verify(mongoRepository).adicionarHistorico(eq(contexto.jornada().id()), any());
    }

    @Test
    void shouldSetMissingNextAttemptDateWhenReprocessingAverbacao() {
        var existente = new JornadaConsignadoModel(
            new ObjectId(),
            Map.of("codProtocolo", "P1"),
            Map.of(),
            Map.of(),
            "",
            "",
            "P1",
            new RetentativaModel(3, null),
            0,
            "PUBLICO",
            "NOVO",
            List.of(historico(HistoricoEstadoJornadaEnum.INICIO_PROCESSO.estado(), null)));
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(existente);

        var contexto = service.iniciar("AVERBAR", request());

        assertEquals(3, contexto.jornada().sTentvJornd().qTentvRstteJornd());
        assertNotNull(contexto.jornada().sTentvJornd().dProxTentvJornd());
    }

    @Test
    void shouldKeepExistingAttemptDateWhenRetryCountIsMissingInAverbacao() {
        LocalDateTime dataJaDefinida = LocalDateTime.now().minusMinutes(5);
        var existente = new JornadaConsignadoModel(
            new ObjectId(),
            Map.of("codProtocolo", "P1"),
            Map.of(),
            Map.of(),
            "",
            "",
            "P1",
            new RetentativaModel(null, dataJaDefinida),
            0,
            "PUBLICO",
            "NOVO",
            List.of(historico(HistoricoEstadoJornadaEnum.INICIO_PROCESSO.estado(), null)));
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(existente);

        var contexto = service.iniciar("AVERBAR", request());

        assertEquals(0, contexto.jornada().sTentvJornd().qTentvRstteJornd());
        assertEquals(dataJaDefinida, contexto.jornada().sTentvJornd().dProxTentvJornd());
    }

    @Test
    void shouldReprocessFinalizedAverbacaoKeepingAttemptsAndIgnoringPreviousItgResponse() {
        var existente = jornada(List.of(historico(HistoricoEstadoJornadaEnum.FIM_PROCESSO.estado(), null)),
            Map.of("respostaItg", Map.of("cdRetCode", "SU00002")));
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(existente);

        var contexto = service.iniciar("AVERBAR", request());

        verify(mongoRepository).adicionarHistorico(eq(existente.id()), any());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
        assertSame(existente.sTentvJornd(), contexto.jornada().sTentvJornd());
        assertSame(existente.sContdRquisJornd(), contexto.jornada().sContdRquisJornd());
    }

    @Test
    void shouldNotControlAverbacaoWithoutMongo() {
        var semMongo = new JornadaProcessamentoService(Optional.empty(),
            new DocumentoConversorJacksonAdapter(JSON));

        var contexto = semMongo.iniciar("AVERBAR", request());
        semMongo.registrarRetornoAverbacao(contexto, RespostaAverbadora.erro("E", "M"));

        assertFalse(contexto.controleAtivo());
        verifyNoInteractions(mongoRepository);
    }

    @Test
    void shouldRecordAverbacaoReturnInSingleWriteBeforePublishing() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(Map.of("codProtocolo", "P1")));
        var contexto = service.iniciar("AVERBAR", request());
        clearInvocations(mongoRepository);
        var resposta = RespostaAverbadora.de(new RespostaAverbadora.Resultado(
            "IN00236", true, "Reserva efetuada", new BigDecimal("2936260000179"), null));

        service.registrarRetornoAverbacao(contexto, resposta);

        var captor = ArgumentCaptor.forClass(JornadaConsignadoModel.class);
        verify(mongoRepository, times(1)).persistirDadosConsulta(captor.capture());
        verifyNoMoreInteractions(mongoRepository);
        JornadaConsignadoModel gravada = captor.getValue();
        assertEquals(contexto.jornada().sContdRquisJornd(), gravada.sContdRquisJornd());
        assertSame(contexto.jornada().sTentvJornd(), gravada.sTentvJornd());
        assertEquals("IN00236", gravada.cRetorJornd());
        assertEquals("Reserva efetuada", gravada.rRetorJornd());
        assertEquals(HistoricoEstadoJornadaEnum.FIM_PROCESSO.estado(), gravada.aHistEstJornd().getLast().rEstJornd());

        Map<?, ?> retornoApi = (Map<?, ?>) gravada.sContdResptJornd();
        assertEquals("AVERBACAO", retornoApi.get("operacao"));
        assertEquals("C1", retornoApi.get("nrContrato"));
        assertEquals("2936260000179", retornoApi.get("seqContrato"));
        assertNotNull(retornoApi.get("dtOperacao"));
        assertEquals("IN00236", retornoApi.get("cdRetCode"));
        assertEquals("Reserva efetuada", retornoApi.get("dsRetCode"));
        assertEquals(List.of(), retornoApi.get("contratosRenovados"));
        assertEquals("P1", retornoApi.get("codProtocolo"));

        Map<?, ?> resultado = resultadoGravado(gravada);
        assertEquals(2936260000179L, resultado.get("NroTEC"));
        assertEquals(Boolean.TRUE, resultado.get("IsSuccess"));
        assertTrue(resultado.containsKey("Servidor"));
        assertNull(resultado.get("Servidor"));
    }

    @Test
    void shouldRecordAverbacaoFailureOnlyInHistory() {
        var anterior = jornada(List.of(historico("FIM_PROCESSO", null)), Map.of("cdRetCode", "SU00001"));
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(anterior);
        var contexto = service.iniciar("AVERBAR", request());
        clearInvocations(mongoRepository);

        service.registrarRetornoAverbacao(contexto, RespostaAverbadora.erro("ERR_CONSULTA_ITG", "ITG fora"));

        var captor = ArgumentCaptor.forClass(HistoricoStatusModel.class);
        verify(mongoRepository).adicionarHistorico(eq(anterior.id()), captor.capture());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
        assertEquals("EM_PROCESSO", captor.getValue().rEstJornd());
        assertEquals("codigo=ERR_CONSULTA_ITG; mensagem=ITG fora", captor.getValue().rErroJornd());
    }

    @Test
    void shouldRecordMissingSuccessFlagAndMissingResultOnlyInHistory() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(Map.of("codProtocolo", "P1")));
        var contexto = service.iniciar("AVERBAR", request());
        clearInvocations(mongoRepository);

        service.registrarRetornoAverbacao(contexto,
            RespostaAverbadora.de(new RespostaAverbadora.Resultado("E", null, "indefinido", null, null)));
        service.registrarRetornoAverbacao(contexto, RespostaAverbadora.de(null));

        var captor = ArgumentCaptor.forClass(HistoricoStatusModel.class);
        verify(mongoRepository, times(2)).adicionarHistorico(eq(contexto.jornada().id()), captor.capture());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
        assertTrue(captor.getAllValues().stream().allMatch(item -> "EM_PROCESSO".equals(item.rEstJornd())));
        assertTrue(captor.getAllValues().getFirst().rErroJornd().contains("IsSuccess ausente"));
        assertEquals("Resposta sem resultado valido", captor.getAllValues().getLast().rErroJornd());
    }

    @Test
    void shouldRecordUnexpectedFailureOnlyInHistory() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(Map.of("codProtocolo", "P1")));
        var contexto = service.iniciar("AVERBAR", request());
        clearInvocations(mongoRepository);

        service.registrarFalha(contexto, new IllegalStateException("falha"));

        var captor = ArgumentCaptor.forClass(HistoricoStatusModel.class);
        verify(mongoRepository).adicionarHistorico(eq(contexto.jornada().id()), captor.capture());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
        assertEquals("EM_PROCESSO", captor.getValue().rEstJornd());
        assertEquals("IllegalStateException: falha", captor.getValue().rErroJornd());
    }

    @Test
    void shouldStartRefinPreservingRequestRecordedByPub() {
        var requisicaoPub = Map.of("codProtocolo", "P1", "jornada", "REFIN",
            "dadosNegocio", Map.of("nrContrato", "C1", "cdMatricula", "000123"));
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(requisicaoPub));

        var contexto = service.iniciar("REFIN", requestRefin());

        assertTrue(contexto.controleAtivo());
        assertEquals("REFIN", contexto.operacao());
        verify(mongoRepository).adicionarHistorico(eq(contexto.jornada().id()), any());
        verify(mongoRepository, never()).inserirJornada(any());
        assertSame(requisicaoPub, contexto.jornada().sContdRquisJornd());
        assertEquals(HistoricoEstadoJornadaEnum.EM_PROCESSO.estado(),
            contexto.jornada().aHistEstJornd().getLast().rEstJornd());
    }

    @Test
    void shouldRejectRefinWhenJourneyIsMissingOrHasEmptyRequest() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(null);
        assertThrows(JornadaInvalidaException.class, () -> service.iniciar("REFIN", requestRefin()));

        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(Map.of()));
        assertThrows(JornadaInvalidaException.class, () -> service.iniciar("REFIN", requestRefin()));

        verify(mongoRepository, never()).persistirDadosConsulta(any());
        verify(mongoRepository, never()).inserirJornada(any());
    }

    @Test
    void shouldRecordRefinReturnInSingleWriteWithRenewedContractsAsObjects() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(Map.of("codProtocolo", "P1")));
        var contexto = service.iniciar("REFIN", requestRefin());
        clearInvocations(mongoRepository);
        var resposta = RespostaAverbadora.de(RespostaAverbadora.Envelope.REFINANCIAMENTO,
            new RespostaAverbadora.Resultado("IN00236", true, "Refin efetuado", new BigDecimal("2936260000179"), null));
        var resultado = new ResultadoRefin(resposta, List.of(new ContratoRenovado("C0", "1")), null, null, null);

        service.registrarRetornoRefin(contexto, resultado);

        var captor = ArgumentCaptor.forClass(JornadaConsignadoModel.class);
        verify(mongoRepository, times(1)).persistirDadosConsulta(captor.capture());
        verifyNoMoreInteractions(mongoRepository);
        JornadaConsignadoModel gravada = captor.getValue();
        assertEquals("IN00236", gravada.cRetorJornd());
        assertEquals("Refin efetuado", gravada.rRetorJornd());
        assertEquals(HistoricoEstadoJornadaEnum.FIM_PROCESSO.estado(), gravada.aHistEstJornd().getLast().rEstJornd());

        Map<?, ?> retornoApi = (Map<?, ?>) gravada.sContdResptJornd();
        assertEquals("REFIN", retornoApi.get("operacao"));
        assertEquals("C1", retornoApi.get("nrContrato"));
        assertEquals("2936260000179", retornoApi.get("seqContrato"));
        assertEquals("IN00236", retornoApi.get("cdRetCode"));
        assertEquals(List.of(Map.of("nrContrato", "C0", "nroTec", "1")), retornoApi.get("contratosRenovados"));
        assertEquals("P1", retornoApi.get("codProtocolo"));

        Map<?, ?> transacao = (Map<?, ?>) gravada.sContdTransPrincRespt();
        Map<?, ?> envelope = (Map<?, ?>) transacao.get("RefinanciamentoResponse");
        Map<?, ?> resultadoGravado = (Map<?, ?>) envelope.get("RefinanciamentoResult");
        assertEquals("IN00236", resultadoGravado.get("CodigoRetorno"));
        assertEquals(Boolean.TRUE, resultadoGravado.get("IsSuccess"));
    }

    @Test
    void shouldRecordRefinDenialOnlyInHistory() {
        when(mongoRepository.buscarPorProtocolo("P1")).thenReturn(jornadaDoPub(Map.of("codProtocolo", "P1")));
        var contexto = service.iniciar("REFIN", requestRefin());
        clearInvocations(mongoRepository);

        service.registrarRetornoRefin(contexto, ResultadoRefin.erro("NEGADO_REFIN", "Nenhum contrato elegivel"));

        var captor = ArgumentCaptor.forClass(HistoricoStatusModel.class);
        verify(mongoRepository).adicionarHistorico(eq(contexto.jornada().id()), captor.capture());
        verify(mongoRepository, never()).persistirDadosConsulta(any());
        assertEquals("EM_PROCESSO", captor.getValue().rEstJornd());
        assertEquals("codigo=NEGADO_REFIN; mensagem=Nenhum contrato elegivel", captor.getValue().rErroJornd());
    }

    @Test
    void shouldNotRecordRefinReturnWithoutJourneyControl() {
        var semMongo = new JornadaProcessamentoService(Optional.empty(),
            new DocumentoConversorJacksonAdapter(JSON));

        var contexto = semMongo.iniciar("REFIN", requestRefin());
        semMongo.registrarRetornoRefin(contexto, ResultadoRefin.erro("E", "M"));

        assertFalse(contexto.controleAtivo());
        verifyNoInteractions(mongoRepository);
    }

    private static MensagemAverbacao request() {
        return JSON.readValue("""
            {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1",
             "dadosNegocio":{"nrContrato":"C1","nrCpf":"01234567890"}}
            """, MensagemAverbacao.class);
    }

    private static MensagemRefin requestRefin() {
        return JSON.readValue("""
            {"codConvenio":"1009","produto":"PUBLICO","jornada":"REFIN","codProtocolo":"P1",
             "dadosNegocio":{"nrContrato":"C1","nrCpf":"01234567890","cdMatricula":"000123"}}
            """, MensagemRefin.class);
    }

    private static JornadaConsignadoModel jornada(List<HistoricoStatusModel> historico, Object respostaJornada) {
        return new JornadaConsignadoModel(
            new ObjectId(),
            Map.of("codProtocolo", "P1"),
            respostaJornada,
            Map.of(),
            "",
            "",
            "P1",
            new RetentativaModel(1, LocalDateTime.now().minusMinutes(1)),
            0,
            "PUBLICO",
            "NOVO",
            historico);
    }

    private static JornadaConsignadoModel jornadaDoPub(Object requisicao) {
        return new JornadaConsignadoModel(
            new ObjectId(),
            requisicao,
            Map.of(),
            Map.of(),
            "",
            "",
            "P1",
            null,
            0,
            "PUBLICO",
            "NOVO",
            List.of(historico(HistoricoEstadoJornadaEnum.INICIO_PROCESSO.estado(), null)));
    }

    private static Map<?, ?> resultadoGravado(JornadaConsignadoModel jornada) {
        Map<?, ?> transacao = (Map<?, ?>) jornada.sContdTransPrincRespt();
        Map<?, ?> envelope = (Map<?, ?>) transacao.get("ReservarMargemResponse");
        return (Map<?, ?>) envelope.get("ReservarMargemResult");
    }

    private static HistoricoStatusModel historico(String estado, String erro) {
        return new HistoricoStatusModel(LocalDateTime.now().minusMinutes(2), estado, erro);
    }
}
