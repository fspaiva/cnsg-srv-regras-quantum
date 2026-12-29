package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.inelegibilidade;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.ConsultaMargemItgQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.InelegibilidadeParamPublicoDto;

public interface InelegibilidadeParamPublicoPort {

    InelegibilidadeParamPublicoDto validarInelegibilidade(ConsultaMargemItgQuantumDto consultaMargemItgQuantumDto, String averbadora);

}
