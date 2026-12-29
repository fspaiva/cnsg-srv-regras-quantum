package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ResultadoProcessarMargemResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.VinculoQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ResultadoProcessarMargemResponseMapper {

    @Mapping(target = "statusCode", source = "statusCode")
    @Mapping(target = "vinculos", source = "resultado.vinculos")
    ResultadoProcessarMargemResponseDto toResponse(ResultadoProcessamentoMargemDto resultado, String statusCode);

    VinculoQuantumResponseDto toVinculoResponse(VinculoRespostaQuantumDto vinculo);
}
