package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.servicebus;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.MensagemRetornoAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DisplayName("RespostaQuantumProducer - publicação de resposta assíncrona")
class RespostaQuantumProducerTest {

    private final ServiceBusSenderClient sender = mock(ServiceBusSenderClient.class);
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final RespostaQuantumProducer producer = new RespostaQuantumProducer(sender, mapper);

    @Test
    @DisplayName("Deve publicar retorno do refin no formato RefinanciamentoResponse")
    void devePublicarRetornoRefinNoFormatoDaAverbadora() {
        var resposta = RespostaAverbadora.erro(RespostaAverbadora.Envelope.REFINANCIAMENTO, "NEGADO_REFIN", "Negado");

        producer.enviarRetornoAverbacao(new MensagemRetornoAverbacao("P2", resposta));

        var captor = ArgumentCaptor.forClass(ServiceBusMessage.class);
        verify(sender).sendMessage(captor.capture());
        ServiceBusMessage publicada = captor.getValue();
        JsonNode json = mapper.readTree(publicada.getBody().toBytes());
        JsonNode resultado = json.get("retJornada").get("RefinanciamentoResponse").get("RefinanciamentoResult");
        assertEquals("P2", publicada.getCorrelationId());
        assertEquals("P2", json.get("codProtocolo").asString());
        assertEquals("NEGADO_REFIN", resultado.get("CodigoRetorno").asString());
        assertFalse(json.has("respostaApi"));
    }

    @Test
    @DisplayName("Deve publicar retorno da averbacao no formato ReservarMargemResponse mantendo chaves nulas")
    void devePublicarRetornoAverbacaoNoFormatoDaAverbadora() {
        var mapperNonNull = JsonMapper.builder()
            .changeDefaultPropertyInclusion(incl -> JsonInclude.Value.construct(
                JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
            .build();
        var producerNonNull = new RespostaQuantumProducer(sender, mapperNonNull);
        var mensagem = new MensagemRetornoAverbacao("P1", RespostaAverbadora.erro("ERR_CONSULTA_ITG", "Falha"));

        producerNonNull.enviarRetornoAverbacao(mensagem);

        var captor = ArgumentCaptor.forClass(ServiceBusMessage.class);
        verify(sender).sendMessage(captor.capture());
        ServiceBusMessage publicada = captor.getValue();
        JsonNode json = mapper.readTree(publicada.getBody().toBytes());
        JsonNode resultado = json.get("retJornada").get("ReservarMargemResponse").get("ReservarMargemResult");
        assertEquals("P1", publicada.getCorrelationId());
        assertEquals("P1", json.get("codProtocolo").asString());
        assertEquals("ERR_CONSULTA_ITG", resultado.get("CodigoRetorno").asString());
        assertFalse(resultado.get("IsSuccess").asBoolean());
        assertTrue(resultado.get("NroTEC").isNull());
        assertTrue(resultado.get("Servidor").isNull());
    }

    @Test
    @DisplayName("Nao deve definir correlationId quando protocolo estiver vazio")
    void naoDeveDefinirCorrelationIdSemProtocolo() {
        producer.enviarRetornoAverbacao(new MensagemRetornoAverbacao(" ", RespostaAverbadora.erro("E", "M")));

        var captor = ArgumentCaptor.forClass(ServiceBusMessage.class);
        verify(sender).sendMessage(captor.capture());
        assertNull(captor.getValue().getCorrelationId());
    }

    @Test
    @DisplayName("Deve tentar publicar somente uma vez quando ocorrer erro")
    void deveTentarPublicarSomenteUmaVezQuandoOcorrerErro() {
        var mensagem = new MensagemRetornoAverbacao("P1", RespostaAverbadora.erro("E", "M"));
        doThrow(new RuntimeException("erro no envio")).when(sender).sendMessage(org.mockito.ArgumentMatchers.any(ServiceBusMessage.class));

        assertThrows(RuntimeException.class, () -> producer.enviarRetornoAverbacao(mensagem));
        verify(sender, times(1)).sendMessage(org.mockito.ArgumentMatchers.any(ServiceBusMessage.class));
    }
}
