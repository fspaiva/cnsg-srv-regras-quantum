package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto;

import jakarta.validation.constraints.NotBlank;

public record InelegibilidadeParamPublicoResponseDto(
    @NotBlank String codTrava,
    @NotBlank String elegivel
) {
}
