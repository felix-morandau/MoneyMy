# MoneyMy Specification Document

## 1. Document Control

| Field | Value |
|---|---|
| Version | 0.4 |
| Status | Draft |
| Last updated | 2026-12-21 |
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
| Backend | Java 25, Spring Boot, Gradle (Kotlin DSL) | Already used it; provides capabilities like Spring Security which enhance the security in a banking app |
| Frontend | React + TypeScript | Familiar with the technology; works well |
| Database | PostgreSQL |  |
| Reverse proxy | Traefik | Already used it; has all needed capabilities |
| Messaging | SQS, with ElasticMQ for local emulation | Cheaper and simpler than alternatives on AWS |
| Infrastructure as Code | Terraform | Already required by NFR-12 |
| Container orchestration | Kubernetes/Docker(local) | Already required by NFR-13 |
| CI/CD platform | TBD | Must satisfy NFR-11 (zero-manual-step deploys) |
| Push notifications | Firebase Cloud Messaging (FCM) | Single API for Android, iOS, and Web push instead of integrating APNs/Web Push separately |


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
| FR-17 | The system should deliver a push notification to a user's registered device(s) when a notification is created for them. |
| FR-18 | The system should allow a user to issue a virtual card linked to an account. |
| FR-19 | The system should allow a user to make a payment with a card, debiting the linked account. |
| FR-20 | The system should decline a card payment that would overdraw the linked account. |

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
| NFR-17 | The system should approve or decline a card authorization request within the real-time window required by the card issuing provider (target: under 1 second). |

## 6. Use Cases

| ID | Name | Actor | Trigger | Related FR/NFR |
|---|---|---|---|---|
| UC-01 | Register Account | Prospective user | User submits sign-up form | FR-01, FR-14 |
| UC-02 | Log In | Registered user | User submits credentials | FR-14 |
| UC-03 | Top Up Wallet | Registered user | User initiates a top-up via the payment provider | FR-05, FR-15 |
| UC-04 | Send Money | Registered user (sender) | User submits a transfer request | FR-03, FR-06, FR-07, FR-11, FR-13, FR-16 |
| UC-05 | View Balance & Transaction History | Registered user | User opens their wallet view | FR-10 |
| UC-06 | Receive Transfer Notification | Registered user (recipient) | A transfer completes | FR-08 |
| UC-07 | View Notifications | Registered user | User opens their notification list | FR-08 |
| UC-08 *(corner case)* | Retried / Duplicate Transfer Submission | Registered user / client app | Client resubmits a transfer request after a timeout or lost response | FR-12 |
| UC-09 *(corner case)* | System Crash Mid-Transfer | System (operational fault) | Process crashes after debiting the sender, before crediting the recipient | FR-11, NFR-05 |
| UC-10 | Make a Card Payment | Registered user (cardholder) | Cardholder uses a card to pay a merchant | FR-19, FR-20, FR-21, NFR-17 |

### UC-01 — Register Account
**Precondition:** User has a valid email address not already registered.
**Main flow:**
1. User submits email, password, and any required profile info.
2. System validates input and checks email uniqueness.
3. System creates a User record and a default Account with zero balance.
4. System returns a session/auth token.
**Alternate flow (email already registered):** at step 2, system rejects with an error; no records are created.

### UC-02 — Log In
**Precondition:** User has an existing account.
**Main flow:**
1. User submits credentials.
2. System validates credentials.
3. System issues a session/auth token.
**Exception flow (invalid credentials):** system rejects with an error; no token issued.

### UC-03 — Top Up Wallet
**Precondition:** User is authenticated.
**Main flow:**
1. User selects a top-up amount and is redirected to the payment provider's hosted flow.
2. User completes payment with the provider.
3. Provider confirms success to the system (e.g. webhook).
4. System credits the user's account balance and records the top-up.
**Alternate flow (payment declined/fails):** provider reports failure; system does not credit the balance.

### UC-04 — Send Money
**Precondition:** Sender is authenticated and holds a funded account.
**Main flow:**
1. Sender selects a recipient and enters an amount.
2. System validates the recipient exists and the amount is positive.
3. System checks the sender's balance covers the amount.
4. System debits the sender and credits the recipient as a single atomic operation, recording the transaction.
5. System queues a notification event (see UC-06).
**Alternate flow (insufficient funds):** at step 3, system rejects the transfer; no balances change.
**Alternate flow (concurrent contention):** if another transfer touching the same account(s) is in flight at the same time, the system serializes or safely retries so balances stay correct and neither transfer deadlocks.

### UC-05 — View Balance & Transaction History
**Precondition:** User is authenticated.
**Main flow:**
1. User opens their wallet view.
2. System returns current balance and a paginated list of past transactions.

### UC-06 — Receive Transfer Notification
**Precondition:** A transfer to this user's account has just completed.
**Main flow:**
1. The completed transfer writes an event to the outbox in the same DB transaction as the balance update.
2. A relay process publishes the event from the outbox to the messaging system.
3. A notification is created and delivered to the recipient within 10 seconds.
**Alternate flow (delivery failure):** system retries delivery without duplicating the recorded notification.

### UC-07 — View Notifications
**Precondition:** User is authenticated.
**Main flow:**
1. User opens their notifications list.
2. System returns notifications ordered by recency, with read/unread state.
3. User marks a notification as read.

### UC-08 — *(Corner case)* Retried / Duplicate Transfer Submission
**Precondition:** Sender previously submitted a transfer request that timed out or whose response was lost.
**Main flow:**
1. Client resubmits the same transfer request with the same idempotency key.
2. System recognizes the key as already processed.
3. System returns the original result without moving money a second time.

### UC-09 — *(Corner case)* System Crash Mid-Transfer
**Precondition:** A transfer has debited the sender but the process crashes before crediting the recipient and/or writing the outbox event.
**Main flow:**
1. System detects the incomplete transaction on recovery/restart.
2. System either completes or fully rolls back the transfer, so it never settles in a partial state.
3. Normal processing resumes with zero data loss.

### UC-10 — Make a Card Payment
**Precondition:** Card is active and linked to a funded account.
**Main flow:**
1. The card network sends a real-time authorization request for the payment amount.
2. System atomically checks the linked account's balance and reserves/debits the amount, within the provider's authorization window.
3. System approves the authorization and responds to the card network.
4. System records the payment as a ledger transaction (debit the account, credit a clearing account representing the external merchant/network).
5. System creates a notification for the cardholder.
**Alternate flow (insufficient funds):** system declines the authorization; no balance change.
**Alternate flow (authorization timeout):** if the system cannot respond within the provider's window, the authorization defaults to decline.

## 7. Data Model Overview
Core entities (per project scope): **Users**, **Accounts**, **Cards**, a ledger made of **Ledger Transactions** + **Ledger Entries** recording every balance-affecting event, a **Notifications** table, **Devices**, plus an **Outbox** table for reliable event publishing. The Outbox is intentionally left off the diagram's relationship lines below — it typically references the originating event generically (aggregate type + id) rather than through a strict foreign key, and rows are pruned/archived once relayed.

An account's balance is not stored on `ACCOUNTS` — it is derived from the sum of its `LEDGER_ENTRIES`, since the ledger, not `ACCOUNTS`, is the source of truth for money movement. `ACCOUNTS` can also represent a system **clearing account** with no owning user, used whenever money crosses the system boundary (a top-up, or a card payment to an external merchant) — this is why the `USERS`–`ACCOUNTS` relationship below is optional rather than mandatory.

```mermaid
erDiagram
    USERS |o--o{ ACCOUNTS : owns
    ACCOUNTS ||--o{ CARDS : issues
    ACCOUNTS ||--o{ LEDGER_ENTRIES : affects
    LEDGER_TRANSACTIONS ||--o{ LEDGER_ENTRIES : posts
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ DEVICES : registers

    USERS {
        uuid id PK
        string email
        string password_hash
        string username
        string first_name
        string last_name
        date date_of_birth
        string country "ISO 3166-1 alpha-2"
        string theme "LIGHT, DARK, SYSTEM"
        string preferred_currency "ISO 4217, display only"
        string language "EN, RO, DE, FR, ES"
        timestamp created_at
    }
    DEVICES {
        uuid id PK
        uuid user_id FK
        string platform
        string push_token
        string device_name
        timestamp last_connected_at
        timestamp created_at
    }
    ACCOUNTS {
        uuid id PK
        uuid user_id FK "nullable for clearing accounts"
        string currency
        string type "wallet | clearing"
        timestamp created_at
    }
    CARDS {
        uuid id PK
        uuid account_id FK
        string stripe_card_id
        string type "virtual | physical"
        string status "active | inactive | canceled"
        string last4
        int exp_month
        int exp_year
        timestamp created_at
    }
    LEDGER_TRANSACTIONS {
        uuid id PK
        string type "transfer | topup | payment"
        string status
        string idempotency_key
        timestamp created_at
    }
    LEDGER_ENTRIES {
        uuid id PK
        uuid transaction_id FK
        uuid account_id FK
        decimal amount "signed: negative = debit, positive = credit"
        timestamp created_at
    }
    NOTIFICATIONS {
        uuid id PK
        uuid user_id FK
        string type
        string channel
        jsonb payload
        boolean read
        timestamp created_at
    }
```

## 8. Architecture Overview

Four services, each with its own database (no shared DB, no cross-service joins):
- **User Service** — identity, authentication, devices.
- **Banking Service** — accounts (metadata only — see Section 7) and cards.
- **Notification Service** — notifications and push delivery.
- **Transaction Service** — the ledger (`LEDGER_TRANSACTIONS` + `LEDGER_ENTRIES`); the source of truth for balance.

Client traffic (web and mobile) enters through **Traefik**, acting as reverse proxy/gateway, which routes to User, Banking, and Notification. Transaction Service is not exposed externally — it's reachable only from Banking, and only internally.

Banking and Transaction talk over **synchronous gRPC** for the latency-critical path: card authorization (balance check-and-reserve, within the NFR-17 window) and registering a completed transaction against an account. Everything else — notification fan-out, device-replica updates, cross-service event propagation — goes over an **asynchronous message bus (SQS / RabbitMQ)**, fed by each service's own outbox.

```mermaid
flowchart TB
    Web[Web Client] --> Gateway
    Mobile[Mobile Client] --> Gateway
    Gateway[Traefik - Reverse Proxy / Gateway]

    Gateway --> UserSvc[User Service]
    Gateway --> BankingSvc[Banking Service]
    Gateway ~~~ TxnSvc[Transaction Service]
    Gateway --> NotifSvc[Notification Service]

    BankingSvc --- Sync([gRPC sync])
    TxnSvc --- Sync

    UserSvc ---> UserDB[(User DB)]
    BankingSvc ---> BankingDB[(Banking DB)]
    TxnSvc ---> TxnDB[(Transaction / Ledger DB)]
    NotifSvc ---> NotifDB[(Notification DB)]

    Queue[["Message Bus: SQS / RabbitMQ"]]
    UserSvc -->|events| Queue
    BankingSvc -->|events| Queue
    TxnSvc -->|events| Queue
    NotifSvc -->|events| Queue
```