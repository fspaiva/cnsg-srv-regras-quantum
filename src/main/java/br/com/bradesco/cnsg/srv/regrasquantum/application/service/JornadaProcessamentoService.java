package br.com.bradesco.cnsg.srv.regrasquantum.application.service;

import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.lib.model.RetentativaModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.enumarator.HistoricoEstadoJornadaEnum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.JornadaInvalidaException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.DadosContrato;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaQuantum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.SolicitacaoQuantum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.DocumentoConversorPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import br.com.bradesco.cnsg.srv.regrasquantum.util.SolicitacaoQuantumResumo;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class JornadaProcessamentoService {
    private static final Logger LOGGER = LoggerFactory.getLogger(JornadaProcessamentoService.class);
    private static final String PRODUTO_PADRAO = "CONSIGNADO";

    private final Optional<MongoRepositoryPort> mongoRepository;
    private final DocumentoConversorPort documentoConversor;

    public JornadaProcessamentoService(Optional<MongoRepositoryPort> mongoRepository,
                                       DocumentoConversorPort documentoConversor) {
        this.mongoRepository = mongoRepository;
        this.documentoConversor = documentoConversor;
    }

    public ContextoJornada iniciar(String operacao, SolicitacaoQuantum request) {
        String protocolo = protocolo(request);
        if (protocolo == null || protocolo.isBlank() || mongoRepository.isEmpty()) {
            LOGGER.info("{} protocolo={} controle-jornada-desativado: motivo={}",
                operacao,
                protocolo,
                mongoRepository.isEmpty() ? "mongo-ausente" : "protocolo-ausente");
            return ContextoJornada.semControle(operacao, request);
        }
        LOGGER.info("{} protocolo={}: payload recebido no inicio da jornada: {}",
            operacao, protocolo, SolicitacaoQuantumResumo.gerar(request));
        JornadaConsignadoModel registrada = jornadaRegistradaPeloPub(operacao, protocolo);
        LOGGER.info("{} protocolo={}: jornada do pub carregada com sucesso", operacao, protocolo);
        JornadaConsignadoModel emProcesso = copiarCom(
            registrada,
            registrada.sContdRquisJornd(),
            registrada.sContdResptJornd(),
            registrada.sContdTransPrincRespt(),
            registrada.cRetorJornd(),
            registrada.rRetorJornd(),
            retentativaComData(registrada.sTentvJornd()),
            registrada.nPriorJornd(),
            valorOuPadrao(registrada.iProdtTrans(), valorOuPadrao(request.produto(), PRODUTO_PADRAO)),
            valorOuPadrao(registrada.iJorndTrans(), valorOuPadrao(request.jornada(), operacao)),
            adicionarHistorico(registrada.aHistEstJornd(), HistoricoEstadoJornadaEnum.EM_PROCESSO.estado()));

        mongoRepository.get().adicionarHistorico(registrada.id(), emProcesso.aHistEstJornd().getLast());
        LOGGER.info("{} protocolo={}: jornada marcada em processamento", operacao, protocolo);
        return ContextoJornada.controlado(operacao, request, emProcesso);
    }

    public void registrarRetornoAverbacao(ContextoJornada contexto, RespostaAverbadora resposta) {
        if (!contexto.controleAtivo()) {
            logRetornoNaoRegistrado(contexto);
            return;
        }
        RespostaAverbadora.Resultado resultado = resposta == null ? null : resposta.resultado();
        if (!registrarErroSeNecessario(contexto, resultado)) {
            registrarRetorno(contexto, RespostaQuantum.deAverbacao(nrContrato(contexto.request()), resultado), resposta);
        }
    }

    public void registrarRetornoRefin(ContextoJornada contexto, ResultadoRefin resultado) {
        if (!contexto.controleAtivo()) {
            logRetornoNaoRegistrado(contexto);
            return;
        }
        RespostaAverbadora.Resultado resposta = resultado == null ? null : resultado.resultado();
        if (!registrarErroSeNecessario(contexto, resposta)) {
            registrarRetorno(contexto, RespostaQuantum.deRefin(nrContrato(contexto.request()), resultado),
                resultado.resposta());
        }
    }

    private boolean registrarErroSeNecessario(ContextoJornada contexto, RespostaAverbadora.Resultado resultado) {
        if (resultado != null && Boolean.TRUE.equals(resultado.sucesso())) {
            return false;
        }
        String erro = resultado == null
            ? "Resposta sem resultado valido"
            : "codigo=" + resultado.codigoRetorno() + "; mensagem=" + resultado.mensagem()
                + (resultado.sucesso() == null ? "; IsSuccess ausente" : "");
        registrarErro(contexto, erro);
        return true;
    }

    public void registrarFalha(ContextoJornada contexto, RuntimeException falha) {
        if (contexto.controleAtivo()) {
            registrarErro(contexto, falha.getClass().getSimpleName() + ": " + falha.getMessage());
        } else {
            logRetornoNaoRegistrado(contexto);
        }
    }

    private void registrarErro(ContextoJornada contexto, String erro) {
        mongoRepository.get().adicionarHistorico(contexto.jornada().id(), new HistoricoStatusModel(
            LocalDateTime.now(), HistoricoEstadoJornadaEnum.EM_PROCESSO.estado(), erro));
        LOGGER.warn("{} protocolo={}: retorno sem sucesso registrado no historico",
            contexto.operacao(), protocolo(contexto.request()));
    }

    private void registrarRetorno(ContextoJornada contexto, RespostaQuantum retorno, RespostaAverbadora resposta) {
        Map<String, Object> retornoApi = comoDocumento(retorno);
        retornoApi.put("codProtocolo", protocolo(contexto.request()));

        JornadaConsignadoModel jornada = contexto.jornada();
        JornadaConsignadoModel finalizada = copiarCom(
            jornada,
            jornada.sContdRquisJornd(),
            retornoApi,
            comoDocumento(resposta),
            retorno.cdRetCode(),
            retorno.dsRetCode(),
            jornada.sTentvJornd(),
            jornada.nPriorJornd(),
            jornada.iProdtTrans(),
            jornada.iJorndTrans(),
            adicionarHistorico(jornada.aHistEstJornd(), HistoricoEstadoJornadaEnum.FIM_PROCESSO.estado()));

        mongoRepository.get().persistirDadosConsulta(finalizada);
        LOGGER.info("{} protocolo={}: retorno registrado na jornada com codigo={}",
            contexto.operacao(), protocolo(contexto.request()), retorno.cdRetCode());
    }

    private void logRetornoNaoRegistrado(ContextoJornada contexto) {
        LOGGER.info("{} protocolo={}: retorno nao registrado porque controle de jornada esta inativo",
            contexto.operacao(), protocolo(contexto.request()));
    }

    private JornadaConsignadoModel jornadaRegistradaPeloPub(String operacao, String protocolo) {
        JornadaConsignadoModel registrada = mongoRepository.get().buscarPorProtocolo(protocolo);
        if (registrada == null) {
            LOGGER.warn("{} protocolo={}: jornada nao encontrada para requisicao do pub", operacao, protocolo);
            throw new JornadaInvalidaException("Protocolo " + protocolo + ": jornada nao encontrada");
        }
        if (semConteudo(registrada.sContdRquisJornd())) {
            LOGGER.warn("{} protocolo={}: jornada sem conteudo de requisicao do pub", operacao, protocolo);
            throw new JornadaInvalidaException(
                "Protocolo " + protocolo + ": jornada sem conteudo de requisicao (sContdRquisJornd)");
        }
        return registrada;
    }

    private boolean semConteudo(Object conteudo) {
        return switch (conteudo) {
            case null -> true;
            case Map<?, ?> mapa -> mapa.isEmpty();
            case CharSequence texto -> texto.toString().isBlank();
            default -> false;
        };
    }

    private RetentativaModel retentativaComData(RetentativaModel tentativa) {
        if (tentativa != null && tentativa.qTentvRstteJornd() != null
            && tentativa.dProxTentvJornd() != null) {
            return tentativa;
        }
        return new RetentativaModel(
            tentativa == null || tentativa.qTentvRstteJornd() == null ? 0 : tentativa.qTentvRstteJornd(),
            tentativa == null || tentativa.dProxTentvJornd() == null
                ? LocalDateTime.now()
                : tentativa.dProxTentvJornd());
    }

    private Map<String, Object> comoDocumento(Object valor) {
        return documentoConversor.paraMapa(valor);
    }

    private JornadaConsignadoModel copiarCom(
        JornadaConsignadoModel base,
        Object sContdRquisJornd,
        Object sContdResptJornd,
        Object sContdTransPrincRespt,
        String cRetorJornd,
        String rRetorJornd,
        RetentativaModel sTentvJornd,
        Integer nPriorJornd,
        String iProdtTrans,
        String iJorndTrans,
        List<HistoricoStatusModel> historico) {
        return new JornadaConsignadoModel(
            base.id(),
            sContdRquisJornd == null ? Map.of() : sContdRquisJornd,
            sContdResptJornd == null ? Map.of() : sContdResptJornd,
            sContdTransPrincRespt == null ? Map.of() : sContdTransPrincRespt,
            valorOuVazio(cRetorJornd),
            valorOuVazio(rRetorJornd),
            base.cProtJornd(),
            sTentvJornd == null ? new RetentativaModel(0, null) : sTentvJornd,
            nPriorJornd == null ? 0 : nPriorJornd,
            valorOuPadrao(iProdtTrans, PRODUTO_PADRAO),
            valorOuPadrao(iJorndTrans, "NAO_INFORMADO"),
            historico == null ? List.of() : historico);
    }

    private List<HistoricoStatusModel> adicionarHistorico(List<HistoricoStatusModel> historico, String estado) {
        List<HistoricoStatusModel> atualizado = new ArrayList<>();
        if (historico != null) {
            atualizado.addAll(historico);
        }
        atualizado.add(new HistoricoStatusModel(LocalDateTime.now(), estado, null));
        return atualizado;
    }

    private String nrContrato(SolicitacaoQuantum request) {
        DadosContrato dadosNegocio = request == null ? null : request.dadosNegocio();
        return dadosNegocio == null ? null : dadosNegocio.nrContrato();
    }

    private String valorOuPadrao(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String valorOuVazio(String value) {
        return value == null ? "" : value;
    }

    private String protocolo(SolicitacaoQuantum request) {
        return request == null ? null : request.codProtocolo();
    }

    public record ContextoJornada(
        boolean controleAtivo,
        String operacao,
        SolicitacaoQuantum request,
        JornadaConsignadoModel jornada) {

        static ContextoJornada semControle(String operacao, SolicitacaoQuantum request) {
            return new ContextoJornada(false, operacao, request, null);
        }

        static ContextoJornada controlado(String operacao, SolicitacaoQuantum request,
                                          JornadaConsignadoModel jornada) {
            return new ContextoJornada(true, operacao, request, jornada);
        }
    }
}
