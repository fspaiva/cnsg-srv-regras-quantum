package br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model;

import java.util.List;

public record DadosConsultaMargemItgQuantumDto(
    List<RetornoConsultaMargemItgQuantumDto> retornoConsultaMargem
) { }
