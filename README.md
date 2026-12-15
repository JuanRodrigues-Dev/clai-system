# CLAI System

> Sistema de Gestão do Fluxo de Atendimento e Acompanhamento de Estudantes com Necessidades Educacionais Específicas do **IFPB - Campus Cajazeiras**.

[![Licença](https://img.shields.io/badge/licença-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21_LTS-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19.2-blue.svg)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-~6.0-3178C6.svg)](https://www.typescriptlang.org/)
[![Vite](https://img.shields.io/badge/Vite-8.3-646CFF.svg)](https://vitejs.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17_Alpine-336791.svg)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker_Compose-v2-2496ED.svg)](https://www.docker.com/)

---

## 📌 Sobre o Projeto

O **CLAI System** é uma plataforma institucional desenvolvida para a **Coordenação Local de Acessibilidade e Inclusão (CLAI)** do **Instituto Federal da Paraíba (IFPB) - Campus Cajazeiras**.

O sistema centraliza e informatiza o processo de acompanhamento dos estudantes com necessidades educacionais específicas, substituindo o controle fragmentado por planilhas, papel e mensagens soltas por uma base histórica unificada, auditável (LGPD) e segura. Ele apoia a comunicação multiprofissional, a emissão de documentos pedagógicos (Plano de Ação, PEI, PEA e RAI) e a geração de indicadores preventivos contra evasão escolar. **O sistema não substitui a avaliação profissional da CLAI.**

### 👥 Perfis de Acesso (RBAC) e Atores do Sistema

As roles abaixo são semeadas no banco via Flyway (`V2`) e validadas no backend com Spring Security (`@EnableMethodSecurity` / `@PreAuthorize`):

- **`ROLE_ADMIN`:** Administração global, Gestão de Usuários (`/usuarios`) e consulta à Trilha de Auditoria LGPD (`/auditoria`).
- **`ROLE_CLAI`:** Equipe CLAI / Multiprofissional com acesso ao fluxo completo (Estudantes, Cursos/Disciplinas, Estudo de Caso, Acompanhamento, Atendimentos, Plano de Ação, PEI/PEA, RAI e histórico do prontuário).
- **`ROLE_PEDAGOGICO`:** Equipe Pedagógica atuando em Estudantes, Estudo de Caso, Acompanhamento, Atendimentos, Planos de Ação e PEI/PEA.
- **`ROLE_PROFESSOR`:** Docentes com consulta aos Planos de Ação e PEI/PEA e responsabilidade pela elaboração e atualização do Relatório de Acompanhamento Individualizado (RAI) por disciplina adaptada.
- **`ROLE_COORDENADOR`, `ROLE_ASSISTENTE` e `ROLE_DDE`:** Perfis semeados para leitura gerencial/institucional e evolução das permissões por curso e diretoria.

### 🔄 Escopo de Atendimento (Fases 01 a 04)

Conforme a regulamentação do IFPB, a plataforma cobre integralmente o ciclo das **Fases 01 a 04**:

1. **Fase 01 — Entrada e Identificação:** Cadastro de estudantes, cursos/disciplinas e elaboração do Estudo de Caso multiprofissional.
2. **Fase 02 — Acompanhamento e Plano de Ação:** Gestão do ciclo de acompanhamento contínuo, histórico de atendimentos pontuais e emissão do Plano de Ação Institucional por semestre.
3. **Fase 03 — Planejamento Educacional Individualizado (PEI & PEA):** Construção colaborativa do PEI com progressão controlada de status (`EM_ELABORACAO → AGUARDANDO_ASSINATURAS → HOMOLOGADO`) e vínculo dos Planos de Ensino Adaptados (PEA) por disciplina.
4. **Fase 04 — Acompanhamento dos Resultados (RAI):** Registro e consulta do Relatório de Acompanhamento Individualizado pelos docentes para avaliar a eficácia das adaptações curriculares.

> **Nota de Escopo:** As etapas de certificação diferenciada (Fases 05 a 07) ocorrem fora da plataforma, via processos administrativos do SUAP.

---

## 🏗️ Arquitetura do Sistema

```mermaid
flowchart LR
    User["Usuário (Navegador)"] -->|HTTP :80| GW["Gateway Nginx"]
    GW -->|"/"| FE["Frontend SPA\nReact 19 + TypeScript + Vite"]
    GW -->|"/api/*"| BE["Backend API REST\nSpring Boot 4.1.1 / Java 21"]

    subgraph Backend ["Camadas do Backend (br.edu.ifpb.clai)"]
        SEC["Spring Security\nJWT + Refresh Token (RTR)\nRBAC (@PreAuthorize)"]
        CTRL["Controllers REST\n(X-API-Version: 1 / DTOs)"]
        AOP["AuditoriaAspect\n(@Auditar AOP / LGPD)"]
        SVC["Services\n(Regras de Negócio)"]
        REPO["Repositories\n(Spring Data JPA)"]
        SEC --> CTRL --> SVC --> REPO
        SVC -. "@AfterReturning" .-> AOP --> REPO
    end

    BE --> Backend
    REPO -->|JDBC / Flyway V1..V12| DB[("PostgreSQL 17\n(Volume Persistente)")]
```

---

## 🛠️ Stack Utilizada

| Camada | Tecnologia | Versão | Descrição |
| :--- | :--- | :--- | :--- |
| **Backend** | Java | 21 LTS | Linguagem principal da API REST. |
| | Spring Boot | 4.1.1 | WebMVC, Data JPA, Security, Validation, Actuator, AOP. |
| | Flyway | Gerenciado pelo Boot | Migrações versionadas (`V1` a `V12`) com `ddl-auto: validate` (ADR 0003). |
| | Testcontainers / JUnit 5 | — | Testes unitários, `@WebMvcTest` e integração com PostgreSQL real. |
| **Frontend** | React | 19.2 | SPA baseada em componentes funcionais organizados por feature. |
| | TypeScript | ~6.0 | Tipagem estática para contratos da API e componentes. |
| | Vite | 8.3 | Build tool e dev server com proxy `/api` → `:8080`. |
| | Tailwind CSS | 4.3 | Estilização utilitária com tokens institucionais `@theme`. |
| | React Router | 7.x | Roteamento SPA com rotas protegidas (`ProtectedRoute`). |
| | Axios | 1.x | Cliente HTTP com header `X-API-Version: 1` e interceptor 401 com RTR. |
| | Oxlint & Vitest | — | Lint rápido em Rust e testes automatizados do cliente HTTP/autenticação. |
| **Banco de Dados** | PostgreSQL | 17 Alpine | Banco relacional único conteinerizado com volume persistente. |
| **Gateway / Proxy** | Nginx | 1.27 Alpine | Proxy reverso unificando `/` (frontend) e `/api/` (backend). |
| **Infraestrutura** | Docker & Compose | v2+ | Orquestração local (`dev`/`prod`) + preparo de deploy (Vercel + Render). |

---

## 📂 Estrutura do Repositório (Monorepo)

```text
clai-system/
├── apps/
│   ├── clai-backend/           # API REST em Spring Boot (Java 21)
│   │   ├── docs/               # ADRs (decisoes/) e Agent Logs (agentes/)
│   │   ├── src/main/java/      # controller, service, repository, model, config
│   │   ├── src/main/resources/ # application*.yaml e db/migration/ (Flyway V1..V12)
│   │   ├── src/test/java/      # Testes unitários, slice (@WebMvcTest) e Testcontainers
│   │   ├── AGENT.md            # Instruções locais do backend
│   │   ├── Dockerfile          # Multi-stage build (Maven + Temurin 21 JRE)
│   │   └── pom.xml             # Dependências e plugins Maven
│   └── clai-frontend/          # SPA React 19 + TypeScript + Vite
│       ├── docs/               # Agent Logs (agentes/)
│       ├── src/                # api/, features/, shared/, types/
│       ├── AGENT.md            # Instruções locais do frontend
│       ├── Dockerfile          # Multi-stage build (Node 22 + Nginx)
│       ├── nginx.conf          # Fallback SPA (index.html)
│       └── package.json        # Dependências e scripts npm
├── gateway/
│   └── nginx.conf              # Reverse proxy unificando frontend e /api/
├── AGENTS.md                   # Regras globais do monorepo para agentes de IA
├── .env.example                # Modelo de variáveis de ambiente (sem segredos)
├── docker-compose-dev.yml      # Ambiente de desenvolvimento (Postgres exposto em :5432)
├── docker-compose-prod.yml     # Ambiente de produção (Postgres isolado na rede interna)
├── render.yaml                 # Blueprint de infraestrutura para deploy
└── README.md                   # Documentação global do projeto
```

---

## 🚀 Guia de Instalação e Execução

### Pré-requisitos

- [Git](https://git-scm.com/)
- [Docker](https://docs.docker.com/get-docker/) (24+) e [Docker Compose](https://docs.docker.com/compose/) (v2+)

### Execução com Docker Compose (Recomendado)

#### 1. Clonar o repositório

```bash
git clone https://github.com/JuanRodrigues-Dev/clai-system.git
cd clai-system
```

#### 2. Configurar o arquivo de ambiente

Crie o arquivo `.env.dev` na raiz a partir do modelo `.env.example` (nunca versione arquivos `.env` reais):

```bash
cp .env.example .env.dev
```

Principais variáveis definidas em `.env.example`:

```env
SPRING_PROFILES_ACTIVE=dev
POSTGRES_DB=claidb
POSTGRES_USER=claiapp
POSTGRES_PASSWORD=clai123
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/claidb
SPRING_DATASOURCE_USERNAME=claiapp
SPRING_DATASOURCE_PASSWORD=clai123
JWT_SECRET=super_secret_jwt_key_example_minimum_256_bits_length_here
JWT_EXPIRATION_MINUTES=15
REFRESH_TOKEN_EXPIRATION_HOURS=168
ADMIN_EMAIL=admin@ifpb.edu.br
ADMIN_PASSWORD=sua_senha_local_aqui
```

`REFRESH_TOKEN_EXPIRATION_HOURS` define a validade em horas dos refresh tokens emitidos a partir da configuração atual (padrão: 168 horas). Alterar esse valor afeta somente novas emissões; tokens já persistidos mantêm a data de expiração original.

> O administrador inicial (`ROLE_ADMIN`) só é criado automaticamente na inicialização se `ADMIN_EMAIL` e `ADMIN_PASSWORD` estiverem preenchidos.

#### 3. Subir todos os serviços

```bash
docker compose -f docker-compose-dev.yml --env-file .env.dev up --build -d
```

#### 4. Acessar a aplicação

| Serviço | URL | Descrição |
| :--- | :--- | :--- |
| **Frontend Web** | [http://localhost](http://localhost) | Interface SPA do sistema (via Gateway Nginx na porta 80). |
| **Health Check API** | [http://localhost/api/actuator/health](http://localhost/api/actuator/health) | Integridade da API e banco (`{ "status": "UP" }`). |
| **Backend API (Direto)** | [http://localhost:8080](http://localhost:8080) | Acesso direto ao Spring Boot em ambiente `dev`. |
| **PostgreSQL** | `localhost:5432` | Banco local (usuário `claiapp`, banco `claidb`). |

#### 5. Encerrar os serviços

```bash
docker compose -f docker-compose-dev.yml down
```

### Execução Individual para Desenvolvimento Local

```bash
# 1. Subir apenas o PostgreSQL
docker compose -f docker-compose-dev.yml --env-file .env.dev up -d db

# 2. Executar o Backend (JDK 21)
cd apps/clai-backend
./mvnw spring-boot:run

# 3. Executar o Frontend (Node.js 22 LTS)
cd apps/clai-frontend
npm install
npm run dev
```

### Testes Automatizados

```bash
# Backend (JUnit 5 + MockMvc + Testcontainers/PostgreSQL)
cd apps/clai-backend
./mvnw test

# Frontend (Vitest + TypeScript build + Oxlint)
cd apps/clai-frontend
npm test
npm run lint
npm run build
```

---

## 🔌 API do Backend

Todos os endpoints de negócio utilizam versionamento por cabeçalho (`X-API-Version: 1`, padrão `1` quando omitido — ADR 0004) e tratamento global de erros no padrão **RFC 9457 (`ProblemDetail`)**. A autenticação usa **JWT + Refresh Token Rotation (RTR)**.

| Módulo | Endpoints | Permissões |
| :--- | :--- | :--- |
| **Autenticação (RTR)** | `POST /auth/login` (alias `POST /v1/auth`), `POST /auth/refresh`, `POST /auth/logout` | Público (renovação bloqueia contas inativas) |
| **Perfil Logado** | `GET /auth/me` | Autenticado |
| **Gestão de Usuários** | `GET /usuarios`, `POST /usuarios`, `PATCH /usuarios/{id}/status` (revoga refresh tokens ao inativar) | `ADMIN` |
| **Estudantes** | `GET /alunos` (paginado, filtros `busca` e `curso`), `GET /alunos/{matricula}` / `POST`, `PUT`, `PATCH` | Leitura: Autenticado · Escrita: `ADMIN`, `CLAI`, `PEDAGOGICO` |
| **Cursos e Disciplinas** | `GET /cursos`, `GET /cursos/{id}`, `GET /disciplinas`, `GET /disciplinas/curso/{cursoId}`, `GET /disciplinas/{id}` / `POST`, `PUT`, `PATCH` | Leitura: Autenticado · Escrita: `ADMIN`, `CLAI` |
| **Estudo de Caso** | `POST /estudos-caso`, `GET /estudos-caso/aluno/{matricula}`, `PUT /estudos-caso/aluno/{matricula}` | `CLAI`, `ADMIN`, `PEDAGOGICO` |
| **Acompanhamento** | `POST /acompanhamentos`, `GET /acompanhamentos/aluno/{matricula}`, `PUT /acompanhamentos/{id}` | `CLAI`, `ADMIN`, `PEDAGOGICO` |
| **Atendimentos** | `POST /atendimentos`, `GET /atendimentos/aluno/{matricula}`, `PUT /atendimentos/{id}` | `CLAI`, `ADMIN`, `PEDAGOGICO` |
| **Plano de Ação** | `GET /planos-acao/aluno/{matricula}` / `POST /planos-acao`, `PUT /planos-acao/{id}` | Leitura: `CLAI`, `ADMIN`, `PEDAGOGICO`, `PROFESSOR` · Escrita: `CLAI`, `ADMIN`, `PEDAGOGICO` |
| **PEI** | `GET /peis/aluno/{matricula}` / `POST /peis`, `PUT /peis/{id}/status` | Leitura: `CLAI`, `ADMIN`, `PEDAGOGICO`, `PROFESSOR` · Escrita: `CLAI`, `ADMIN`, `PEDAGOGICO` |
| **PEA por Disciplina** | `GET /peis/{id}/peas` / `POST /peis/{id}/peas`, `PUT /peis/{id}/peas/{peaId}` | Leitura: `CLAI`, `ADMIN`, `PEDAGOGICO`, `PROFESSOR` · Escrita: `CLAI`, `ADMIN`, `PEDAGOGICO` |
| **RAI Docente** | `POST /rais`, `GET /rais/pea/{peaId}`, `PUT /rais/{id}` | `PROFESSOR`, `CLAI`, `ADMIN` |
| **Dashboard e Alertas** | `GET /dashboard/metricas` | Autenticado |
| **Auditoria LGPD** | `GET /auditoria` (paginado, filtros por usuário, recurso, ação, período, `identificadorRecurso` e `somenteAlteracoes`) | `ADMIN` e `CLAI` |

---

## 🌐 Ambiente em Produção (Deploy)

| Serviço | Plataforma | URL |
| :--- | :--- | :--- |
| **Frontend SPA** | Vercel | [https://clai-system-clai-frontend.vercel.app](https://clai-system-clai-frontend.vercel.app) |
| **Backend API + PostgreSQL** | Render | [https://clai-backend-ec17.onrender.com](https://clai-backend-ec17.onrender.com) |

---

## 🎤 Roteiro de Apresentação (Demonstração Ponta a Ponta)

Sequência recomendada para demonstrar todo o fluxo regulatório (Fases 01 a 04), acessibilidade, gestão de acesso e conformidade LGPD:

1. **Autenticação segura com JWT + Refresh Token Rotation (RTR) e Perfil (`/login` e `/perfil`):**
   - Realizar login em `/login` e acessar `/perfil` para visualizar perfil/roles vindas de `GET /auth/me` e demonstrar a alternância de **Modo Claro / Modo Escuro** (preservando impressão/PDF em fundo claro) e o widget oficial **VLibras**.
   - Explicar a renovação automática transparente no interceptor 401 e a revogação de sessão em `/auth/logout`.
2. **Gestão de Usuários e RBAC (`/usuarios`):**
   - Com perfil `ADMIN`, acessar `/usuarios`, criar um novo usuário (ex.: perfil `ROLE_PROFESSOR`) via `POST /usuarios` e demonstrar o controle de permissões reais no backend (restrição de escrita em `/alunos`, `/cursos`, `/disciplinas` e acesso específico para leitura de PEI/PEA e registro de RAI).
   - Demonstrar a inativação de conta (`PATCH /usuarios/{id}/status`), que revoga imediatamente todos os refresh tokens do usuário e bloqueia renovações futuras.
3. **Painel Gerencial e Alertas de Evasão (`/inicio`):**
   - Apresentar os 4 cards estatísticos (`GET /dashboard/metricas`) e a tabela de alertas preventivos de risco de evasão (estudantes há 30+ dias sem atendimento ou com acompanhamento pausado).
4. **Fase 01 — Cadastro, Filtros Reais e Estudo de Caso (`/estudantes` e `/prontuarios`):**
   - Filtrar estudantes por nome/matrícula e curso (`GET /alunos?busca=&curso=`, paginação padrão de 20 itens), revisar cursos/disciplinas em `/informacoes-academicas` e abrir o prontuário com o **Stepper das Fases 01–04** para registrar/editar o **Estudo de Caso** (sem armazenar laudos médicos — privacidade LGPD).
5. **Fase 02 — Acompanhamento, Atendimentos, Recusa e Plano de Ação:**
   - Iniciar o **Acompanhamento contínuo**, registrar um **Atendimento pontual**, demonstrar o encerramento/reabertura do ciclo (incluindo emissão/impressão da **Declaração de Recusa — Anexo IV**) e emitir o **Plano de Ação Institucional**.
6. **Fase 03 — PEI e PEAs por Disciplina:**
   - Criar o **PEI**, vincular **PEAs** (adaptações metodológicas e critérios de avaliação) por disciplina e avançar o status do PEI até `HOMOLOGADO`.
7. **Fase 04 — Relatório RAI Docente:**
   - Expandir uma disciplina adaptada (PEA) e registrar o **Relatório de Acompanhamento Individualizado (RAI)** avaliando a eficácia das adaptações e ajustes recomendados.
8. **Conformidade LGPD — Trilha de Auditoria (`/auditoria` e aba Histórico do Prontuário):**
   - Acessar o painel administrativo de **Auditoria (LGPD)** e a aba **Histórico do Prontuário** (com filtro de alterações), demonstrando o registro imutável (usuário, recurso, ação, identificador e resumo seguro sem exposição de conteúdo clínico) das operações recém-executadas.

---

## 🗺️ Evoluções Futuras (Roadmap Pós-MVP)

Itens mapeados fora do escopo do MVP das Fases 01 a 04 para próximas iterações:

- Integração com o **SUAP** para importação oficial de turmas, matrículas, notas e frequência (evitando duplicação manual).
- Normalização de `aluno.curso` como chave estrangeira para `curso` e modelagem de `Turma`/`Matrícula` (permitindo restringir docentes estritamente às suas turmas).
- Notificações automatizadas (e-mail/WhatsApp) e alertas de evasão combinando faltas e rendimento acadêmico.
- Banco de indicadores qualitativos reutilizáveis para o RAI e exportação de relatórios gerenciais consolidados.

---

## 🌿 Padrão de Versionamento e Fluxo Git

- **Branch Base:** `development` (toda tarefa parte da `development` e retorna via Pull Request revisado).
- **Proteção da `main`:** recebe código exclusivamente via PR da `development` ao fechamento de cada Sprint.
- **Nomenclatura de Branches:**
  - `feature/task-{id}-{descricao}`
  - `fix/task-{id}-{descricao}`
  - `docs/task-{id}-{descricao}`
- **Commits:** padrão **Conventional Commits** (`feat:`, `fix:`, `docs:`, `style:`, `refactor:`, `test:`, `chore:`, `perf:`).

---

## 📚 Documentação Adicional

- [AGENTS.md (Regras globais do monorepo)](AGENTS.md)
- [Backend AGENT.md](apps/clai-backend/AGENT.md) e [ADRs do Backend](apps/clai-backend/docs/decisoes/)
- [Frontend AGENT.md](apps/clai-frontend/AGENT.md)

---

## 👥 Autores e Contribuidores

Projeto acadêmico desenvolvido para a disciplina de **Programação para Web I** no **IFPB Campus Cajazeiras** (Curso Superior de Tecnologia em Análise e Desenvolvimento de Sistemas):

- **Coordenação do Domínio:** Coordenação Local de Acessibilidade e Inclusão (CLAI / IFPB Campus Cajazeiras)
- **Equipe de Desenvolvimento:** Carlos Victor, Diego Sousa, João Victor Batista, Juan Rodrigues, Luiz Henrique Moreira e Ruan Vituriano.
