package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.mapper.margem;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.ResultadoProcessarMargemResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem.VinculoQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("ResultadoProcessarMargemResponseMapper - Testes Unitários")
class ResultadoProcessarMargemResponseMapperTest {

    private final ResultadoProcessarMargemResponseMapper mapper =
        Mappers.getMapper(ResultadoProcessarMargemResponseMapper.class);

    @Test
    @DisplayName("Deve mapear resultado do domínio para response REST com statusCode e vínculos")
    void deveMapearResultadoParaResponse() {
        var vinculos = List.of(
            new VinculoRespostaQuantumDto("S", "S", "18", "1", "1", "", "S",
                1, "EFETIVO", "EMPRESTIMO", "", "", new BigDecimal("12.19")),
            new VinculoRespostaQuantumDto("S", "S", "19", "1", "4", "", "S",
                1, "CARGO COMISSAO", "EMPRESTIMO", "", "", new BigDecimal("100"))
        );
        var resultado = new ResultadoProcessamentoMargemDto(vinculos);

        ResultadoProcessarMargemResponseDto response = mapper.toResponse(resultado, "200");

        then(response.statusCode()).isEqualTo("200");
        then(response.vinculos()).hasSize(2);
        then(response.vinculos().get(0).cdMatricula()).isEqualTo("18");
        then(response.vinculos().get(0).vlMargemDisp()).isEqualByComparingTo(new BigDecimal("12.19"));
        then(response.vinculos().get(0).descricaoTipoMargem()).isEqualTo("EMPRESTIMO");
        then(response.vinculos().get(0).desCargo()).isEqualTo("EFETIVO");
        then(response.vinculos().get(1).cdMatricula()).isEqualTo("19");
        then(response.vinculos().get(1).desCargo()).isEqualTo("CARGO COMISSAO");
    }

    @Test
    @DisplayName("Deve mapear todos os campos de VinculoRespostaQuantumDto para VinculoQuantumResponseDto")
    void deveMapearTodosOsCamposDoVinculo() {
        var vinculoDomain = new VinculoRespostaQuantumDto("S", "N", "MAT001", "ORG01", "1",
            "TRV01", "S", 2, "ANALISTA", "CARTAO", "ORGAO X", "JOAO", new BigDecimal("500.75"));

        VinculoQuantumResponseDto response = mapper.toVinculoResponse(vinculoDomain);

        then(response.autorizacaoEmprestimo()).isEqualTo("S");
        then(response.autorizacaoPortabilidade()).isEqualTo("N");
        then(response.cdMatricula()).isEqualTo("MAT001");
        then(response.codOrgao()).isEqualTo("ORG01");
        then(response.codSituacaoFuncional()).isEqualTo("1");
        then(response.codTrava()).isEqualTo("TRV01");
        then(response.elegivel()).isEqualTo("S");
        then(response.codigoTipoMargem()).isEqualTo(2);
        then(response.desCargo()).isEqualTo("ANALISTA");
        then(response.descricaoTipoMargem()).isEqualTo("CARTAO");
        then(response.nmOrgao()).isEqualTo("ORGAO X");
        then(response.nome()).isEqualTo("JOAO");
        then(response.vlMargemDisp()).isEqualByComparingTo(new BigDecimal("500.75"));
    }

    @Test
    @DisplayName("Deve mapear resultado com vínculos vazios")
    void deveMapearResultadoComVinculosVazios() {
        var resultado = new ResultadoProcessamentoMargemDto(List.of());

        ResultadoProcessarMargemResponseDto response = mapper.toResponse(resultado, "200");

        then(response.statusCode()).isEqualTo("200");
        then(response.vinculos()).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar null para vínculo nulo")
    void deveRetornarNullParaVinculoNulo() {
        then(mapper.toVinculoResponse(null)).isNull();
    }
}
