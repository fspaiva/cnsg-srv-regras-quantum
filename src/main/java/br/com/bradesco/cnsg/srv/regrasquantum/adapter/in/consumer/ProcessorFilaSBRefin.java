package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.ProcessarQuantumUseCase;
import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "servicebus.enabled", havingValue = "true")
public class ProcessorFilaSBRefin extends AbstractQuantumConsumer {
    private final ProcessarQuantumUseCase useCase;

    public ProcessorFilaSBRefin(ObjectMapper mapper, ProcessarQuantumUseCase useCase) {
        super(mapper, "processor-fila-sb-refin", "refin");
        this.useCase = useCase;
    }

    @Override
    public void onMessage(ServiceBusReceivedMessageContext context) {
        consumir(context, MensagemRefin.class, useCase::refinanciar);
    }
}
