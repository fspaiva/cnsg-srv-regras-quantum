package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.ItgQuantumException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ContratoRefinanciado;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ContratoRenovado;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoContratoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes.Operacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.ItgQuantumPort;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RefinServiceTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String REQUEST = """
        {"codConvenio":"1009","codProtocolo":"P1","dadosNegocio":{"nrContrato":"NOVO","nrCpf":"0123","cdMatricula":"M",
        "contratosRefinanciados":[{"nrContrato":"A"},{"nrContrato":"B"}]}}
        """;
    private static final String LEGACY_REQUEST = """
        {"codConvenio":"1009","codProtocolo":"P1","dadosNegocio":{"nrContrato":"NOVO","nrCpf":"0123","cdMatricula":"M",
        "contratosRenovados":["A","B"]}}
        """;
    private static final Operacao A = op("A", "123", "M", " R ", "12345678901234567890123.00");
    private static final Operacao B = op("B", "123.0", "M", " P ", "20");
    private final ItgQuantumPort itg = mock(ItgQuantumPort.class);
    private final RefinService service = new RefinService(itg);

    @ParameterizedTest
    @ValueSource(strings = {"", ",\"nrsTecRefinanciar\":[999]", ",\"numerosTecRefinanciar\":[999]"})
    void shouldUseOnlyTecsFromQueryInRequestedOrder(String supplied) {
        var request = read(REQUEST.replace("\"M\",", "\"M\"" + supplied + ","));
        approveQuery(List.of(B, A));
        var tecs = List.of(A.nroTec(), B.nroTec());
        var result = respostaItg("OK", null);
        when(itg.refinanciar(request, tecs)).thenReturn(result);
        var response = service.refinanciar(request);
        assertEquals("OK", response.resultado().codigoRetorno());
        assertEquals(renovados(A, B), response.contratosRenovados());
        assertNull(response.mensagemGlobal());
        assertEquals(2, response.resultadosContratos().size());
        var order = inOrder(itg);
        order.verify(itg).consultarOperacoes(new ConsultaOperacoes("1009", "0123", "M", "P1"));
        order.verify(itg).refinanciar(request, tecs);
        order.verifyNoMoreInteractions();
    }

    @Test
    void shouldAcceptLegacyContratosRenovadosAsFallbackContractList() {
        var request = read(LEGACY_REQUEST);
        approveQuery(List.of(B, A));
        var tecs = List.of(A.nroTec(), B.nroTec());
        var result = respostaItg("OK", null);
        when(itg.refinanciar(request, tecs)).thenReturn(result);

        var response = service.refinanciar(request);

        assertEquals("OK", response.resultado().codigoRetorno());
        assertEquals(renovados(A, B), response.contratosRenovados());
        verify(itg).consultarOperacoes(new ConsultaOperacoes("1009", "0123", "M", "P1"));
        verify(itg).refinanciar(request, tecs);
    }

    @Test
    void shouldFallbackToLegacyContratosRenovadosWhenContratosRefinanciadosIsEmpty() {
        var request = read("""
            {"codConvenio":"1009","codProtocolo":"P1","dadosNegocio":{"nrContrato":"NOVO","nrCpf":"0123","cdMatricula":"M",
            "contratosRefinanciados":[],"contratosRenovados":["A"]}}
            """);
        approveQuery(List.of(A));
        var tecs = List.of(A.nroTec());
        var result = respostaItg("OK", null);
        when(itg.refinanciar(request, tecs)).thenReturn(result);

        var response = service.refinanciar(request);

        assertEquals("OK", response.resultado().codigoRetorno());
        assertEquals(renovados(A), response.contratosRenovados());
        verify(itg).consultarOperacoes(new ConsultaOperacoes("1009", "0123", "M", "P1"));
        verify(itg).refinanciar(request, tecs);
    }

    @Test
    void shouldAcceptLegacyContratosRenovadosObjectWithNrContratoArray() {
        var request = read("""
            {"codConvenio":"1009","codProtocolo":"P1","dadosNegocio":{"nrContrato":"NOVO","nrCpf":"0123","cdMatricula":"M",
            "contratosRenovados":{"nrContrato":["A","B"]}}}
            """);
        approveQuery(List.of(B, A));
        var tecs = List.of(A.nroTec(), B.nroTec());
        var result = respostaItg("OK", null);
        when(itg.refinanciar(request, tecs)).thenReturn(result);

        var response = service.refinanciar(request);

        assertEquals("OK", response.resultado().codigoRetorno());
        assertEquals(renovados(A, B), response.contratosRenovados());
        verify(itg).consultarOperacoes(new ConsultaOperacoes("1009", "0123", "M", "P1"));
        verify(itg).refinanciar(request, tecs);
    }

    static Stream<String> entradasInvalidas() {
        return Stream.of("null", "{}", REQUEST.replace("\"1009\"", "\" \""),
            REQUEST.replace("\"0123\"", "null"), REQUEST.replace("\"0123\"", "\"abc\""),
            REQUEST.replace("\"M\"", "\"\""), REQUEST.replace("[{\"nrContrato\":\"A\"},{\"nrContrato\":\"B\"}]", "[]"),
            REQUEST.replace("{\"nrContrato\":\"A\"}", "null"), REQUEST.replace("\"B\"", "\" \""),
            LEGACY_REQUEST.replace("\"B\"]", "\" \"]"), LEGACY_REQUEST.replace("\"A\",\"B\"", ""));
    }

    @ParameterizedTest
    @MethodSource("entradasInvalidas")
    void shouldValidateBeforeQuery(String json) {
        assertEquals("E0001", assertThrows(BusinessException.class, () -> service.refinanciar(read(json))).getErrorCode());
        verifyNoInteractions(itg);
    }

    static Stream<Arguments> recusas() {
        return Stream.of(
            Arguments.of(List.of(A, B, B), "consulta ambigua"),
            Arguments.of(List.of(A, op("B", null, "M", "1", "20")), "CPF ou matricula"),
            Arguments.of(List.of(A, op("B", "9", "M", "1", "20")), "CPF ou matricula"),
            Arguments.of(List.of(A, op("B", "123", null, "1", "20")), "CPF ou matricula"),
            Arguments.of(List.of(A, op("B", "123", "m", "1", "20")), "CPF ou matricula"),
            Arguments.of(List.of(A, op("B", "123", "M", null, "20")), "SituacaoOperacao"),
            Arguments.of(List.of(A, op("B", "123", "M", "Inativo", "20")), "SituacaoOperacao"),
            Arguments.of(List.of(A, op("B", "123", "M", "1", null)), "TEC ausente ou invalido"),
            Arguments.of(List.of(A, op("B", "123", "M", "1", "0")), "TEC ausente ou invalido"),
            Arguments.of(List.of(A, op("B", "123", "M", "1", "-1")), "TEC ausente ou invalido"),
            Arguments.of(List.of(A, op("B", "123", "M", "1", "1.5")), "TEC ausente ou invalido"),
            Arguments.of(List.of(A, op("B", "123", "M", "1", "12345678901234567890123")), "TEC compartilhado"),
            Arguments.of(Arrays.asList(null, A, op(null, "123", "M", "1", "20")), "contrato nao encontrado"));
    }

    @ParameterizedTest
    @MethodSource("recusas")
    void shouldDenyIneligibleContractWithoutDiscardingEligibleOnes(List<Operacao> rows, String motivo) {
        var selection = ElegibilidadeRefin.selecionar(
            List.of(contrato("A"), contrato("B")), new BigDecimal("123"), "M", rows);

        assertEquals(List.of(A.nroTec()), selection.tecs());
        assertTrue(selection.resultados().get(1).motivo().toLowerCase().contains(motivo.toLowerCase()));
    }

    @Test
    void shouldRejectDuplicateContractInInput() {
        approveQuery(List.of(A, B));
        var result = service.refinanciar(read(REQUEST.replace("\"B\"", "\"A\"")));
        assertEquals("NEGADO_REFIN", result.resultado().codigoRetorno());
        assertTrue(result.resultado().mensagem().contains("A: NEGADO (contrato duplicado"));
        verify(itg, never()).refinanciar(any(), any());
    }

    @Test
    void shouldNotRefinanceWhenNoContractIsEligible() {
        approveQuery(List.of());
        var result = service.refinanciar(read(REQUEST));

        assertEquals("NEGADO_REFIN", result.resultado().codigoRetorno());
        assertTrue(result.resultado().mensagem().contains("Contrato nao encontrado"));
        assertEquals("Contratos a serem refinanciados não encontrados na averbadora", result.mensagemGlobal());
        assertEquals(2, result.resultadosContratos().size());
        assertTrue(result.resultadosContratos().stream().allMatch(item -> "NEGADO".equals(item.resultado())));
        verify(itg, never()).refinanciar(any(), any());
    }

    @Test
    void shouldReturnIndividualDenialsWithoutGlobalMissingMessageWhenAllAreInactive() {
        approveQuery(List.of(op("A", "123", "M", "I", "10"), op("B", "123", "M", "I", "20")));

        var result = service.refinanciar(read(REQUEST));

        assertEquals("NEGADO_REFIN", result.resultado().codigoRetorno());
        assertNull(result.mensagemGlobal());
        assertEquals(2, result.resultadosContratos().size());
        assertTrue(result.resultadosContratos().stream().allMatch(item -> "NEGADO".equals(item.resultado())));
        verify(itg, never()).refinanciar(any(), any());
    }

    @Test
    void shouldTreatNullOperationListAsContractsNotFound() {
        when(itg.consultarOperacoes(any())).thenReturn(new ResultadoConsultaOperacoes(true, null, null));

        var result = service.refinanciar(read(REQUEST));

        assertEquals("Contratos a serem refinanciados não encontrados na averbadora", result.mensagemGlobal());
        assertEquals(2, result.resultadosContratos().size());
        verify(itg, never()).refinanciar(any(), any());
    }

    @Test
    void shouldSendEligibleContractsWhenBatchContainsIneligibleAndMissingContracts() {
        var request = read(REQUEST.replace("\"B\"}]}", "\"B\"},{\"nrContrato\":\"C\"}]}"));
        when(itg.consultarOperacoes(any())).thenReturn(new ResultadoConsultaOperacoes("00", true, "Consulta concluida",
            List.of(A, op("B", "123", "M", "I", "20"))));
        var response = respostaItg("Q00", "Retorno Quantum");
        when(itg.refinanciar(request, List.of(A.nroTec()))).thenReturn(response);

        var result = service.refinanciar(request);

        verify(itg).refinanciar(request, List.of(A.nroTec()));
        assertEquals("Q00", result.resultado().codigoRetorno());
        assertEquals("Retorno Quantum", result.resultado().mensagem());
        assertEquals(renovados(A), result.contratosRenovados());
        assertEquals("00", result.consultaOperacoes().codigoRetorno());
        assertTrue(result.consultaOperacoes().isSuccess());
        assertEquals("Consulta concluida", result.consultaOperacoes().mensagem());
        assertEquals("Contratos a serem refinanciados não encontrados na averbadora", result.mensagemGlobal());
        assertEquals(3, result.resultadosContratos().size());
        assertEquals("ELEGIVEL", result.resultadosContratos().get(0).resultado());
        assertEquals("NEGADO", result.resultadosContratos().get(1).resultado());
        assertEquals("NEGADO", result.resultadosContratos().get(2).resultado());
        String payload = JSON.writeValueAsString(result);
        assertTrue(payload.contains("\"codigoRetorno\":\"00\""));
        assertTrue(payload.contains("\"mensagemGlobal\":\"Contratos a serem refinanciados não encontrados na averbadora\""));
        assertFalse(payload.contains("nrCpf"));
    }

    @Test
    void shouldPropagateRefinExecutionFailureToBeConvertedByOrchestrator() {
        approveQuery(List.of(A, B));
        var failure = new ItgQuantumException("ERR_CONSULTA_ITG", "timeout", null);
        when(itg.refinanciar(any(), any())).thenThrow(failure);

        assertSame(failure, assertThrows(ItgQuantumException.class, () -> service.refinanciar(read(REQUEST))));
    }

    @Test
    void shouldKeepAverbadoraResponseUnchangedAndUseRefinanciamentoEnvelopeOnDenial() {
        approveQuery(List.of(A, B));
        var resposta = respostaItg("IN00236", "Refin efetuado");
        when(itg.refinanciar(any(), any())).thenReturn(resposta);

        assertSame(resposta, service.refinanciar(read(REQUEST)).resposta());

        approveQuery(List.of());
        var negado = service.refinanciar(read(REQUEST));
        assertTrue(negado.resposta().payload().has("RefinanciamentoResponse"));
        assertEquals(Boolean.FALSE, negado.resultado().sucesso());
        assertEquals(List.of(), negado.contratosRenovados());
    }
    @Test
    void shouldReturnOneFunctionalOutcomeForEveryRequestedContract() {
        var selection = ElegibilidadeRefin.selecionar(
            List.of(contrato("A"), contrato("B"), contrato("C")),
            new BigDecimal("123"), "M", List.of(A, op("B", "123", "M", "I", "20")));

        assertEquals(List.of(A.nroTec()), selection.tecs());
        assertEquals(3, selection.resultados().size());
        assertEquals(new ResultadoContratoRefin("A", A.nroTec(), "ELEGIVEL", null, " R "),
            selection.resultados().get(0));
        assertEquals(new ResultadoContratoRefin("B", new BigDecimal("20"), "NEGADO",
            "SituacaoOperacao nao elegivel", "I"), selection.resultados().get(1));
        assertEquals(new ResultadoContratoRefin("C", null, "NEGADO", "Contrato nao encontrado", null),
            selection.resultados().get(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"R", "P", "1"})
    void shouldAcceptOnlyConfirmedEligibleStatuses(String status) {
        var selection = ElegibilidadeRefin.selecionar(List.of(contrato("A")), new BigDecimal("123"),
            "M", List.of(op("A", "123", "M", status, "10")));

        assertEquals(List.of(new BigDecimal("10")), selection.tecs());
        assertEquals("ELEGIVEL", selection.resultados().getFirst().resultado());
    }

    @Test
    void shouldNotTreatUnknownStatusAsEligible() {
        var selection = ElegibilidadeRefin.selecionar(List.of(contrato("A")), new BigDecimal("123"),
            "M", List.of(op("A", "123", "M", "Ativo", "10")));

        assertTrue(selection.tecs().isEmpty());
        assertEquals("NEGADO", selection.resultados().getFirst().resultado());
    }

    @Test
    void shouldNotRequireProtocolForEligibility() {
        var request = read(REQUEST.replace("\"P1\"", "null"));
        approveQuery(List.of(A, B));
        service.refinanciar(request);
        verify(itg).refinanciar(request, List.of(A.nroTec(), B.nroTec()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "false", "missingFlag", "blankMessage"})
    void shouldDistinguishUnsuccessfulQueryFromIneligibility(String scenario) {
        switch (scenario) {
            case "false", "missingFlag", "blankMessage" -> when(itg.consultarOperacoes(any())).thenReturn(
                new ResultadoConsultaOperacoes("Q01", scenario.equals("false") ? false : null,
                    scenario.equals("blankMessage") ? " " : "indisponivel", List.of(A, B)));
        }
        var result = service.refinanciar(read(REQUEST));
        assertEquals("ERR_CONSULTA_OPERACOES", result.resultado().codigoRetorno());
        assertFalse(result.resultado().mensagem().contains("NEGADO"));
        assertEquals(List.of(), result.contratosRenovados());
        assertTrue(result.resultadosContratos().isEmpty());
        if (!"null".equals(scenario)) {
            assertEquals("Q01", result.consultaOperacoes().codigoRetorno());
            assertEquals(scenario.equals("false") ? false : null, result.consultaOperacoes().isSuccess());
            assertEquals(scenario.equals("blankMessage") ? " " : "indisponivel",
                result.consultaOperacoes().mensagem());
            if ("blankMessage".equals(scenario)) {
                assertTrue(result.resultado().mensagem().contains("sem resultado valido"));
            }
        }
        verify(itg, never()).refinanciar(any(), any());
    }

    @Test
    void shouldReadTechnicalQueryFieldsFromTheApprovedItgResponse() {
        var result = JSON.readValue("""
            {"CodigoRetorno":"Q01","IsSuccess":false,"Mensagem":"Falha funcional","operacoes":[]}
            """, ResultadoConsultaOperacoes.class);
        var existingContract = JSON.readValue("""
            {"sucesso":true,"mensagem":"Consulta concluida","operacoes":[]}
            """, ResultadoConsultaOperacoes.class);

        assertEquals("Q01", result.codigoRetorno());
        assertFalse(result.isSuccess());
        assertEquals("Falha funcional", result.mensagem());
        assertTrue(existingContract.isSuccess());
        assertEquals("Consulta concluida", existingContract.mensagem());
    }

    @Test
    void shouldPropagateTechnicalQueryFailureForRedeliveryWithoutExecutingRefin() {
        var failure = new ItgQuantumException("ERR_CONSULTA_OPERACOES", "timeout", null);
        when(itg.consultarOperacoes(any())).thenThrow(failure);
        assertSame(failure, assertThrows(ItgQuantumException.class, () -> service.refinanciar(read(REQUEST))));
        verify(itg, never()).refinanciar(any(), any());
    }

    private static RespostaAverbadora respostaItg(String codigo, String mensagem) {
        return RespostaAverbadora.de(RespostaAverbadora.Envelope.REFINANCIAMENTO,
            new RespostaAverbadora.Resultado(codigo, true, mensagem, null, null));
    }

    private static List<ContratoRenovado> renovados(Operacao... operacoes) {
        return Arrays.stream(operacoes)
            .map(op -> new ContratoRenovado(op.nrContrato(), op.nroTec().stripTrailingZeros().toPlainString()))
            .toList();
    }

    private void approveQuery(List<Operacao> rows) {
        when(itg.consultarOperacoes(any())).thenReturn(new ResultadoConsultaOperacoes(true, null, rows));
    }

    private static MensagemRefin read(String json) {
        return JSON.readValue(json, MensagemRefin.class);
    }

    private static ContratoRefinanciado contrato(String nrContrato) {
        return new ContratoRefinanciado(nrContrato, null, null, null, null, null, null, null, null, null, null, null);
    }

    private static Operacao op(String contrato, String cpf, String matricula, String situacao, String tec) {
        return new Operacao(contrato, cpf == null ? null : new BigDecimal(cpf), matricula, situacao,
            tec == null ? null : new BigDecimal(tec));
    }
}
