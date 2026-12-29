package br.com.bradesco.cnsg.srv.regrasquantum.adapter.common.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ConsultaMargemItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.DadosConsultaMargemItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.MargemConsultaItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.MargensConsultaItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.RetornoConsultaMargemItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto.ServidorConsultaItgQuantumResponseDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargemConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;

@DisplayName("ConsultaMargemItgQuantumMapper - Testes Unitários")
class ConsultaMargemItgQuantumMapperTest {

    private final ConsultaMargemItgQuantumMapper mapper = Mappers.getMapper(ConsultaMargemItgQuantumMapper.class);

    @Test
    @DisplayName("Deve converter toda a resposta Quantum para os modelos de domínio")
    void deveConverterRespostaQuantum() {
        var resposta = new ConsultaMargemItgQuantumResponseDto(
            "Consulta realizada com sucesso",
            "SU00001",
            new DadosConsultaMargemItgQuantumResponseDto(List.of(new RetornoConsultaMargemItgQuantumResponseDto(
                new MargensConsultaItgQuantumResponseDto(List.of(
                    new MargemConsultaItgQuantumResponseDto("EMPRESTIMO", 10, 2, 1,
                        new BigDecimal("1500.50"), new BigDecimal("1800.00")),
                    new MargemConsultaItgQuantumResponseDto("CARTAO", 20, 3, 2,
                        new BigDecimal("300.00"), new BigDecimal("400.00")))),
                new ServidorConsultaItgQuantumResponseDto(new BigDecimal("12345678901"), "ANALISTA", 7, "ORG01",
                    "2010-03-01", "MAT001", "INST01", "01", "EFETIVO", "ATIVO"))))
        );

        var resultado = mapper.toDto(resposta);

        then(resultado.mensagem()).isEqualTo("Consulta realizada com sucesso");
        then(resultado.codigoRetorno()).isEqualTo("SU00001");
        then(resultado.dados().retornoConsultaMargem()).hasSize(1);
        var retorno = resultado.dados().retornoConsultaMargem().get(0);
        then(retorno.margens().margem()).hasSize(2);
        var margem = retorno.margens().margem().get(0);
        then(margem.produto()).isEqualTo("EMPRESTIMO");
        then(margem.codigoProduto()).isEqualTo(10);
        then(margem.grupoProduto()).isEqualTo(2);
        then(margem.tipoReservaMargem()).isEqualTo(1);
        then(margem.valorMargem()).isEqualByComparingTo("1500.50");
        then(margem.valorMargemBruta()).isEqualByComparingTo("1800.00");
        then(retorno.margens().margem().get(1).produto()).isEqualTo("CARTAO");
        var servidor = retorno.servidor();
        then(servidor.cpf()).isEqualByComparingTo("12345678901");
        then(servidor.cargo()).isEqualTo("ANALISTA");
        then(servidor.codAutarquia()).isEqualTo(7);
        then(servidor.codOrgao()).isEqualTo("ORG01");
        then(servidor.dataAdmissao()).isEqualTo("2010-03-01");
        then(servidor.matricula()).isEqualTo("MAT001");
        then(servidor.matriculaInstituidor()).isEqualTo("INST01");
        then(servidor.tipoContratacao()).isEqualTo("01");
        then(servidor.tipoContratacaoDesc()).isEqualTo("EFETIVO");
        then(servidor.vinculo()).isEqualTo("ATIVO");
    }

    @Test
    @DisplayName("Deve retornar nulo ao mapear resposta ou consulta nula")
    void deveRetornarNuloParaEntradasNulas() {
        then(mapper.toDto(null)).isNull();
        then(mapper.toRequetDto(null)).isNull();
    }

    @Test
    @DisplayName("Deve preservar estruturas nulas da resposta Quantum")
    void devePreservarEstruturasNulas() {
        then(mapper.toDto(new ConsultaMargemItgQuantumResponseDto("mensagem", "retorno", null)).dados()).isNull();

        then(mapper.toDto(new ConsultaMargemItgQuantumResponseDto(null, null,
            new DadosConsultaMargemItgQuantumResponseDto(null))).dados().retornoConsultaMargem()).isNull();

        var comElementosNulos = mapper.toDto(new ConsultaMargemItgQuantumResponseDto(null, null,
            new DadosConsultaMargemItgQuantumResponseDto(Arrays.asList(
                null,
                new RetornoConsultaMargemItgQuantumResponseDto(null, null),
                new RetornoConsultaMargemItgQuantumResponseDto(new MargensConsultaItgQuantumResponseDto(null), null),
                new RetornoConsultaMargemItgQuantumResponseDto(
                    new MargensConsultaItgQuantumResponseDto(Arrays.asList((MargemConsultaItgQuantumResponseDto) null)),
                    null))))).dados().retornoConsultaMargem();

        then(comElementosNulos).hasSize(4);
        then(comElementosNulos.get(0)).isNull();
        then(comElementosNulos.get(1)).isEqualTo(new RetornoConsultaMargemItgQuantumDto(null, null));
        then(comElementosNulos.get(2).margens().margem()).isNull();
        then(comElementosNulos.get(3).margens().margem()).containsExactly((MargemConsultaItgQuantumDto) null);
    }
}