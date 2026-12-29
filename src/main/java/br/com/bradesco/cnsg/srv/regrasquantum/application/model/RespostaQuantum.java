package br.com.bradesco.cnsg.srv.regrasquantum.application.model;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ContratoRenovado;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaTecnica;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoContratoRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoRefin;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.ALWAYS)
public record RespostaQuantum(
    String operacao, String nrContrato, String seqContrato, String dtOperacao,
    String cdRetCode, String dsRetCode, String dtInicioProcessoCip,
    String nrProcessoCip, List<ContratoRenovado> contratosRenovados,
    @JsonInclude(JsonInclude.Include.NON_NULL) ResultadoConsultaTecnica consultaOperacoes,
    @JsonInclude(JsonInclude.Include.NON_NULL) List<ResultadoContratoRefin> resultadosContratos,
    @JsonInclude(JsonInclude.Include.NON_NULL) String mensagemGlobal
) {
    private static final DateTimeFormatter DATA_OPERACAO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String OPERACAO_AVERBACAO = "AVERBACAO";
    private static final String OPERACAO_REFIN = "REFIN";

    public RespostaQuantum {
        contratosRenovados = contratosRenovados == null ? List.of() : List.copyOf(contratosRenovados);
        resultadosContratos = resultadosContratos == null ? null : List.copyOf(resultadosContratos);
    }

    public static RespostaQuantum deAverbacao(String contrato, RespostaAverbadora.Resultado resultado) {
        return new RespostaQuantum(OPERACAO_AVERBACAO, contrato, resultado.nroTecTexto(), agora(),
            resultado.codigoRetorno(), resultado.mensagem(), null, null, List.of(), null, null, null);
    }

    public static RespostaQuantum deRefin(String contrato, ResultadoRefin refin) {
        RespostaAverbadora.Resultado resultado = refin.resultado();
        return new RespostaQuantum(OPERACAO_REFIN, contrato, resultado.nroTecTexto(), agora(),
            resultado.codigoRetorno(), resultado.mensagem(), null, null, refin.contratosRenovados(),
            refin.consultaOperacoes(), refin.resultadosContratos(), refin.mensagemGlobal());
    }

    private static String agora() {
        return LocalDateTime.now().format(DATA_OPERACAO);
    }
}
