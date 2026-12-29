package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResultadoConsultaTecnica(String codigoRetorno, Boolean isSuccess, String mensagem) {
}
