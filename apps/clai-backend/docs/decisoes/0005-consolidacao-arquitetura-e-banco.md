# 0005. Consolidação da Arquitetura em Camadas, PostgreSQL via Docker e Segurança (RTR + Auditoria AOP)

Data: 2026-12-01  
Status: Aceito (consolida e substitui trechos desatualizados dos ADRs 0001 e 0002)

## Contexto

Os ADRs iniciais (`0001-arquitetura-por-camada.md` e `0002-banco-postgresql.md`) foram redigidos no início da Sprint 1 e ainda continham trechos de rascunho/planejamento inicial (como menção a banco hospedado no Supabase). Seguindo a regra do projeto de **nunca editar nem apagar ADRs existentes**, este ADR consolida as decisões efetivamente adotadas no código até o fechamento da Sprint 3.

## Decisão

1. **Arquitetura Backend em Camadas (Monolito REST):**
   - Pacote base `br.edu.ifpb.clai` dividido em `controller` → `service` → `repository`, com entidades e DTOs em `model/` (`model/dto`), configurações e segurança em `config/` e exceções de domínio em `service/exception/`.
   - Controllers expõem exclusivamente DTOs (`record`), utilizam versionamento por cabeçalho `X-API-Version: 1` (ADR 0004) e delegam o tratamento de erros ao `GlobalExceptionHandler` (`ProblemDetail`, RFC 9457).
2. **Persistência Única em PostgreSQL 17 Conteinerizado + Flyway:**
   - O sistema utiliza **PostgreSQL 17 Alpine** orquestrado via Docker Compose em desenvolvimento/produção local (e PostgreSQL gerenciado em nuvem no deploy), sem dependência de Supabase e sem uso de H2/SQLite.
   - Todo o schema (incluindo `auditoria_log` e `refresh_token`) é versionado via Flyway (`V1` a `V12`) com `spring.jpa.hibernate.ddl-auto: validate` (ADR 0003).
   - Testes de integração utilizam **Testcontainers (PostgreSQL)** para validar migrations e queries contra o motor real.
3. **Autenticação, Autorização e Auditoria LGPD:**
   - Autenticação stateless com **JWT** (claim `roles`) associada a **Refresh Token Rotation (RTR)** persistido na tabela `refresh_token` (`V10`), com bloqueio pessimista na rotação e revogação em `POST /auth/logout`.
   - Autorização real no backend via `@EnableMethodSecurity` e `@PreAuthorize`, com papéis persistidos em `roles` e `users_roles`.
   - Trilha de auditoria imutável (`@Immutable`) gravada via Spring AOP (`@Auditar` + `AuditoriaAspect`) em transação isolada (`Propagation.REQUIRES_NEW`), sem registro de textos clínicos ou dados sensíveis no resumo (LGPD).

## Consequências

- **Positivas:** alinhamento completo entre documentação arquitetural e código em produção; ambiente 100% reproduzível via Docker Compose; segurança e rastreabilidade LGPD centralizadas no backend.
- **Trade-offs:** a tabela `auditoria_log` permanece no mesmo PostgreSQL da aplicação (separação em banco dedicado de auditoria fica mapeada como evolução futura); o armazenamento de tokens no `localStorage` no frontend é simples para SPA desacoplada, devendo ser reavaliado para cookies `HttpOnly` caso o sistema adote BFF ou domínio único em produção institucional.
