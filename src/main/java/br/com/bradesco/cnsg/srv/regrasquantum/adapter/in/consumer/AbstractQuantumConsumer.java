package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.JornadaInvalidaException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.SolicitacaoQuantum;
import br.com.bradesco.cnsg.srv.regrasquantum.util.SolicitacaoQuantumResumo;
import com.azure.messaging.servicebus.ServiceBusErrorContext;
import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;
import com.azure.messaging.servicebus.models.DeadLetterOptions;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

public abstract class AbstractQuantumConsumer implements BaseConsumer {
    static final String MOTIVO_JSON_INVALIDO = "JSON_INVALIDO";
    static final String MOTIVO_FALHA_PROCESSAMENTO = "FALHA_PROCESSAMENTO";
    static final String MOTIVO_JORNADA_INVALIDA = "JORNADA_INVALIDA";
    private static final int TAMANHO_MAXIMO_DESCRICAO = 1000;
    private static final int TAMANHO_MAXIMO_PREVIEW = 600;
    private static final Logger LOG_ERRO = LoggerFactory.getLogger(AbstractQuantumConsumer.class);

    private final ObjectMapper mapper;
    private final String prefixoEvento;
    private final Logger log;

    protected AbstractQuantumConsumer(ObjectMapper mapper, String componente, String prefixoEvento) {
        this.mapper = mapper;
        this.prefixoEvento = prefixoEvento;
        this.log = LoggerFactory.getLogger(getClass());
    }

    @Override
    public void onError(ServiceBusErrorContext context) {
        LOG_ERRO.error("servicebus-processor-erro: queue-name={}", context.getEntityPath(), context.getException());
    }

    protected <T extends SolicitacaoQuantum> void consumir(ServiceBusReceivedMessageContext context, Class<T> tipo,
                                                           Consumer<T> processamento) {
        String corpoMensagem = context.getMessage().getBody().toString();
        log.info("{}: message-id={}, queue-name={}, corpo-mensagem={}",
            evento("mensagem-recebida"), context.getMessage().getMessageId(),
            context.getEntityPath(), corpoMensagem);
        T request;
        try {
            request = mapper.readValue(corpoMensagem, tipo);
        } catch (JacksonException e) {
            moverParaDeadLetterJsonInvalido(context, e, payloadPreview(corpoMensagem));
            return;
        }
        log.info("{}: cod-protocolo={}, codConvenio={}, payload-resumo={}, message-id={}, queue-name={}",
            evento("mensagem-parseada"), protocolo(request),
            request == null ? null : request.codConvenio(), resumoPayload(request),
            context.getMessage().getMessageId(), context.getEntityPath());
        try {
            processamento.accept(request);
        } catch (JornadaInvalidaException e) {
            moverParaDeadLetter(context, evento("jornada-invalida"), MOTIVO_JORNADA_INVALIDA, e, request);
            return;
        } catch (RuntimeException e) {
            moverParaDeadLetter(context, evento("processamento-falhou"), MOTIVO_FALHA_PROCESSAMENTO, e, request);
            return;
        }
        context.complete();
        log.info("{}: cod-protocolo={}, message-id={}, queue-name={}",
            evento("mensagem-concluida"), protocolo(request),
            context.getMessage().getMessageId(), context.getEntityPath());
    }

    private void moverParaDeadLetter(ServiceBusReceivedMessageContext context, String evento, String motivo,
                                     RuntimeException erro, SolicitacaoQuantum request) {
        log.error("{}: cod-protocolo={}, message-id={}, queue-name={}, payload-resumo={}",
            evento, protocolo(request), context.getMessage().getMessageId(),
            context.getEntityPath(), resumoPayload(request), erro);
        enviarParaDeadLetter(context, motivo, erro);
    }

    private void moverParaDeadLetterJsonInvalido(ServiceBusReceivedMessageContext context, RuntimeException erro,
                                                 String payloadPreview) {
        log.error("{}: message-id={}, queue-name={}, payload-preview={}",
            evento("json-invalido"), context.getMessage().getMessageId(),
            context.getEntityPath(), payloadPreview, erro);
        enviarParaDeadLetter(context, MOTIVO_JSON_INVALIDO, erro);
    }

    private void enviarParaDeadLetter(ServiceBusReceivedMessageContext context, String motivo,
                                      RuntimeException erro) {
        context.deadLetter(new DeadLetterOptions()
            .setDeadLetterReason(motivo)
            .setDeadLetterErrorDescription(descricao(erro)));
    }

    private String evento(String sufixo) {
        return prefixoEvento + "-" + sufixo;
    }

    private String descricao(RuntimeException erro) {
        String descricao = erro.getClass().getSimpleName() + ": " + erro.getMessage();
        return descricao.length() <= TAMANHO_MAXIMO_DESCRICAO
            ? descricao
            : descricao.substring(0, TAMANHO_MAXIMO_DESCRICAO);
    }

    private String payloadPreview(String corpoMensagem) {
        if (corpoMensagem == null) {
            return null;
        }
        String normalizado = corpoMensagem.replaceAll("\\s+", " ").trim();
        return normalizado.length() <= TAMANHO_MAXIMO_PREVIEW
            ? normalizado
            : normalizado.substring(0, TAMANHO_MAXIMO_PREVIEW);
    }

    private String protocolo(SolicitacaoQuantum request) {
        return request == null ? null : request.codProtocolo();
    }

    private String resumoPayload(SolicitacaoQuantum request) {
        return SolicitacaoQuantumResumo.gerar(request);
    }
}
