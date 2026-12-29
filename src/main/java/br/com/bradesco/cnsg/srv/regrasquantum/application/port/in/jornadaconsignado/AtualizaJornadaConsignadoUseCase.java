package br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado;

import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;

import java.util.List;

public interface AtualizaJornadaConsignadoUseCase {
	void atualizaConsulta(JornadaConsignadoTratarModel jornadaConsignadoTratarModel,
                          List<VinculoRespostaQuantumDto> vinculos);
}
