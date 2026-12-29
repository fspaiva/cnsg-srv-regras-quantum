package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.database;

import br.com.bradesco.cnsg.lib.model.JornadaConsignadoModel;
import br.com.bradesco.cnsg.lib.model.HistoricoStatusModel;
import br.com.bradesco.cnsg.lib.config.MongoConnectionFactory;
import br.com.bradesco.cnsg.lib.repository.JornadaConsignadoMongoRepository;
import br.com.bradesco.cnsg.srv.regrasquantum.application.exception.MongoPersistenceException;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.UpdateResult;
import java.time.LocalDateTime;
import org.bson.BsonDocument;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import com.mongodb.MongoClientSettings;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JornadaConsignadoMongoAdapterTest {

    @Mock private JornadaConsignadoMongoRepository repository;
    @Mock private MongoConnectionFactory connectionFactory;
    @Mock private MongoDatabase database;
    @Mock private MongoCollection<Document> collection;

    private JornadaConsignadoMongoAdapter adapter;
    private JornadaConsignadoModel jornada;

    @BeforeEach
    void setUp() {
        when(connectionFactory.createConnection()).thenReturn(database);
        when(database.getCollection("jornadas")).thenReturn(collection);
        adapter = new JornadaConsignadoMongoAdapter(repository, connectionFactory, "jornadas");
        jornada = new JornadaConsignadoModel(new ObjectId(), null, null, null, null, null, "PROTOCOLO",
            null, 1, "CONSIGNADO", "MARGEM", null);
    }

    @Test
    void deveBuscarJornadaPeloProtocolo() {
        when(repository.findByProtocolo("PROTOCOLO")).thenReturn(jornada);

        then(adapter.buscarPorProtocolo("PROTOCOLO")).isSameAs(jornada);
    }

    @Test
    void devePersistirJornadaPeloId() {
        adapter.persistirDadosConsulta(jornada);

        verify(repository).update(jornada.id().toString(), jornada);
    }

    @Test
    void deveInserirJornada() {
        adapter.inserirJornada(jornada);

        verify(repository).insert(jornada);
    }

    @Test
    void deveAdicionarSomenteHistoricoComAtualizacaoAtomica() {
        when(collection.updateOne(any(Bson.class), any(Bson.class))).thenReturn(UpdateResult.acknowledged(1, 1L, null));
        var historico = new HistoricoStatusModel(LocalDateTime.of(2026, 12, 28, 12, 0), "FIM_PROCESSO", "E0001");

        adapter.adicionarHistorico(jornada.id(), historico);

        var filtro = ArgumentCaptor.forClass(Bson.class);
        var atualizacao = ArgumentCaptor.forClass(Bson.class);
        verify(collection).updateOne(filtro.capture(), atualizacao.capture());
        var codecs = MongoClientSettings.getDefaultCodecRegistry();
        BsonDocument filtroBson = filtro.getValue().toBsonDocument(Document.class, codecs);
        BsonDocument updateBson = atualizacao.getValue().toBsonDocument(Document.class, codecs);
        then(filtroBson.getObjectId("_id").getValue()).isEqualTo(jornada.id());
        then(updateBson.keySet()).containsExactly("$push");
        var item = updateBson.getDocument("$push").getDocument("aHistEstJornd");
        then(item.getString("rEstJornd").getValue()).isEqualTo("FIM_PROCESSO");
        then(item.getString("rErroJornd").getValue()).isEqualTo("E0001");
    }

    @Test
    void deveFalharQuandoJornadaNaoExistirAoAdicionarHistorico() {
        when(collection.updateOne(any(Bson.class), any(Bson.class))).thenReturn(UpdateResult.acknowledged(0, 0L, null));

        thenThrownBy(() -> adapter.adicionarHistorico(jornada.id(),
            new HistoricoStatusModel(LocalDateTime.now(), "FIM_PROCESSO", "erro")))
            .isInstanceOf(MongoPersistenceException.class)
            .hasMessage("Jornada nao encontrada para atualizar historico");
    }

    @Test
    void devePropagarFalhaDoMongoAoAdicionarHistorico() {
        var causa = new MongoException("falha");
        when(collection.updateOne(any(Bson.class), any(Bson.class))).thenThrow(causa);

        thenThrownBy(() -> adapter.adicionarHistorico(jornada.id(),
            new HistoricoStatusModel(LocalDateTime.now(), "FIM_PROCESSO", "erro")))
            .isInstanceOf(MongoPersistenceException.class)
            .hasMessage("Erro ao atualizar historico da jornada no MongoDB")
            .hasCause(causa);
    }

    @Test
    void deveConverterFalhaDoMongoEmMongoPersistenceException() {
        var causa = new MongoException("falha");
        doThrow(causa).when(repository).update(anyString(), any());

        thenThrownBy(() -> adapter.persistirDadosConsulta(jornada))
            .isInstanceOf(MongoPersistenceException.class)
            .hasMessage("Erro ao persistir jornada no MongoDB")
            .hasCause(causa);
    }
}
