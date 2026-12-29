package br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.SolicitacaoQuantum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.ALWAYS)
public record MensagemRefin(
    String codConvenio, String produto, String jornada, String codProtocolo,
    DadosNegocioRefin dadosNegocio
) implements SolicitacaoQuantum {
}
