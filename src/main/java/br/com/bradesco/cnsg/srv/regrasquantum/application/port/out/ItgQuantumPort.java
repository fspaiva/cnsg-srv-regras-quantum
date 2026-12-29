package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out;

import br.com.bradesco.cnsg.srv.regrasquantum.application.model.RespostaAverbadora;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.averbacao.MensagemAverbacao;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ConsultaOperacoes;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.MensagemRefin;
import br.com.bradesco.cnsg.srv.regrasquantum.application.model.refin.ResultadoConsultaOperacoes;
import java.math.BigDecimal;
import java.util.List;

public interface ItgQuantumPort {
    RespostaAverbadora averbar(MensagemAverbacao request);
    ResultadoConsultaOperacoes consultarOperacoes(ConsultaOperacoes consulta);
    RespostaAverbadora refinanciar(MensagemRefin request, List<BigDecimal> tecsElegiveis);
}
