package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.ALWAYS)
public record ContratoRefinanciado(
    String nrContrato, String dtLiberacao, Integer qtParcelasEmAberto,
    Integer qtParcelasPagas, Integer prazoTotal, BigDecimal vlContrato,
    BigDecimal vlLiquidoLiberado, BigDecimal vlParcela, BigDecimal vlSaldoDevedor,
    BigDecimal vlFinanciado, BigDecimal txCet, BigDecimal txJuros
) {
}
