package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InelegibilidadeParamPublicoMapper {
    InelegibilidadeParamPublicoDto toDomain(InelegibilidadeParamPublicoResponseDto response);
}
