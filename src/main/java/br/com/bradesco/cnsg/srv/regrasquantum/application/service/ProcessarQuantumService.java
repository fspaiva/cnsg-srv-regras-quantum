package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BaseException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.BusinessException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.MensagemRetornoAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.SolicitacaoQuantum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.ProcessarQuantumUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.RespostaQuantumPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Service
@ConditionalOnProperty(name = "servicebus.enabled", havingValue = "true")
public class ProcessarQuantumService implements ProcessarQuantumUseCase {
    private static final Logger LOG = LoggerFactory.getLogger(ProcessarQuantumService.class);
    private static final String OPERACAO_AVERBAR = "AVERBAR";
    private static final String OPERACAO_REFIN = "REFIN";
    private final AverbacaoService averbacao;
    private final RefinService refin;
    private final RespostaQuantumPort producer;
    private final JornadaProcessamentoService jornada;

    public ProcessarQuantumService(AverbacaoService averbacao, RefinService refin,
                                   RespostaQuantumPort producer,
                                   JornadaProcessamentoService jornada) {
        this.averbacao = averbacao;
        this.refin = refin;
        this.producer = producer;
        this.jornada = jornada;
    }

    @Override
    public void averbar(MensagemAverbacao request) {
        if (!deveProcessar(OPERACAO_AVERBAR, "averbacao", request)) {
            return;
        }
        LOG.info("processamento-averbacao-iniciado: operacao={}, cod-protocolo={}, codConvenio={}, produto={}, jornada={}, payload-resumo={}",
            OPERACAO_AVERBAR, request.codProtocolo(), request.codConvenio(),
            request.produto(), request.jornada(), resumoPayload(request));
        JornadaProcessamentoService.ContextoJornada contexto = jornada.iniciar(OPERACAO_AVERBAR, request);
        LOG.info("processamento-averbacao-contexto-jornada: operacao={}, cod-protocolo={}, controle-ativo={}",
            OPERACAO_AVERBAR, request.codProtocolo(), contexto.controleAtivo());
        RespostaAverbadora resposta;
        try {
            resposta = executarAverbacao(request);
        } catch (RuntimeException e) {
            jornada.registrarFalha(contexto, e);
            throw e;
        }
        logRetornoItg("processamento-averbacao-retorno-itg", OPERACAO_AVERBAR, request, resultado(resposta));
        jornada.registrarRetornoAverbacao(contexto, resposta);
        publicar(OPERACAO_AVERBAR, request, resposta);
    }

    @Override
    public void refinanciar(MensagemRefin request) {
        if (!deveProcessar(OPERACAO_REFIN, "refinanciamento", request)) {
            return;
        }
        LOG.info("processamento-refin-iniciado: operacao={}, cod-protocolo={}, codConvenio={}, produto={}, jornada={}, payload-resumo={}",
            OPERACAO_REFIN, request.codProtocolo(), request.codConvenio(),
            request.produto(), request.jornada(), resumoPayload(request));
        JornadaProcessamentoService.ContextoJornada contexto = jornada.iniciar(OPERACAO_REFIN, request);
        ResultadoRefin resultado;
        try {
            resultado = executarRefin(request);
        } catch (RuntimeException e) {
            jornada.registrarFalha(contexto, e);
            throw e;
        }
        logRetornoItg("processamento-refin-retorno-itg", OPERACAO_REFIN, request, resultado(resultado.resposta()));
        jornada.registrarRetornoRefin(contexto, resultado);
        publicar(OPERACAO_REFIN, request, resultado.resposta());
    }

    private boolean deveProcessar(String operacao, String descricao, SolicitacaoQuantum request) {
        if (request == null) {
            throw new BusinessException("E0001", "Mensagem de " + descricao + " nao informada");
        }
        if (request.codProtocolo() == null || request.codProtocolo().isBlank()) {
            LOG.warn("processamento-cod-protocolo-ausente: operacao={}", operacao);
            return false;
        }
        return true;
    }

    private RespostaAverbadora executarAverbacao(MensagemAverbacao request) {
        try {
            return averbacao.averbar(request);
        } catch (BaseException e) {
            logFalhaConvertida("averbacao-falha-convertida-em-resposta", request, e);
            return RespostaAverbadora.erro(e.getErrorCode(), e.getErrorMessage());
        }
    }

    private ResultadoRefin executarRefin(MensagemRefin request) {
        try {
            return refin.refinanciar(request);
        } catch (BaseException e) {
            logFalhaConvertida("refin-falha-convertida-em-resposta", request, e);
            return ResultadoRefin.erro(e.getErrorCode(), e.getErrorMessage());
        }
    }

    private void publicar(String operacao, SolicitacaoQuantum request, RespostaAverbadora resposta) {
        producer.enviarRetornoAverbacao(new MensagemRetornoAverbacao(request.codProtocolo(), resposta));
        LOG.info("processamento-resposta-publicada: operacao={}, cod-protocolo={}, codigo-retorno={}",
            operacao, request.codProtocolo(), codigoRetorno(resultado(resposta)));
    }

    private void logRetornoItg(String evento, String operacao, SolicitacaoQuantum request,
                               RespostaAverbadora.Resultado resultado) {
        LOG.info("{}: operacao={}, cod-protocolo={}, codigo-retorno={}",
            evento, operacao, request.codProtocolo(), codigoRetorno(resultado));
    }

    private void logFalhaConvertida(String evento, SolicitacaoQuantum request, BaseException e) {
        LOG.warn("{}: cod-protocolo={}, codigo-retorno={}, payload-resumo={}",
            evento, request.codProtocolo(), e.getErrorCode(), resumoPayload(request), e);
    }

    private RespostaAverbadora.Resultado resultado(RespostaAverbadora resposta) {
        return resposta == null ? null : resposta.resultado();
    }

    private String codigoRetorno(RespostaAverbadora.Resultado resultado) {
        return resultado == null ? null : resultado.codigoRetorno();
    }

    private String resumoPayload(SolicitacaoQuantum request) {
        return "codProtocolo=" + request.codProtocolo()
            + ",codConvenio=" + request.codConvenio()
            + ",produto=" + request.produto()
            + ",jornada=" + request.jornada()
            + ",nrContrato=" + (request.dadosNegocio() == null ? null : request.dadosNegocio().nrContrato());
    }
}
