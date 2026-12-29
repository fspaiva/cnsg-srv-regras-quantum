package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetJornadaRespostaQuantumDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Monta a resposta da jornada Quantum ({@link RetJornadaRespostaQuantumDto}) a partir do protocolo da
 * solicitação e da resposta da consulta de margem, que é repassada integralmente em {@code retJornada}.
 */
@Mapper(componentModel = "spring")
public interface ConsultaMargemItgQuantumRetJornadaMapper {

    @Mapping(target = "codProtocolo", source = "codProtocolo")
    @Mapping(target = "retJornada", source = "consulta")
    RetJornadaRespostaQuantumDto toRetJornada(String codProtocolo, ConsultaMargemItgQuantumDto consulta);
}
