package br.com.bradesco.cnsg.srv.regrasquantum.adapter.out.database.config;

import br.com.bradesco.cnsg.lib.config.MongoConnectionFactory;
import br.com.bradesco.cnsg.lib.repository.JornadaConsignadoMongoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoJornadaConfig {

    @Bean(destroyMethod = "close")
    public MongoConnectionFactory mongoConnectionFactory(
            @Value("${mongodb.username}") String username,
            @Value("${mongodb.password}") String password,
            @Value("${mongodb.host}") String host,
            @Value("${mongodb.database}") String databaseName) {
        return new MongoConnectionFactory(username, password, host, databaseName);
    }

    @Bean
    public JornadaConsignadoMongoRepository jornadaConsignadoMongoRepository(
            MongoConnectionFactory connectionFactory,
            @Value("${mongodb.collection}") String collectionName) {
        return new JornadaConsignadoMongoRepository(connectionFactory.createConnection(), collectionName);
    }
}
