package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper.ConsultaMargemItgQuantumMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosNegocioDto;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.Mockito.*;

class ConsultaMargemItgQuantumAdapterTest {

    @Test
    void mapsAndDelegatesQuantumQuery() {
        var mapper = mock(ConsultaMargemItgQuantumMapper.class);
        var feign = mock(ConsultaMargemItgQuantumFeignClient.class);
        var query = new ConsultaMargemDto("PROTOCOLO", "111741", null, null, "CONSIGNADO", "MARGEM", "CONSULTAR",
            new DadosNegocioDto("12345678901", "MAT001"));
        var request = new ConsultaMargemItgQuantumRequestDto("12345678901", "111741", "MAT001", "ORG01", "PROTOCOLO");
        var response = new ConsultaMargemItgQuantumResponseDto("Sucesso", "SU00001", null);
        when(mapper.toRequetDto(query)).thenReturn(request);
        when(feign.consultarMargem(request)).thenReturn(response);
        var expected = Mappers.getMapper(ConsultaMargemItgQuantumMapper.class).toDto(response);
        when(mapper.toDto(response)).thenReturn(expected);

        var result = new ConsultaMargemItgQuantumAdapter(mapper, feign).consultarMargem(query);

        then(result).isEqualTo(expected);
        verify(feign).consultarMargem(request);
        verify(mapper).toDto(response);
    }

    @Test
    void deveRelancarFeignExceptionQuandoRequestForNulo() {
        var feign = mock(ConsultaMargemItgQuantumFeignClient.class);
        var mapper = mock(ConsultaMargemItgQuantumMapper.class);

        var query = new ConsultaMargemDto("PROTOCOLO", "111741", null, null, "CONSIGNADO", "MARGEM", "CONSULTAR",
            new DadosNegocioDto("12345678901", "MAT001"));
        var request = new ConsultaMargemItgQuantumRequestDto("12345678901", "111741", "MAT001", "ORG01", "PROTOCOLO");

        FeignException exception = mock(FeignException.class);
        when(exception.status()).thenReturn(500);
        when(exception.request()).thenReturn(null);
        when(exception.contentUTF8()).thenReturn("erro interno");
        when(mapper.toRequetDto(query)).thenReturn(request);
        when(feign.consultarMargem(request)).thenThrow(exception);

        assertThatThrownBy(() -> new ConsultaMargemItgQuantumAdapter(mapper, feign).consultarMargem(query))
            .isSameAs(exception);

        verify(feign).consultarMargem(request);
    }

    @Test
    void deveRelancarExcecaoGenericaQuandoFalhaNaoForFeignException() {
        var feign = mock(ConsultaMargemItgQuantumFeignClient.class);
        var mapper = mock(ConsultaMargemItgQuantumMapper.class);
        var query = new ConsultaMargemDto("PROTOCOLO", "111741", null, null, "CONSIGNADO", "MARGEM", "CONSULTAR",
            new DadosNegocioDto("12345678901", "MAT001"));
        var request = new ConsultaMargemItgQuantumRequestDto("12345678901", "111741", "MAT001", "ORG01", "PROTOCOLO");

        RuntimeException exception = new RuntimeException("Falha inesperada de serializacao");

        when(mapper.toRequetDto(query)).thenReturn(request);
        when(feign.consultarMargem(request)).thenThrow(exception);

        assertThatThrownBy(() -> new ConsultaMargemItgQuantumAdapter(mapper, feign).consultarMargem(query))
            .isSameAs(exception);

        verify(feign).consultarMargem(request);
    }
}
