package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.inelegibilidade.dto;

public record InelegibilidadeParamPublicoRequestDto(
    String codigoElegibilidade,
    String averbadora,
    String margem,
    String jornada
) {
}
