# Catálogo FT4 - Plataforma B2B de Representação Comercial

Sistema web full-stack desenvolvido para a **FT4 Representações**, voltado para lojistas do setor de bicicletas consultarem linhas oficiais de fábricas representadas, montarem cestas de compra por SKU e enviarem pedidos organizados diretamente para atendimento comercial via WhatsApp.

🔗 **Aplicação em produção:** [catalogo-ft4.vercel.app](https://catalogo-ft4.vercel.app)

> **Nota sobre o primeiro acesso:** a API está hospedada no plano gratuito do Render e hiberna após 15 minutos de inatividade. Caso o servidor esteja em repouso, a primeira requisição pode levar cerca de 30 a 50 segundos para responder.

---

## Funcionalidades

### Vitrine Pública (Lojistas)
- **Catálogo de Fábricas Representadas:** listagem das marcas atendidas, resumo de linha e cobertura regional.
- **Busca e Navegação por Linha:** consulta rápida de peças por SKU, fábrica ou especificação técnica.
- **Cesta Inteligente e Envio via WhatsApp:** montagem do pedido com separação automática por fábrica, geração de protocolo no banco de dados e formatação pronta para envio ao representante.

### Painel Administrativo (`/admin`)
- **Acesso Restrito:** autenticação administrativa com credenciais parametrizadas via variáveis de ambiente.
- **Gestão do Catálogo:** cadastro, edição e controle de status de fábricas representadas e produtos.
- **Histórico de Pedidos:** consulta de pedidos registrados por protocolo ou CNPJ.

---

## Arquitetura e Stack

| Camada | Tecnologias | Hospedagem em Produção |
| :--- | :--- | :--- |
| **Frontend** | Angular, TypeScript, SCSS, Nginx (Docker) | Vercel (CDN + SPA fallback) |
| **Backend** | Java 21, Spring Boot, Spring Data JPA, Spring Security, Flyway | Render (Container Docker) |
| **Testes** | JUnit 5, Mockito, Spring MockMvc | Execução automatizada via Maven |
| **Banco de Dados** | PostgreSQL | Neon (Serverless Postgres) |
| **Infraestrutura Local** | Docker (builds multi-stage), Docker Compose | Ambiente local reproduzível |

### Estrutura do Repositório

```text
CatalogoFt4/
├── backend/              # API REST Spring Boot, migrations Flyway, testes (JUnit 5/Mockito/MockMvc) e Dockerfile
├── frontend/             # Aplicação Angular, configuração Nginx, vercel.json e Dockerfile
├── .env.example          # Modelo de variáveis de ambiente para execução local
└── docker-compose.yml    # Orquestração completa (PostgreSQL + Backend + Frontend)
```

---

## Testes Automatizados

O backend conta com suíte de testes automatizados construída com **JUnit 5**, **Mockito** e **MockMvc**, cobrindo:
- **Testes unitários (JUnit 5 + Mockito):** validação isolada das regras de negócio na camada de serviço, tratamento de exceções e cenários de borda.
- **Testes da camada web (MockMvc):** verificação dos endpoints REST, contratos de entrada/saída JSON, códigos HTTP e regras de segurança das rotas públicas e administrativas.

Para executar toda a suíte localmente:

```bash
cd backend
./mvnw test
```

---

## Como Executar Localmente com Docker

Pré-requisitos: **Docker** e **Docker Compose** instalados.

1. Clone o repositório e acesse a pasta do projeto:
   ```bash
   git clone [https://github.com/matheussimelo-LEAqua/CatalogoFt4.git](https://github.com/matheussimelo-LEAqua/CatalogoFt4.git)
   cd CatalogoFt4
   ```

2. Crie o arquivo `.env` na raiz a partir do modelo de exemplo:
   ```bash
   cp .env.example .env
   ```

3. Suba toda a stack (banco, API e frontend):
   ```bash
   docker compose up --build
   ```

4. Acesse no navegador:
   - **Aplicação:** `http://localhost:4200`
   - **API:** `http://localhost:8080/api/fabricas`
   - **Painel Administrativo:** `http://localhost:4200/admin` (usando `ADMIN_USER` e `ADMIN_PASSWORD` definidos no `.env`)

---

## Variáveis de Ambiente

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `DB_NAME` | Nome do banco PostgreSQL (uso no Docker local) | `catalogoft4_db` |
| `DB_URL` | String JDBC completa (uso em produção) | `jdbc:postgresql://<host>/<db>?sslmode=require` |
| `DB_USER` | Usuário do banco de dados | `ft4_db` |
| `DB_PASSWORD` | Senha do banco de dados | `sua_senha_segura` |
| `ADMIN_USER` | Usuário de acesso ao painel `/admin` | `admin` |
| `ADMIN_PASSWORD` | Senha de acesso ao painel `/admin` | `sua_senha_admin` |
| `CORS_ALLOWED_ORIGINS` | Origens liberadas pela API (sem `/` no final) | `https://catalogo-ft4.vercel.app` |
| `FRONTEND_PORT` | Porta exposta do Nginx no ambiente local | `4200` |
| `SPRING_JPA_SHOW_SQL` | Controla exibição de queries SQL nos logs | `false` (produção) |
| `SPRINGDOC_SWAGGER_UI_ENABLED` | Habilita/desabilita interface do Swagger | `false` (produção) |

---

## Deploy em Produção

O ambiente de produção opera com deploy contínuo integrado ao GitHub:
- **Neon:** banco PostgreSQL gerenciado na região `US East (Ohio)` com migrations aplicadas automaticamente pelo **Flyway** na subida da API.
- **Render:** build e execução do container Spring Boot diretamente pelo `backend/Dockerfile`, com segredos e `CORS_ALLOWED_ORIGINS` gerenciados no painel de variáveis.
- **Vercel:** build estático do Angular com roteamento SPA garantido via `frontend/vercel.json`.
