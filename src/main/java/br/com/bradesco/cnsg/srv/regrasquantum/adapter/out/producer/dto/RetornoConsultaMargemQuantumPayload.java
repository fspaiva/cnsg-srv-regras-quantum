package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RetornoConsultaMargemQuantumPayload(
    @JsonProperty("Margens") MargensQuantumPayload margens,
    @JsonProperty("Servidor") ServidorQuantumPayload servidor
) {}
