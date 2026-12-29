package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

public record ConsultaMargemDto(
    String codProtocolo,
    String codConvenio,
    String codConveniotExt,
    String nrCnpjConvenio,
    String produto,
    String jornada,
    String funcao,
    DadosNegocioDto dadosNegocio) { }
