package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record ContratoRenovado(String nrContrato, String nroTec) {
}
