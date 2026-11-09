# Gestor — Gestão de Investimentos

Aplicação desktop multiplataforma para acompanhamento e análise de carteiras de investimentos na B3.

**Nome de trabalho:** Gestor  
**Versão:** 0.1 — desenvolvimento inicial  
**Status:** Sprint 0 — Etapa D (Frontend JavaFX)

---

## 1. Visão do projeto

O Gestor é uma aplicação desktop destinada a investidores pessoa física, permitindo cadastrar ativos, acompanhar carteiras, consultar cotações, calcular resultados e gerar relatórios.

A arquitetura prevê uma aplicação local-first, com interface desktop em JavaFX e backend Python responsável pelas regras de negócio e processamento dos dados.

## 2. Tecnologias

### Backend

- Python 3
- FastAPI
- SQLAlchemy 2.0
- Psycopg 3
- PostgreSQL 16
- python-dotenv

### Frontend

- Java 22
- JavaFX 22.0.2
- Maven 3.9.12
- Java HttpClient
- FXML e CSS — previstos para a evolução das interfaces.

### Ferramentas

- Git
- IntelliJ IDEA
- Docker — ambiente de desenvolvimento.

## 3. Estrutura do projeto

```text
Gestor/
├── backend/
│   ├── app/
│   │   ├── api/
│   │   │   └── routes/
│   │   │       ├── root.py
│   │   │       └── health.py
│   │   ├── core/
│   │   │   ├── config.py
│   │   │   └── database.py
│   │   ├── models/
│   │   ├── schemas/
│   │   ├── services/
│   │   └── main.py
│   └── ...
│
├── frontend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── br/com/gestor/
│       │   │       ├── Main.java
│       │   │       └── service/
│       │   │           └── ApiClient.java
│       │   └── resources/
│       └── test/
│           └── java/
│
├── database/
├── docs/
├── .gitignore
└── README.md
```

## 4. Backend — FastAPI

O backend é responsável pela API REST, validações, regras de negócio e acesso à persistência.

### Organização

- `main.py`: inicialização da aplicação e registro dos routers.
- `api/routes/`: definição dos endpoints.
- `core/config.py`: configurações gerais.
- `core/database.py`: engine, sessões e dependência de acesso ao banco.
- `models/`: modelos de dados.
- `schemas/`: validação e estrutura dos dados.
- `services/`: regras de negócio.

### Endpoints disponíveis

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/` | Informações básicas da API |
| GET | `/health` | Verificação de saúde da aplicação |
| GET | `/health/db` | Verificação da conexão PostgreSQL |

### Executar localmente

```bash
cd backend
source .venv/bin/activate
uvicorn app.main:app --reload
```

Documentação Swagger:

http://127.0.0.1:8000/docs

### Banco de dados

A implementação atual utiliza PostgreSQL 16, SQLAlchemy 2.0 e Psycopg 3.

As credenciais e variáveis de ambiente são carregadas pelo arquivo `.env`, que não deve ser versionado.

## 5. Frontend — JavaFX

O frontend é responsável pela apresentação e interação com o usuário.

### Organização

- `Main.java`: inicialização da aplicação e interface JavaFX.
- `service/ApiClient.java`: centralização da comunicação HTTP com o backend.

### Configuração

O projeto utiliza Maven para gerenciamento de dependências e compilação.

Na pasta `frontend`:

Resolver dependências:

```bash
mvn dependency:resolve
```

Compilar:

```bash
mvn clean compile
```

Executar:

```bash
mvn javafx:run
```

### Comunicação com o backend

A comunicação é realizada por HTTP utilizando a API REST.

- Backend: FastAPI.
- Endereço local: `http://127.0.0.1:8000`.
- Documentação: `http://127.0.0.1:8000/docs`.
- Cliente HTTP: Java HttpClient.
- Processamento assíncrono: CompletableFuture.

O `ApiClient` centraliza as requisições e o tratamento das respostas HTTP.

A primeira integração utiliza o endpoint `/health`.

## 6. Arquitetura

```text
JavaFX
   |
   | HTTP / REST / JSON
   |
ApiClient
   |
FastAPI
   |
SQLAlchemy
   |
PostgreSQL
```

A arquitetura prevê evolução para MVC/MVVM, mantendo separadas as responsabilidades de apresentação, controle, serviços e persistência.

O backend permanece como responsável pelas regras de negócio e cálculos financeiros.

## 7. Controle de versão

O projeto utiliza um único repositório Git na raiz `Gestor`, contemplando:

- Backend
- Frontend
- Banco de dados
- Documentação

As alterações são registradas em commits organizados por funcionalidade e componente.

## 8. Status do desenvolvimento

### Sprint 0 — Preparação do ambiente

- [x] Etapa A — Planejamento e definição do projeto.
- [x] Etapa B — Preparação do ambiente e banco de dados.
- [x] Etapa C — Desenvolvimento do backend.
- [x] Configuração inicial do Maven.
- [x] Resolução das dependências JavaFX.
- [x] Criação da aplicação JavaFX mínima.
- [x] Execução inicial da janela JavaFX.
- [x] Implementação inicial do cliente HTTP (`ApiClient`).
- [x] Compilação do frontend com Maven.
- [ ] Etapa D — Integração e validação do frontend com o backend.
- [ ] Atualização automática do status de conexão na interface.
- [ ] Organização da arquitetura MVC/MVVM.

### Próximas etapas

- Sprint 1 — Fundação, API e persistência.
- Sprint 2 — Carteiras e cadastro de ativos.
- Sprint 3 — Cotações e consolidação.
- Sprint 4 — Transações, custo médio e proventos.
- Sprint 5 — Gráficos, relatórios e exportação.
- Sprint 6 — Usuários, autenticação e múltiplas carteiras.
- Sprint 7 — Qualidade, segurança e prontidão comercial.
- Sprint 8 — Empacotamento multiplataforma.

---

## 9. Documentação de referência

A proposta original do projeto está documentada em:

**Proposta de Projeto — Software Desktop Multiplataforma, versão 0.1.**

Esse documento estabelece a visão do produto, arquitetura, decisões técnicas, modelo conceitual, escopo e planejamento dos sprints.

O README deve refletir a implementação atual, enquanto a proposta funciona como referência para decisões e evolução do produto.

---

**Documento vivo:** atualizar este README ao final de cada etapa ou quando houver mudanças relevantes na arquitetura, tecnologias, estrutura ou decisões do projeto.