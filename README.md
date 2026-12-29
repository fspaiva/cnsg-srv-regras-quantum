# cnsg-srv-regras-quantum

<div align="center">

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=spring)
![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-2026.0.0-6DB33F?style=for-the-badge&logo=spring)
![Maven](https://img.shields.io/badge/Maven-3.8+-C71A36?style=for-the-badge&logo=apache-maven)
![Versão](https://img.shields.io/badge/vers%C3%A3o-0.0.1--SNAPSHOT-blue?style=for-the-badge)
![Arquitetura](https://img.shields.io/badge/arquitetura-Hexagonal_(SRV_HEX_V2)-purple?style=for-the-badge)

</div>

> **Regras Quantum** — microsserviço que processa a resposta da averbadora Quantum na jornada de consulta de margem.

## Índice

- [Visão Geral](#visão-geral)
- [Descrição do Domínio](#descrição-do-domínio)
- [Stack Tecnológica](#stack-tecnológica)
- [Fluxo Principal](#fluxo-principal)
- [Integrações Externas](#integrações-externas)
- [Estrutura de Pacotes](#estrutura-de-pacotes)
- [Como Rodar Localmente](#como-rodar-localmente)
- [Variáveis de Ambiente](#variáveis-de-ambiente)
- [Exemplos de Payload](#exemplos-de-payload)
- [Observabilidade e Logs](#observabilidade-e-logs)
- [Testes](#testes)
- [Certificados e Segurança](#certificados-e-segurança)
- [Health Check](#health-check)
- [Como Contribuir](#como-contribuir)
- [Referências](#referências)

## Visão Geral

O serviço expõe `POST /v1/margem/consultar`. A partir da solicitação recebida, ele consulta a margem no serviço de integração Quantum (`cnsg-srv-itg-quantum`), verifica a inelegibilidade no serviço de parâmetros públicos (`cnsg-srv-orq-param-publico`) e monta a resposta da jornada (`retJornada`). Os vínculos calculados são gravados no documento da jornada consignado no MongoDB, localizado pelo protocolo. Em seguida, publica essa resposta na fila de resposta Quantum do Azure Service Bus. O resultado da publicação e a mensagem montada são retornados ao chamador.

## Descrição do Domínio

O processamento executa as seguintes etapas:

1. Converte a requisição REST (`ConsultarMargemRequestDto`) para o modelo de domínio `ConsultaMargemDto` com o `ConsultarMargemMapper`.
2. Consulta a margem no serviço de integração Quantum, enviando convênio, produto, jornada, função, protocolo e `dadosNegocio` (CPF e matrícula).
3. Consulta a inelegibilidade informando o `codigoRetorno` da consulta de margem e a averbadora fixa `QUANTUM`.
   Se não houver trava `T`, consulta o `tipoContratacaoDesc` de cada titular, na ordem recebida, até encontrá-la.
   Se nenhuma consulta retornar `T`, utiliza o resultado da última consulta; sem titulares, mantém o resultado inicial.
   Um titular ausente ou sem `tipoContratacaoDesc` interrompe o processamento com erro de entrada (HTTP 400).
4. Monta o `retJornada` com `statusCode` `200` e um vínculo para cada margem cuja `verbaDescricao` seja `EMPRESTIMO`. As demais margens são desconsideradas.
5. Busca a jornada consignado no MongoDB pelo `codProtocolo` e a atualiza:
   - acrescenta ao histórico (`aHistEstJornd`) o estado `EM_PROCESSO`, com a data e a hora atuais;
   - grava os vínculos em `sContdResptJornd`, no formato `{ "vinculos": [...] }`;
   - mantém os demais campos do documento.

   Se a jornada não existir, é lançada `MensagemCollectionNotFoundException`. Uma falha do MongoDB na gravação é convertida em `MongoPersistenceException`. Nos dois casos, a mensagem não é publicada e a API retorna **HTTP 422**.
6. Publica a mensagem `{ codProtocolo, retJornada }` na fila e retorna o resultado no corpo e no status HTTP.

### Regras de montagem do vínculo

| Campo do vínculo | Origem |
|---|---|
| `cdMatricula` | `titular.matricula` |
| `codOrgao` | `titular.orgaoCodigo` |
| `codSituacaoFuncional` | `titular.situacaoFuncional` |
| `desCargo` | `titular.categoria` |
| `nmOrgao` | `titular.orgaoDescricao` |
| `nome` | `titular.nome` |
| `codTrava` / `elegivel` | Resultado da consulta de inelegibilidade |
| `descricaoTipoMargem` | `margem.verbaDescricao` (sempre `EMPRESTIMO`) |
| `vlMargemDisp` | `margem.valorMargemDisponivel`, convertido para decimal |
| `codigoTipoMargem`, `autorizacaoEmprestimo`, `autorizacaoPortabilidade` | Não preenchidos (`null`) |

- A resposta deve conter **entre 1 e 5 vínculos**. Caso contrário, é lançada `QuantidadeVinculosInvalidaException`, retornada como **HTTP 422**. Isso inclui o caso em que nenhum titular possui margem `EMPRESTIMO`.
- `valorMargemDisponivel` deve usar ponto como separador decimal (por exemplo, `1500.50`). Um valor inválido interrompe o processamento com **HTTP 400**; valor vazio resulta em `vlMargemDisp` nulo.
- Campos de texto ausentes no titular são enviados como string vazia.

## Stack Tecnológica

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 25 | Linguagem e runtime |
| Spring Boot | 4.2.0 | Web MVC, Actuator, validação e JSON |
| Spring Cloud | 2026.0.0 | OpenFeign para integração HTTP |
| OpenFeign + OkHttp | Feign gerenciado pelo BOM Spring Cloud; OkHttp 5.5.1 | Clientes HTTP da consulta de margem e de elegibilidade |
| Azure Service Bus SDK | 7.17.15 | Publicação da resposta Quantum |
| cnsg-lib-persiste-mongo | 0.0.11 | Acesso à coleção da jornada consignado no MongoDB (driver 5.17.0) |
| MapStruct | 1.6.3 | Mapeamento entre contratos REST/Feign e modelos de domínio |
| SpringDoc OpenAPI | 3.2.1 | Documentação da API |
| Micrometer / OpenTelemetry | Gerenciado pelo parent | Métricas e rastreamento |
| cnsg-lib-log-estruturado | 1.5.0 | Logs estruturados (`EventoLogger`), métricas (`@Metrica`) e tracing no Service Bus |
| Zalando Logbook | 3.9.0 | Log JSON de request/response HTTP |
| JaCoCo | 0.8.15 | Relatório de cobertura |
| ArchUnit corporativo | 2.3.1 | Validação da arquitetura `SPRINGBOOT_SRV_HEX_V2` |

As versões gerenciadas são definidas pelo parent `spring-boot-starter-parent` 4.2.0 e pelo BOM Spring Cloud 2026.0.0. As bibliotecas e os plugins não gerenciados são versionados no `pom.xml`.

O OkHttp 5.5.1 é usado pelo Feign e pelo exportador OpenTelemetry. Essa versão é afetada pela
[CVE-2026-129482](https://github.com/advisories/GHSA-p22c-cv6w-qc6x), que pode contornar certificate pinning para hostnames com ponto final.

## Fluxo Principal

```mermaid
flowchart TD
    A[POST /v1/margem/consultar] --> B[Converter requisição para ConsultaMargemDto]
    B --> C[Consultar margem no ITG Quantum]
    C --> D[Consultar inelegibilidade]
    D -- Titular sem tipo de contratação --> E[HTTP 400]
    D --> F[Montar retJornada com margens EMPRESTIMO]
    F -- Fora de 1 a 5 vínculos --> G[HTTP 422]
    F -- Valor de margem inválido --> E
    F --> M[Buscar jornada no MongoDB pelo protocolo]
    M -- Não encontrada --> G
    M --> N[Gravar vínculos e histórico EM_PROCESSO]
    N -- Falha no MongoDB --> G
    N --> H{Producer configurado?}
    H -- Não --> I[HTTP 503 e mensagem não publicada]
    H -- Sim --> J[Enviar para Service Bus]
    J -- Sucesso --> K[HTTP 200 e mensagem publicada]
    J -- Falha --> L[HTTP 500 e falha no envio]
```

Uma falha nas consultas externas interrompe o fluxo antes da publicação e segue o tratamento de erros da API.

## Integrações Externas

```mermaid
flowchart LR
    CLIENTE[Chamador] -->|POST /v1/margem/consultar| APP[cnsg-srv-regras-quantum]
    APP -->|POST consulta de margem| ITG[cnsg-srv-itg-quantum]
    APP -->|GET inelegibilidades| PARAM[cnsg-srv-orq-param-publico]
    APP -->|Publicação| SB[(Azure Service Bus<br/>fila resposta Quantum)]
    APP -->|Busca e atualização da jornada| MONGO[(MongoDB<br/>coleção da jornada consignado)]
```

| Integração | Operação | Configuração |
|---|---|---|
| `ConsultaMargemItgQuantumFeignClient` | `POST` com convênio, produto, jornada, função, protocolo e `dadosNegocio` | `feign.client.cnsg-srv-itg-quantum.url` e `path` |
| `InelegibilidadeParamPublicoFeignClient` | `GET` com `codigoElegibilidade` e `averbadora` | `feign.client.cnsg-srv-orq-param-publico.url` e `path` |
| `RespostaQuantumProducer` | Envio da mensagem de resposta | `app.servicebus.resposta-quantum.connection-string` e `queue-name` |
| `JornadaConsignadoMongoAdapter` | Busca da jornada pelo protocolo e atualização do documento | `mongodb.host`, `database`, `collection`, `username` e `password` |

A conexão com o MongoDB usa o protocolo `mongodb+srv` e é criada pela `MongoConnectionFactory` da `cnsg-lib-persiste-mongo`, configurada em `MongoJornadaConfig`. O adapter de inelegibilidade não informa `margem` nem `jornada` na consulta. O interceptor Feign propaga o cabeçalho `Authorization` quando presente na requisição recebida. O producer propaga os cabeçalhos de tracing na mensagem com o `ServiceBusTracingHelper` da `cnsg-lib-log-estruturado`.

## Estrutura de Pacotes

Arquitetura hexagonal (Ports & Adapters):

```text
br.com.bradesco.cnsg.srv.regrasquantum
├── adapter
│   ├── common
│   │   ├── json                  # Configuração JSON
│   │   ├── mapper                # Mapeamento Feign <-> domínio (ITG Quantum e inelegibilidade)
│   │   └── validator             # Validação de DTOs
│   ├── in
│   │   └── api/rest
│   │       ├── controller/margem # Endpoint e contrato OpenAPI
│   │       ├── dto/margem        # Requisição e resposta REST
│   │       ├── handler           # Tratamento de erros
│   │       └── mapper/margem     # Mapeamento da requisição REST para o domínio
│   └── out
│       ├── client/feign          # Clientes HTTP e adapters (ITG Quantum e inelegibilidade)
│       ├── database              # Adapter, configuração e mapper da jornada consignado no MongoDB
│       ├── logging/logcloud      # Configuração de logs e do Logbook
│       └── producer              # Publicação no Service Bus
├── application
│   ├── domain/model              # Modelos de domínio, incluindo jornadaconsignado e enumarator
│   ├── exception                 # Exceções de negócio e infraestrutura
│   ├── mapper                    # Montagem do retJornada a partir da consulta de margem
│   ├── port/in                   # Casos de uso de consulta de margem e da jornada consignado
│   ├── port/out                  # Portas do ITG Quantum, inelegibilidade, Service Bus e MongoDB
│   ├── usecase/jornadaconsignado # Busca e atualização da jornada consignado
│   └── usecase/margem            # Orquestração do processamento
└── util                          # Utilitários, validações e constantes de log
```

## Como Rodar Localmente

### Pré-requisitos

| Ferramenta ou acesso | Observação |
|---|---|
| JDK 25 | Necessário para compilar e executar |
| Maven 3.8+ | Build e dependências |
| Acesso à rede e aos repositórios corporativos | Necessário para dependências internas e para as integrações |
| Azure Service Bus | Connection string e fila válidas para testar a publicação real |
| MongoDB | Credenciais e acesso ao cluster da jornada consignado, necessários para processar uma consulta |

### Passo a passo

1. Clone o repositório e entre no diretório:

   ```bash
   git clone https://github.com/Bradesco-Core/cnsg-srv-regras-quantum.git
   cd cnsg-srv-regras-quantum
   ```

2. Compile e execute os testes:

   ```bash
   mvn clean test
   ```

3. Configure as variáveis necessárias para acessar as integrações, conforme [Variáveis de Ambiente](#variáveis-de-ambiente), e inicie com o profile `default`:

   ```bash
   mvn spring-boot:run
   ```

4. Para gerar e executar o JAR:

   ```bash
   mvn clean package
   java -jar target/cnsg-srv-regras-quantum.jar
   ```

5. Para usar o profile de container, configure as variáveis exigidas e execute:

   ```bash
   java -jar target/cnsg-srv-regras-quantum.jar --spring.profiles.active=container
   ```

| Profile | Propósito | Características |
|---|---|---|
| `default` | Desenvolvimento local, quando nenhum profile é ativado | Configuração local de Feign, Swagger habilitado e detalhes do health exibidos |
| `container` | Ambiente de container | Swagger e API docs desabilitados por padrão; configuração externa por variáveis |

O Spring MVC utiliza a estratégia padrão `PathPatternParser` para o mapeamento das rotas.

No profile `default`, o Service Bus está habilitado por padrão, mas a connection string é vazia. Sem configuração válida do producer, a aplicação pode iniciar, porém `/consultar` retornará HTTP 503 após as consultas externas.

### Docker

O Dockerfile recebe o JAR já compilado em `target/` e usa imagens corporativas:

```bash
mvn clean package
docker build -f docker/Dockerfile --build-arg PACKAGE_NAME=cnsg-srv-regras-quantum --build-arg PACKAGE_VERSION=0.0.1-SNAPSHOT -t cnsg-srv-regras-quantum .
```

### Swagger UI

No profile `default`, o Swagger é habilitado. No profile `container`, use `SWAGGER_ENABLED=true` para habilitar a interface e a API de documentação; o padrão é `false`. O `values.yaml` de DEV habilita essa opção.

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Variáveis de Ambiente

### Integrações

| Variável | Default local (`default`) | Descrição |
|---|---|---|
| `FEIGN_CNSG_SRV_ITG_QUANTUM_URL` | URL de desenvolvimento configurada no YAML | URL base do serviço de integração Quantum |
| `FEIGN_CNSG_SRV_ITG_QUANTUM_PATH` | `/api/v1/margem` | Path da consulta de margem |
| `FEIGN_CNSG_SRV_ORQ_PARAM_PUBLICO_URL` | URL de desenvolvimento configurada no YAML | URL base do serviço de parâmetros públicos |
| `FEIGN_CNSG_SRV_ORQ_PARAM_PUBLICO_PATH` | `/v1/inelegibilidades` | Path da consulta de inelegibilidade |
| `SERVICEBUS_CONNECTION_STRING` | Segredo (`connection-string-azure-bus-key`) | Connection string do Service Bus para consumo/publicação no fluxo assíncrono |
| `SERVICEBUS_FILA_AVERBAR` | `sbqaverbarquantum0001` | Fila consumida no fluxo AVERBAR |
| `SERVICEBUS_FILA_REFIN` | `sbqrefinquantum0001` | Fila consumida no fluxo REFIN |
| `FILA_RESPOSTA_AVERB` | `sb-cnsg-eav-resp-averb-quantum` | Fila de resposta publicada no fluxo AVERBAR/REFIN |
| `AZURE_SERVICEBUS_ENABLED` | `true` | Habilita a configuração do Service Bus |
| `AZURE_SERVICEBUS_RESPOSTA_QUANTUM_CONNECTION_STRING` | Vazia | Connection string para envio à fila |
| `AZURE_SERVICEBUS_RESPOSTA_QUANTUM_QUEUE_NAME` | `sb-cnsg-eav-resp-marg-quantum` | Nome da fila de resposta Quantum (fluxo de margem) |
| `MONGODB_HOST` | Cluster de desenvolvimento configurado no YAML | Host do cluster MongoDB (`mongodb+srv`) |
| `MONGODB_DATABASE` | Base de desenvolvimento configurada no YAML | Base de dados da jornada consignado |
| `MONGODB_COLLECTION` | `cJorndCsndo` | Coleção da jornada consignado |
| `MONGODB_USERNAME` | Usuário de desenvolvimento configurado no YAML | Usuário do MongoDB |
| `MONGODB_PASSWORD` | Configurada no YAML local | Senha do MongoDB; em ambientes reais, forneça por cofre de segredos |

No profile `container`, essas propriedades não têm valores padrão no `application.yml` e devem ser fornecidas pela configuração do ambiente. O producer só é criado quando o Service Bus está habilitado e a connection string não está em branco.

### Outras configurações

| Variável | Default | Descrição |
|---|---|---|
| `SERVER_PORT` | `8080` no YAML base | Porta HTTP; o profile `default` define `8080` diretamente |
| `SERVER_MAX_HTTP_HEADER_SIZE` | `8KB` | Tamanho máximo de headers |
| `OPENFEIGN_HTTPCLIENT_CONNECT_TIMEOUT` | `6000` | Timeout de conexão Feign, em ms |
| `OPENFEIGN_HTTPCLIENT_READ_TIMEOUT` | `6000` | Timeout de leitura Feign, em ms |
| `OPENFEIGN_RETRY_PERIOD` | `100` | Período inicial do retry Feign, em ms |
| `OPENFEIGN_RETRY_MAX_PERIOD` | `2000` | Período máximo do retry Feign, em ms |
| `OPENFEIGN_RETRY_MAX_ATTEMPTS` | `3` | Máximo de tentativas do retry Feign |
| `LOG_LEVEL_ROOT` | `INFO` | Nível de log raiz |
| `LOG_LEVEL_BR_COM_BRADESCO` | `INFO` | Nível de log dos pacotes Bradesco |
| `LOG_LEVEL_LOGBOOK` | `INFO` | Nível do log HTTP de request/response (Logbook) |
| `LOG_LEVEL_COM_AZURE_MESSAGING_SERVICEBUS` | `ERROR` | Nível de log do SDK do Service Bus |
| `LOG_LEVEL_COM_AZURE_CORE_AMQP_IMPLEMENTATION` | `ERROR` | Nível de log interno do AMQP da Azure |
| `TIMEZONE` | `America/Sao_Paulo` no YAML base | Fuso horário configurado na aplicação |
| `SWAGGER_ENABLED` | `false` no profile `container` | Habilita Swagger UI e documentação OpenAPI no container |

## Exemplos de Payload

Os valores são ilustrativos.

### 1. Requisição de consulta

`POST /v1/margem/consultar`:

```json
{
  "codConvenio": "111741",
  "produto": "CONSIGNADO",
  "jornada": "MARGEM",
  "funcao": "CONSULTAR",
  "codProtocolo": "2026112700012345",
  "dadosNegocio": {
    "nrCpf": "12345678901",
    "nrMatricula": "MAT001"
  }
}
```

O mesmo conteúdo é repassado ao serviço de integração Quantum.

### 2. Resposta do serviço de integração Quantum (consumida pela aplicação)

```json
{
  "versaoLayout": "1.0",
  "codigoRetorno": "SU00001",
  "statusNegocio": { "sucesso": true, "codigo": "00", "mensagem": "Consulta realizada com sucesso" },
  "erros": [],
  "titular": [{
    "cpf": "12345678901",
    "nome": "NOME DO SERVIDOR",
    "matricula": "MAT001",
    "situacaoFuncional": "ATIVO",
    "tipoContratacaoDesc": "EFETIVO",
    "categoria": "SERVIDOR",
    "orgaoCodigo": "001",
    "orgaoDescricao": "ORGAO EXEMPLO",
    "origem": { "averbadora": "QUANTUM", "orgaoCodigo": "001", "orgaoDescricao": "ORGAO EXEMPLO", "codConvenio": "111741" },
    "margens": [
      { "tipoMargem": "CONSIGNAVEL", "verbaCodigo": "V01", "verbaDescricao": "EMPRESTIMO", "valorMargemDisponivel": "1500.50" },
      { "tipoMargem": "CARTAO", "verbaCodigo": "V02", "verbaDescricao": "CARTAO", "valorMargemDisponivel": "300.00" }
    ]
  }]
}
```

Nesse exemplo, apenas a margem `EMPRESTIMO` gera vínculo.

### 3. Resposta HTTP após publicação confirmada

```json
{
  "coRetorno": 200,
  "msgRetorno": "Mensagem publicada com sucesso",
  "codProtocolo": "2026112700012345",
  "retJornada": {
    "statusCode": "200",
    "vinculos": [{
      "cdMatricula": "MAT001",
      "codOrgao": "001",
      "codSituacaoFuncional": "ATIVO",
      "codTrava": "",
      "elegivel": "S",
      "desCargo": "SERVIDOR",
      "descricaoTipoMargem": "EMPRESTIMO",
      "nmOrgao": "ORGAO EXEMPLO",
      "nome": "NOME DO SERVIDOR",
      "vlMargemDisp": 1500.50
    }]
  }
}
```

Campos nulos podem ser omitidos conforme a configuração JSON. `coRetorno` e `msgRetorno` pertencem à resposta HTTP, não à mensagem publicada.

| HTTP / `coRetorno` | `msgRetorno` | Situação |
|---|---|---|
| 200 | `Mensagem publicada com sucesso` | Envio concluído com sucesso |
| 503 | `Mensagem não publicada: producer não configurado` | Service Bus desabilitado ou connection string ausente |
| 500 | `Falha ao enviar mensagem para publicação` | Falha de validação da mensagem ou de envio |

Em caso de falha no envio, a confirmação da publicação pode ser desconhecida. Outros erros seguem o tratamento de erros da API no formato Problem Details, sem os campos de retorno acima:

| HTTP | Situação |
|---|---|
| 400 | Entrada inválida: titular sem `tipoContratacaoDesc` ou `valorMargemDisponivel` inválido |
| 422 | Quantidade de vínculos fora do intervalo de 1 a 5 (`QuantidadeVinculosInvalidaException`) |
| 500 / 503 | Falhas das integrações externas, conforme o tratamento de erros Feign |

### 4. Mensagem enviada ao Service Bus

A mensagem contém o protocolo e a resposta da consulta Quantum, sem `coRetorno` e `msgRetorno`. Todos os nomes de atributos são serializados em PascalCase, independentemente do formato da resposta HTTP:

```json
{
  "CodProtocolo": "2026112700012345",
  "RetJornada": {
    "Mensagem": "Consulta realizada com sucesso",
    "CodigoRetorno": "SU00001",
    "Dados": {
      "RetornoConsultaMargem": [{
        "Margens": {
          "Margem": [{
            "Produto": "EMPRESTIMO",
            "CodigoProduto": 10,
            "GrupoProduto": 2,
            "TipoReservaMargem": 1,
            "ValorMargem": 1500.50,
            "ValorMargemBruta": 1800.00
          }]
        },
        "Servidor": {
          "Cpf": 12345678901,
          "Cargo": "ANALISTA",
          "CodAutarquia": 7,
          "CodOrgao": "ORG01",
          "DataAdmissao": "2010-03-01",
          "Matricula": "MAT001",
          "MatriculaInstituidor": "INST01",
          "TipoContratacao": "01",
          "TipoContratacaoDesc": "EFETIVO",
          "Vinculo": "ATIVO"
        }
      }]
    }
  }
}
```

## Observabilidade e Logs

- **Logs de negócio:** emitidos em JSON com o `EventoLogger` da `cnsg-lib-log-estruturado`, com os campos `evento`, `acao`, `etapa` e `origem`. As chaves dos campos ficam centralizadas em `util/LogConstants`.
- **Logs HTTP:** request e response são registrados em JSON pelo Zalando Logbook no logger `org.zalando.logbook.Logbook`. Os headers `Authorization`, `X-Api-Key` e `Cookie` e os campos de CPF (`nrCpf`, `cpf`) são ofuscados. Os endpoints de health, Swagger e API docs não são registrados.
- **Métricas:** o endpoint e o caso de uso são instrumentados com `@Metrica`, que gera contador de execuções (com status) e histograma de latência.
- **Tracing:** o `traceId` é propagado nos logs e nos cabeçalhos da mensagem publicada no Service Bus.

O Logbook 3.9.0 depende de Jackson 2. Como o Spring Boot 4 usa Jackson 3, o `LogbookJacksonConfiguration` registra um `ObjectMapper` Jackson 2 usado apenas pelo Logbook.

## Testes

```bash
# Testes automatizados e relatório JaCoCo
mvn test

# Testes direcionados ao processamento e ao endpoint
mvn -Dtest=OrquestraConsultaMargemServiceTest,ProcessarMargemControllerTest,ConsultaMargemItgQuantumRetJornadaMapperTest test

# Testes da persistência da jornada consignado (MongoDB)
mvn -Dtest='JornadaConsignado*Test,MongoJornadaConfigTest,*JornadaConsignadoServiceTest,HistoricoEstadoJornadaEnumTest' test

# Verificações do ciclo Maven
mvn verify
```

O relatório JaCoCo é gerado em `target/site/jacoco`. A suíte cobre mais de 90% das linhas do código. Os testes usam dependências simuladas para as integrações externas, para o Service Bus e para o MongoDB, sem abrir conexões; testar uma publicação ou uma gravação real requer acesso e configuração desses serviços.

| Componente da jornada consignado | Teste |
|---|---|
| `JornadaConsignadoMongoAdapter` | `JornadaConsignadoMongoAdapterTest`: busca por protocolo, gravação pelo `id` e conversão de `MongoException` |
| `MongoJornadaConfig` | `MongoJornadaConfigTest`: criação da factory e do repositório da coleção |
| `JornadaConsignadoMapper` | `JornadaConsignadoMapperTest`: conversão nos dois sentidos, vínculos e remoção de nulos |
| `BuscaJornadaConsignadoService` | `BuscaJornadaConsignadoServiceTest`: jornada encontrada e não encontrada |
| `AtualizaJornadaConsignadoService` | `AtualizaJornadaConsignadoServiceTest`: histórico `EM_PROCESSO`, vínculos e preservação dos campos |
| `OrquestraConsultaMargemService` | `OrquestraConsultaMargemServiceTest`: atualização antes da publicação e interrupção sem jornada |
| Modelos e enum | `JornadaConsignadoTratarModelTest` e `HistoricoEstadoJornadaEnumTest` |

### Validação de arquitetura

```bash
mvn -DruleGroup=SPRINGBOOT_SRV_HEX_V2 -DvalidationMode=REQUIRED clean compile br.com.bradesco.escore.sdk.arch:ensw-lib-maven-plugin-archunit:2.3.1:check
```

O plugin está configurado em modo `WARNING` no build padrão.

## Certificados e Segurança

O cliente Feign usa OkHttp. Apesar do nome `FeignNoSSLConfig`, a configuração atual não desabilita a validação de certificados SSL. As antigas variáveis de pool HC5 não configuram o pool do OkHttp.

Em container, o Spring importa opcionalmente configurações de `/mnt/secrets-store/`. Forneça connection strings e outros segredos pelo mecanismo seguro do ambiente; não os registre no repositório nem em logs.

## Health Check

O Actuator usa `base-path: /` e expõe o endpoint `health`:

| Endpoint | Uso |
|---|---|
| `GET /health` | Saúde geral; detalhes habilitados no profile `default` |
| `GET /health/liveness` | Verificação de liveness |
| `GET /health/readiness` | Verificação de readiness |

## Como Contribuir

1. Crie uma branch a partir de `main`.
2. Implemente a alteração e os testes correspondentes.
3. Execute os testes e as verificações pertinentes antes de abrir o pull request.
4. Descreva a alteração e vincule a demanda.

### Padrão de branches

| Tipo | Padrão | Exemplo |
|---|---|---|
| Funcionalidade | `feature/<descricao>` | `feature/retorno-elegibilidade` |
| Correção | `bugfix/<descricao>` | `bugfix/publicacao-resposta` |
| Correção urgente | `hotfix/<descricao>` | `hotfix/falha-integracao` |
| Manutenção | `chore/<descricao>` | `chore/atualiza-dependencias` |
| Release | `release/<versao>` | `release/1.0.0` |

### Conventional Commits

| Tipo | Uso | Exemplo |
|---|---|---|
| `feat` | Nova funcionalidade | `feat(margem): retorna elegibilidade` |
| `fix` | Correção | `fix(producer): trata falha no envio` |
| `docs` | Documentação | `docs(readme): atualiza exemplos` |
| `refactor` | Refatoração sem mudança de comportamento | `refactor(margem): extrai mapeamento` |
| `test` | Testes | `test(margem): cobre producer ausente` |
| `chore` | Build e manutenção | `chore(deps): atualiza dependencias` |

## Referências

- [Spring Boot — documentação oficial](https://docs.spring.io/spring-boot/index.html)
- [Spring Cloud OpenFeign](https://docs.spring.io/spring-cloud-openfeign/reference/)
- [Azure Service Bus — SDK Java](https://learn.microsoft.com/azure/service-bus-messaging/service-bus-java-how-to-use-queues)
- [MapStruct](https://mapstruct.org/documentation/stable/reference/html/)
- [SpringDoc OpenAPI](https://springdoc.org/)
- [Kubernetes — Liveness e Readiness](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/)
- [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/)
- [Padrões Centralizados SRV HEX](https://github.com/Bradesco-Core/ensw-cmn-documents/blob/main/v1/srv-hex/README.md)
