package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import org.mapstruct.factory.Mappers;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;

class ConsultaMargemItgQuantumRetJornadaMapperTest {

    private final ConsultaMargemItgQuantumRetJornadaMapper mapper = Mappers.getMapper(ConsultaMargemItgQuantumRetJornadaMapper.class);

    @Test
    void deveMontarRetJornadaComProtocoloERespostaDoQuantum() {
        var consulta = new ConsultaMargemItgQuantumDto("Sucesso", "SU00001",
            new DadosConsultaMargemItgQuantumDto(List.of()));

        var resultado = mapper.toRetJornada("PROTOCOLO", consulta);

        then(resultado.codProtocolo()).isEqualTo("PROTOCOLO");
        then(resultado.retJornada()).isSameAs(consulta);
    }

    @Test
    void devePreservarRetJornadaNulo() {
        var resultado = mapper.toRetJornada("PROTOCOLO", null);

        then(resultado.codProtocolo()).isEqualTo("PROTOCOLO");
        then(resultado.retJornada()).isNull();
    }
}
