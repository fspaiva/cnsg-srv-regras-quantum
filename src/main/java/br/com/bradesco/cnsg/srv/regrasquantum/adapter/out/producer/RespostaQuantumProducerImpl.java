package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer;

import br.com.bradesco.cnsg.lib.log.estruturado.tracing.ServiceBusTracingHelper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.validator.DtoValidator;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto.MensagemQuantumPayload;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.mapper.MensagemQuantumMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetJornadaRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfraErrorCode;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.servicebus.RespostaQuantumProducer;
import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

import java.util.Objects;

/**
 * Adapter de saída que publica mensagens na fila de resposta de margem Quantum do Azure Service Bus
 * ({@code sb-cnsg-eav-resp-marg-quantum}).
 *
 * <p>Instanciado por {@code RespostaQuantumProducerConfiguration}, que o cria
 * apenas quando o {@link ServiceBusSenderClient} correspondente está disponível.</p>
 */
public class RespostaQuantumProducerImpl implements RespostaQuantumProducer {

    private static final Logger LOG = LoggerFactory.getLogger(RespostaQuantumProducerImpl.class);

    private final ServiceBusSenderClient senderClient;
    private final JsonMapper objectMapper;
    private final DtoValidator dtoValidator;
    private final ServiceBusTracingHelper tracingHelper;
    private final MensagemQuantumMapper mensagemMapper;

    public RespostaQuantumProducerImpl(ServiceBusSenderClient senderClient,
                                       JsonMapper objectMapper,
                                       DtoValidator dtoValidator,
                                       ServiceBusTracingHelper tracingHelper,
                                       MensagemQuantumMapper mensagemMapper) {
        this.senderClient = senderClient;
        this.objectMapper = objectMapper;
        this.dtoValidator = dtoValidator;
        this.tracingHelper = tracingHelper;
        this.mensagemMapper = mensagemMapper;
    }

    @Override
    public void send(RetJornadaRespostaQuantumDto msg) throws IllegalArgumentException, InfrastructureException {
        if (Objects.isNull(msg)) {
            throw new IllegalArgumentException("Mensagem de resposta Quantum não informada.");
        }
        dtoValidator.validate(msg);

        try {
            ServiceBusMessage serviceBusMessage = criarMensagem(msg);

            senderClient.sendMessage(serviceBusMessage);

            LOG.info("publicar-mensagem-concluido: cod-protocolo={}, message-id={}",
                msg.codProtocolo(), serviceBusMessage.getMessageId());
        } catch (Exception e) {
            LOG.error("publicar-mensagem-erro: cod-protocolo={}", msg.codProtocolo(), e);
            throw new InfrastructureException(InfraErrorCode.SERVICE_BUS_SEND_ERROR, e);
        }
    }

    private ServiceBusMessage criarMensagem(RetJornadaRespostaQuantumDto msg) {
        MensagemQuantumPayload payload = mensagemMapper.toPayload(msg);
        ServiceBusMessage serviceBusMessage = new ServiceBusMessage(objectMapper.writeValueAsBytes(payload));
        tracingHelper.propagateTracingHeaders(serviceBusMessage);
        serviceBusMessage.setContentType("application/json");
        return serviceBusMessage;
    }
}
