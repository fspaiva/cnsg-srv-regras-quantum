package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

public record RetornoConsultaMargemItgQuantumDto(
    MargensConsultaItgQuantumDto margens,
    ServidorConsultaItgQuantumDto servidor
) { }
