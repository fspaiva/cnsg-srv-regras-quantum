package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itgquantum.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MargemConsultaItgQuantumResponseDto(
    @JsonProperty("Produto") String produto,
    @JsonProperty("CodigoProduto") Integer codigoProduto,
    @JsonProperty("GrupoProduto") Integer grupoProduto,
    @JsonProperty("TipoReservaMargem") Integer tipoReservaMargem,
    @JsonProperty("ValorMargem") BigDecimal valorMargem,
    @JsonProperty("ValorMargemBruta") BigDecimal valorMargemBruta
) {}
