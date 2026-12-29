package br.com.bradesco.cnsg.srv.regrasquantum.util;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.DadosContrato;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.SolicitacaoQuantum;

public final class SolicitacaoQuantumResumo {
    private SolicitacaoQuantumResumo() {
    }

    public static String gerar(SolicitacaoQuantum request) {
        if (request == null) {
            return "request=null";
        }
        DadosContrato dadosNegocio = request.dadosNegocio();
        return "codProtocolo=" + request.codProtocolo()
            + ",codConvenio=" + request.codConvenio()
            + ",produto=" + request.produto()
            + ",jornada=" + request.jornada()
            + ",nrContrato=" + (dadosNegocio == null ? null : dadosNegocio.nrContrato());
    }
}
