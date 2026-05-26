# DataFlare Final Pitch Options

## Objetivo

Este arquivo traz 3 versoes de pitch para a apresentacao final do DataFlare.

Todas as versoes:

- seguem o roteiro pedido: problema, publico, solucao, MVP, validacao, diferencial, impacto e proximos passos
- cabem em um video de 2 a 3 minutos
- foram baseadas nos documentos e no estado final validado do MVP

Observacao importante:

- a parte de "pesquisa" foi escrita com base na analise do contexto e do processo atual descritos na documentacao do projeto, sem inventar entrevistas ou dados que nao aparecem no repositorio

## Pitch 1 - Executivo E Objetivo

**Melhor uso:** banca com foco em negocio, clareza e entrega.

**Tempo estimado:** 2min20s a 2min40s.

**Titulo sugerido no YouTube:** DataFlare | Pitch Final MVP

### 1. Problema

Na analise do contexto do projeto, identificamos um processo fragmentado para registrar eventos de gas flaring em operacoes offshore. As informacoes ficam espalhadas entre planilhas, e-mails e registros informais, o que torna o processo lento, pouco padronizado e dificil de auditar. Isso gera retrabalho, risco de perda de evidencias e baixa confiabilidade para decisoes operacionais e de compliance.

### 2. Publico

O DataFlare foi pensado para os principais atores desse fluxo: operadores que registram os eventos, supervisores e gerentes que revisam e aprovam, administradores que controlam usuarios e catalogos, e auditores que precisam consultar historico e evidencias com rastreabilidade.

### 3. Solucao

Nossa solucao foi criar uma plataforma unica para registrar, revisar, aprovar, auditar e analisar eventos de gas flaring. A proposta de valor do DataFlare e transformar um processo manual e disperso em um fluxo digital estruturado, com papeis bem definidos, historico preservado, anexos controlados e dados prontos para consulta e tomada de decisao.

### 4. MVP

O MVP entregue ja cobre o fluxo principal de ponta a ponta. Ele inclui autenticacao com perfis de acesso, administracao de usuarios, catalogos de unidades, equipamentos e motivos, cadastro e edicao de eventos, upload de evidencias, submissao para revisao, workflow de aprovacao, trilha de auditoria, relatorios com exportacao em CSV e PDF e notificacoes por e-mail.

### 5. Validacao

Esse MVP nao ficou so no conceito. O projeto foi validado com testes automatizados no backend, testes e build do frontend, subida local completa da aplicacao e um smoke test que percorre o fluxo central: login, criacao de usuarios, configuracao de catalogos, cadastro do evento, envio de anexo, submissao, revisao, aprovacao e consulta de auditoria.

### 6. Diferencial

O principal diferencial e unir valor de negocio com uma arquitetura pragmatica. Em vez de microservicos prematuros, usamos um modular monolith, que mantem separacao clara entre modulos como identidade, evento, workflow, auditoria e relatorios, mas com menor custo de complexidade. Isso acelera a entrega do MVP sem perder qualidade tecnica nem evolucao futura.

### 7. Impacto

Com isso, o DataFlare reduz desorganizacao operacional, aumenta a confiabilidade do processo, melhora a governanca sobre evidencias e cria uma base estruturada para compliance e analytics. Em termos praticos, a empresa ganha mais controle, mais rastreabilidade e dados melhores para decidir.

### 8. Proximos passos

Os proximos passos sao evoluir a experiencia para producao, ampliar dashboards analiticos, fortalecer observabilidade, preparar integracoes corporativas como SSO e levar componentes locais, como armazenamento de anexos, para servicos cloud como Azure Blob Storage. Assim, o MVP vira uma base real de produto.

## Pitch 2 - Narrativo E Humano

**Melhor uso:** banca que valoriza contexto, problema real e fluidez na fala.

**Tempo estimado:** 2min30s a 2min50s.

**Titulo sugerido no YouTube:** DataFlare | Do Registro Manual Ao Fluxo Auditavel

### 1. Problema

Imagine um operador registrando um evento de gas flaring e, depois disso, parte das informacoes fica em planilhas, parte em e-mails e parte em anexos soltos. Foi exatamente esse cenario que guiou a pesquisa de contexto do DataFlare. O problema nao e apenas registrar o evento, e conseguir provar depois o que aconteceu, quem aprovou, quais evidencias foram anexadas e se aquele dado realmente pode ser usado para compliance e gestao.

### 2. Publico

Por isso, o DataFlare atende todo o fluxo, e nao apenas um unico usuario. Ele serve ao operador que registra, ao supervisor que revisa, ao gerente que aprova, ao auditor que precisa investigar historicos e ao administrador que garante governanca sobre usuarios e dados de referencia.

### 3. Solucao

Nossa proposta foi concentrar toda essa jornada em uma unica plataforma web. No DataFlare, o evento nasce de forma estruturada, recebe anexos, segue para revisao, passa por decisao e deixa um rastro completo para consulta posterior. A proposta de valor esta em substituir improviso por processo confiavel.

### 4. MVP

No MVP, isso ja acontece de forma funcional. O sistema possui login com controle por papeis, telas para administracao e catalogos, criacao e edicao de eventos, envio de evidencias, submissao para workflow, acoes de revisao e aprovacao, consultas de auditoria, relatorios exportaveis e notificacoes por e-mail.

### 5. Validacao

Para validar a proposta, nao ficamos apenas na interface. O projeto passou por testes automatizados, build do frontend, execucao local completa e um fluxo de smoke test que confirma o ciclo central do produto. Ou seja, o MVP foi validado da autenticacao ate a aprovacao e a auditoria, com papeis diferentes participando do processo.

### 6. Diferencial

O diferencial do DataFlare e que ele foi pensado como produto e como arquitetura ao mesmo tempo. Tecnicamente, usamos um modular monolith para manter separacao clara entre dominios sem carregar a complexidade de microservicos cedo demais. Do ponto de vista do usuario, isso se traduz em mais consistencia, menos pontos de falha e evolucao mais rapida.

### 7. Impacto

O impacto esperado e direto: menos retrabalho, mais padronizacao, mais rastreabilidade e mais seguranca para auditoria e tomada de decisao. Alem disso, o projeto cria uma base de dados estruturada que pode sustentar relatorios melhores e analises futuras.

### 8. Proximos passos

Como evolucao, os proximos passos incluem fortalecer a camada analitica, ampliar integracoes corporativas, refinar a experiencia dos perfis revisores e preparar o sistema para um ambiente cloud e de producao. Em resumo, o DataFlare ja valida o problema e a solucao, e agora esta pronto para escalar maturidade.

## Pitch 3 - Tecnico E Estrategico

**Melhor uso:** banca que cobra decisao arquitetural, viabilidade tecnica e defesa de MVP.

**Tempo estimado:** 2min20s a 2min45s.

**Titulo sugerido no YouTube:** DataFlare | MVP Validado Com Arquitetura Modular

### 1. Problema

O ponto de partida do DataFlare foi um problema operacional com forte impacto tecnico e regulatorio: registros de gas flaring descentralizados, pouca padronizacao, dificuldade de comprovar aprovacoes e baixa qualidade dos dados para relatorios. A pesquisa baseada na documentacao do projeto mostrou um processo dependente de controles manuais, o que compromete confiabilidade, auditoria e escala.

### 2. Publico

Esse problema afeta diferentes perfis ao mesmo tempo: operacao, supervisao, gestao, auditoria e administracao. Por isso, o produto foi desenhado para cobrir o fluxo completo e respeitar responsabilidade por papel, em vez de resolver apenas um ponto isolado da jornada.

### 3. Solucao

Nossa solucao foi desenvolver o DataFlare como uma plataforma web com backend e frontend separados e um backend organizado como modular monolith. A proposta de valor e simples: centralizar o processo, garantir rastreabilidade e entregar uma base consistente para compliance, relatorios e evolucao futura, sem pagar o custo de uma arquitetura distribuida antes da hora.

### 4. MVP

O MVP implementa os modulos essenciais do dominio: identidade, catalogos, eventos, workflow, auditoria, relatorios e notificacoes. Na pratica, isso significa autenticacao JWT, controle de papeis, administracao de usuarios, cadastro de eventos, anexos versionados, revisao e aprovacao, trilha auditavel, exportacao de relatorios e notificacoes por e-mail.

### 5. Validacao

A validacao foi feita em varias camadas. O backend passou pela suite completa de testes Maven, o frontend foi validado com testes e build de producao, e o fluxo fim a fim foi exercitado por um smoke test local que percorre autenticacao, cadastro, submissao, workflow e auditoria. Isso demonstra que o MVP esta coerente, executavel e verificavel.

### 6. Diferencial

O maior diferencial esta na combinacao entre arquitetura e foco de negocio. O modular monolith separa modulos por responsabilidade, usa eventos internos para integrar auditoria, relatorios e notificacoes, e mantem baixo acoplamento sem multiplicar servicos. E uma escolha pragmatica: mais velocidade agora, sem bloquear escalabilidade depois.

### 7. Impacto

O resultado e um produto que aumenta governanca, reduz fragilidade operacional e cria um historico confiavel para compliance e analise gerencial. Ao mesmo tempo, entrega uma base tecnica limpa para evoluir novas capacidades sem reescrever o sistema.

### 8. Proximos passos

Os proximos passos sao ampliar observabilidade, sofisticar dashboards e analytics, evoluir integracoes corporativas, reforcar requisitos de producao e, quando fizer sentido, preparar extracoes ou servicos externos a partir de modulos ja bem delimitados. Ou seja, o MVP nao e um prototipo descartavel; ele ja nasce como fundacao de produto.

## Recomendacao Rapida

- use o Pitch 1 se a prioridade for clareza, objetividade e valor de negocio
- use o Pitch 2 se a prioridade for narrativa e conexao com o problema real
- use o Pitch 3 se a banca costuma explorar arquitetura, trade-offs e justificativa tecnica

## Sugestao De Gravacao

- fale em ritmo calmo, entre 130 e 150 palavras por minuto
- use de 6 a 8 slides, um por bloco principal do roteiro
- termine o video reforcando que o MVP foi validado ponta a ponta e que os proximos passos ja estao claros
- publique no YouTube como "nao listado" e compartilhe apenas o link final