package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.producer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record MargemQuantumPayload(
    @JsonProperty("Produto") String produto,
    @JsonProperty("CodigoProduto") Integer codigoProduto,
    @JsonProperty("GrupoProduto") Integer grupoProduto,
    @JsonProperty("TipoReservaMargem") Integer tipoReservaMargem,
    @JsonProperty("ValorMargem") BigDecimal valorMargem,
    @JsonProperty("ValorMargemBruta") BigDecimal valorMargemBruta
) {}
