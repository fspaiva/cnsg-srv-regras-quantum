package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.database;

import br.com.bradesco.cnsg.lib.config.MongoConnectionFactory;
import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.lib.repository.JornadaConsignadoMongoRepository;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.MongoPersistenceException;
import br.com.bradesco.cnsg.srv.regrasquantum.application.port.out.jornadaconsignado.MongoRepositoryPort;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JornadaConsignadoMongoAdapter implements MongoRepositoryPort {

	private final JornadaConsignadoMongoRepository repository;
    private final MongoCollection<Document> collection;

    private static final Logger LOG = LoggerFactory.getLogger(JornadaConsignadoMongoAdapter.class);

	public JornadaConsignadoMongoAdapter(JornadaConsignadoMongoRepository repository,
            MongoConnectionFactory connectionFactory, @Value("${mongodb.collection}") String collectionName) {
		this.repository = repository;
        this.collection = connectionFactory.createConnection().getCollection(collectionName);
	}

	@Override
	public JornadaConsignadoModel buscarPorProtocolo(String codProtocolo) {
        LOG.info("buscar-jornada-consignado-codprotocolo: cod-protocolo={}", codProtocolo);
		return repository.findByProtocolo(codProtocolo);
	}

	@Override
	public void inserirJornada(JornadaConsignadoModel jornadaConsignadoModel) {
		try {
			repository.insert(jornadaConsignadoModel);
			LOG.info("inserir-jornada-consignado: model={}", jornadaConsignadoModel);
		} catch (MongoException e) {
			LOG.error("inserir-jornada-consignado: model={}", jornadaConsignadoModel, e);
			throw new MongoPersistenceException("", "Erro ao persistir jornada no MongoDB", e);
		}
	}

	@Override
	public void persistirDadosConsulta(JornadaConsignadoModel jornadaConsignadoModel) {
		try {
			repository.update(jornadaConsignadoModel.id().toString(), jornadaConsignadoModel);
            LOG.info("persistir-jornada-consignado: model={}", jornadaConsignadoModel);
		} catch (MongoException e) {
            LOG.error("persistir-jornada-consignado: model={}", jornadaConsignadoModel, e);
			throw new MongoPersistenceException("", "Erro ao persistir jornada no MongoDB", e);
		}
	}

    @Override
    public void adicionarHistorico(ObjectId id, HistoricoStatusModel historico) {
        Document registro = new Document("dEstJornd", historico.dEstJornd())
            .append("rEstJornd", historico.rEstJornd())
            .append("rErroJornd", historico.rErroJornd());
        try {
            var resultado = collection.updateOne(Filters.eq("_id", id), Updates.push("aHistEstJornd", registro));
            if (resultado.getMatchedCount() != 1) {
                throw new MongoPersistenceException("", "Jornada nao encontrada para atualizar historico", null);
            }
        } catch (MongoException e) {
            throw new MongoPersistenceException("", "Erro ao atualizar historico da jornada no MongoDB", e);
        }
    }

}
