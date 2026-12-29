package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

public record StatusNegocioItgQuantumDto(
    String codigo,
    String mensagem,
    Boolean sucesso
) {}
