package br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.margem;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ResultadoProcessamentoMargemDto;

public interface OrquestraConsultaMargemUseCase {
	ResultadoProcessamentoMargemDto executarOrquestracao(ConsultaMargemDto consultaMargemQueryDto);
}
