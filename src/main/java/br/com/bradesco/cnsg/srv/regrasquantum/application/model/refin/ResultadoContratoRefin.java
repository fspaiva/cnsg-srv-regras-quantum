package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResultadoContratoRefin(
    String nrContrato,
    BigDecimal nroTec,
    String resultado,
    String motivo,
    String situacaoOperacao
) {
}
