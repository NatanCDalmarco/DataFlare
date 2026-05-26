# AI Study Pack Instructions

## Purpose

This document tells you exactly how to use the DataFlare documentation pack with external AI study tools.

The goal is not to make those tools generate code.

The goal is to make them help you:

- understand the project deeply
- prepare a technical presentation
- simulate interview questions
- generate summaries, study notes, or audio-style explanations

## 1. Best File Bundle To Upload First

Upload these files first and nothing else:

- `README.md`
- `ARQUITETURA.md`
- `AI_REAMDME.md`
- `docs/MODULE_BOUNDARIES.md`
- `IMPLEMENTATION_PLAN.md`
- `docs/presentation/00-START-HERE.md`
- `docs/presentation/01-PROJECT-BRIEFING.md`
- `docs/presentation/02-REPOSITORY-AND-IMPLEMENTATION-GUIDE.md`
- `docs/step-summaries/STEP-01-SUMMARY.md`
- `docs/step-summaries/STEP-02-SUMMARY.md`
- `docs/step-summaries/STEP-03-SUMMARY.md`
- `docs/step-summaries/STEP-04-SUMMARY.md`
- `docs/step-summaries/STEP-05-SUMMARY.md`
- `docs/step-summaries/STEP-06-SUMMARY.md`
- `docs/step-summaries/STEP-07-SUMMARY.md`
- `docs/step-summaries/STEP-08-SUMMARY.md`
- `docs/step-summaries/STEP-09-SUMMARY.md`

This gives the AI:

- the business context
- the architecture
- the module boundaries
- the implementation roadmap
- the execution history through Step 09

## 2. Files To Add Only In A Second Round

If you want deeper technical explanations after the AI already understands the project, add selected source files such as:

- backend config files under `apps/backend/src/main/resources`
- selected backend controllers and services from `identity`, `catalog`, `event`, and `workflow`
- frontend shell files like `apps/web/src/app/layout/AppShell.tsx`, `apps/web/src/app/router.tsx`, and `apps/web/src/shared/api/httpClient.ts`

Do not start with all source files at once.

That usually makes the AI focus on code details too early and lose the bigger picture.

## 3. Recommended Prompts For NotebookLM Or Gemini

### Prompt 1: High-level explanation

Explain this project to me like I need to present it to an engineering team. Focus on the business problem, the architecture choice, the module boundaries, what is already implemented, and what remains.

### Prompt 2: Architecture defense

Act like an engineering interviewer. Ask me difficult but fair questions about why this project uses a modular monolith instead of microservices, and evaluate my answers.

### Prompt 3: Folder and module understanding

Teach me the purpose of each main folder and each main backend module. Do not just list them. Explain what each one is responsible for in the real product.

### Prompt 4: Step-by-step oral prep

Create a 10-minute presentation script for this project. Start with the business problem, then architecture, then repository structure, then current implementation progress, then next steps.

### Prompt 5: Deep study quiz

Quiz me on this project in increasing difficulty. Start with basic repository and architecture questions, then move to workflow, security, persistence, and module boundary questions.

### Prompt 6: Explain the tradeoffs

Explain the tradeoffs and benefits of the architecture, persistence model, and internal integration strategy used in this project. Keep it practical and presentation-friendly.

### Prompt 7: Podcast or spoken summary

Create a spoken-style explanation of this project as if two engineers were discussing it in a 12-minute technical podcast.

## 4. Best Study Sequence For You

Use the AI in this order:

1. ask for a project overview
2. ask for a folder and module explanation
3. ask for a challenge-style architecture defense session
4. ask for flashcards or quiz questions
5. ask for a short presentation script
6. ask for a mock Q and A session

This sequence helps you go from passive understanding to active recall.

## 5. What To Tell The AI About Your Context

Use a prompt like this:

I am preparing to present this project to another engineering team as an intern candidate. Teach me the project so I can explain it clearly and answer technical questions confidently. Focus on architecture, module responsibilities, current progress, tradeoffs, and how to talk about the system professionally.

## 6. What Not To Ask First

Avoid starting with prompts like:

- explain every library in detail
- describe every class line by line
- generate production code improvements immediately

Those are not the best first-pass study prompts for presentation prep.

## 7. Recommended Output Types To Ask For

Ask the AI to generate:

- a 5-minute explanation
- a 10-minute presentation script
- a one-page cheat sheet
- flashcards
- interview questions and model answers
- a mock panel Q and A
- a spoken podcast-style explanation

## 8. Best Way To Use The Step Summaries

The step summaries are most useful for these questions:

- what has already been implemented?
- what changed in each phase?
- what should the next phase build on?

They are not the best place to learn architecture from scratch.

That is why the presentation pack exists separately.

## 9. Best Way To Use Source Code If You Need It Later

After the AI already understands the project, give it selected source files for one module at a time.

Good module-by-module order:

1. `identity`
2. `catalog`
3. `event`
4. `workflow`

That order matches the implemented business progression and is easier to study.

## 10. Final Recommendation

If you only have time for one external-AI session, upload the curated bundle and ask for:

1. a project explanation
2. a presentation script
3. a difficult mock Q and A
4. a short revision cheat sheet

That gives you the highest study value with the least noise.