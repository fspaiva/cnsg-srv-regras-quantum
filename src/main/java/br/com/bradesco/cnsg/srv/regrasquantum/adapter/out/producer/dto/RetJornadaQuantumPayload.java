package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RetJornadaQuantumPayload(
    @JsonProperty("Mensagem") String mensagem,
    @JsonProperty("CodigoRetorno") String codigoRetorno,
    @JsonProperty("Dados") DadosQuantumPayload dados
) {}
