# Issue #253 — Access Token e Refresh Token Rotation

**Status:** implementação concluída e validada nos escopos documentados abaixo.
**Data da atualização:** 2026-12-16
**Issue:** #253 — Refinar e evidenciar estratégia Access Token + Refresh Token Rotation (RTR)

Este documento registra os requisitos e o comportamento implementado. As decisões arquiteturais consolidadas estão no ADR 0006.

## Objetivos

- Reduzir o prazo padrão do Access Token para 15 minutos.
- Tornar configurável, em horas, a duração do Refresh Token.
- Detectar reutilização de Refresh Token revogado e revogar os tokens ativos do usuário associado.
- Registrar eventos de autenticação sem expor credenciais.
- Preservar respostas HTTP genéricas para falhas de autenticação.
- Validar a rotação concorrente no PostgreSQL e o comportamento do frontend diante de respostas 401.

## Implementação concluída

### Access Token

- Prazo padrão de 15 minutos.
- Configuração por `JWT_EXPIRATION_MINUTES`.
- Tokens já emitidos conservam a expiração registrada na claim `exp`.
- Formato JWT e contrato de autenticação preservados.

### Refresh Token

- Configuração por `REFRESH_TOKEN_EXPIRATION_HOURS`.
- Valor padrão de 168 horas.
- Valores iguais ou inferiores a zero são rejeitados.
- A validade é calculada na emissão; tokens persistidos mantêm o `expira_em` original.
- A rotação válida revoga o token anterior e emite um novo par.

### Reutilização e revogação

- A consulta do token para rotação utiliza bloqueio pessimista.
- Tokens desconhecidos ou expirados são tratados como inválidos.
- Tokens conhecidos e já revogados são classificados internamente como reutilizados.
- A reutilização provoca a revogação dos Refresh Tokens ativos do usuário associado.
- A operação de renovação utiliza `noRollbackFor = CredenciaisInvalidasException.class` para preservar a revogação mesmo quando retorna falha de autenticação.
- A resposta externa permanece genérica, com HTTP 401.
- O escopo da revogação é o usuário inteiro, não uma família ou dispositivo individual.

### Auditoria

- Eventos tipados para login, renovação, logout e reutilização detectada.
- A auditoria reutiliza a infraestrutura existente e sua transação isolada.
- Não são registrados tokens, senhas, hashes de tokens ou cabeçalhos Authorization.
- Falhas na gravação da auditoria não devem expor dados de autenticação.

### Frontend

- O interceptor HTTP compartilha uma única renovação em andamento entre requisições simultâneas.
- Requisições que recebem 401 atrasado podem reutilizar o Access Token já rotacionado.
- O frontend verifica se o par de tokens armazenado ainda corresponde à sessão que iniciou a renovação antes de persistir a resposta.
- Respostas de renovação inválidas são rejeitadas.
- Falhas de rede ou HTTP 5xx na renovação não limpam automaticamente a sessão local.
- Falha 401 no endpoint de renovação limpa a sessão local e redireciona para login.

## Validações realizadas

### Backend

- Testes de `AuthServiceTest`, `RefreshTokenServiceTest` e `PeiPostgresIntegrationTest` executados com sucesso.
- Teste de concorrência da rotação executado com PostgreSQL via Testcontainers.
- Cenário concorrente: uma requisição realiza a rotação; a segunda encontra o token revogado, provoca revogação dos tokens ativos e recebe 401.
- Persistência da revogação validada no cenário de falha de autenticação.

### Frontend

- `npm.cmd test`: 14 testes aprovados em 2 arquivos.
- `npm.cmd run build`: concluído com sucesso.
- `npm.cmd run lint`: 0 erros e 20 avisos preexistentes em outros componentes.

### Cobertura de concorrência no frontend

- Resposta 401 antiga recebida após outra requisição concluir a rotação: reutilização do token atualizado sem nova chamada de refresh.
- Substituição externa dos tokens durante uma renovação pendente: a resposta antiga não sobrescreve o novo par armazenado.

## Limites e decisões

- Não foi criada nova migration: a estrutura existente já armazena expiração e estado de revogação.
- Não foi alterado o contrato dos endpoints de autenticação.
- Não foi introduzido BFF nem armazenamento HttpOnly nesta issue.
- A concorrência com o mesmo Refresh Token não possui período de tolerância. Uma segunda requisição pode ser interpretada como reutilização e revogar os tokens ativos do usuário.
- O armazenamento em `localStorage` permanece como decisão arquitetural atual, com eventual reavaliação futura caso a aplicação adote BFF ou domínio único institucional.

## Histórico de commits

1. `cff5b36` — planejamento da estratégia RTR.
2. `b4cb41d` — teste de expiração do Access Token JWT.
3. `17c4ea9` — prazo padrão do Access Token em 15 minutos.
4. `ea9a6d1` — validade configurável do Refresh Token.
5. `90efa43` — auditoria de eventos de autenticação.
6. `5646e25` — revogação de sessões ao reutilizar Refresh Token.
7. `7aa8409` — teste de concorrência da rotação no backend.
8. `44aae1d` — cobertura de concorrência da renovação no frontend.
