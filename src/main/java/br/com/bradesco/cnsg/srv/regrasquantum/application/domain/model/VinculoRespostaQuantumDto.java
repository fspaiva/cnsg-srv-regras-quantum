package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

import java.math.BigDecimal;

public record VinculoRespostaQuantumDto(
    String autorizacaoEmprestimo,
    String autorizacaoPortabilidade,
    String cdMatricula,
    String codOrgao,
    String codSituacaoFuncional,
    String codTrava,
    String elegivel,
    Integer codigoTipoMargem,
    String desCargo,
    String descricaoTipoMargem,
    String nmOrgao,
    String nome,
    BigDecimal vlMargemDisp
) {
}
