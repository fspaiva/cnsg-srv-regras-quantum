package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.DadosContrato;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.ALWAYS)
public record DadosNegocioRefin(
    String nrContrato, String nmCliente, String nrAgencia, String nrConta,
    String nrDigConta, String meioLiberacao, String txJurosMensal, String nrCpf,
    String cdMatricula, String dtContrato, String qtParcelas, String vlPrimeiraParcela,
    String dtVencPrimeiraParcela, String vlUltimaParcela, String dtVencUltimaParcela,
    String canal, String vlTotalDevido, String vlLiberado, String vlTributo,
    String vlSeguro, String txCet, String txCetAno, String cdOrgao, String orgMatInst,
    List<ContratoRefinanciado> contratosRefinanciados,
    Object contratosRenovados
) implements DadosContrato {
}
