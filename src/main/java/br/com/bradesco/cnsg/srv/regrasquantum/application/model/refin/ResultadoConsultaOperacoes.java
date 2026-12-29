package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResultadoConsultaOperacoes(
    @JsonAlias("CodigoRetorno") String codigoRetorno,
    @JsonAlias({"IsSuccess", "sucesso"}) Boolean isSuccess,
    @JsonAlias("Mensagem") String mensagem,
    List<Operacao> operacoes
) {
    public ResultadoConsultaOperacoes(Boolean sucesso, String mensagem, List<Operacao> operacoes) {
        this(null, sucesso, mensagem, operacoes);
    }

    public Boolean sucesso() {
        return isSuccess;
    }

    public record Operacao(String nrContrato, BigDecimal nrCpf, String cdMatricula,
                           String situacaoOperacao, BigDecimal nroTec) {}
}
