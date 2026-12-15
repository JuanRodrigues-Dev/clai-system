# Issue #253 — Planejamento de Access Token e Refresh Token Rotation

**Status:** decisões planejadas; implementação pendente.  
**Issue:** #253 — Refinar e evidenciar estratégia Access Token + Refresh Token Rotation (RTR)

Este documento registra o comportamento pretendido para a Issue #253. Os itens abaixo são decisões de planejamento e não afirmam que já estejam implementados. O estado atual deve ser conferido no código; as decisões só passam a descrever o sistema após a implementação correspondente e sua validação.

## Objetivos

- Reduzir o prazo padrão do Access Token para 15 minutos sem alterar o contrato existente de autenticação.
- Tornar configurável, em horas, a duração do Refresh Token.
- Detectar reutilização de um Refresh Token já revogado e revogar os Refresh Tokens ativos do usuário associado.
- Registrar eventos de autenticação sem expor tokens ou outras credenciais.
- Manter respostas HTTP genéricas para falhas de autenticação.

## Decisões planejadas

### Access Token

- O prazo padrão planejado é **15 minutos**.
- A configuração atual por `JWT_EXPIRATION_MINUTES` será preservada para permitir sobrescrita por ambiente.
- O formato JWT, a assinatura, as claims, os endpoints e o contrato de resposta `{ token, refreshToken }` devem permanecer compatíveis.
- O novo prazo se aplica a Access Tokens emitidos após a alteração. Tokens já emitidos conservam a expiração incluída na claim `exp`.

### Refresh Token

- A duração será configurável em horas pela variável de ambiente **`REFRESH_TOKEN_EXPIRATION_HOURS`**.
- O valor padrão planejado é **168 horas**, equivalente aos sete dias atualmente usados no código.
- O valor deve ser positivo. Tokens já persistidos mantêm o instante `expira_em` gravado; a nova configuração afeta emissões futuras.
- Na rotação normal, um Refresh Token válido é consumido/revogado e um novo par — Access Token e Refresh Token — é emitido. O contrato dos endpoints atuais deve ser preservado.

### Reutilização e revogação

- Um Refresh Token conhecido e marcado como revogado, quando reapresentado ao endpoint de renovação, será tratado internamente como reutilização detectada.
- A detecção será feita consultando o registro sob o bloqueio pessimista já usado na rotação. Tokens desconhecidos e expirados continuarão sendo rejeitados, mas não devem ser confundidos internamente com reutilização de token conhecido revogado.
- Após a detecção, serão revogados todos os Refresh Tokens ainda ativos do usuário associado, aproveitando o método existente `RefreshTokenService.revogarTodosDoUsuario` e a consulta de repositório correspondente.
- O escopo planejado é o usuário inteiro. O modelo atual não identifica famílias ou sessões independentes; portanto, esta decisão não promete revogação seletiva por dispositivo ou família.
- A transação deve confirmar a revogação mesmo quando o fluxo termina em erro de autenticação. A implementação deverá tratar explicitamente o rollback transacional para que a ação de segurança não seja desfeita ao produzir a resposta 401.

### Auditoria e respostas HTTP

- Eventos relevantes de autenticação — incluindo sucesso/falha de login, renovação, logout e reutilização detectada — devem ser registrados sem Access Token, Refresh Token, senha, hash de token, cabeçalho Authorization ou corpo de credenciais.
- Os metadados do evento devem ser limitados ao necessário e não incluir credenciais em detalhes, mensagens ou logs.
- A detecção de reutilização não será revelada ao cliente: falhas de autenticação devem manter resposta HTTP **401 genérica**, compatível com o tratamento atual de credenciais inválidas.
- A persistência da auditoria de reutilização deve ser independente do rollback da renovação, seguindo o mecanismo transacional isolado existente para auditoria quando aplicável.

## Compatibilidade e limites

- Não está planejada alteração do formato dos endpoints de login, refresh e logout nem do armazenamento de tokens no frontend nesta issue.
- A diminuição do Access Token implica renovações mais frequentes; o cliente já possui fluxo de renovação ao receber 401 e deverá permanecer compatível.
- Duas renovações concorrentes usando o mesmo Refresh Token podem ser indistinguíveis de reutilização: após a primeira rotação, a segunda chamada pode encontrar o token revogado e disparar revogação dos tokens ativos do usuário. A validação com PostgreSQL deverá evidenciar esse comportamento. Qualquer período de tolerância exigiria decisão adicional.
- Esta etapa documental não altera código, configuração, schema ou dados. Não se presume nova migração: o schema existente já armazena `expira_em` e estado de revogação por token. Mudanças futuras no schema deverão ter justificativa técnica própria.

## Critérios de validação planejados

- Confirmar que o Access Token emitido recebe expiração de 15 minutos por padrão e respeita `JWT_EXPIRATION_MINUTES` quando configurada.
- Confirmar que a expiração de Refresh Token usa `REFRESH_TOKEN_EXPIRATION_HOURS`, com default 168, e que o valor é aplicado a novas emissões.
- Confirmar que uma rotação válida revoga normalmente o token anterior e emite um novo par.
- Confirmar que, após a detecção de reutilização de token revogado, a revogação dos Refresh Tokens ativos do usuário persiste mesmo quando a resposta HTTP é 401.
- Confirmar que tokens desconhecidos ou expirados continuam rejeitados e não são classificados como reutilização de token revogado.
- Confirmar respostas HTTP genéricas e ausência de credenciais nos eventos de auditoria/logs.
- Validar concorrência e persistência com PostgreSQL real, além de testes unitários e de controller.

