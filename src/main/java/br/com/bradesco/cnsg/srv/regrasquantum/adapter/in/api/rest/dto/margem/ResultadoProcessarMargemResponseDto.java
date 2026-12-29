package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.api.rest.dto.margem;

import java.util.List;

public record ResultadoProcessarMargemResponseDto(
    String statusCode,
    List<VinculoQuantumResponseDto> vinculos
) { }
