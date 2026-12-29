package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.DocumentoConversorJacksonAdapter;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ItgQuantumException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.JornadaInvalidaException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.MensagemRetornoAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.ItgQuantumPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.RespostaQuantumPort;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProcessarQuantumServiceTest {
    private static final RespostaAverbadora SUCESSO = RespostaAverbadora.de(new RespostaAverbadora.Resultado(
        "IN00236", true, "Reserva efetuada", new BigDecimal("2936260000179"), null));
    private static final RespostaAverbadora SUCESSO_REFIN = RespostaAverbadora.de(
        RespostaAverbadora.Envelope.REFINANCIAMENTO,
        new RespostaAverbadora.Resultado("SU00001", true, "Refinanciamento efetuado", new BigDecimal("999"), null));
    private final ItgQuantumPort itg = mock(ItgQuantumPort.class);
    private final RespostaQuantumPort producer = mock(RespostaQuantumPort.class);
    private final JornadaProcessamentoService jornada =
        new JornadaProcessamentoService(Optional.empty(),
            new DocumentoConversorJacksonAdapter(JsonMapper.builder().build()));
    private final ProcessarQuantumService service =
        new ProcessarQuantumService(new AverbacaoService(itg), new RefinService(itg), producer, jornada);
    private final MensagemAverbacao averbacao = JsonMapper.builder().build().readValue("""
        {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1",
         "dadosNegocio":{"nrContrato":"C1","nrCpf":"01234567890",
         "cnpjConvenio":"042498600000171","codConvenioExt":"1009"}}
        """, MensagemAverbacao.class);
    private final MensagemRefin refin = JsonMapper.builder().build().readValue("""
        {"codConvenio":"1009","produto":"PUBLICO","jornada":"REFIN","codProtocolo":"P2",
         "dadosNegocio":{"nrContrato":"C2","nrCpf":"123","cdMatricula":"M","contratosRefinanciados":[{"nrContrato":"C0"}]}}
        """, MensagemRefin.class);

    @Test
    void shouldPublishAverbadoraResponseUnchangedWithProtocol() {
        when(itg.averbar(averbacao)).thenReturn(SUCESSO);

        service.averbar(averbacao);

        verify(itg).averbar(same(averbacao));
        var mensagem = published();
        assertEquals("P1", mensagem.codProtocolo());
        assertSame(SUCESSO, mensagem.retJornada());
        var json = JsonMapper.builder().build().valueToTree(mensagem);
        assertTrue(json.get("retJornada").get("ReservarMargemResponse").has("ReservarMargemResult"));
    }

    @Test
    void shouldPersistAverbacaoReturnBeforePublishingAsLastStep() {
        var jornadaMock = mock(JornadaProcessamentoService.class);
        var svc = new ProcessarQuantumService(new AverbacaoService(itg), new RefinService(itg),
            producer, jornadaMock);
        var contexto = JornadaProcessamentoService.ContextoJornada.semControle("AVERBAR", averbacao);
        when(jornadaMock.iniciar("AVERBAR", averbacao)).thenReturn(contexto);
        when(itg.averbar(any())).thenReturn(SUCESSO);

        svc.averbar(averbacao);

        var ordem = inOrder(jornadaMock, itg, producer);
        ordem.verify(jornadaMock).iniciar("AVERBAR", averbacao);
        ordem.verify(itg).averbar(any());
        ordem.verify(jornadaMock).registrarRetornoAverbacao(contexto, SUCESSO);
        ordem.verify(producer).enviarRetornoAverbacao(new MensagemRetornoAverbacao("P1", SUCESSO));
        ordem.verifyNoMoreInteractions();
    }

    @Test
    void shouldPublishRefinAverbadoraResponseUnchangedWithProtocol() {
        mockConsultaElegivel();
        when(itg.refinanciar(refin, List.of(BigDecimal.ONE))).thenReturn(SUCESSO_REFIN);

        service.refinanciar(refin);

        var mensagem = published();
        assertEquals("P2", mensagem.codProtocolo());
        assertSame(SUCESSO_REFIN, mensagem.retJornada());
        var json = JsonMapper.builder().build().valueToTree(mensagem);
        assertEquals("SU00001", json.get("retJornada").get("RefinanciamentoResponse")
            .get("RefinanciamentoResult").get("CodigoRetorno").asString());
    }

    @Test
    void shouldPersistRefinReturnOnceBeforePublishingAsLastStep() {
        var refinMock = mock(RefinService.class);
        var jornadaMock = mock(JornadaProcessamentoService.class);
        var svc = new ProcessarQuantumService(mock(AverbacaoService.class), refinMock, producer, jornadaMock);
        var contexto = JornadaProcessamentoService.ContextoJornada.semControle("REFIN", refin);
        var resultado = new ResultadoRefin(SUCESSO_REFIN, List.of(), null, null, null);
        when(jornadaMock.iniciar("REFIN", refin)).thenReturn(contexto);
        when(refinMock.refinanciar(refin)).thenReturn(resultado);

        svc.refinanciar(refin);

        var ordem = inOrder(jornadaMock, refinMock, producer);
        ordem.verify(jornadaMock).iniciar("REFIN", refin);
        ordem.verify(refinMock).refinanciar(refin);
        ordem.verify(jornadaMock).registrarRetornoRefin(contexto, resultado);
        ordem.verify(producer).enviarRetornoAverbacao(new MensagemRetornoAverbacao("P2", SUCESSO_REFIN));
        ordem.verifyNoMoreInteractions();
    }

    @Test
    void shouldNotProcessWhenProtocolIsNullOrBlank() {
        for (String protocolo : new String[] {null, "", "   "}) {
            var semProtocolo = new MensagemAverbacao("1009", averbacao.produto(), averbacao.jornada(), protocolo,
                averbacao.dadosNegocio());
            service.averbar(semProtocolo);
            var refinSemProtocolo = new MensagemRefin("1009", "PUBLICO", "REFIN", protocolo, refin.dadosNegocio());
            service.refinanciar(refinSemProtocolo);
        }
        verifyNoInteractions(itg);
        verifyNoInteractions(producer);
    }

    @Test
    void shouldPublishRefinValidationFailureAsUnsuccessfulResponseWithoutCallingItg() {
        var invalid = new MensagemRefin("1009", "PUBLICO", "REFIN", "P2", null);

        service.refinanciar(invalid);

        verifyNoInteractions(itg);
        var retorno = published().retJornada();
        assertEquals(RespostaAverbadora.erro(RespostaAverbadora.Envelope.REFINANCIAMENTO, "E0001",
            "Informe convenio, CPF, matricula e contratosRefinanciados/contratosRenovados com nrContrato"), retorno);
    }

    @Test
    void shouldRejectNullRequests() {
        assertThrows(BusinessException.class, () -> service.averbar(null));
        assertThrows(BusinessException.class, () -> service.refinanciar(null));
        verifyNoInteractions(itg);
        verifyNoInteractions(producer);
    }

    @Test
    void shouldPublishItgFailureAsUnsuccessfulResponseWithoutRetrying() {
        var failure = new ItgQuantumException("ERR_CONSULTA_ITG", "ITG retornou HTTP 503", null);
        when(itg.averbar(averbacao)).thenThrow(failure);

        service.averbar(averbacao);

        verify(itg, times(1)).averbar(averbacao);
        assertEquals(RespostaAverbadora.erro("ERR_CONSULTA_ITG", "ITG retornou HTTP 503"),
            published().retJornada());
    }

    @Test
    void shouldPublishRefinItgFailureAsUnsuccessfulResponseWithoutRetrying() {
        mockConsultaElegivel();
        var failure = new ItgQuantumException("E0022", "Negado pelo ITG", null);
        when(itg.refinanciar(refin, List.of(BigDecimal.ONE))).thenThrow(failure);

        service.refinanciar(refin);

        verify(itg, times(1)).refinanciar(refin, List.of(BigDecimal.ONE));
        assertEquals(RespostaAverbadora.erro(RespostaAverbadora.Envelope.REFINANCIAMENTO, "E0022", "Negado pelo ITG"),
            published().retJornada());
    }

    @Test
    void shouldPublishValidationFailureAsUnsuccessfulResponseWithoutCallingItg() {
        var semDados = new MensagemAverbacao("1009", "PUBLICO", "NOVO", "P1", null);

        service.averbar(semDados);

        verifyNoInteractions(itg);
        var resultado = published().retJornada().resultado();
        assertEquals("E0001", resultado.codigoRetorno());
        assertFalse(resultado.sucesso());
    }

    @Test
    void shouldPropagateJourneyPersistenceFailureBeforeCallingItg() {
        var jornadaMock = mock(JornadaProcessamentoService.class);
        var failure = new IllegalStateException("Mongo indisponivel");
        var serviceWithJourney = new ProcessarQuantumService(
            new AverbacaoService(itg), new RefinService(itg), producer, jornadaMock);
        when(jornadaMock.iniciar("AVERBAR", averbacao)).thenThrow(failure);

        assertSame(failure, assertThrows(IllegalStateException.class, () -> serviceWithJourney.averbar(averbacao)));

        verify(jornadaMock).iniciar("AVERBAR", averbacao);
        verifyNoMoreInteractions(jornadaMock);
        verifyNoInteractions(itg, producer);
    }

    @Test
    void shouldPropagateInvalidJourneyWithoutCallingItgOrPublishing() {
        var jornadaMock = mock(JornadaProcessamentoService.class);
        var invalida = new JornadaInvalidaException("Protocolo P1: jornada nao encontrada");
        var serviceWithJourney = new ProcessarQuantumService(
            new AverbacaoService(itg), new RefinService(itg), producer, jornadaMock);
        when(jornadaMock.iniciar("AVERBAR", averbacao)).thenThrow(invalida);
        when(jornadaMock.iniciar("REFIN", refin)).thenThrow(invalida);

        assertSame(invalida, assertThrows(JornadaInvalidaException.class,
            () -> serviceWithJourney.averbar(averbacao)));
        assertSame(invalida, assertThrows(JornadaInvalidaException.class,
            () -> serviceWithJourney.refinanciar(refin)));

        verify(jornadaMock).iniciar("AVERBAR", averbacao);
        verify(jornadaMock).iniciar("REFIN", refin);
        verifyNoMoreInteractions(jornadaMock);
        verifyNoInteractions(itg, producer);
    }

    @Test
    void shouldNotPublishWhenAverbacaoReturnCannotBePersisted() {
        var jornadaMock = mock(JornadaProcessamentoService.class);
        var serviceWithJourney = new ProcessarQuantumService(
            new AverbacaoService(itg), new RefinService(itg), producer, jornadaMock);
        var contexto = JornadaProcessamentoService.ContextoJornada.semControle("AVERBAR", averbacao);
        when(jornadaMock.iniciar("AVERBAR", averbacao)).thenReturn(contexto);
        when(itg.averbar(averbacao)).thenReturn(SUCESSO);
        doThrow(new IllegalStateException("Mongo indisponivel"))
            .when(jornadaMock).registrarRetornoAverbacao(contexto, SUCESSO);

        assertThrows(IllegalStateException.class, () -> serviceWithJourney.averbar(averbacao));

        verifyNoInteractions(producer);
    }

    @Test
    void shouldNotPublishWhenRefinReturnCannotBePersisted() {
        var jornadaMock = mock(JornadaProcessamentoService.class);
        var serviceWithJourney = new ProcessarQuantumService(
            new AverbacaoService(itg), new RefinService(itg), producer, jornadaMock);
        var contexto = JornadaProcessamentoService.ContextoJornada.semControle("REFIN", refin);
        when(jornadaMock.iniciar("REFIN", refin)).thenReturn(contexto);
        mockConsultaElegivel();
        when(itg.refinanciar(refin, List.of(BigDecimal.ONE))).thenReturn(SUCESSO_REFIN);
        doThrow(new IllegalStateException("Mongo indisponivel"))
            .when(jornadaMock).registrarRetornoRefin(eq(contexto), any());

        assertThrows(IllegalStateException.class, () -> serviceWithJourney.refinanciar(refin));

        verifyNoInteractions(producer);
    }

    @Test
    void shouldPropagatePublicationFailureInsteadOfReportingSuccess() {
        when(itg.averbar(averbacao)).thenReturn(SUCESSO);
        doThrow(new IllegalStateException("SB indisponivel")).when(producer).enviarRetornoAverbacao(any());
        assertThrows(IllegalStateException.class, () -> service.averbar(averbacao));
        verify(producer, times(1)).enviarRetornoAverbacao(any());
    }

    @Test
    void shouldPropagateUnexpectedFailuresInsteadOfPublishingMisleadingItgError() {
        when(itg.averbar(averbacao)).thenThrow(new IllegalStateException("bug"));
        mockConsultaElegivel();
        when(itg.refinanciar(any(), any())).thenThrow(new IllegalStateException("bug"));
        assertThrows(IllegalStateException.class, () -> service.averbar(averbacao));
        assertThrows(IllegalStateException.class, () -> service.refinanciar(refin));
        verifyNoInteractions(producer);
    }

    @Test
    void shouldRecordUnexpectedAverbacaoFailureAndPropagateIt() {
        var jornadaMock = mock(JornadaProcessamentoService.class);
        var contexto = JornadaProcessamentoService.ContextoJornada.semControle("AVERBAR", averbacao);
        when(jornadaMock.iniciar("AVERBAR", averbacao)).thenReturn(contexto);
        var failure = new IllegalStateException("falha inesperada");
        when(itg.averbar(averbacao)).thenThrow(failure);
        var serviceWithJourney = new ProcessarQuantumService(
            new AverbacaoService(itg), new RefinService(itg), producer, jornadaMock);

        assertSame(failure, assertThrows(IllegalStateException.class, () -> serviceWithJourney.averbar(averbacao)));

        verify(jornadaMock).registrarFalha(contexto, failure);
        verify(jornadaMock, never()).registrarRetornoAverbacao(any(), any());
        verifyNoInteractions(producer);
    }

    @Test
    void shouldSerializeRequiredNullFieldsDespiteGlobalNonNullSetting() {
        var envelope = new MensagemRetornoAverbacao(null,
            RespostaAverbadora.erro(RespostaAverbadora.Envelope.REFINANCIAMENTO, "E", "M"));
        var mapper = JsonMapper.builder()
            .changeDefaultPropertyInclusion(inclusion -> JsonInclude.Value.construct(
                JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL)).build();
        String json = mapper.writeValueAsString(envelope);
        assertTrue(json.contains("\"codProtocolo\":null"));
        assertTrue(json.contains("\"retJornada\":"));
        assertTrue(json.contains("\"NroTEC\":null"));
        assertFalse(json.contains("\"respostaApi\""));
    }

    @Test
    void shouldPublishBothLocalRefinDenialsInAverbadoraFormat() {
        when(itg.consultarOperacoes(any())).thenReturn(null, new ResultadoConsultaOperacoes(true, null, List.of()));
        service.refinanciar(refin);
        service.refinanciar(refin);

        var captor = ArgumentCaptor.forClass(MensagemRetornoAverbacao.class);
        verify(producer, times(2)).enviarRetornoAverbacao(captor.capture());
        assertEquals("ERR_CONSULTA_OPERACOES", captor.getAllValues().get(0).retJornada().resultado().codigoRetorno());
        assertEquals("NEGADO_REFIN", captor.getAllValues().get(1).retJornada().resultado().codigoRetorno());
        assertFalse(captor.getAllValues().get(1).retJornada().resultado().sucesso());
        verify(itg, never()).refinanciar(any(), any());
    }

    private void mockConsultaElegivel() {
        var op = new ResultadoConsultaOperacoes.Operacao("C0", new BigDecimal("123"), "M", "1", BigDecimal.ONE);
        when(itg.consultarOperacoes(any())).thenReturn(new ResultadoConsultaOperacoes(true, null, List.of(op)));
    }

    private MensagemRetornoAverbacao published() {
        var captor = ArgumentCaptor.forClass(MensagemRetornoAverbacao.class);
        verify(producer).enviarRetornoAverbacao(captor.capture());
        return captor.getValue();
    }
}
