
## Backend

API REST desenvolvida com FastAPI, integrada ao PostgreSQL por meio do SQLAlchemy.

### Tecnologias
- Python
- FastAPI
- SQLAlchemy 2.0
- Psycopg 3
- PostgreSQL 16
- python-dotenv

### Estrutura da aplicação

```text
app/
├── api/
│   └── routes/
│       ├── root.py
│       └── health.py
├── core/
│   ├── config.py
│   └── database.py
├── models/
├── schemas/
├── services/
└── main.py
```

### Organização

- `main.py`: inicialização da aplicação e registro dos routers.
- `api/routes/`: definição dos endpoints da API.
- `core/config.py`: configurações gerais da aplicação.
- `core/database.py`: engine, sessões e dependência de acesso ao banco.
- `models/`: modelos de dados.
- `schemas/`: validação e estrutura dos dados.
- `services/`: regras de negócio.

### Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/` | Informações básicas da API |
| GET | `/health` | Saúde da aplicação |
| GET | `/health/db` | Verificação da conexão PostgreSQL |

### Executar localmente

```bash
source .venv/bin/activate
uvicorn app.main:app --reload
```

Documentação Swagger:

http://127.0.0.1:8000/docs

### Configuração

As credenciais e variáveis de ambiente são carregadas pelo arquivo `.env`, que não deve ser versionado.

## Frontend — JavaFX

### Tecnologias

- Java 22
- JavaFX 22.0.2
- Maven 3.9.12
- FXML para estruturação das interfaces
- CSS para estilização
- HttpClient para comunicação com a API REST

### Estrutura

```text
frontend/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/
    │   └── resources/
    └── test/
        └── java/
```

### Configuração

O projeto utiliza Maven para gerenciamento de dependências e compilação.

Para resolver as dependências:

```bash
cd frontend
mvn dependency:resolve
```

Para compilar:

```bash
mvn clean package
```

Para executar:

```bash
mvn javafx:run
```

### Integração com Backend

A comunicação entre frontend e backend será realizada através de HTTP utilizando API REST.

- Backend: FastAPI
- Endereço local: `http://127.0.0.1:8000`
- Documentação da API: `http://127.0.0.1:8000/docs`

### Arquitetura

```text
JavaFX
   |
   | HTTP / REST
   |
FastAPI
   |
SQLAlchemy
   |
PostgreSQL
```

### Controle de versão

O projeto utiliza um único repositório Git na raiz `Gestor`, contemplando:

- Backend
- Frontend
- Banco de dados
- Documentação

As alterações serão registradas em commits organizados por funcionalidade e componente.

### Status do desenvolvimento

- [x] Etapa A — Planejamento e definição do projeto
- [x] Etapa B — Preparação do ambiente e banco de dados
- [x] Etapa C — Desenvolvimento do Backend
- [x] Configuração inicial do Maven
- [x] Resolução das dependências JavaFX
- [ ] Etapa D — Desenvolvimento do Frontend JavaFX
