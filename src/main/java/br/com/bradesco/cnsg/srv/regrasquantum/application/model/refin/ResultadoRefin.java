package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import java.util.List;

public record ResultadoRefin(
    RespostaAverbadora resposta,
    List<ContratoRenovado> contratosRenovados,
    ResultadoConsultaTecnica consultaOperacoes,
    List<ResultadoContratoRefin> resultadosContratos,
    String mensagemGlobal
) {
    public ResultadoRefin {
        contratosRenovados = contratosRenovados == null ? List.of() : List.copyOf(contratosRenovados);
        resultadosContratos = resultadosContratos == null ? null : List.copyOf(resultadosContratos);
    }

    public static ResultadoRefin erro(String codigo, String mensagem) {
        return negado(codigo, mensagem, null, null, null);
    }

    public static ResultadoRefin negado(String codigo, String mensagem, ResultadoConsultaTecnica consulta,
                                        List<ResultadoContratoRefin> resultados, String mensagemGlobal) {
        return new ResultadoRefin(RespostaAverbadora.erro(RespostaAverbadora.Envelope.REFINANCIAMENTO, codigo,
            mensagem), List.of(), consulta, resultados, mensagemGlobal);
    }

    public RespostaAverbadora.Resultado resultado() {
        return resposta == null ? null : resposta.resultado();
    }
}
