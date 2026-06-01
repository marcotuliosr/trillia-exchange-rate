# Exchange Monitor — Backend

API REST de monitoramento contínuo da taxa de câmbio **USD/BRL**, desenvolvida em Java com Spring Boot.

O scheduler coleta cotações periodicamente via [AwesomeAPI](https://docs.awesomeapi.com.br/api-de-moedas), persiste o histórico em banco H2 e os expõe via endpoints REST documentados com Swagger/OpenAPI.

---

## Arquitetura Hexagonal (Ports and Adapters)

O domínio é completamente isolado de frameworks, banco de dados e APIs externas. As dependências apontam sempre para dentro.

```
┌─────────────────────────────────────────────────────────────┐
│                        ADAPTERS IN                          │
│                                                             │
│  ExchangeRatePollingScheduler    ExchangeRateController     │
└──────────────────┬───────────────────────────┬─────────────┘
                   │                           │
┌──────────────────▼───────────────────────────▼─────────────┐
│                      CORE (Domain)                          │
│                                                             │
│       SyncExchangeRateUseCase    GetExchangeRateUseCase     │
│                │                          │                 │
│    FetchExternalRatePort            ExchangeRatePort        │
└──────────────────┬───────────────────────────┬─────────────┘
                   │                           │
┌──────────────────▼───────────────────────────▼─────────────┐
│                       ADAPTERS OUT                          │
│                                                             │
│     AwesomeApiExchangeService        ExchangeRateService    │
│       (OpenFeign / HTTP)           (Spring Data JPA / H2)  │
└─────────────────────────────────────────────────────────────┘
```

### Estrutura de Pacotes

```
adapters/
├── in/
│   ├── web/
│   │   ├── converter/    ExchangeRateMapper (domínio → DTO de resposta)
│   │   ├── response/     ExchangeRateResponse (contrato REST)
│   │   └── ExchangeRateController
│   └── scheduler/        ExchangeRatePollingScheduler
└── out/
    ├── client/           AwesomeApiFeignClient
    ├── repository/
    │   ├── entity/       ExchangeRateEntity (JPA)
    │   └── SpringDataExchangeRateRepository
    ├── service/          AwesomeApiExchangeService + ExchangeRateService
    └── shared/model/     AwesomeApiResponse

core/
├── domain/   ExchangeRate (record imutável)
└── ports/out/
    ├── ExchangeRatePort        (save, findLatest, findByPeriod)
    └── FetchExternalRatePort   (fetchCurrentRate)
```

### Decisões de Design

| Decisão | Justificativa |
|---|---|
| Arquitetura Hexagonal | Isola o domínio de infraestrutura; facilita testes unitários sem mocks de banco ou HTTP |
| `converter/` e `response/` separados | Desacopla o mapper do DTO de resposta; cada sub-pacote tem responsabilidade única |
| `ExchangeRateService` (adapter de persistência) | Implementa `ExchangeRatePort` encapsulando o Spring Data JPA sem vazar para o domínio |
| `shared/model/` para DTOs de terceiros | Isola modelos de deserialização da API externa; não vaza para outros adapters |
| Timezone UTC no banco | Melhor prática de persistência; conversão para BRT feita na camada de entrada ao filtrar histórico |
| OpenFeign | Consumo declarativo e testável da AwesomeAPI; elimina boilerplate de HTTP client |
| H2 in-memory | Plug and play — sem instalação de banco externo |
| YAGNI | A resposta da AwesomeAPI contém alta, baixa, variação etc. O sistema persiste estritamente `currencyPair`, `bid` e `fetchedAt` |

---

## Tecnologias

| Tecnologia | Função |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 4.x | Framework principal |
| Spring Cloud OpenFeign | Consumo declarativo da AwesomeAPI |
| Spring Data JPA + Hibernate | Camada de persistência |
| H2 Database | Banco in-memory (plug and play) |
| Spring Boot Actuator | Health check (`/actuator/health`) |
| Springdoc OpenAPI (Swagger) | Documentação interativa da API |
| Lombok | Redução de boilerplate + logging (`@Slf4j`) |
| JUnit 5 + Mockito | Testes unitários |

---

## Como Executar

### Docker (recomendado — via docker-compose na raiz)

```bash
# Na raiz do projeto
docker compose up --build
```

### Local

**Pré-requisito:** JDK 21+

```bash
# macOS/Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. O scheduler começa a buscar cotações automaticamente a cada 60 segundos.

---

## Documentação Interativa — Swagger UI

Com a aplicação rodando, acesse:

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/api-docs` |
| Health check | `http://localhost:8080/actuator/health` |

O Swagger UI permite explorar e testar todos os endpoints diretamente pelo browser, sem precisar de nenhuma ferramenta externa.

---

## Endpoints da API

### `GET /rates/latest`

Retorna o registro mais recente capturado pelo scheduler.

| Código | Descrição |
|---|---|
| 200 | Cotação encontrada |
| 404 | Nenhuma cotação coletada ainda |

**Resposta 200 OK:**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "code": "USD",
  "codein": "BRL",
  "bid": 5.0321,
  "timestamp": "2026-05-31T05:00:00Z"
}
```

---

### `GET /rates/history?start_date=YYYY-MM-DD&end_date=YYYY-MM-DD`

Retorna cotações do período. Datas interpretadas no fuso `America/Sao_Paulo` (BRT).

| Parâmetro | Tipo | Exemplo |
|---|---|---|
| `start_date` | string (YYYY-MM-DD) | `2026-05-01` |
| `end_date` | string (YYYY-MM-DD) | `2026-05-31` |

| Código | Descrição |
|---|---|
| 200 | Lista de cotações do período |
| 400 | Formato de data inválido ou parâmetros ausentes |

**Exemplo:**
```
GET /rates/history?start_date=2026-05-28&end_date=2026-05-31
```

---

## Variáveis de Configuração

Arquivo `src/main/resources/application.properties`:

| Propriedade | Padrão | Descrição |
|---|---|---|
| `polling.interval.ms` | `60000` | Intervalo de polling em milissegundos (60s padrão) |
| `awesome-api.base-url` | `https://economia.awesomeapi.com.br` | URL da AwesomeAPI |
| `springdoc.swagger-ui.path` | `/swagger-ui.html` | Caminho do Swagger UI |
| `springdoc.api-docs.path` | `/api-docs` | Caminho do OpenAPI JSON |

---

## Testes

```bash
./mvnw test
```

Testes unitários cobrindo os casos de uso (`GetExchangeRateUseCase`, `SyncExchangeRateUseCase`) e o controller — happy path e error paths.

---

Desenvolvido por **Marco Tulio Da Silva Rocha**
