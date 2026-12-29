package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConsultaMargemItgQuantumMapper {
    ConsultaMargemItgQuantumDto toDto(ConsultaMargemItgQuantumResponseDto response);

    @Mapping(target = "nrCpf", source = "dadosNegocio.nrCpf")
    @Mapping(target = "nrMatricula", source = "dadosNegocio.nrMatricula")
    @Mapping(target = "nrConvenio", source = "codConvenio")
    @Mapping(target = "protocolo", source = "codProtocolo")
    ConsultaMargemItgQuantumRequestDto toRequetDto(ConsultaMargemDto consultaMargemDto);

}
