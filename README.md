
## Backend

API desenvolvida com FastAPI e integrada ao PostgreSQL utilizando SQLAlchemy.

### Tecnologias
- Python
- FastAPI
- SQLAlchemy
- Psycopg 3
- PostgreSQL 16
- python-dotenv

### Banco de dados
As configurações de conexão são carregadas por variáveis de ambiente através do arquivo `.env`.

Exemplo:

DATABASE_URL=postgresql+psycopg://dev:SENHA@localhost:5432/data_db

### Executar a aplicação

Ativar o ambiente virtual:

source .venv/bin/activate

Iniciar a API:

uvicorn app.main:app --reload

### Documentação

http://127.0.0.1:8000/docs

### Saúde da aplicação

http://127.0.0.1:8000/health/db
