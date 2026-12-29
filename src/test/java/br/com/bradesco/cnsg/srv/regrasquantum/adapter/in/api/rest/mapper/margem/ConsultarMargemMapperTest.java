package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ConsultarMargemRequestDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosNegocioDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("ConsultarMargemMapper - Testes Unitários")
class ConsultarMargemMapperTest {

    private final ConsultarMargemMapper mapper = Mappers.getMapper(ConsultarMargemMapper.class);

    @Test
    @DisplayName("Deve converter o request REST com query params para o modelo de domínio")
    void deveConverterRequestParaDominio() {
        var request = new ConsultarMargemRequestDto("12345678901", "MAT001", "MARGEM", "CONSIGNADO",
            "CONSULTAR", "111741", "102teste", "090213788000107", "PROTO-001");

        var resultado = mapper.toDomain(request);

        then(resultado).isEqualTo(new ConsultaMargemDto("PROTO-001", "111741", "102teste", "090213788000107",
            "CONSIGNADO", "MARGEM", "CONSULTAR", new DadosNegocioDto("12345678901", "MAT001")));
    }

    @Test
    @DisplayName("Deve mapear matricula do request para nrMatricula do domínio")
    void deveMapearMatriculaParaNrMatricula() {
        var request = new ConsultarMargemRequestDto("12345678901", "a2334", "NOVO", "PUBLICO",
            "MF", "124000000102", null, null, null);

        var resultado = mapper.toDomain(request);

        then(resultado.dadosNegocio().nrMatricula()).isEqualTo("a2334");
        then(resultado.dadosNegocio().nrCpf()).isEqualTo("12345678901");
    }

    @Test
    @DisplayName("Deve retornar nulo para request nulo")
    void deveTratarEntradasNulas() {
        then(mapper.toDomain(null)).isNull();
    }

    @Test
    @DisplayName("Deve mapear campos opcionais como nulos quando não informados")
    void deveMapearCamposOpcionaisNulos() {
        var request = new ConsultarMargemRequestDto("12345678901", "MAT001", "MARGEM", "CONSIGNADO",
            "CONSULTAR", "111741", null, null, null);

        var resultado = mapper.toDomain(request);

        then(resultado.codConveniotExt()).isNull();
        then(resultado.nrCnpjConvenio()).isNull();
        then(resultado.codProtocolo()).isNull();
        then(resultado.codConvenio()).isEqualTo("111741");
    }
}
