# Exchange Monitor — Frontend

SPA desenvolvida em **React 19 + TypeScript** que consome a API REST Spring Boot de monitoramento de câmbio USD/BRL.

---

## Funcionalidades

- Exibição da cotação atual com **auto-refresh a cada 30 segundos**
- Consulta de histórico por período (data inicial → data final)
- **Gráfico de linha** do histórico com Recharts
- Feedback inline de erros (sem `alert()`)
- Loading state em todos os fluxos

---

## Tecnologias

| Tecnologia | Função |
|---|---|
| React 19 | Construção da interface |
| TypeScript | Tipagem estática |
| Vite | Build e dev server |
| Recharts | Gráfico de linha do histórico |
| Fetch API | Consumo dos endpoints REST |
| nginx | Servidor estático + proxy reverso (Docker) |

---

## Arquitetura

```
src/
├── api/
│   └── rates.ts           # Camada de serviço (fetch + error handling)
├── components/
│   ├── LatestRateCard.tsx  # Card da cotação atual com auto-refresh
│   └── HistorySection.tsx  # Filtro por data + gráfico de linha + tabela
├── hooks/
│   └── useLatestRate.ts    # Custom hook com auto-refresh (setInterval 30s)
├── types/
│   └── index.ts            # Interface ExchangeRate
└── App.tsx                 # Orquestrador principal
```

Fluxo de dados:

```
Backend REST API
  GET /rates/latest  →  useLatestRate (hook) →  LatestRateCard
  GET /rates/history →  HistorySection       →  gráfico + tabela
```

---

## Como Executar

### Opção 1 — Docker Compose (recomendado)

> **Pré-requisito:** apenas **Docker**. Node.js não é necessário.

Na raiz do repositório:

```bash
docker compose up --build
```

| Serviço | URL |
|---|---|
| Frontend | `http://localhost:3000` |

O nginx serve os arquivos estáticos e faz proxy das chamadas `/rates/*` para o backend internamente.

---

### Opção 2 — Local (desenvolvimento)

> **Pré-requisito:** Node.js 20+ e backend Spring Boot rodando em `http://localhost:8080`.

```bash
npm install
npm run dev
```

Acesse: `http://localhost:5173`

O frontend aponta por padrão para `http://localhost:8080`. Para sobrescrever, crie um `.env` na pasta `frontend/`:

```env
VITE_API_BASE_URL=http://localhost:8080
```

---

## Endpoints Consumidos

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/rates/latest` | Cotação mais recente |
| GET | `/rates/history?start_date=YYYY-MM-DD&end_date=YYYY-MM-DD` | Histórico por período |

A documentação completa dos endpoints está disponível no Swagger UI do backend em `http://localhost:8080/swagger-ui.html`.

---

Desenvolvido por **Marco Tulio Da Silva Rocha**
