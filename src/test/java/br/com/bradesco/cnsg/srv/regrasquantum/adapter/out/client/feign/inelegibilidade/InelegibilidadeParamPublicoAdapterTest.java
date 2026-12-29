package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.InelegibilidadeParamPublicoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InelegibilidadeParamPublicoAdapterTest {

    @Mock private InelegibilidadeParamPublicoFeignClient feignClient;

    private InelegibilidadeParamPublicoAdapter adapter;

    @BeforeEach
    void setUp() {
        InelegibilidadeParamPublicoMapper mapper = response -> response == null ? null
            : new InelegibilidadeParamPublicoDto(response.codTrava(), response.elegivel());
        adapter = new InelegibilidadeParamPublicoAdapter(mapper, feignClient);
    }

    @Test
    void devePararNaTravaInicial() {
        when(feignClient.validarInelegibilidade(request("SU00001")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("T", "N"));

        var resultado = adapter.validarInelegibilidade(response("EFETIVO", "TEMPORARIO"), "QUANTUM");

        then(resultado).isEqualTo(new InelegibilidadeParamPublicoDto("T", "N"));
        verify(feignClient).validarInelegibilidade(request("SU00001"));
        verifyNoMoreInteractions(feignClient);
    }

    @Test
    void deveConsultarNaOrdemAteEncontrarTrava() {
        when(feignClient.validarInelegibilidade(request("SU00001"))).thenReturn(null);
        when(feignClient.validarInelegibilidade(request("EFETIVO")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("", "S"));
        when(feignClient.validarInelegibilidade(request("TEMPORARIO")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("T", "N"));

        var resultado = adapter.validarInelegibilidade(response("EFETIVO", "TEMPORARIO", "OUTRO"), "QUANTUM");

        then(resultado).isEqualTo(new InelegibilidadeParamPublicoDto("T", "N"));
        InOrder ordem = inOrder(feignClient);
        ordem.verify(feignClient).validarInelegibilidade(request("SU00001"));
        ordem.verify(feignClient).validarInelegibilidade(request("EFETIVO"));
        ordem.verify(feignClient).validarInelegibilidade(request("TEMPORARIO"));
        verifyNoMoreInteractions(feignClient);
    }

    @Test
    void deveUsarUltimoResultadoQuandoNenhumaConsultaRetornarTrava() {
        when(feignClient.validarInelegibilidade(request("SU00001")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("", "S"));
        when(feignClient.validarInelegibilidade(request("EFETIVO")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("OUTRA", "S"));
        when(feignClient.validarInelegibilidade(request("TEMPORARIO")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("", "N"));

        var resultado = adapter.validarInelegibilidade(response("EFETIVO", "TEMPORARIO"), "QUANTUM");

        then(resultado).isEqualTo(new InelegibilidadeParamPublicoDto("", "N"));
        InOrder ordem = inOrder(feignClient);
        ordem.verify(feignClient).validarInelegibilidade(request("SU00001"));
        ordem.verify(feignClient).validarInelegibilidade(request("EFETIVO"));
        ordem.verify(feignClient).validarInelegibilidade(request("TEMPORARIO"));
        verifyNoMoreInteractions(feignClient);
    }

    @Test
    void deveRetornarNullQuandoUltimaConsultaNaoRetornarResultado() {
        when(feignClient.validarInelegibilidade(request("SU00001")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("", "S"));
        when(feignClient.validarInelegibilidade(request("EFETIVO")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("", "N"));

        var resultado = adapter.validarInelegibilidade(response("EFETIVO", "TEMPORARIO"), "QUANTUM");

        then(resultado).isNull();
        verify(feignClient).validarInelegibilidade(request("TEMPORARIO"));
    }

    @Test
    void deveContinuarQuandoCodTravaForNulo() {
        when(feignClient.validarInelegibilidade(request("SU00001")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto(null, "S"));
        when(feignClient.validarInelegibilidade(request("EFETIVO")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("T", "N"));

        then(adapter.validarInelegibilidade(response("EFETIVO"), "QUANTUM"))
            .isEqualTo(new InelegibilidadeParamPublicoDto("T", "N"));
    }

    @Test
    void deveManterResultadoInicialQuandoListaEstiverAusenteOuVazia() {
        when(feignClient.validarInelegibilidade(request("SU00001")))
            .thenReturn(new InelegibilidadeParamPublicoResponseDto("", "S"));

        then(adapter.validarInelegibilidade(new ConsultaMargemItgQuantumDto(null, "SU00001", null), "QUANTUM"))
            .isEqualTo(new InelegibilidadeParamPublicoDto("", "S"));
        then(adapter.validarInelegibilidade(consultaMargem(null), "QUANTUM"))
            .isEqualTo(new InelegibilidadeParamPublicoDto("", "S"));
        then(adapter.validarInelegibilidade(consultaMargem(List.of()), "QUANTUM"))
            .isEqualTo(new InelegibilidadeParamPublicoDto("", "S"));
        then(adapter.validarInelegibilidade(response(), "QUANTUM"))
            .isEqualTo(new InelegibilidadeParamPublicoDto("", "S"));
    }

    @Test
    void deveRejeitarTipoDeContratacaoAusente() {
        thenThrownBy(() -> adapter.validarInelegibilidade(response(" "), "QUANTUM"))
            .isInstanceOf(InvalidInputException.class);
        verify(feignClient).validarInelegibilidade(request("SU00001"));
        verifyNoMoreInteractions(feignClient);
    }

    @Test
    void deveRejeitarRetornoOuServidorAusente() {
        var response = consultaMargem(Arrays.asList(null, new RetornoConsultaMargemItgQuantumDto(null, null)));

        thenThrownBy(() -> adapter.validarInelegibilidade(response, "QUANTUM"))
            .isInstanceOf(InvalidInputException.class);
        verify(feignClient).validarInelegibilidade(request("SU00001"));
        verifyNoMoreInteractions(feignClient);
    }

    private static InelegibilidadeParamPublicoRequestDto request(String codigo) {
        return new InelegibilidadeParamPublicoRequestDto(codigo, "QUANTUM", null, null);
    }

    private static ConsultaMargemItgQuantumDto response(String... tipos) {
        List<RetornoConsultaMargemItgQuantumDto> retornos = Arrays.stream(tipos)
            .map(tipo -> new RetornoConsultaMargemItgQuantumDto(null, new ServidorConsultaItgQuantumDto(
                null, null, null, null, null, null, null, null, tipo, null)))
            .toList();
        return consultaMargem(retornos);
    }

    private static ConsultaMargemItgQuantumDto consultaMargem(List<RetornoConsultaMargemItgQuantumDto> retornos) {
        return new ConsultaMargemItgQuantumDto(null, "SU00001", new DadosConsultaMargemItgQuantumDto(retornos));
    }
}