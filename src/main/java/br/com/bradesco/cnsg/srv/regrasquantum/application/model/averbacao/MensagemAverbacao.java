package br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.SolicitacaoQuantum;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record MensagemAverbacao(
    String codConvenio, String produto, String jornada, String codProtocolo,
    DadosNegocioAverbacao dadosNegocio
) implements SolicitacaoQuantum {
}
