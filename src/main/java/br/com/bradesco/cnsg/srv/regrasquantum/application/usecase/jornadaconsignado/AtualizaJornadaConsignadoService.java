package br.com.bradesco.cnsg.srv.regrasquantum.application.usecase.jornadaconsignado;


import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.VinculoRespostaQuantumDto;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.enumarator.HistoricoEstadoJornadaEnum;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.HistoricoStatusTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.JornadaConsignadoTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.domain.model.jornadaconsignado.RetentativaTratarModel;
import br.com.bradesco.cnsg.srv.regrasquantum.application.mapper.JornadaConsignadoMapper;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.in.jornadaconsignado.AtualizaJornadaConsignadoUseCase;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AtualizaJornadaConsignadoService implements AtualizaJornadaConsignadoUseCase {

    private final MongoRepositoryPort mongoRepositoryPort;

	public AtualizaJornadaConsignadoService(MongoRepositoryPort mongoRepositoryPort) {
		this.mongoRepositoryPort = mongoRepositoryPort;
	}

	@Override
	public void atualizaConsulta(JornadaConsignadoTratarModel mensagemCollectionModel,
                                 List<VinculoRespostaQuantumDto> vinculosRespostaQuantumDto) {
        String codProtocolo = exigirProtocolo(mensagemCollectionModel.getcProtJornd());
		mensagemCollectionModel.addHistoricoStatus(
            new HistoricoStatusTratarModel(
				LocalDateTime.now(),
            HistoricoEstadoJornadaEnum.EM_PROCESSO.estado(),
				null
		));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put(
            "sContdTransPrincRespt",
            JornadaConsignadoMapper.INSTANCE.toObjectMapOrEmpty(mensagemCollectionModel.getsContdTransPrincRespt())
        );

        Map<String, Object> sContdTransPrincRespt = JornadaConsignadoMapper.INSTANCE.withoutNullValues(payload);
        Map<String, Object> sContdResptJornd = JornadaConsignadoMapper.INSTANCE.toWrappedMap(vinculosRespostaQuantumDto);

		JornadaConsignadoTratarModel jornadaConsignadoTratarModel = JornadaConsignadoTratarModel.builder()
			.id(mensagemCollectionModel.getId())
            .sContdRquisJornd(
                JornadaConsignadoMapper.INSTANCE.toObjectMapOrEmpty(mensagemCollectionModel.getsContdRquisJornd()))
			.sContdResptJornd(sContdResptJornd)
            .sContdTransPrincRespt(sContdTransPrincRespt)
            .cRetorJornd(valorOuVazio(mensagemCollectionModel.getcRetorJornd()))
			.rRetorJornd(valorOuVazio(mensagemCollectionModel.getrRetorJornd()))
			.cProtJornd(codProtocolo)
            .sTentvJornd(normalizarRetentativa(mensagemCollectionModel.getsTentvJornd()))
            .nPriorJornd(mensagemCollectionModel.getnPriorJornd() == null
                ? 0
                : mensagemCollectionModel.getnPriorJornd())
			.iProdtTrans(valorOuVazio(mensagemCollectionModel.getiProdtTrans()))
			.iJorndTrans(valorOuVazio(mensagemCollectionModel.getiJorndTrans()))
			.aHistEstJornd(mensagemCollectionModel.getaHistEstJornd())
			.build();

        mongoRepositoryPort.persistirDadosConsulta(
			JornadaConsignadoMapper.INSTANCE.jornadaConsignadoTratarModelToJornadaConsignadoModel(jornadaConsignadoTratarModel)
		);
	}

    private String exigirProtocolo(String codProtocolo) {
        if (codProtocolo == null || codProtocolo.isBlank()) {
            throw new IllegalStateException("Protocolo ausente na jornada consignado");
        }
        return codProtocolo;
    }

    private String valorOuVazio(String value) {
        return value == null ? "" : value;
    }

    private RetentativaTratarModel normalizarRetentativa(RetentativaTratarModel retentativa) {
        int tentativas = retentativa == null || retentativa.getqTentvRstteJornd() == null
            ? 0
            : retentativa.getqTentvRstteJornd();
        LocalDateTime proximaTentativa = retentativa == null ? null : retentativa.getdProxTentvJornd();
        return new RetentativaTratarModel(tentativas,
            proximaTentativa == null ? LocalDateTime.now() : proximaTentativa);
    }
}
