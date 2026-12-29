package br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.jornadaconsignado;

import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.JornadaConsignadoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.MensagemCollectionNotFoundException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.BuscaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class BuscaJornadaConsignadoService implements BuscaJornadaConsignadoUseCase {

	private final MongoRepositoryPort mongoRepositoryPort;

	public BuscaJornadaConsignadoService(MongoRepositoryPort mongoRepositoryPort) {
		this.mongoRepositoryPort = mongoRepositoryPort;
	}

	@Override
	public JornadaConsignadoTratarModel buscaJornadaConsignado(String codProtocolo) {
		JornadaConsignadoModel jornadaConsignadoModel = mongoRepositoryPort.buscarPorProtocolo(codProtocolo);
		if (Objects.isNull(jornadaConsignadoModel)) {
			throw new MensagemCollectionNotFoundException("",
					"Historico da consulta da margem nao encontrado com o protocolo ->: " + codProtocolo);
		}
		return JornadaConsignadoMapper.INSTANCE.jornadaConsignadoModelToJornadaConsignadoTratarModel(jornadaConsignadoModel);
	}

}
