# Exchange Monitor — Trillia Tech Challenge

Aplicação fullstack de monitoramento contínuo da taxa de câmbio **USD/BRL** desenvolvida para o desafio técnico da Trillia.

O backend coleta cotações periodicamente via [AwesomeAPI](https://docs.awesomeapi.com.br/api-de-moedas), persiste o histórico e expõe os dados via API REST documentada com Swagger/OpenAPI. O frontend React exibe a cotação em tempo real com gráfico de histórico por período.

---

## Estrutura do Repositório

```
trillia-exchange-monitor/
├── backend/                  Java 21 + Spring Boot — API REST + polling automático
│   ├── src/
│   │   └── main/java/com/challenge/exchange_monitor/
│   │       ├── adapters/
│   │       │   ├── in/
│   │       │   │   ├── web/
│   │       │   │   │   ├── converter/    ExchangeRateMapper (domínio → DTO)
│   │       │   │   │   ├── response/     ExchangeRateResponse (contrato REST)
│   │       │   │   │   └── ExchangeRateController (REST + Swagger)
│   │       │   │   └── scheduler/        ExchangeRatePollingScheduler (agendador)
│   │       │   └── out/
│   │       │       ├── client/           AwesomeApiFeignClient (OpenFeign)
│   │       │       ├── repository/
│   │       │       │   ├── entity/       ExchangeRateEntity (JPA)
│   │       │       │   └── SpringDataExchangeRateRepository
│   │       │       ├── service/          AwesomeApiExchangeService + ExchangeRateService
│   │       │       └── shared/model/     AwesomeApiResponse
│   │       ├── application/  Casos de Uso (SyncExchangeRateUseCase, GetExchangeRateUseCase)
│   │       └── core/         Domínio + Ports (ExchangeRatePort, FetchExternalRatePort)
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                 React 19 + TypeScript — SPA de monitoramento
│   ├── src/
│   │   ├── api/rates.ts      Camada de serviço (fetch + error handling)
│   │   ├── components/       LatestRateCard, HistorySection
│   │   ├── hooks/            useLatestRate (auto-refresh 30s)
│   │   └── types/            Interface ExchangeRate
│   ├── Dockerfile
│   └── nginx.conf
├── docker-compose.yml
└── README.md
```

---

## Arquitetura

### Backend — Arquitetura Hexagonal (Ports and Adapters)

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

### Fluxo de Dados Completo

```
AwesomeAPI (externa)
       ↓  polling automático (padrão: 60s via @Scheduled)
  Spring Boot
       ↓  Spring Data JPA
  H2 Database (in-memory)
       ↓  REST API documentada via Swagger/OpenAPI
  GET /rates/latest
  GET /rates/history?start_date=&end_date=
       ↓  nginx proxy interno (Docker)
  Frontend React
  ├── auto-refresh 30s  →  LatestRateCard
  └── busca por período →  HistorySection (gráfico + tabela)
```

### Frontend — Estrutura de Componentes

```
App.tsx
├── LatestRateCard       # Cotação atual com auto-refresh (useLatestRate hook)
└── HistorySection       # Filtro por data + gráfico de linha + tabela
         └── rates.ts    # Fetch para /rates/latest e /rates/history
```

---

## Tecnologias

### Backend
| Tecnologia | Função |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 4.x | Framework principal |
| Spring Cloud OpenFeign | Consumo declarativo da AwesomeAPI |
| Spring Data JPA + Hibernate | Camada de persistência |
| H2 Database | Banco in-memory (plug and play, sem instalação externa) |
| Spring Boot Actuator | Health check para orquestração Docker |
| Springdoc OpenAPI (Swagger) | Documentação interativa da API |
| Lombok | Redução de boilerplate + logging (`@Slf4j`) |
| JUnit 5 + Mockito | Testes unitários |

### Frontend
| Tecnologia | Função |
|---|---|
| React 19 | Construção da interface |
| TypeScript | Tipagem estática |
| Vite | Build e dev server |
| Recharts | Gráfico de linha do histórico |
| Fetch API | Consumo dos endpoints REST |
| nginx | Servidor estático + proxy reverso (Docker) |

---

## Como Executar

### Opção 1 — Docker Compose (recomendado)

> **Pré-requisito:** apenas **Docker** instalado. Node.js e JDK não são necessários.

Na raiz do repositório:

```bash
docker compose up --build
```

O backend compila dentro do container via Maven multi-stage. O frontend aguarda o backend estar saudável (healthcheck automático via `/actuator/health`) antes de iniciar.

| Serviço | URL |
|---|---|
| Frontend | `http://localhost:3000` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/api-docs` |
| Health check | `http://localhost:8080/actuator/health` |

> As chamadas do frontend ao backend passam pelo nginx internamente (`/rates → backend:8080`), sem expor dependências extras ao browser.

---

### Opção 2 — Local (desenvolvimento)

**Pré-requisitos:** JDK 21+, Node.js 20+, npm.

**Backend:**
```bash
cd backend

# macOS/Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. O Swagger UI fica disponível em `http://localhost:8080/swagger-ui.html`. O scheduler começa a buscar cotações automaticamente a cada 60 segundos.

**Frontend** (em outro terminal):
```bash
cd frontend
npm install
npm run dev
```

Acesse: `http://localhost:5173`

O frontend aponta por padrão para `http://localhost:8080`. Para sobrescrever, crie um `.env` na pasta `frontend/`:

```env
VITE_API_BASE_URL=http://localhost:8080
```

---

## Documentação da API — Swagger UI

Com o backend rodando, acesse o Swagger UI para explorar e testar todos os endpoints interativamente:

```
http://localhost:8080/swagger-ui.html
```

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

---

## Funcionalidades do Frontend

- Exibição da cotação atual com **auto-refresh a cada 30 segundos**
- Consulta de histórico por período (data inicial → data final)
- **Gráfico de linha** do histórico com Recharts
- Feedback inline de erros (sem `alert()`)
- Loading state em todos os fluxos

---

## Decisões de Design

| Decisão | Justificativa |
|---|---|
| Arquitetura Hexagonal | Separa domínio, aplicação e infraestrutura em camadas; use cases chamam ports/out, adapters implementam ports/out |
| H2 in-memory | Plug and play — dispensa instalação de banco de dados na máquina do avaliador |
| DTO de resposta separado | Desacopla o contrato da API REST da entidade JPA; permite customizar chaves (`code`, `codein`, `id`) sem poluir o domínio |
| Timezone em UTC no banco | Melhor prática de persistência; conversão para BRT feita na camada de entrada ao filtrar histórico |
| OpenFeign | Consumo declarativo e testável da API externa; elimina boilerplate de HTTP client |
| Swagger/OpenAPI | Documentação interativa e sempre atualizada; permite testar endpoints sem ferramentas externas |
| nginx proxy reverso | Frontend e backend comunicam-se internamente no Docker; browser acessa apenas a porta 3000 |
| Docker multi-stage | Imagem final leve: JRE Alpine (backend) + nginx Alpine (frontend) |
| YAGNI | A resposta da AwesomeAPI contém alta, baixa, variação etc. O sistema persiste estritamente `currencyPair`, `bid` e `fetchedAt` |

---

## Testes

```bash
cd backend
./mvnw test
```

14 testes unitários cobrindo:
- `GetExchangeRateUseCase` — getLatest e getHistory (com e sem dados)
- `SyncExchangeRateUseCase` — busca, persistência, falha da API externa
- `ExchangeRateController` — todos os endpoints, happy path e error paths (MockMvc)

---

Desenvolvido por **Marco Tulio Da Silva Rocha**
