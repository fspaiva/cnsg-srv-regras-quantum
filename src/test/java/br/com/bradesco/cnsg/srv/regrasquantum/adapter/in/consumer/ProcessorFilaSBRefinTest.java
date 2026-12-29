package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer;

import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.JornadaInvalidaException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.ProcessarQuantumUseCase;
import com.azure.core.util.BinaryData;
import com.azure.messaging.servicebus.ServiceBusReceivedMessage;
import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;
import com.azure.messaging.servicebus.models.DeadLetterOptions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProcessorFilaSBRefinTest {
    private static final String MENSAGEM = """
        {"codConvenio":"1009","produto":"PUBLICO","jornada":"REFIN","codProtocolo":"P1",
         "dadosNegocio":{"nrContrato":"C1","contratosRefinanciados":[{"nrContrato":"A"}]}}
        """;
    private final ProcessarQuantumUseCase useCase = mock(ProcessarQuantumUseCase.class);
    private final ServiceBusReceivedMessageContext context = mock(ServiceBusReceivedMessageContext.class);
    private final ProcessorFilaSBRefin consumer = new ProcessorFilaSBRefin(JsonMapper.builder().build(), useCase);

    @Test
    void deveConcluirMensagemProcessada() {
        receber(MENSAGEM);

        consumer.onMessage(context);

        var captor = ArgumentCaptor.forClass(MensagemRefin.class);
        verify(useCase).refinanciar(captor.capture());
        assertEquals("P1", captor.getValue().codProtocolo());
        assertEquals("A", captor.getValue().dadosNegocio().contratosRefinanciados().getFirst().nrContrato());
        verify(context).complete();
        verify(context, never()).abandon();
        verify(context, never()).deadLetter(any(DeadLetterOptions.class));
    }

    @Test
    void deveMoverJsonInvalidoParaDeadLetterSemRetentativa() {
        receber("{invalido");

        consumer.onMessage(context);

        verifyNoInteractions(useCase);
        assertEquals(AbstractQuantumConsumer.MOTIVO_JSON_INVALIDO, deadLetter().getDeadLetterReason());
        verify(context, never()).complete();
        verify(context, never()).abandon();
    }

    @Test
    void deveMoverJornadaInvalidaParaDeadLetterComMotivoProprio() {
        receber(MENSAGEM);
        doThrow(new JornadaInvalidaException("Protocolo P1: jornada nao encontrada"))
            .when(useCase).refinanciar(any());

        consumer.onMessage(context);

        var opcoes = deadLetter();
        assertEquals(AbstractQuantumConsumer.MOTIVO_JORNADA_INVALIDA, opcoes.getDeadLetterReason());
        assertEquals("JornadaInvalidaException: Protocolo P1: jornada nao encontrada",
            opcoes.getDeadLetterErrorDescription());
        verify(context, never()).complete();
        verify(context, never()).abandon();
    }

    @Test
    void deveMoverFalhaDeProcessamentoParaDeadLetterSemRetentativa() {
        receber(MENSAGEM);
        doThrow(new IllegalStateException("Mongo indisponivel")).when(useCase).refinanciar(any());

        consumer.onMessage(context);

        var opcoes = deadLetter();
        assertEquals(AbstractQuantumConsumer.MOTIVO_FALHA_PROCESSAMENTO, opcoes.getDeadLetterReason());
        assertEquals("IllegalStateException: Mongo indisponivel", opcoes.getDeadLetterErrorDescription());
        verify(context, never()).complete();
        verify(context, never()).abandon();
    }

    private void receber(String corpo) {
        var mensagem = mock(ServiceBusReceivedMessage.class);
        when(mensagem.getBody()).thenReturn(BinaryData.fromString(corpo));
        when(mensagem.getMessageId()).thenReturn("M1");
        when(context.getMessage()).thenReturn(mensagem);
        when(context.getEntityPath()).thenReturn("fila-refin");
    }

    private DeadLetterOptions deadLetter() {
        var captor = ArgumentCaptor.forClass(DeadLetterOptions.class);
        verify(context).deadLetter(captor.capture());
        return captor.getValue();
    }
}
