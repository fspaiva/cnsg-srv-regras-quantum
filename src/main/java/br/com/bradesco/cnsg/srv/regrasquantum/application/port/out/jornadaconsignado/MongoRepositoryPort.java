package br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado;

import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import org.bson.types.ObjectId;

public interface MongoRepositoryPort {
	JornadaConsignadoModel buscarPorProtocolo(String codProtocolo);
	void inserirJornada(JornadaConsignadoModel mensagemCollection);
	void persistirDadosConsulta(JornadaConsignadoModel mensagemCollection);
	void adicionarHistorico(ObjectId id, HistoricoStatusModel historico);
}
