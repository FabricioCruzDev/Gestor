# Gestor — Gestão de Investimentos

Aplicação desktop multiplataforma, com foco inicial em ações negociadas na B3, para acompanhamento de carteiras, movimentações, cotações, resultados e relatórios.

O projeto adota uma arquitetura local-first: a interface desktop JavaFX consome uma API local FastAPI, responsável pelas validações, regras de negócio, cálculos e acesso aos dados.

> **Nome de trabalho:** Gestor. A marca ainda não foi validada formalmente.

## Estado atual

**Sprint 0 — Preparação do ambiente e integração inicial: concluído.**

**Sprint 1 — Fundação da API, persistência e cadastro/listagem de ativos: em andamento.**

- Backend FastAPI estruturado e executando localmente.
- Persistência PostgreSQL 16 configurada.
- Frontend JavaFX executando com Java 22 e Maven.
- Comunicação HTTP entre JavaFX e FastAPI validada.
- Verificação assíncrona do endpoint `/health`.
- Controller separado da inicialização da aplicação.
- Monitoramento automático da conexão ao iniciar e a cada 30 segundos.
- Barra inferior de status com indicação visual: verde (conectado), vermelho (indisponível) e preto (verificando).
- Verificação manual disponível.
- Encerramento do monitoramento ao fechar a janela.
- Modelo de ativos implementado com suporte a ações, FIIs, ETFs e criptoativos.
- Cadastro e listagem de ativos integrados entre JavaFX e FastAPI.
- Tipos de ativos centralizados em Enum no backend e disponibilizados por `GET /assets/types`.
- ComboBox de tipos no JavaFX carregado dinamicamente pela API.
- Migração Alembic `0621c7140fe4` aplicada para permitir `CRYPTO` na constraint `ck_assets_asset_type` do PostgreSQL.

## Tecnologias

### Backend
- Python
- FastAPI
- Uvicorn
- SQLAlchemy
- Psycopg 3
- PostgreSQL 16
- `python-dotenv` para configuração por variáveis de ambiente

### Frontend
- Java 22
- JavaFX 22.0.2
- Maven 3.9.12
- Java `HttpClient` para comunicação HTTP
- `CompletableFuture` para chamadas assíncronas

### Desenvolvimento
- Git
- Visual Studio Code - Python
- Docker para infraestrutura local do PostgreSQL
- IntelliJ IDEA - Java

## Estrutura do repositório

```text
Gestor/
├── backend/
│   ├── app/
│   │   ├── api/
│   │   │   └── routes/
│   │   ├── core/
│   │   │   ├── config.py
│   │   │   └── database.py
│   │   ├── models/
│   │   ├── schemas/
│   │   ├── services/
│   │   └── main.py
│   └── requirements.txt
├── frontend/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/br/com/gestor/
│           │   ├── Main.java
│           │   ├── controller/
│           │   │   └── MainController.java
│           │   └── service/
│           │       └── ApiClient.java
│           └── resources/
├── database/
├── docs/
├── .gitignore
└── README.md
```

A estrutura representa a organização prevista/atual de alto nível; diretórios ainda sem implementação funcional serão preenchidos conforme os próximos sprints.

## Backend

### Executar localmente

Na raiz do repositório:

```bash
cd backend
source .venv/bin/activate
uvicorn app.main:app --reload
```

A API fica disponível em `http://127.0.0.1:8000`.

### Endpoints disponíveis

| Método | Endpoint | Finalidade |
|---|---|---|
| GET | `/` | Rota raiz |
| GET | `/health` | Verificação de saúde da API |
| GET | `/health/db` | Verificação de conexão com o banco |
| GET | `/assets/` | Listagem de ativos |
| POST | `/assets/` | Cadastro de ativo |
| GET | `/assets/types` | Consulta dos tipos de ativos suportados |

Documentação interativa: `http://127.0.0.1:8000/docs`.

O endpoint `/health` retorna, atualmente, o estado da aplicação, seu nome e a versão informada pela API.

Os tipos de ativos são definidos centralmente em `app/models/enums.py`, por meio do Enum `AssetType`. Os valores atualmente suportados são `ACAO`, `FII`, `ETF` e `CRYPTO` (criptoativos). O endpoint `GET /assets/types` fornece essa lista ao frontend, evitando manter opções fixas no JavaFX.

A tabela `assets` possui a constraint `ck_assets_asset_type`, atualizada por migração Alembic para aceitar os quatro valores. A revisão `0621c7140fe4` (`add_crypto_asset_type`) sucede `3e0e1938940c`.

### Banco de dados

O ambiente atual utiliza PostgreSQL 16, executado em container Docker durante o desenvolvimento. As credenciais e a URL de conexão são configuradas localmente por variáveis de ambiente; o arquivo `.env` não deve ser versionado.

**Decisão técnica registrada:** a proposta inicial v0.1 previa SQLite. Durante a implementação do backend, o projeto passou a utilizar PostgreSQL 16. Essa escolha está adotada no ambiente atual e deverá ser reavaliada/documentada antes de definir a estratégia de persistência distribuída ou de instalação comercial.

## Frontend

### Executar localmente

Com o backend em execução, em outro terminal:

```bash
cd frontend
mvn clean compile
mvn javafx:run
```

### Organização das responsabilidades

- `Main`: inicialização da aplicação JavaFX e configuração da janela.
- `controller/MainController`: montagem e controle da interface, eventos e atualização do estado visual.
- `service/ApiClient`: comunicação HTTP com o backend.

A comunicação utiliza o `HttpClient` nativo do Java e `CompletableFuture`. O resultado assíncrono é aplicado à interface por meio de `Platform.runLater`, evitando bloquear a thread gráfica.

### Monitoramento da API

Ao abrir a tela, o frontend consulta `GET /health`. Uma nova consulta é realizada a cada 30 segundos, e o botão permite solicitar uma verificação manual. A barra inferior apresenta:
- Verde: backend conectado.
- Vermelho: backend indisponível.
- Amarelo: verificação em andamento.

O monitoramento periódico é interrompido quando a janela é fechada.

## Arquitetura de comunicação

```text
┌──────────────────────────────┐
│       Desktop JavaFX         │
│ Main / MainController        │
└──────────────┬───────────────┘
               │ HTTP + JSON
               ▼
┌──────────────────────────────┐
│       ApiClient              │
│ Java HttpClient              │
└──────────────┬───────────────┘
               │
               ▼
┌──────────────────────────────┐
│       FastAPI                │
│ Rotas / Serviços / Regras    │
└──────────────┬───────────────┘
               │ SQLAlchemy
               ▼
┌──────────────────────────────┐
│       PostgreSQL 16          │
└──────────────────────────────┘
```

**Fronteira arquitetural:** JavaFX é a camada de apresentação. O backend Python deve concentrar as validações definitivas, regras financeiras e cálculos. A interface pode realizar validações auxiliares para melhorar a experiência, mas o backend deve validar novamente.

## Plano de desenvolvimento

| Sprint | Objetivo | Situação |
|---|---|---|
| 0 | Ambiente, repositório, aplicações mínimas e integração inicial | **Concluído** |
| 1 | Fundação da API, persistência e cadastro/listagem de ativos | **Em andamento** |
| 2 | Carteiras e experiência de cadastro/gestão de ativos | Planejado |
| 3 | Cotações e consolidação | Planejado |
| 4 | Transações, custo médio e proventos | Planejado |
| 5 | Gráficos, relatórios e exportação | Planejado |
| 6 | Usuários, autenticação e múltiplas carteiras | Planejado |
| 7 | Qualidade, segurança e prontidão comercial | Planejado |
| 8 | Empacotamento multiplataforma | Planejado |

### Critérios de encerramento do Sprint 0

- [x] Ambiente e repositório preparados.
- [x] Backend FastAPI executando localmente.
- [x] PostgreSQL conectado ao backend.
- [x] Aplicação JavaFX executando.
- [x] Comunicação JavaFX–FastAPI validada.
- [x] Tratamento dos cenários de sucesso e indisponibilidade.
- [x] Verificação automática e barra de status implementadas e testadas.
- [x] Documentação técnica atualizada.

## Próximos passos — Sprint 1

A fundação inicial de ativos já está implementada e testada: modelo SQLAlchemy, schemas Pydantic, serviços, endpoints de cadastro/listagem, consumo pelo JavaFX e apresentação em `TableView`. O cadastro também consulta dinamicamente os tipos de ativos pela API.

Próximas atividades do sprint:

1. Continuar a evolução dos fluxos de gestão de ativos, conforme o escopo definido para o sprint.
2. Ampliar testes automatizados e de integração dos contratos e regras.
3. Revisar a documentação técnica e manter as migrações do banco versionadas.
4. Registrar pendências e critérios de aceite antes de encerrar formalmente o Sprint 1.

## Convenções e cuidados

- Não versionar `.env`, credenciais ou dados locais.
- Manter regras financeiras no backend.
- Usar `Decimal` para valores monetários e definir explicitamente precisão e arredondamento.
- Preservar o histórico de movimentações e a rastreabilidade dos cálculos.
- Registrar mudanças relevantes de arquitetura na proposta do projeto.
- Ao final de cada sprint, atualizar README, proposta, pendências e próximos passos.
- Alterações estruturais no PostgreSQL devem ser versionadas com Alembic; não atualizar constraints apenas no modelo SQLAlchemy.
- Usar commits objetivos, preferencialmente no padrão Conventional Commits.

## Escopo e ressalvas

A primeira versão é destinada ao acompanhamento e à organização de investimentos. Não executa ordens, não custodia recursos e não oferece recomendação personalizada. Cobertura de dados de mercado, licenças, custos e regras tributárias deverão ser validados antes de qualquer divulgação comercial.
