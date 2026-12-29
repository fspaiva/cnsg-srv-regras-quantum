package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

public record ConsultaMargemItgQuantumDto(
    String mensagem,
    String codigoRetorno,
    DadosConsultaMargemItgQuantumDto dados
) {}
