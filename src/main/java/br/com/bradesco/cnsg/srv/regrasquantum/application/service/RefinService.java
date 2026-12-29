package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ContratoRefinanciado;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ContratoRenovado;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.DadosNegocioRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaTecnica;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoContratoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.ItgQuantumPort;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RefinService {
    private static final String MENSAGEM_CONTRATO_NAO_ENCONTRADO =
        "Contratos a serem refinanciados não encontrados na averbadora";
    private static final String RESULTADO_ELEGIVEL = "ELEGIVEL";
    private static final Logger LOGGER = LoggerFactory.getLogger(RefinService.class);
    private final ItgQuantumPort itg;

    public RefinService(ItgQuantumPort itg) {
        this.itg = itg;
    }

    public ResultadoRefin refinanciar(MensagemRefin request) {
        var validacao = validarDadosDoContrato(request);
        BigDecimal cpf = validacao.cpf();
        var dados = request.dadosNegocio();
        ResultadoConsultaOperacoes resultado = itg.consultarOperacoes(new ConsultaOperacoes(request.codConvenio(),
            dados.nrCpf(), dados.cdMatricula(), request.codProtocolo()));
        if (resultado == null || !Boolean.TRUE.equals(resultado.isSuccess())) {
            return negarConsulta(request, resultado);
        }
        var selecao = ElegibilidadeRefin.selecionar(validacao.contratosRefinanciados(), cpf, dados.cdMatricula(),
            resultado.operacoes());
        var consultaTecnica = new ResultadoConsultaTecnica(resultado.codigoRetorno(), resultado.isSuccess(),
            resultado.mensagem());
        boolean contratoNaoEncontrado = selecao.resultados().stream()
            .anyMatch(item -> "Contrato nao encontrado".equals(item.motivo()));
        String mensagemGlobal = contratoNaoEncontrado ? MENSAGEM_CONTRATO_NAO_ENCONTRADO : null;
        if (selecao.tecs().isEmpty()) {
            String negados = selecao.resultados().stream()
                .map(item -> item.nrContrato() + ": NEGADO (" + item.motivo() + ")")
                .collect(Collectors.joining("; "));
            return negar(request, "NEGADO_REFIN", "Nenhum contrato refinanciado. " + negados, consultaTecnica,
                selecao.resultados(), mensagemGlobal);
        }
        RespostaAverbadora resposta = itg.refinanciar(request, selecao.tecs());
        return new ResultadoRefin(resposta, contratosRenovados(selecao.resultados()), consultaTecnica,
            selecao.resultados(), mensagemGlobal);
    }

    private List<ContratoRenovado> contratosRenovados(List<ResultadoContratoRefin> resultados) {
        return resultados.stream()
            .filter(item -> RESULTADO_ELEGIVEL.equals(item.resultado()))
            .map(item -> new ContratoRenovado(item.nrContrato(), item.nroTec().stripTrailingZeros().toPlainString()))
            .toList();
    }

    private DadosRefinValidados validarDadosDoContrato(MensagemRefin request) {
        var dados = request == null ? null : request.dadosNegocio();
        var contratosRefinanciados = resolverContratosRefinanciados(dados);
        if (dados == null || vazio(request.codConvenio()) || vazio(dados.nrCpf()) || vazio(dados.cdMatricula())
            || contratosRefinanciados.isEmpty()
            || contratosRefinanciados.stream().anyMatch(c -> c == null || vazio(c.nrContrato()))) {
            throw new BusinessException("E0001",
                "Informe convenio, CPF, matricula e contratosRefinanciados/contratosRenovados com nrContrato");
        }
        if (request.codProtocolo() == null || request.codProtocolo().isBlank()) {
            LOGGER.warn("Refinanciamento do contrato {} sem codProtocolo; resposta sem correlacao de jornada",
                request.dadosNegocio().nrContrato());
        }
        try {
            return new DadosRefinValidados(new BigDecimal(dados.nrCpf()), contratosRefinanciados);
        } catch (NumberFormatException e) {
            throw new BusinessException("E0001", "Informe CPF numerico", e);
        }
    }

    private List<ContratoRefinanciado> resolverContratosRefinanciados(DadosNegocioRefin dados) {
        if (dados == null) {
            return List.of();
        }
        if (dados.contratosRefinanciados() != null && !dados.contratosRefinanciados().isEmpty()) {
            return dados.contratosRefinanciados();
        }
        return resolverContratosRenovados(dados.contratosRenovados());
    }

    private List<ContratoRefinanciado> resolverContratosRenovados(Object contratosRenovados) {
        if (contratosRenovados == null) {
            return List.of();
        }
        if (contratosRenovados instanceof Map<?, ?> mapa) {
            return resolverContratosRenovados(mapa.get("nrContrato"));
        }
        if (contratosRenovados instanceof List<?> lista) {
            return lista.stream()
                .map(this::contratoRefinanciado)
                .toList();
        }
        return List.of(contratoRefinanciado(contratosRenovados));
    }

    private ContratoRefinanciado contratoRefinanciado(Object contrato) {
        Object valorContrato = contrato;
        if (valorContrato instanceof Map<?, ?> mapa) {
            valorContrato = mapa.get("nrContrato");
        }
        String nrContrato = valorContrato == null ? null : String.valueOf(valorContrato).trim();
        return new ContratoRefinanciado(nrContrato,
            null, null, null, null, null, null, null, null, null, null, null);
    }

    private ResultadoRefin negarConsulta(MensagemRefin request, ResultadoConsultaOperacoes resultado) {
        String motivo = resultado == null ? null : resultado.mensagem();
        var consultaTecnica = resultado == null ? null : new ResultadoConsultaTecnica(resultado.codigoRetorno(),
            resultado.isSuccess(), resultado.mensagem());
        return negar(request, "ERR_CONSULTA_OPERACOES", "Consulta indisponivel: "
            + (vazio(motivo) ? "sem resultado valido" : motivo), consultaTecnica, List.of(), null);
    }

    private ResultadoRefin negar(MensagemRefin request, String codigo, String mensagem,
                                 ResultadoConsultaTecnica consulta, List<ResultadoContratoRefin> resultados,
                                 String mensagemGlobal) {
        LOGGER.warn("REFIN protocolo={}: bloqueado antes da execucao; codigo={}", request.codProtocolo(), codigo);
        return ResultadoRefin.negado(codigo, mensagem, consulta, resultados, mensagemGlobal);
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }

    private record DadosRefinValidados(BigDecimal cpf, List<ContratoRefinanciado> contratosRefinanciados) {
    }
}
