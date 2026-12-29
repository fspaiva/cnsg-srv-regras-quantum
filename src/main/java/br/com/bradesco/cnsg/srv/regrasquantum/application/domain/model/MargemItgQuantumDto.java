package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

public record MargemItgQuantumDto(
    String tipoMargem,
    String verbaCodigo,
    String verbaDescricao,
    String valorMargemDisponivel
) { }
