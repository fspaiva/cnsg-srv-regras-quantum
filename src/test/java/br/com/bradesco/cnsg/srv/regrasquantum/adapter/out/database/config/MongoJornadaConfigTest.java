package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.database.config;

import br.com.bradesco.cnsg.lib.config.MongoConnectionFactory;
import com.mongodb.client.MongoDatabase;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MongoJornadaConfigTest {

    private final MongoJornadaConfig config = new MongoJornadaConfig();

    @Test
    void deveCriarConnectionFactoryComAsPropriedadesInformadas() {
        try (var construcao = mockConstruction(MongoConnectionFactory.class,
            (factory, contexto) -> then(contexto.arguments())
                .isEqualTo(List.of("usuario", "senha", "host", "base")))) {

            var factory = config.mongoConnectionFactory("usuario", "senha", "host", "base");

            then(construcao.constructed()).containsExactly(factory);
        }
    }

    @Test
    void deveCriarRepositoryComColecaoConfigurada() {
        var factory = mock(MongoConnectionFactory.class);
        var database = mock(MongoDatabase.class);
        when(factory.createConnection()).thenReturn(database);

        var repository = config.jornadaConsignadoMongoRepository(factory, "jornada");

        then(repository).isNotNull();
        verify(database).getCollection("jornada");
    }

}
