package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record ServidorQuantumPayload(
    @JsonProperty("Cpf") BigDecimal cpf,
    @JsonProperty("Cargo") String cargo,
    @JsonProperty("CodAutarquia") Integer codAutarquia,
    @JsonProperty("CodOrgao") String codOrgao,
    @JsonProperty("DataAdmissao") String dataAdmissao,
    @JsonProperty("Matricula") String matricula,
    @JsonProperty("MatriculaInstituidor") String matriculaInstituidor,
    @JsonProperty("TipoContratacao") String tipoContratacao,
    @JsonProperty("TipoContratacaoDesc") String tipoContratacaoDesc,
    @JsonProperty("Vinculo") String vinculo
) {}
