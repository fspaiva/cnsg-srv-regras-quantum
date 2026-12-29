package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ResultadoProcessamentoMargemMapper {

    default ResultadoProcessamentoMargemDto toResultado(List<VinculoRespostaQuantumDto> vinculos) {
        return new ResultadoProcessamentoMargemDto(vinculos);
    }
}
