# Instruções para agentes — CLAI

## Escopo e documentação

- Este arquivo contém orientações gerais para o monorepo CLAI.
- Antes de alterar um módulo, leia suas instruções locais:
  - Backend: `apps/clai-backend/AGENT.md`
  - Frontend: `apps/clai-frontend/AGENT.md`
- Consulte o README e os documentos pertinentes em `docs/planejamento/` e `docs/decisoes/`.
- Em caso de divergência, verifique a configuração e o código atuais, bem como o status e as consequências dos ADRs. Não assuma que documentação antiga descreve o estado atual.
- Preserve a arquitetura existente. Mudanças arquiteturais ou decisões técnicas novas devem ser justificadas e documentadas conforme as instruções locais.
- Não sobrescreva nem apague documentação existente para registrar uma mudança; acrescente uma entrada ou um novo ADR quando isso for apropriado.

## Organização e arquitetura

- O repositório é um monorepo com aplicações independentes em `apps/`:
  - `apps/clai-frontend`: SPA em React e TypeScript.
  - `apps/clai-backend`: API em Java e Spring Boot.
- `gateway/` contém a configuração do Nginx que encaminha o tráfego ao frontend e à API.
- Os arquivos `docker-compose-*.yml` descrevem a orquestração dos serviços.
- O frontend organiza funcionalidades em `src/features/`, código reutilizado em `src/shared/`, comunicação HTTP em `src/api/` e tipos em `src/types/`. Mantenha essa organização ao adicionar funcionalidades.
- O backend segue arquitetura por camadas no pacote `br.edu.ifpb.clai`: `controller` → `service` → `repository`, com modelos e DTOs em `model/` e configurações em `config/`.
- Controllers delegam regras aos services e expõem DTOs, não entidades JPA.
- Mantenha os contratos entre frontend e backend alinhados. Confira endpoints, DTOs, autenticação e versionamento no código atual e nos ADRs; não deduza o contrato apenas pelo nome de uma tela ou serviço do frontend.

## Padrões de código e escopo das mudanças

- Siga os padrões das classes e funcionalidades próximas antes de introduzir uma convenção nova.
- Faça alterações pequenas, focadas e fáceis de revisar. Evite refatorar áreas não relacionadas à tarefa.
- Reutilize componentes, serviços e mecanismos existentes quando fizer sentido.
- Não adicione dependências sem necessidade clara; registre a justificativa na revisão da mudança.
- Preserve comportamento existente fora do escopo solicitado.
- Não invente dados, indicadores ou regras de negócio. Quando um requisito não estiver documentado nem puder ser inferido com segurança, peça esclarecimento antes de implementá-lo.

## Segurança e privacidade

- Nunca leia, copie ou exponha valores de arquivos `.env` reais, credenciais, tokens, chaves ou segredos.
- Use variáveis de ambiente para configurações sensíveis. Arquivos de exemplo podem documentar nomes e valores fictícios, nunca segredos reais.
- Não registre dados pessoais de estudantes, dados sensíveis, laudos, senhas ou tokens em logs, mensagens de erro, documentação ou exemplos.
- Use somente dados fictícios em exemplos e fixtures.
- A autenticação e autorização efetivas devem ser aplicadas no backend. Proteções visuais no frontend não substituem autorização no servidor.
- Ao alterar autenticação, autorização, CORS ou configuração de segurança, confira os testes e as configurações relacionadas nos dois módulos.

## Testes e verificações

- Consulte os scripts e testes existentes no módulo antes de escolher verificações.
- Para mudanças no backend, use os testes Maven existentes; para o frontend, use os scripts definidos no `package.json`, como lint e build, quando pertinentes.
- Prefira verificações focadas na área alterada e amplie-as quando o impacto justificar.
- Não remova, enfraqueça ou altere testes apenas para fazer uma verificação passar.
- Ao relatar o trabalho, informe quais verificações foram executadas e seus resultados. Se não foram executadas, diga isso claramente.
- Não execute testes ou comandos que alterem dados externos ou persistentes sem autorização explícita.

## Docker e ambiente local

- Consulte o Compose e os Dockerfiles existentes antes de alterar a execução dos serviços.
- Preserve a separação entre frontend, backend, banco e gateway e o roteamento configurado pelo Nginx.
- Use os perfis e variáveis de ambiente documentados para cada ambiente; não inclua valores secretos em comandos, logs ou alterações versionadas.
- Não execute comandos destrutivos, como remover volumes, apagar dados ou reconstruir ambientes com perda de estado, sem autorização explícita.
- Prefira comandos direcionados ao serviço necessário em vez de reiniciar todo o ambiente.

## Git e revisão

- Confira o estado do repositório e a branch atual antes de qualquer operação Git.
- Siga o fluxo de issues, branches e PRs definido nas instruções locais. Não faça commits diretamente em `main` ou `development`.
- Mantenha cada alteração vinculada à tarefa correspondente e inclua apenas arquivos necessários.
- Use mensagens de commit reais, descritivas e no padrão Conventional Commits, por exemplo: `fix: corrigir validação de matrícula`.
- Nunca invente hashes, commits, PRs, resultados de revisão ou referências de issue.
- Não crie commits, branches, tags ou PRs sem solicitação ou autorização para essa ação.
- Antes de concluir, revise o diff para confirmar que contém somente mudanças relacionadas à tarefa e que não inclui segredos ou arquivos locais.
