package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.messaging;

import br.com.bradesco.cnsg.lib.log.estruturado.tracing.ServiceBusTracingHelper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.validator.DtoValidator;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.RespostaQuantumProducerImpl;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.mapper.MensagemQuantumMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosNegocioDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargemConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargensConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetJornadaRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfraErrorCode;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumRetJornadaMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumVinculoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ResultadoProcessamentoMargemMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.AtualizaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.BuscaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.inelegibilidade.InelegibilidadeParamPublicoPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.itgquantum.ConsultaMargemItgQuantumPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.margem.OrquestraConsultaMargemService;
import com.azure.messaging.servicebus.ServiceBusMessage;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import org.mapstruct.factory.Mappers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RespostaQuantumProducerImpl - Testes Unitários")
class RespostaQuantumProducerImplTest {

    private final JsonMapper objectMapper = new JsonMapper();

    @Mock private ServiceBusSenderClient senderClient;
    @Mock private DtoValidator dtoValidator;
    @Mock private ServiceBusTracingHelper tracingHelper;

    private RespostaQuantumProducerImpl producer;
    private RetJornadaRespostaQuantumDto mensagem;

    @BeforeEach
    void setUp() {
        producer = new RespostaQuantumProducerImpl(senderClient, objectMapper, dtoValidator, tracingHelper,
            Mappers.getMapper(MensagemQuantumMapper.class));
        mensagem = new RetJornadaRespostaQuantumDto("2026112600012345", respostaQuantum());
    }

    @Test
    @DisplayName("Publica todos os campos da consulta Quantum em PascalCase")
    void devePublicarMensagemComSucesso() {
        producer.send(mensagem);

        verify(dtoValidator).validate(mensagem);
        ArgumentCaptor<ServiceBusMessage> captor = ArgumentCaptor.forClass(ServiceBusMessage.class);
        verify(senderClient).sendMessage(captor.capture());
        ServiceBusMessage enviada = captor.getValue();
        verify(tracingHelper).propagateTracingHeaders(enviada);
        then(enviada.getContentType()).isEqualTo("application/json");

        JsonNode json = objectMapper.readTree(enviada.getBody().toBytes());
        JsonNode esperado = objectMapper.readTree("""
            {
              "CodProtocolo": "2026112600012345",
              "RetJornada": {
                "Mensagem": "Consulta realizada com sucesso",
                "CodigoRetorno": "SU00001",
                "Dados": {
                  "RetornoConsultaMargem": [{
                    "Margens": {
                      "Margem": [
                        {"Produto": "EMPRESTIMO", "CodigoProduto": 10, "GrupoProduto": 2,
                         "TipoReservaMargem": 1, "ValorMargem": 1500.50, "ValorMargemBruta": 1800.00},
                        {"Produto": "CARTAO", "CodigoProduto": 20, "GrupoProduto": 3,
                         "TipoReservaMargem": 2, "ValorMargem": 300.00, "ValorMargemBruta": 400.00}
                      ]
                    },
                    "Servidor": {
                      "Cpf": 12345678901, "Cargo": "ANALISTA", "CodAutarquia": 7, "CodOrgao": "ORG01",
                      "DataAdmissao": "2010-03-01", "Matricula": "MAT001", "MatriculaInstituidor": "INST01",
                      "TipoContratacao": "01", "TipoContratacaoDesc": "EFETIVO", "Vinculo": "ATIVO"
                    }
                  }]
                }
              }
            }
            """);
        then(json).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Publica a resposta da consulta Quantum recebida pela orquestração")
    void devePublicarDadosDaMargemDaOrquestracao() {
        var quantumPort = mock(ConsultaMargemItgQuantumPort.class);
        var inelegibilidadePort = mock(InelegibilidadeParamPublicoPort.class);
        var query = new ConsultaMargemDto("PROTOCOLO", "111741", null, null, "CONSIGNADO", "MARGEM", "CONSULTAR",
            new DadosNegocioDto("12345678901", "MAT001"));
        var quantumResponse = respostaQuantum();
        when(quantumPort.consultarMargem(query)).thenReturn(quantumResponse);
        when(inelegibilidadePort.validarInelegibilidade(quantumResponse, "QUANTUM"))
            .thenReturn(new InelegibilidadeParamPublicoDto("TRV01", "S"));

        var service = new OrquestraConsultaMargemService(Optional.of(producer), quantumPort, inelegibilidadePort,
            new ConsultaMargemItgQuantumVinculoMapper(),
            Mappers.getMapper(ConsultaMargemItgQuantumRetJornadaMapper.class),
            new ResultadoProcessamentoMargemMapper() {},
            mock(BuscaJornadaConsignadoUseCase.class), mock(AtualizaJornadaConsignadoUseCase.class));
        service.executarOrquestracao(query);

        ArgumentCaptor<ServiceBusMessage> captor = ArgumentCaptor.forClass(ServiceBusMessage.class);
        verify(senderClient).sendMessage(captor.capture());
        JsonNode json = objectMapper.readTree(captor.getValue().getBody().toBytes());
        then(json.get("CodProtocolo").asString()).isEqualTo("PROTOCOLO");
        then(json.get("RetJornada").get("CodigoRetorno").asString()).isEqualTo("SU00001");
        then(json.get("RetJornada").get("Dados").get("RetornoConsultaMargem")).hasSize(1);
    }

    @Test
    @DisplayName("Omite retJornada nulo e preserva campos aninhados nulos")
    void devePreservarTratamentoDeCamposNulos() {
        producer.send(new RetJornadaRespostaQuantumDto("PROTOCOLO", null));
        producer.send(new RetJornadaRespostaQuantumDto("PROTOCOLO",
            new ConsultaMargemItgQuantumDto(null, "SU00001", null)));

        ArgumentCaptor<ServiceBusMessage> captor = ArgumentCaptor.forClass(ServiceBusMessage.class);
        verify(senderClient, org.mockito.Mockito.times(2)).sendMessage(captor.capture());
        JsonNode semRetorno = objectMapper.readTree(captor.getAllValues().get(0).getBody().toBytes());
        JsonNode comDadosNulos = objectMapper.readTree(captor.getAllValues().get(1).getBody().toBytes());
        then(semRetorno).isEqualTo(objectMapper.readTree("""
            {"CodProtocolo":"PROTOCOLO"}
            """));
        then(comDadosNulos).isEqualTo(objectMapper.readTree("""
            {"CodProtocolo":"PROTOCOLO","RetJornada":{"Mensagem":null,"CodigoRetorno":"SU00001","Dados":null}}
            """));
    }

    private static ConsultaMargemItgQuantumDto respostaQuantum() {
        var servidor = new ServidorConsultaItgQuantumDto(new BigDecimal("12345678901"), "ANALISTA", 7, "ORG01",
            "2010-03-01", "MAT001", "INST01", "01", "EFETIVO", "ATIVO");
        var margens = new MargensConsultaItgQuantumDto(List.of(
            new MargemConsultaItgQuantumDto("EMPRESTIMO", 10, 2, 1, new BigDecimal("1500.50"), new BigDecimal("1800.00")),
            new MargemConsultaItgQuantumDto("CARTAO", 20, 3, 2, new BigDecimal("300.00"), new BigDecimal("400.00"))));
        return new ConsultaMargemItgQuantumDto("Consulta realizada com sucesso", "SU00001",
            new DadosConsultaMargemItgQuantumDto(List.of(new RetornoConsultaMargemItgQuantumDto(margens, servidor))));
    }
    @Test
    @DisplayName("Deve lançar IllegalArgumentException quando a mensagem for nula")
    void deveLancarExcecaoQuandoMensagemNula() {
        thenThrownBy(() -> producer.send(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Mensagem de resposta Quantum não informada.");

        verifyNoInteractions(dtoValidator, senderClient);
    }

    @Test
    @DisplayName("Deve propagar IllegalArgumentException quando a validação falha")
    void devePropagarExcecaoQuandoValidacaoFalha() {
        doThrow(new IllegalArgumentException("Erros de validação")).when(dtoValidator).validate(mensagem);

        thenThrownBy(() -> producer.send(mensagem)).isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(senderClient);
    }

    @Test
    @DisplayName("Deve lançar InfrastructureException quando o envio para a fila falha")
    void deveLancarInfrastructureExceptionQuandoEnvioFalha() {
        doThrow(new RuntimeException("Service Bus indisponível")).when(senderClient).sendMessage(any());

        thenThrownBy(() -> producer.send(mensagem))
            .isInstanceOf(InfrastructureException.class)
            .hasFieldOrPropertyWithValue("errorCode", InfraErrorCode.SERVICE_BUS_SEND_ERROR.getCode());
    }
}
