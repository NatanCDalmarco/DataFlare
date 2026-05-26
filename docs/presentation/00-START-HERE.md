# DataFlare Presentation Pack

## Purpose

This folder is the best curated package to study DataFlare and prepare to present it to another team.

It is designed for two uses:

- you reading it directly to understand the project well enough to explain it
- external AI study tools such as NotebookLM, Gemini, or other learning assistants consuming a clean and coherent subset of the repository

This pack is intentionally more presentation-oriented than the step summaries.

## Recommended Reading Order For You

1. `docs/presentation/01-PROJECT-BRIEFING.md`
2. `docs/presentation/02-REPOSITORY-AND-IMPLEMENTATION-GUIDE.md`
3. `docs/presentation/03-AI-STUDY-PACK-INSTRUCTIONS.md`
4. `docs/step-summaries/STEP-01-SUMMARY.md` through `docs/step-summaries/STEP-09-SUMMARY.md`

## Recommended Upload Set For NotebookLM Or Gemini

Use this exact file set first:

- `README.md`
- `ARQUITETURA.md`
- `AI_REAMDME.md`
- `docs/MODULE_BOUNDARIES.md`
- `IMPLEMENTATION_PLAN.md`
- `docs/presentation/01-PROJECT-BRIEFING.md`
- `docs/presentation/02-REPOSITORY-AND-IMPLEMENTATION-GUIDE.md`
- `docs/presentation/03-AI-STUDY-PACK-INSTRUCTIONS.md`
- `docs/step-summaries/STEP-01-SUMMARY.md`
- `docs/step-summaries/STEP-02-SUMMARY.md`
- `docs/step-summaries/STEP-03-SUMMARY.md`
- `docs/step-summaries/STEP-04-SUMMARY.md`
- `docs/step-summaries/STEP-05-SUMMARY.md`
- `docs/step-summaries/STEP-06-SUMMARY.md`
- `docs/step-summaries/STEP-07-SUMMARY.md`
- `docs/step-summaries/STEP-08-SUMMARY.md`
- `docs/step-summaries/STEP-09-SUMMARY.md`

## Files You Should Avoid Giving To External AI First

These files are useful later, but they are not the best first-pass study material:

- `apps/web/README.md`
  It is still the generic Vite template and does not explain the actual DataFlare frontend.
- deep implementation files under `apps/backend/src/...` and `apps/web/src/...`
  Use them only after the AI already understands the architecture and progress story.

## Important Reality Check

There is one notable documentation nuance in the current workspace:

- the architecture documents describe canonical local ports like `8080`, `3000`, `5432`, `9000`, and `8025`
- the current implemented workspace baseline uses conflict-avoiding local defaults from `.env.example`, such as `38080`, `33100`, `35432`, `39100`, and `38025`

When presenting the project, explain this as:

- canonical architecture defaults exist for clarity
- the actual workspace uses environment-driven local ports so the project can coexist with other tools already running on a developer machine

That is a local-setup detail, not an architectural contradiction.