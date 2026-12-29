package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

import java.math.BigDecimal;

public record ServidorConsultaItgQuantumDto(
    BigDecimal cpf,
    String cargo,
    Integer codAutarquia,
    String codOrgao,
    String dataAdmissao,
    String matricula,
    String matriculaInstituidor,
    String tipoContratacao,
    String tipoContratacaoDesc,
    String vinculo
) {}
