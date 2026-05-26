# Architecture Alignment

## Purpose

This document records the architecture alignment that superseded the earlier repository direction.

It is not an open architecture discussion. It exists to explain, clearly and briefly, what changed and why the new planning package is authoritative.

## Final Alignment Decision

The official architecture for this repository is now:

- modular monolith backend
- separate React frontend
- one PostgreSQL database with schema ownership by module
- in-process internal integration for phase 1
- MinIO locally for attachments
- MailHog locally for email testing

## What Was Misaligned Before

The earlier repository documents mixed two incompatible directions:

- a microservices execution plan
- a later recommendation toward modular monolith

That created ambiguity in:

- repository structure
- step ordering
- service boundaries
- database strategy
- local infrastructure
- integration style
- what a coding AI should actually build

## What Is Authoritative Now

The authoritative files are:

1. README.md
2. ARQUITETURA.md
3. AI_REAMDME.md
4. docs/MODULE_BOUNDARIES.md
5. IMPLEMENTATION_PLAN.md

If any old assumption conflicts with those documents, the old assumption is invalid.

## Main Corrections Applied

### System topology
Old assumption:
- many backend services and an API Gateway

New locked decision:
- one Spring Boot backend in `apps/backend`

### Data ownership
Old assumption:
- database-per-service

New locked decision:
- one PostgreSQL database named `dataflare`, with one schema per backend module

### Integration style
Old assumption:
- RabbitMQ-based cross-service integration in phase 1

New locked decision:
- in-process domain events and application-layer calls inside the monolith

### Repository shape
Old assumption:
- service folders such as `apps/identity-service`, `apps/event-service`, and similar

New locked decision:
- `apps/backend` and `apps/web` only

### Reporting
Old assumption:
- separate reporting service and service-level read-model ownership

New locked decision:
- reporting remains a backend module with its own `reporting` schema and projection tables

## Why The New Direction Is Better For This Stage

The new direction is better because it:

- keeps business boundaries explicit without distributed-system cost
- reduces the number of moving parts the coding AI must bootstrap
- makes each step easier for the human author to study
- improves the odds of completing a high-quality MVP with consistent structure
- preserves a clean future extraction path if growth later justifies it

## Non-Negotiable Consequence

A coding AI must not treat both architecture directions as valid.

For this repository state, the modular monolith direction is the only valid implementation target.
