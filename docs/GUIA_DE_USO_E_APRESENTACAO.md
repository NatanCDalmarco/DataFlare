# Guia de Uso e Apresentacao do DataFlare

## 1. Visao geral rapida

DataFlare e uma plataforma para registrar, revisar, aprovar, auditar e analisar eventos de gas flaring em operacoes offshore.

Hoje o produto trabalha com um tipo de evento operacional: `flaring event`. O seed local deixa esse mesmo tipo de evento em todos os estados relevantes do ciclo de vida, para facilitar testes e apresentacoes sem depender de criacao manual de dados.

## 2. Stack e decisoes tecnicas que valem para a apresentacao

### Backend

- Java 21
- Spring Boot 3.3.12
- Spring Web, Spring Security, Spring Data JPA, Validation, Actuator
- Flyway para versionamento de schema
- OpenAPI via springdoc
- JWT com refresh token rotativo

### Frontend

- React 19
- TypeScript
- Vite
- Material UI
- TanStack Query
- React Hook Form
- Zod
- Recharts

### Persistencia e servicos auxiliares

- PostgreSQL como banco principal
- Um banco unico com separacao por schemas de modulo (`identity`, `catalog`, `event`, `workflow`, `audit`, `reporting`)
- MinIO para anexos/evidencias em ambiente local
- MailHog para captura local de emails

### Arquitetura

- Modular monolith
- Um backend Spring Boot unico em `apps/backend`
- Um frontend baseline em `apps/web`
- Um frontend alternativo em `apps/web-glass`
- Comunicacao interna entre modulos por services e eventos de dominio in-process

### Por que isso e bom para stakeholder

- Separacao clara entre cadastro, operacao, aprovacao, auditoria e relatorios
- Controle de acesso por role no backend e no frontend
- Base preparada para crescer sem quebrar o contrato atual
- Banco relacional apropriado para trilha de auditoria, filtros, exportacao e governanca

## 3. Autenticacao e autorizacao

O login usa email e senha. O backend retorna:

- access token JWT para chamadas autenticadas
- refresh token para renovacao de sessao

O frontend guarda a sessao e tenta renovar automaticamente quando recebe `401`, sem forcar o usuario a relogar imediatamente. As telas tambem sao protegidas por role, entao navegacao e acoes mudam conforme o perfil autenticado.

Endpoints principais de autenticacao:

- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `GET /api/v1/auth/me`

## 4. Logins de demonstracao

Esses logins ficam disponiveis quando o backend sobe com o perfil `local`.

| Role | Email | Senha | Melhor uso na demo |
| --- | --- | --- | --- |
| ADMIN | `admin@dataflare.local` | `DataflareAdmin123!` | mostrar governanca geral, usuarios, catalogo e visao transversal |
| OPERATOR | `operator@dataflare.local` | `Operator123!` | mostrar cadastro de evento, edicao, envio e anexos |
| SUPERVISOR | `supervisor@dataflare.local` | `Supervisor123!` | mostrar inbox de workflow, inicio de revisao e devolucao |
| MANAGER | `manager@dataflare.local` | `Manager123!` | mostrar decisao final, relatorios e exportacao |
| AUDITOR | `auditor@dataflare.local` | `Auditor123!` | mostrar trilha de auditoria e leitura analitica |

## 5. O que cada role pode acessar

### ADMIN

- Acessa a visao geral do sistema
- Acessa administracao de usuarios
- Acessa catalogos de unidades, equipamentos e motivos
- Acessa eventos e anexos
- Acessa workflow para consulta geral
- Acessa relatorios
- Acessa auditoria

Observacao importante: o admin enxerga a operacao inteira, mas as acoes de workflow continuam reservadas aos papeis operacionais corretos.

### OPERATOR

- Acessa overview
- Acessa modulo de eventos
- Cria evento
- Edita evento em `DRAFT` ou `SENT_BACK`
- Anexa evidencias em `DRAFT` ou `SENT_BACK`
- Submete evento para workflow

Nao acessa administracao de usuarios, catalogo, relatorios ou auditoria.

### SUPERVISOR

- Acessa overview
- Acessa inbox de workflow
- Inicia revisao de item `SUBMITTED`
- Devolve item `UNDER_REVIEW` para `SENT_BACK`

Nao aprova nem rejeita definitivamente. Tambem nao acessa administracao de usuarios, catalogo, relatorios ou auditoria.

### MANAGER

- Acessa overview
- Acessa inbox de workflow
- Pode iniciar revisao de item `SUBMITTED`
- Pode aprovar ou rejeitar item `UNDER_REVIEW`
- Acessa relatorios e exportacao CSV/PDF

Nao acessa administracao de usuarios nem auditoria detalhada.

### AUDITOR

- Acessa overview
- Acessa relatorios
- Acessa auditoria
- Consegue filtrar por agregado, ator, periodo, modulo e acao

Nao cria evento, nao administra usuarios e nao atua no workflow operacional.

## 6. O que o seed local entrega para testar

### Catalogo

- unidades ativas e inativas
- equipamentos ativos e inativos
- motivos ativos e inativos

Isso ajuda a demonstrar filtros administrativos e o estado de referencia do sistema.

### Eventos

O seed cria seis `flaring events`, um em cada estado principal:

- `DRAFT`
- `SUBMITTED`
- `UNDER_REVIEW`
- `SENT_BACK`
- `APPROVED`
- `REJECTED`

### Anexos

- o evento em `DRAFT` possui anexo versionado (`v1` e `v2` do mesmo arquivo)
- o evento em `SENT_BACK` possui evidencia complementar
- o evento `APPROVED` possui um arquivo de checklist

### Workflow

O seed cria instancias e historico de decisao para todos os eventos que ja passaram por submissao. Isso permite abrir a tela de workflow e mostrar:

- item aguardando revisao
- item em revisao
- item devolvido
- item aprovado
- item rejeitado

### Reporting

O seed escreve a projecao de `reporting.event_report`, entao a tela de relatorios ja abre com dados exportaveis sem precisar executar o fluxo inteiro antes.

### Auditoria

O seed inclui registros de:

- criacao de evento
- atualizacao de evento
- submissao
- registro de anexo
- inicio de revisao
- devolucao
- aprovacao
- rejeicao

Isso deixa a tela de Audit pronta para filtros reais logo na primeira execucao.

## 7. Como subir tudo para uma demo

Use o runbook completo em `docs/LOCAL_RUNBOOK.md`.

Resumo rapido:

1. subir infraestrutura em `infra/docker/compose.yml`
2. subir backend com perfil `local`
3. subir `apps/web`
4. opcionalmente subir `apps/web-glass`
5. validar `http://localhost:38080/actuator/health`
6. abrir a aplicacao em `http://localhost:33100`

Portas principais:

- frontend baseline: `http://localhost:33100`
- glass frontend: `http://localhost:33101`
- backend: `http://localhost:38080`
- swagger: `http://localhost:38080/swagger-ui/index.html`
- MailHog: `http://localhost:38025`
- MinIO Console: `http://localhost:39101`

## 8. Roteiro de apresentacao recomendado

### Roteiro curto de 5 a 8 minutos

1. Entrar como `ADMIN` e mostrar o dashboard/overview.
2. Ir em Admin para provar governanca de usuarios por role.
3. Ir em Catalog para mostrar que o sistema controla unidades, equipamentos e motivos de forma centralizada.
4. Trocar para `OPERATOR` e abrir Events.
5. Mostrar o item em `DRAFT`, a edicao e os anexos versionados.
6. Mostrar tambem o item em `SENT_BACK`, explicando o retrabalho controlado.
7. Trocar para `SUPERVISOR` e abrir Workflow para mostrar a fila operacional.
8. Trocar para `MANAGER` e mostrar Reports com exportacao.
9. Trocar para `AUDITOR` e mostrar Audit com filtros e payload JSON.

### Roteiro mais forte para stakeholder tecnico

1. Comecar pelo `ADMIN` para explicar segregacao de acesso.
2. Mostrar que frontend e backend respeitam a mesma matriz de permissao.
3. Mostrar o fluxo do evento do cadastro ate aprovacao/rejeicao.
4. Mostrar que audit e reporting nao sao telas decorativas: ambos possuem persistencia dedicada.
5. Fechar com exportacao de relatorio e com a observacao de que anexos usam storage dedicado.

## 9. O que vale destacar no frontend

- Navegacao muda por role; a UI nao exibe modulos irrelevantes para o perfil atual.
- Formularios usam validacao forte no cliente e no servidor.
- A experiencia de leitura e operacionalizacao esta separada: Events, Workflow, Reports e Audit tem focos distintos.
- O frontend usa cache e sincronizacao de dados com TanStack Query, reduzindo inconsistencias visuais.
- Relatorios podem ser exportados sem sair da tela.
- Existe uma variante visual (`web-glass`) para demonstrar exploracao de UX sem mudar o contrato do backend.

## 10. O que vale destacar no backend

- Seguranca baseada em JWT com refresh token rotativo.
- Modulos de negocio separados dentro de um monolito modular.
- Banco relacional organizado por schema de dominio.
- Auditoria e reporting alimentados por eventos de dominio apos as mudancas de estado.
- Estrutura pronta para sair do ambiente local para storage e notificacao em nuvem no futuro.

## 11. Banco e armazenamento preparados

### Banco

- PostgreSQL
- migrations com Flyway
- schemas separados por modulo
- bom encaixe para filtros, compliance, auditoria e exportacao

### Arquivos

- MinIO local para evidencias/anexos
- caminho natural para Azure Blob Storage no futuro

### Email/notificacao

- MailHog local para inspecionar emails disparados em fluxos reais

## 12. Observacoes para a demo

- O seed local nao cria emails no MailHog, porque os dados entram direto no banco. Para mostrar notificacao ao vivo, execute uma nova submissao, devolucao, aprovacao ou rejeicao durante a demo.
- O sistema hoje tem um tipo de evento operacional, nao varios tipos diferentes de ocorrencia. O que varia no seed sao os estados do ciclo de vida desse evento.
- Se quiser validar a stack por completo antes da apresentacao, rode tambem `infra/scripts/local-smoke-test.ps1`.