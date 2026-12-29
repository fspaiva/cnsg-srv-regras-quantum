package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto;

import jakarta.validation.constraints.NotBlank;

public record ConsultaMargemItgQuantumRequestDto(
    @NotBlank String nrCpf,
    @NotBlank String nrConvenio,
    String nrMatricula,
    String nrOrgao,
    String protocolo
) {
}
