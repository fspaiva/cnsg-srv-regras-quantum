package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.ProcessarQuantumUseCase;
import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "servicebus.enabled", havingValue = "true")
public class ProcessorFilaSBAverbar extends AbstractQuantumConsumer {
    private final ProcessarQuantumUseCase useCase;

    public ProcessorFilaSBAverbar(ObjectMapper mapper, ProcessarQuantumUseCase useCase) {
        super(mapper, "processor-fila-sb-averbar", "averbar");
        this.useCase = useCase;
    }

    @Override
    public void onMessage(ServiceBusReceivedMessageContext context) {
        consumir(context, MensagemAverbacao.class, useCase::averbar);
    }
}
