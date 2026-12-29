package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MensagemQuantumPayload(
    @JsonProperty("CodProtocolo") String codProtocolo,
    @JsonProperty("RetJornada") RetJornadaQuantumPayload retJornada
) {}
