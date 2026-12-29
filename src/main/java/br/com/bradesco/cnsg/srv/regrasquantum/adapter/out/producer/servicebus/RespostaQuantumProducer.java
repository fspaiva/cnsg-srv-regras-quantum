package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.servicebus;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.MensagemRetornoAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.RespostaQuantumPort;
import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component("respostaAverbacaoQuantumProducer")
@ConditionalOnProperty(name = "servicebus.enabled", havingValue = "true")
public class RespostaQuantumProducer implements RespostaQuantumPort {
    private final ServiceBusSenderClient sender;
    private final ObjectMapper mapper;

    public RespostaQuantumProducer(@Qualifier("senderRespostaAverb") ServiceBusSenderClient sender, ObjectMapper mapper) {
        this.sender = sender;
        this.mapper = mapper;
    }

    @Override
    public void enviarRetornoAverbacao(MensagemRetornoAverbacao mensagem) {
        ServiceBusMessage message = new ServiceBusMessage(mapper.writeValueAsString(mensagem));
        String codProtocolo = mensagem.codProtocolo();
        if (codProtocolo != null && !codProtocolo.isBlank()) {
            message.setCorrelationId(codProtocolo);
        }
        sender.sendMessage(message);
    }
}
