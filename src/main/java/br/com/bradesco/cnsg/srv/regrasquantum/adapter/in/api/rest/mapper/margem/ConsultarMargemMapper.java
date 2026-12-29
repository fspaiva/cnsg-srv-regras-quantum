package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ConsultarMargemRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosNegocioDto;

@Mapper(componentModel = "spring")
public interface ConsultarMargemMapper {

    @Mapping(target = "dadosNegocio", source = "request")
    ConsultaMargemDto toDomain(ConsultarMargemRequestDto request);

    @Mapping(target = "nrCpf", source = "nrCpf")
    @Mapping(target = "nrMatricula", source = "matricula")
    DadosNegocioDto toDadosNegocio(ConsultarMargemRequestDto request);
}
