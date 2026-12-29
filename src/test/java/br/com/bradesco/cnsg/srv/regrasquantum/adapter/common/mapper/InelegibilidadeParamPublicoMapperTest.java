package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto.InelegibilidadeParamPublicoResponseDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.BDDAssertions.then;

class InelegibilidadeParamPublicoMapperTest {

    private final InelegibilidadeParamPublicoMapper mapper = new InelegibilidadeParamPublicoMapperImpl();

    @Test
    void mapsResponseAndHandlesNull() {
        var result = mapper.toDomain(new InelegibilidadeParamPublicoResponseDto("T", "N"));

        then(result.codTrava()).isEqualTo("T");
        then(result.elegivel()).isEqualTo("N");
        then(mapper.toDomain(null)).isNull();
    }
}
