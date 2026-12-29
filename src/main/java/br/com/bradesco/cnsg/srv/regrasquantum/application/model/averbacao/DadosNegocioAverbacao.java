package br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.DadosContrato;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record DadosNegocioAverbacao(
    String nrContrato, String nmCliente, String nrAgencia, String nrConta,
    String nrDigConta, String meioLiberacao, String txJurosMensal, String nrCpf,
    String cdMatricula, String dtContrato, String qtParcelas, String vlPrimeiraParcela,
    String dtVencPrimeiraParcela, String vlUltimaParcela, String dtVencUltimaParcela,
    String canal, String vlTotalDevido, String vlLiberado, String vlTributo,
    String vlSeguro, String txCet, String txCetAno, String cdOrgao, String orgMatInst,
    String cnpjConvenio, String codConvenioExt
) implements DadosContrato {
}
