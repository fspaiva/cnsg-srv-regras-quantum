package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("ResultadoProcessamentoMargemMapper - Testes Unitários")
class ResultadoProcessamentoMargemMapperTest {

    private final ResultadoProcessamentoMargemMapper mapper = new ResultadoProcessamentoMargemMapper() {};

    @Test
    @DisplayName("Deve mapear lista de vínculos para o resultado")
    void deveMapearVinculosParaResultado() {
        var vinculos = List.of(
            new VinculoRespostaQuantumDto("S", "S", "MAT001", "1", "1", "TRV01", "S",
                1, "EFETIVO", "EMPRESTIMO", "", "", new BigDecimal("12.19")),
            new VinculoRespostaQuantumDto("S", "S", "MAT002", "1", "4", "", "S",
                1, "CARGO COMISSAO", "EMPRESTIMO", "", "", new BigDecimal("100"))
        );

        ResultadoProcessamentoMargemDto resultado = mapper.toResultado(vinculos);

        then(resultado.vinculos()).hasSize(2);
        then(resultado.vinculos().get(0).cdMatricula()).isEqualTo("MAT001");
        then(resultado.vinculos().get(0).vlMargemDisp()).isEqualByComparingTo(new BigDecimal("12.19"));
        then(resultado.vinculos().get(1).cdMatricula()).isEqualTo("MAT002");
        then(resultado.vinculos().get(1).vlMargemDisp()).isEqualByComparingTo(new BigDecimal("100"));
    }

    @Test
    @DisplayName("Deve mapear lista vazia para resultado com vínculos vazios")
    void deveMapearListaVaziaParaResultado() {
        ResultadoProcessamentoMargemDto resultado = mapper.toResultado(List.of());

        then(resultado.vinculos()).isEmpty();
    }

    @Test
    @DisplayName("Deve mapear lista nula para resultado com vínculos nulos")
    void deveMapearNuloParaResultadoComVinculosNulos() {
        ResultadoProcessamentoMargemDto resultado = mapper.toResultado(null);

        then(resultado.vinculos()).isNull();
    }
}
