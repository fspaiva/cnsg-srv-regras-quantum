package br.com.bradesco.cnsg.srv.regrasquantum.application.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record MensagemRetornoAverbacao(
    String codProtocolo,
    RespostaAverbadora retJornada
) {
}
