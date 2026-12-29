package br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.margem;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosNegocioDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargemConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargensConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfraErrorCode;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InfrastructureException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.MensagemCollectionNotFoundException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumRetJornadaMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ConsultaMargemItgQuantumVinculoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.ResultadoProcessamentoMargemMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.AtualizaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.BuscaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.inelegibilidade.InelegibilidadeParamPublicoPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.itgquantum.ConsultaMargemItgQuantumPort;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.servicebus.RespostaQuantumProducer;
import org.mapstruct.factory.Mappers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrquestraConsultaMargemServiceTest {

    @Mock private ConsultaMargemItgQuantumPort consultaMargemItgQuantumPort;
    @Mock private InelegibilidadeParamPublicoPort inelegibilidadeParamPublicoPort;
    @Mock private RespostaQuantumProducer respostaQuantumProducer;
    @Mock private BuscaJornadaConsignadoUseCase buscaJornadaConsignadoUseCase;
    @Mock private AtualizaJornadaConsignadoUseCase atualizaJornadaConsignadoUseCase;

    private ConsultaMargemDto query;
    private ConsultaMargemItgQuantumDto respostaQuantum;
    private OrquestraConsultaMargemService service;

    @BeforeEach
    void setUp() {
        query = new ConsultaMargemDto("PROTOCOLO", "111741", null, null, "CONSIGNADO", "MARGEM", "CONSULTAR",
            new DadosNegocioDto("12345678901", "MAT001"));
        respostaQuantum = respostaQuantum();
        service = new OrquestraConsultaMargemService(Optional.of(respostaQuantumProducer),
            consultaMargemItgQuantumPort, inelegibilidadeParamPublicoPort, new ConsultaMargemItgQuantumVinculoMapper(),
            Mappers.getMapper(ConsultaMargemItgQuantumRetJornadaMapper.class),
            new ResultadoProcessamentoMargemMapper() {},
            buscaJornadaConsignadoUseCase, atualizaJornadaConsignadoUseCase);
    }

    @Test
    void deveRetornarVinculosComCodTravaEElegibilidade() {
        stubConsultaETrava();

        ResultadoProcessamentoMargemDto resultado = service.executarOrquestracao(query);

        then(resultado.vinculos()).hasSize(1);
        then(resultado.vinculos().get(0).codTrava()).isEqualTo("TRV01");
        then(resultado.vinculos().get(0).elegivel()).isEqualTo("S");
        then(resultado.vinculos().get(0).cdMatricula()).isEqualTo("MAT001");
    }

    @Test
    void deveAtualizarJornadaConsignadoComVinculosAntesDePublicar() {
        stubConsultaETrava();
        var jornada = JornadaConsignadoTratarModel.builder().cProtJornd("PROTOCOLO").build();
        when(buscaJornadaConsignadoUseCase.buscaJornadaConsignado("PROTOCOLO")).thenReturn(jornada);

        service.executarOrquestracao(query);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<VinculoRespostaQuantumDto>> captor = ArgumentCaptor.forClass(List.class);
        InOrder ordem = inOrder(buscaJornadaConsignadoUseCase, atualizaJornadaConsignadoUseCase, respostaQuantumProducer);
        ordem.verify(buscaJornadaConsignadoUseCase).buscaJornadaConsignado("PROTOCOLO");
        ordem.verify(atualizaJornadaConsignadoUseCase).atualizaConsulta(eq(jornada), captor.capture());
        ordem.verify(respostaQuantumProducer).send(any());
        then(captor.getValue()).hasSize(1);
        then(captor.getValue().get(0).codTrava()).isEqualTo("TRV01");
        then(captor.getValue().get(0).cdMatricula()).isEqualTo("MAT001");
    }

    @Test
    void naoDevePublicarQuandoJornadaConsignadoNaoEncontrada() {
        stubConsultaETrava();
        when(buscaJornadaConsignadoUseCase.buscaJornadaConsignado("PROTOCOLO"))
            .thenThrow(new MensagemCollectionNotFoundException("", "nao encontrado"));

        thenThrownBy(() -> service.executarOrquestracao(query))
            .isInstanceOf(MensagemCollectionNotFoundException.class);
        verifyNoInteractions(atualizaJornadaConsignadoUseCase, respostaQuantumProducer);
    }

    @Test
    void deveConsultarInelegibilidadeComARespostaDoQuantum() {
        stubConsultaETrava();

        service.executarOrquestracao(query);

        verify(consultaMargemItgQuantumPort).consultarMargem(query);
        verify(inelegibilidadeParamPublicoPort).validarInelegibilidade(respostaQuantum, "QUANTUM");
    }

    @Test
    void deveRetornarVinculosMesmoSemResultadoDeInelegibilidade() {
        when(consultaMargemItgQuantumPort.consultarMargem(query)).thenReturn(respostaQuantum);
        when(inelegibilidadeParamPublicoPort.validarInelegibilidade(respostaQuantum, "QUANTUM")).thenReturn(null);

        ResultadoProcessamentoMargemDto resultado = service.executarOrquestracao(query);

        then(resultado.vinculos()).hasSize(1);
        then(resultado.vinculos().get(0).codTrava()).isEmpty();
        then(resultado.vinculos().get(0).elegivel()).isEmpty();
    }

    @Test
    void deveRetornarVinculosMesmoQuandoProducerNaoConfigurado() {
        stubConsultaETrava();
        service = new OrquestraConsultaMargemService(Optional.empty(),
            consultaMargemItgQuantumPort, inelegibilidadeParamPublicoPort, new ConsultaMargemItgQuantumVinculoMapper(),
            Mappers.getMapper(ConsultaMargemItgQuantumRetJornadaMapper.class),
            new ResultadoProcessamentoMargemMapper() {},
            buscaJornadaConsignadoUseCase, atualizaJornadaConsignadoUseCase);

        ResultadoProcessamentoMargemDto resultado = service.executarOrquestracao(query);

        then(resultado.vinculos()).hasSize(1);
        verifyNoInteractions(respostaQuantumProducer);
    }

    @Test
    void deveRetornarVinculosMesmoComFalhaAoPublicar() {
        stubConsultaETrava();
        doThrow(new InfrastructureException(InfraErrorCode.SERVICE_BUS_SEND_ERROR))
            .when(respostaQuantumProducer).send(any());

        ResultadoProcessamentoMargemDto resultado = service.executarOrquestracao(query);

        then(resultado.vinculos()).hasSize(1);
    }

    @Test
    void deveRetornarVinculosMesmoComMensagemInvalida() {
        stubConsultaETrava();
        doThrow(new IllegalArgumentException("invalida")).when(respostaQuantumProducer).send(any());

        ResultadoProcessamentoMargemDto resultado = service.executarOrquestracao(query);

        then(resultado.vinculos()).hasSize(1);
    }

    @Test
    void deveRetornarVinculosVaziosQuandoNaoHouverMargemDeEmprestimo() {
        var semEmprestimo = new ConsultaMargemItgQuantumDto("Sucesso", "SU00001",
            new DadosConsultaMargemItgQuantumDto(List.of(new RetornoConsultaMargemItgQuantumDto(
                new MargensConsultaItgQuantumDto(List.of(
                    new MargemConsultaItgQuantumDto("CARTAO", 20, 3, 2, new BigDecimal("300.00"), null))),
                respostaQuantum.dados().retornoConsultaMargem().get(0).servidor()))));
        when(consultaMargemItgQuantumPort.consultarMargem(query)).thenReturn(semEmprestimo);

        ResultadoProcessamentoMargemDto resultado = service.executarOrquestracao(query);

        then(resultado.vinculos()).isEmpty();
        verify(atualizaJornadaConsignadoUseCase).atualizaConsulta(any(), eq(List.of()));
        verify(respostaQuantumProducer).send(any());
    }

    @Test
    void devePublicarRespostaQuantumAposAtualizarJornada() {
        stubConsultaETrava();

        service.executarOrquestracao(query);

        verify(respostaQuantumProducer).send(any());
    }

    private void stubConsultaETrava() {
        when(consultaMargemItgQuantumPort.consultarMargem(query)).thenReturn(respostaQuantum);
        when(inelegibilidadeParamPublicoPort.validarInelegibilidade(respostaQuantum, "QUANTUM"))
            .thenReturn(new InelegibilidadeParamPublicoDto("TRV01", "S"));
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
}
