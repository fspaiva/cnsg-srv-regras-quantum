package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem;

import java.math.BigDecimal;

public record VinculoQuantumResponseDto(
    String autorizacaoEmprestimo,
    String autorizacaoPortabilidade,
    String cdMatricula,
    String codOrgao,
    String codSituacaoFuncional,
    String codTrava,
    Integer codigoTipoMargem,
    String desCargo,
    String descricaoTipoMargem,
    String elegivel,
    String nmOrgao,
    String nome,
    BigDecimal vlMargemDisp
) { }
