package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.client.feign.itg.dto;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.DadosNegocioRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record ExecucaoRefin(String codConvenio, String produto, String jornada, String codProtocolo,
                           DadosExecucao dadosNegocio) {
    public ExecucaoRefin(MensagemRefin request, List<BigDecimal> tecs) {
        this(request.codConvenio(), request.produto(), request.jornada(), request.codProtocolo(),
            new DadosExecucao(request.dadosNegocio(), List.copyOf(tecs)));
    }

    public record DadosExecucao(@JsonUnwrapped DadosNegocioRefin dados, List<BigDecimal> nrsTecRefinanciar) {}
}
