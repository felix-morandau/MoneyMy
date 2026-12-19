# MoneyMy Specification Document

## 1. Document Control

| Field | Value |
|---|---|
| Version | 0.3 |
| Status | Draft |
| Last updated | 2026-12-17 |
| Owner | Felix |

## 2. Introduction

### 2.1 Purpose
MoneyMy is a portfolio project for a cloud engineer application (Azure/AWS, Terraform, Kubernetes, CI/CD, monitoring, FinOps). It is a small wallet app where users send pretend money to each other. Later on other features/services might be added to it (e.g. pretend trading). Its purpose is to demonstrate the ability to design, deploy, load-test, and operate a system where correctness mistakes and security matter.

### 2.2 Scope
- Users sign up and get a wallet with fictional money.
- Users can add real balance to their wallet via a third-party payment provider (e.g. Stripe).
- Users send money to other users, view their balance and history, and receive a notification when money arrives.
- The system must preserve correctness (no double payments, no lost money, no overdrafts) even under load or crashes.
- MoneyMy starts as a standalone system (its only external dependency is the payment provider), but is expected to grow additional internal services over time (e.g. pretend trading) — the architecture should not assume it will stay a single service forever.

### 2.3 Definitions & Acronyms

| Term | Meaning |
|---|---|
| FR / NFR | Functional Requirement / Non-Functional Requirement |
| TPS | Transactions Per Second |
| RPO | Recovery Point Objective — max acceptable data loss, measured in time |
| RTO | Recovery Time Objective — max acceptable downtime after a failure |
| SLA | Service Level Agreement/objective (here: availability target) |
| IaC | Infrastructure as Code |
| CI/CD | Continuous Integration / Continuous Deployment |
| FinOps | Cloud financial operations / cost accountability practice |

## 3. Tech Stack

| Layer | Choice | Rationale |
|---|---|---|
| Cloud provider | AWS (specific services TBD) | Target is learning cloud and AWS is best for my budget (0$) |
| Backend | Java 21, Spring Boot, Gradle | Already used it; provides capabilities like Spring Security which enhance the security in a banking app |
| Frontend | React + TypeScript | Familiar with the technology; works well |
| Database | PostgreSQL |  |
| Reverse proxy | Traefik | Already used it; has all needed capabilities |
| Messaging | SQS, with ElasticMQ for local emulation | Cheaper and simpler than alternatives on AWS |
| Infrastructure as Code | Terraform | Already required by NFR-12 |
| Container orchestration | Kubernetes/Docker(local) | Already required by NFR-13 |
| CI/CD platform | TBD | Must satisfy NFR-11 (zero-manual-step deploys) |


## 4. Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | The system should allow users to create an account. |
| FR-02 | The system should allow users to create multiple financial accounts. |
| FR-03 | The system should allow users to transfer money between accounts. |
| FR-04 | The system should allow users to exchange different currencies. |
| FR-05 | The system should communicate with external financial services to let users add balance to their account via a third-party payment provider (e.g. Stripe). |
| FR-06 | The system should validate a transaction. |
| FR-07 | The system should reject an invalid transfer. |
| FR-08 | The system should send notifications within 10 seconds of a completed transfer. |
| FR-09 | The system should log events. |
| FR-10 | The system should allow users to view their account balance and transaction history. |
| FR-11 | The system should ensure a transfer either fully completes (sender debited and recipient credited) or has no effect at all, even if the system crashes partway through. |
| FR-12 | The system should process a duplicate or retried transfer request exactly once. |
| FR-13 | The system should prevent two concurrent transfers on the same account(s) from corrupting balances or deadlocking each other. |
| FR-14 | The system should require users to authenticate before performing any transaction. |
| FR-15 | The system should credit a user's balance only after the external payment provider confirms the top-up succeeded. |
| FR-16 | The system should keep balances correct and consistent for an account receiving a high volume of concurrent incoming transfers. |

## 5. Non-Functional Requirements

| ID | Requirement |
|---|---|
| NFR-01 | The system should respond to a transfer request within 500ms (p95) under normal load. |
| NFR-02 | The system should sustain at least 500 transactions per second system-wide, within the latency target in NFR-01, with load spread across many accounts. |
| NFR-03 | The system should correctly handle many simultaneous transfers targeting the same account (or the same account pair) with no lost updates, no deadlock, and no double spend — the "hot account" scenario (ties to FR-13/FR-16). |
| NFR-04 | The system should remain available 99.5% of the time, measured weekly. |
| NFR-05 | The system should recover from a single service crash with zero data loss (RPO = 0) and resume normal operation within a defined recovery window (RTO target, to be set). |
| NFR-06 | The system should scale horizontally so that one high-traffic account does not degrade latency for other users. |
| NFR-07 | The system should encrypt data in transit (TLS) and at rest. |
| NFR-08 | The system should never store raw card or bank credentials itself — all card data stays within the payment provider's hosted flow. |
| NFR-09 | The system should emit structured logs and metrics for every service, covering both business events (transfers, top-ups) and infrastructure health. |
| NFR-10 | The system should expose dashboards for latency, error rate, and throughput per service. |
| NFR-11 | The system should deploy to a fresh environment through CI/CD with no manual steps. |
| NFR-12 | The system should define all infrastructure as code (Terraform), so any environment can be rebuilt from scratch. |
| NFR-13 | The system should package each service as a container, deployable independently on Kubernetes. |
| NFR-14 | The system should report cloud cost per environment and, ideally, per transaction. |
| NFR-15 | The system should be stress-testable within a $0 AWS free-tier budget, or within the $200 free credit granted on account creation. |
| NFR-16 | The system should retain transaction and audit logs for at least 90 days for traceability. |

## 6. Use Cases

| ID | Name | Actor | Trigger | Related FR/NFR |
|---|---|---|---|---|
| UC-01 | *(to be written)* | | | |

## 7. Data Model Overview
Core entities (per project scope): **Users**, **Accounts**, **Transactions**, plus an **Outbox** table for reliable event publishing (e.g. notifications). Full schema to be detailed separately.
