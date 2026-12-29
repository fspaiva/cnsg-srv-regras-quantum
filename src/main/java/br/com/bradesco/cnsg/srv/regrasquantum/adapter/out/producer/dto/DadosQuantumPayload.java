package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record DadosQuantumPayload(
    @JsonProperty("RetornoConsultaMargem") List<RetornoConsultaMargemQuantumPayload> retornoConsultaMargem
) {}
