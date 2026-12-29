package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ContratoRefinanciado;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoContratoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes.Operacao;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

final class ElegibilidadeRefin {
    static final String MOTIVO_CONTRATO_NAO_ENCONTRADO = "Contrato nao encontrado";
    static final String MOTIVO_CONSULTA_AMBIGUA = "Consulta ambigua para o contrato";
    static final String MOTIVO_DIVERGENCIA_CPF_MATRICULA = "CPF ou matricula divergente/ausente";
    static final String MOTIVO_SITUACAO_NAO_ELEGIVEL = "SituacaoOperacao nao elegivel";
    static final String MOTIVO_TEC_INVALIDO = "TEC ausente ou invalido";
    static final String MOTIVO_TEC_COMPARTILHADO = "TEC compartilhado por mais de um contrato";
    static final String MOTIVO_CONTRATO_DUPLICADO_REQUEST = "contrato duplicado na request";

    private ElegibilidadeRefin() {}

    record Selecao(List<BigDecimal> tecs, List<ResultadoContratoRefin> resultados) {}

    static Selecao selecionar(List<ContratoRefinanciado> contratos, BigDecimal cpf, String matricula,
                              List<Operacao> operacoes) {
        var porContrato = Objects.requireNonNullElse(operacoes, List.<Operacao>of()).stream()
            .filter(op -> op != null && op.nrContrato() != null)
            .collect(Collectors.groupingBy(Operacao::nrContrato));
        Map<String, Long> quantidadePorContrato = contratos.stream()
            .collect(Collectors.groupingBy(ContratoRefinanciado::nrContrato, Collectors.counting()));
        Set<BigDecimal> tecsUsadas = new HashSet<>();
        List<BigDecimal> tecs = new ArrayList<>();
        List<ResultadoContratoRefin> resultados = new ArrayList<>();
        for (var contrato : contratos) {
            String numero = contrato.nrContrato();
            var encontrados = porContrato.getOrDefault(numero, List.of());
            if (quantidadePorContrato.getOrDefault(numero, 0L) > 1) {
                resultados.add(negado(numero, null, MOTIVO_CONTRATO_DUPLICADO_REQUEST));
                continue;
            }
            String motivo = verificar(encontrados, cpf, matricula, tecsUsadas);
            if (motivo != null) {
                resultados.add(negado(numero, encontrados.size() == 1 ? encontrados.getFirst() : null, motivo));
                continue;
            }
            var operacao = encontrados.getFirst();
            tecs.add(operacao.nroTec());
            resultados.add(new ResultadoContratoRefin(numero, operacao.nroTec(), "ELEGIVEL", null,
                operacao.situacaoOperacao()));
        }
        return new Selecao(List.copyOf(tecs), List.copyOf(resultados));
    }

    private static String verificar(List<Operacao> encontrados, BigDecimal cpf, String matricula,
                                    Set<BigDecimal> tecsUsadas) {
        if (encontrados.isEmpty()) {
            return MOTIVO_CONTRATO_NAO_ENCONTRADO;
        }
        if (encontrados.size() != 1) {
            return MOTIVO_CONSULTA_AMBIGUA;
        }
        var operacao = encontrados.getFirst();
        if (operacao.nrCpf() == null || cpf.compareTo(operacao.nrCpf()) != 0
            || !matricula.equals(operacao.cdMatricula())) {
            return MOTIVO_DIVERGENCIA_CPF_MATRICULA;
        }
        if (!situacaoElegivel(operacao.situacaoOperacao())) {
            return MOTIVO_SITUACAO_NAO_ELEGIVEL;
        }
        var tec = operacao.nroTec();
        if (tec == null || tec.signum() <= 0 || tec.stripTrailingZeros().scale() > 0) {
            return MOTIVO_TEC_INVALIDO;
        }
        return tecsUsadas.add(tec.stripTrailingZeros()) ? null : MOTIVO_TEC_COMPARTILHADO;
    }

    private static boolean situacaoElegivel(String situacao) {
        if (situacao == null) {
            return false;
        }
        return switch (situacao.trim().toUpperCase(Locale.ROOT)) {
            case "R", "P", "1" -> true;
            default -> false;
        };
    }

    private static ResultadoContratoRefin negado(String numero, Operacao operacao, String motivo) {
        return new ResultadoContratoRefin(numero, operacao == null ? null : operacao.nroTec(), "NEGADO", motivo,
            operacao == null ? null : operacao.situacaoOperacao());
    }
}
