package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.JornadaInvalidaException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.ProcessarQuantumUseCase;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.azure.core.util.BinaryData;
import com.azure.messaging.servicebus.ServiceBusReceivedMessage;
import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;
import com.azure.messaging.servicebus.models.DeadLetterOptions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProcessorFilaSBAverbarTest {
    private static final String MENSAGEM = """
        {"codConvenio":"1009","produto":"PUBLICO","jornada":"NOVO","codProtocolo":"P1",
         "dadosNegocio":{"nrContrato":"C1"}}
        """;
    private final ProcessarQuantumUseCase useCase = mock(ProcessarQuantumUseCase.class);
    private final ServiceBusReceivedMessageContext context = mock(ServiceBusReceivedMessageContext.class);
    private final ProcessorFilaSBAverbar consumer = new ProcessorFilaSBAverbar(JsonMapper.builder().build(), useCase);

    @Test
    void deveConcluirMensagemProcessada() {
        receber(MENSAGEM);

        consumer.onMessage(context);

        var captor = ArgumentCaptor.forClass(MensagemAverbacao.class);
        verify(useCase).averbar(captor.capture());
        assertEquals("P1", captor.getValue().codProtocolo());
        verify(context).complete();
        verify(context, never()).abandon();
        verify(context, never()).deadLetter(any(DeadLetterOptions.class));
    }

    @Test
    void deveMoverJsonInvalidoParaDeadLetterSemRetentativa() {
        receber("{invalido");

        consumer.onMessage(context);

        verifyNoInteractions(useCase);
        assertEquals(ProcessorFilaSBAverbar.MOTIVO_JSON_INVALIDO, deadLetter().getDeadLetterReason());
        verify(context, never()).complete();
        verify(context, never()).abandon();
    }

    @Test
    void deveRegistrarCorpoOriginalMesmoQuandoJsonForInvalido() {
        String corpo = "{\n  \"nrCpf\": \"00000000000\", \"dados\": \"" + "x".repeat(1500) + "\"";
        receber(corpo);
        var logger = (Logger) LoggerFactory.getLogger(ProcessorFilaSBAverbar.class);
        var appender = new ListAppender<ILoggingEvent>();
        appender.start();
        logger.addAppender(appender);
        try {
            consumer.onMessage(context);

            String mensagemLog = appender.list.getFirst().getFormattedMessage();
            assertEquals(true, mensagemLog.contains("averbar-mensagem-recebida"));
            assertEquals(true, mensagemLog.contains(corpo));
            assertEquals(ProcessorFilaSBAverbar.MOTIVO_JSON_INVALIDO, deadLetter().getDeadLetterReason());
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Test
    void deveMoverFalhaDeProcessamentoParaDeadLetterSemRetentativa() {
        receber(MENSAGEM);
        doThrow(new IllegalStateException("Mongo indisponivel")).when(useCase).averbar(any());

        consumer.onMessage(context);

        var opcoes = deadLetter();
        assertEquals(ProcessorFilaSBAverbar.MOTIVO_FALHA_PROCESSAMENTO, opcoes.getDeadLetterReason());
        assertEquals("IllegalStateException: Mongo indisponivel", opcoes.getDeadLetterErrorDescription());
        verify(context, never()).complete();
        verify(context, never()).abandon();
    }

    @Test
    void deveMoverJornadaInvalidaParaDeadLetterComMotivoProprio() {
        receber(MENSAGEM);
        doThrow(new JornadaInvalidaException("Protocolo P1: jornada nao encontrada")).when(useCase).averbar(any());

        consumer.onMessage(context);

        var opcoes = deadLetter();
        assertEquals(ProcessorFilaSBAverbar.MOTIVO_JORNADA_INVALIDA, opcoes.getDeadLetterReason());
        assertEquals("JornadaInvalidaException: Protocolo P1: jornada nao encontrada",
            opcoes.getDeadLetterErrorDescription());
        verify(context, never()).complete();
        verify(context, never()).abandon();
    }

    @Test
    void deveLimitarDescricaoDoErroNaDeadLetter() {
        receber(MENSAGEM);
        doThrow(new IllegalStateException("x".repeat(5000))).when(useCase).averbar(any());

        consumer.onMessage(context);

        assertEquals(1000, deadLetter().getDeadLetterErrorDescription().length());
    }

    private void receber(String corpo) {
        var mensagem = mock(ServiceBusReceivedMessage.class);
        when(mensagem.getBody()).thenReturn(BinaryData.fromString(corpo));
        when(mensagem.getMessageId()).thenReturn("M1");
        when(context.getMessage()).thenReturn(mensagem);
        when(context.getEntityPath()).thenReturn("fila-averbar");
    }

    private DeadLetterOptions deadLetter() {
        var captor = ArgumentCaptor.forClass(DeadLetterOptions.class);
        verify(context).deadLetter(captor.capture());
        return captor.getValue();
    }
}
