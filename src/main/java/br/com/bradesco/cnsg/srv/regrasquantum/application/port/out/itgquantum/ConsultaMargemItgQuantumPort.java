package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.itgquantum;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemDto;

public interface ConsultaMargemItgQuantumPort {

    ConsultaMargemItgQuantumDto consultarMargem(ConsultaMargemDto consultaMargemQueryDto);

}
