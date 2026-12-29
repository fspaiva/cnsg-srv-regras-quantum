package br.com.bradesco.cnsg.srv.regrasquantum.application.mapper;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.DadosConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargemConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.MargensConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.RetornoConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ServidorConsultaItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.QuantidadeVinculosInvalidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.stream.IntStream;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

class ConsultaMargemItgQuantumVinculoMapperTest {

    private final ConsultaMargemItgQuantumVinculoMapper mapper = new ConsultaMargemItgQuantumVinculoMapper();

    @Test
    void deveGerarUmVinculoPorMargemDeEmprestimo() {
        var consulta = consulta(
            retorno(servidor("MAT001"), margem("EMPRESTIMO", "100.50"), margem("CARTAO", "50.00")),
            retorno(servidor("MAT002"), margem("EMPRESTIMO", "75.00")));

        var vinculos = mapper.toVinculos(consulta, "TRV01", "S");

        then(vinculos).hasSize(2);
        var vinculo = vinculos.get(0);
        then(vinculo.cdMatricula()).isEqualTo("MAT001");
        then(vinculo.codOrgao()).isEqualTo("ORG01");
        then(vinculo.codSituacaoFuncional()).isEqualTo("ATIVO");
        then(vinculo.codTrava()).isEqualTo("TRV01");
        then(vinculo.elegivel()).isEqualTo("S");
        then(vinculo.codigoTipoMargem()).isEqualTo(1);
        then(vinculo.desCargo()).isEqualTo("ANALISTA");
        then(vinculo.descricaoTipoMargem()).isEqualTo("EMPRESTIMO");
        then(vinculo.nmOrgao()).isEmpty();
        then(vinculo.nome()).isEmpty();
        then(vinculo.vlMargemDisp()).isEqualByComparingTo("100.50");
        then(vinculo.autorizacaoEmprestimo()).isNull();
        then(vinculo.autorizacaoPortabilidade()).isNull();
        then(vinculos.get(1).cdMatricula()).isEqualTo("MAT002");
    }

    @Test
    void devePreencherCamposAusentesComVazio() {
        var servidorVazio = new ServidorConsultaItgQuantumDto(null, null, null, null, null, null, null, null, null, null);

        var vinculo = mapper.toVinculos(consulta(retorno(servidorVazio, margem("EMPRESTIMO", "1"))), null, null).get(0);

        then(vinculo.cdMatricula()).isEmpty();
        then(vinculo.codOrgao()).isEmpty();
        then(vinculo.codSituacaoFuncional()).isEmpty();
        then(vinculo.codTrava()).isEmpty();
        then(vinculo.elegivel()).isEmpty();
        then(vinculo.desCargo()).isEmpty();
    }

    @Test
    void deveIgnorarRetornosSemServidorOuSemMargens() {
        var consulta = consulta(
            null,
            retorno(null, margem("EMPRESTIMO", "1")),
            new RetornoConsultaMargemItgQuantumDto(null, servidor("MAT-SEM-MARGENS")),
            new RetornoConsultaMargemItgQuantumDto(new MargensConsultaItgQuantumDto(null), servidor("MAT-LISTA-NULA")),
            retorno(servidor("MAT-NULO"), (MargemConsultaItgQuantumDto) null),
            retorno(servidor("MAT-VALIDO"), margem("EMPRESTIMO", "10.00")));

        var vinculos = mapper.toVinculos(consulta, "TRV01", "S");

        then(vinculos).hasSize(1);
        then(vinculos.get(0).cdMatricula()).isEqualTo("MAT-VALIDO");
    }

    @Test
    void deveRetornarListaVaziaQuandoNenhumaMargemForDeEmprestimo() {
        var consulta = consulta(retorno(servidor("MAT001"), margem("CARTAO", "50.00"), margem(null, "1")));

        then(mapper.toVinculos(consulta, "TRV01", "S")).isEmpty();
    }

    @Test
    void deveAceitarCincoVinculos() {
        var retornos = IntStream.range(0, 5)
            .mapToObj(index -> retorno(servidor("MAT00" + index), margem("EMPRESTIMO", "1")))
            .toArray(RetornoConsultaMargemItgQuantumDto[]::new);

        then(mapper.toVinculos(consulta(retornos), "TRV01", "S")).hasSize(5);
    }

    @Test
    void deveRejeitarMaisDeCincoVinculos() {
        var retornos = IntStream.range(0, 2)
            .mapToObj(index -> retorno(servidor("MAT00" + index),
                margem("EMPRESTIMO", "1"), margem("EMPRESTIMO", "2"), margem("EMPRESTIMO", "3")))
            .toArray(RetornoConsultaMargemItgQuantumDto[]::new);

        thenThrownBy(() -> mapper.toVinculos(consulta(retornos), "TRV01", "S"))
            .isInstanceOf(QuantidadeVinculosInvalidaException.class)
            .hasMessageContaining("Quantidade encontrada: 6")
            .extracting("quantidade").isEqualTo(6);
    }

    @Test
    void deveRetornarListaVaziaQuandoConsultaOuDadosEstiveremAusentes() {
        then(mapper.toVinculos(null, null, null)).isEmpty();
        then(mapper.toVinculos(new ConsultaMargemItgQuantumDto(null, null, null), null, null)).isEmpty();
        then(mapper.toVinculos(
            new ConsultaMargemItgQuantumDto(null, null, new DadosConsultaMargemItgQuantumDto(null)), null, null))
            .isEmpty();
    }

    private static ConsultaMargemItgQuantumDto consulta(RetornoConsultaMargemItgQuantumDto... retornos) {
        return new ConsultaMargemItgQuantumDto("Sucesso", "SU00001",
            new DadosConsultaMargemItgQuantumDto(Arrays.asList(retornos)));
    }

    private static RetornoConsultaMargemItgQuantumDto retorno(ServidorConsultaItgQuantumDto servidor,
                                                              MargemConsultaItgQuantumDto... margens) {
        return new RetornoConsultaMargemItgQuantumDto(new MargensConsultaItgQuantumDto(Arrays.asList(margens)), servidor);
    }

    private static ServidorConsultaItgQuantumDto servidor(String matricula) {
        return new ServidorConsultaItgQuantumDto(new BigDecimal("12345678901"), "ANALISTA", 7, "ORG01",
            "2010-03-01", matricula, null, "01", "EFETIVO", "ATIVO");
    }

    private static MargemConsultaItgQuantumDto margem(String produto, String valor) {
        return new MargemConsultaItgQuantumDto(produto, 10, 2, 1, new BigDecimal(valor), null);
    }
}
