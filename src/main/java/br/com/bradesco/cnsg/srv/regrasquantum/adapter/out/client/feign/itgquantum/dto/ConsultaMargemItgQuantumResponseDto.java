package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Resposta da consulta de margem com a estrutura e os nomes de campo do Quantum (ConsultaMargemRetorno).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConsultaMargemItgQuantumResponseDto(
    @JsonProperty("Mensagem") String mensagem,
    @JsonProperty("CodigoRetorno") String codigoRetorno,
    @JsonProperty("Dados") DadosConsultaMargemItgQuantumResponseDto dados) {}
