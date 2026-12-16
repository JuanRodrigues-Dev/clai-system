# 0006. Estratégia de Access Token, Refresh Token Rotation e Auditoria de Sessões

Data: 2026-12-16
Status: Aceito

## Contexto

A autenticação da aplicação utiliza JWT para autenticação stateless e Refresh Tokens persistidos no PostgreSQL. A evolução da estratégia exige validade curta para Access Tokens, duração configurável para Refresh Tokens, rotação segura, detecção de reutilização e auditoria de eventos de sessão.

A implementação foi realizada na Issue #253, preservando os contratos existentes da API e a infraestrutura de persistência.

## Decisões

### 1. Access Token

- O prazo padrão é de 15 minutos.
- O valor pode ser sobrescrito por `JWT_EXPIRATION_MINUTES`.
- A expiração é incorporada ao JWT emitido; tokens existentes não têm sua expiração recalculada.

### 2. Refresh Token

- A duração é configurável por `REFRESH_TOKEN_EXPIRATION_HOURS`.
- O padrão é 168 horas.
- Valores não positivos são rejeitados.
- A expiração é gravada no momento da emissão. Alterações posteriores na configuração não modificam tokens já persistidos.

### 3. Rotação e reutilização

- A rotação consulta o Refresh Token com bloqueio pessimista no repositório.
- Um token válido é revogado e substituído por um novo par de tokens.
- Tokens desconhecidos ou expirados são rejeitados como inválidos.
- A reapresentação de um token conhecido e revogado é classificada internamente como reutilização.
- Ao detectar reutilização, todos os Refresh Tokens ativos do usuário associado são revogados.
- A revogação deve persistir mesmo quando a operação termina com HTTP 401. O serviço de autenticação utiliza `noRollbackFor` para evitar desfazer essa ação de segurança.
- A resposta ao cliente permanece genérica, sem revelar se houve reutilização.

### 4. Concorrência

- O bloqueio pessimista serializa a análise e a rotação do mesmo token no PostgreSQL.
- Duas requisições simultâneas com o mesmo Refresh Token não recebem uma tolerância especial: após a primeira rotação, a segunda pode detectar reutilização e revogar os tokens ativos do usuário.
- Esse comportamento foi validado com teste de integração usando PostgreSQL via Testcontainers.
- Não há isolamento de sessões por dispositivo ou família de tokens no modelo atual.

### 5. Auditoria

- Eventos de autenticação são registrados por meio de eventos tipados.
- A auditoria utiliza transação isolada (`REQUIRES_NEW`) e a infraestrutura existente.
- Os registros não devem conter Access Tokens, Refresh Tokens, senhas, hashes de tokens ou cabeçalhos Authorization.
- A reutilização detectada possui evento específico de auditoria.
- Não foi necessária nova tabela ou migration para essa evolução.

### 6. Cliente frontend

- O interceptor HTTP compartilha uma renovação em andamento entre requisições que recebem 401.
- Uma resposta 401 atrasada, referente a um Access Token antigo, pode repetir a requisição com o token atualizado.
- Antes de persistir uma resposta de renovação, o cliente verifica se os tokens locais ainda correspondem ao par que iniciou aquela renovação.
- O contrato de resposta `{ token, refreshToken }` permanece inalterado.
- O armazenamento atual continua em `localStorage`; a adoção de BFF e cookies HttpOnly não faz parte desta decisão.

## Consequências

### Positivas

- Menor janela de validade do Access Token.
- Duração do Refresh Token configurável por ambiente.
- Detecção de reutilização de token revogado.
- Revogação dos tokens ativos do usuário em caso de reutilização detectada.
- Auditoria de eventos de autenticação sem persistência de credenciais.
- Comportamento concorrente validado no PostgreSQL real.
- Frontend preparado para respostas 401 simultâneas e atrasadas.

### Trade-offs e limitações

- A concorrência com o mesmo Refresh Token pode provocar revogação de todos os tokens ativos do usuário, inclusive o recém-emitido.
- O modelo não permite revogação seletiva por dispositivo ou família.
- O frontend continua utilizando `localStorage`, cuja reavaliação fica para uma evolução arquitetural futura.
- Não foi necessária alteração do schema ou nova migration.

## Evidências de validação

- Testes unitários de autenticação e Refresh Token.
- Testes de integração com PostgreSQL via Testcontainers.
- Teste de concorrência da rotação no backend.
- Testes do interceptor HTTP para renovação compartilhada, resposta 401 atrasada e substituição externa de tokens.
- Build do frontend concluído com sucesso.
- Lint do frontend sem erros; avisos existentes em outros componentes permanecem fora do escopo desta decisão.

## Referências

- Issue #253 — Refinar estratégia Access Token + Refresh Token Rotation.
- `docs/planejamento/issue-253-access-refresh-rtr.md`.
- Commits `cff5b36`, `b4cb41d`, `17c4ea9`, `ea9a6d1`, `90efa43`, `5646e25`, `7aa8409` e `44aae1d`.
