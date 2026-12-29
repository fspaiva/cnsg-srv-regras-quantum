package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RetornoConsultaMargemItgQuantumResponseDto(
    @JsonProperty("Margens") MargensConsultaItgQuantumResponseDto margens,
    @JsonProperty("Servidor") ServidorConsultaItgQuantumResponseDto servidor
) { }
