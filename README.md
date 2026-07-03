# High-Throughput Ledger Core

A cloud-native transactional ledger service designed for high-integrity financial operations. Built with **Spring Boot 3.x**, **Java 21**, **PostgreSQL**, and **RabbitMQ**, the application focuses on transactional consistency, concurrency control, and asynchronous event processing following **Clean Architecture**, **Domain-Driven Design (DDD)**, and **Event-Driven Architecture (EDA)** principles.

---

# Overview

The service provides a reliable transactional engine for account management and money transfers while maintaining strict consistency guarantees. Business rules remain isolated from infrastructure concerns, allowing the domain model to evolve independently of external technologies.

Core objectives include:

* Atomic financial transactions
* Strong consistency for balance updates
* Safe concurrent execution
* Asynchronous integration with external services
* Clear separation of responsibilities through layered architecture

---

# Architecture

The application separates synchronous transaction execution from asynchronous event distribution.

```text
                        +------------------+
                        |      Client      |
                        +--------+---------+
                                 |
                                 v
                        +------------------+
                        |  REST Controller |
                        +--------+---------+
                                 |
                                 v
                    +--------------------------+
                    |   Application Service    |
                    +------------+-------------+
                                 |
                      Transaction Boundary
                                 |
          +----------------------+----------------------+
          |                                             |
          v                                             v
+----------------------+                  +--------------------------+
|      Domain          |                  |       PostgreSQL         |
| Accounts             |<---------------->| Pessimistic Locking      |
| Transactions         |                  | (SELECT ... FOR UPDATE)  |
| Money                |                  +--------------------------+
+----------------------+
                                 |
                          Transaction Commit
                                 |
                                 v
                   +-----------------------------+
                   | TransactionCompletedEvent   |
                   +-------------+---------------+
                                 |
                                 v
                        +------------------+
                        |    RabbitMQ      |
                        +------------------+
                                 |
              +------------------+------------------+
              |                  |                  |
              v                  v                  v
      Notification         Audit Service      Analytics
```

---

# Clean Architecture

The project follows a layered Clean Architecture with dependency inversion, ensuring that business rules remain independent from frameworks and infrastructure.

```text
                 Infrastructure
          (REST Controllers, JPA, RabbitMQ)
                      │
                      ▼
                Application
                 (Use Cases)
                      │
                      ▼
                   Domain
        (Entities, Value Objects, Rules)
```

Dependency direction:

* **Domain** is the innermost layer and contains the core business model. It has no dependencies on any other layer.
* **Application** orchestrates use cases, defines transaction boundaries, and depends only on the Domain layer.
* **Infrastructure** provides technical implementations such as REST controllers, JPA repositories, messaging adapters, configuration, and external integrations. It depends on both the Application and Domain layers.

This separation allows business rules to evolve independently from persistence, messaging, or web frameworks while improving maintainability, flexibility, and testability.

---

# Domain-Driven Design

The financial domain is modeled explicitly to preserve business invariants.

## Entities

* Account
* Transaction

## Value Objects

* Money

The `Money` value object encapsulates all monetary operations using `BigDecimal`, preventing precision loss while enforcing currency consistency and arithmetic validation.

---

# Persistence Model

Financial transactions are persisted in PostgreSQL using two distinct identifiers.

* **id**: Database-generated primary key (`BIGINT`) used internally by the persistence layer.
* **transactionId**: Immutable business identifier used by the domain model. It is protected by a database `UNIQUE` constraint and can safely be exposed outside the application.

This separation keeps the persistence model independent from the domain while avoiding the exposure of database implementation details.

---

# Event-Driven Architecture

The transactional engine is decoupled from secondary business processes.

Once a transfer has been successfully committed to the database, the application publishes a `TransactionCompletedEvent` to RabbitMQ.

Consumers can independently subscribe to these events to execute additional workflows, including:

* Notification delivery
* Audit logging
* Reporting
* Analytics
* Fraud detection
* Third-party integrations

This approach improves scalability while keeping the transactional core isolated from downstream services.

---

# Transaction Flow

1. The client submits a transfer request.
2. The application validates the request.
3. Source and destination accounts are loaded.
4. PostgreSQL acquires pessimistic write locks.
5. Domain rules are executed.
6. Account balances are updated atomically.
7. The transaction is persisted.
8. The database transaction commits successfully.
9. A `TransactionCompletedEvent` is published to RabbitMQ.

If any step fails before the commit, the entire transaction is rolled back automatically.

---

# Consistency Guarantees

The application provides several guarantees designed for financial systems.

## Atomic Transactions

All balance updates execute within a single database transaction.

Either every operation succeeds, or the entire transaction is rolled back.

Partial updates cannot occur.

---

## Concurrency Control

Concurrent modifications are prevented using PostgreSQL pessimistic write locking.

```sql
SELECT ...
FOR UPDATE
```

This mechanism prevents situations such as:

* Double spending
* Lost updates
* Concurrent balance corruption

---

## Monetary Precision

All monetary calculations are implemented exclusively with `BigDecimal`.

Floating-point numeric types are intentionally avoided to eliminate precision errors.

---

## Event Publication

Events are published only after a successful database commit, ensuring that consumers process only completed transactions.

For production environments requiring stronger delivery guarantees, the architecture can be extended using the **Transactional Outbox Pattern**.

---

# Technology Stack

| Layer            | Technology                |
| ---------------- | ------------------------- |
| Language         | Java 21                   |
| Framework        | Spring Boot 3.x           |
| Persistence      | Spring Data JPA           |
| Database         | PostgreSQL                |
| Messaging        | RabbitMQ                  |
| Build Tool       | Maven                     |
| Containerization | Docker                    |
| API              | REST                      |
| Architecture     | Clean Architecture        |
| Design           | Domain-Driven Design      |
| Integration      | Event-Driven Architecture |

---

# REST API

## Account Management

### Create Account

```http
POST /api/v1/accounts
```

Request

```json
{
  "customerId": "usr_99ab",
  "currency": "EUR",
  "initialBalance": 500.00
}
```

---

### Get Account

```http
GET /api/v1/accounts/{accountId}
```

Returns account metadata together with the current balance.

---

## Transaction Engine

### Execute Transfer

```http
POST /api/v1/transactions/transfers
```

Request

```json
{
  "sourceAccountId": "acc_1111",
  "destinationAccountId": "acc_2222",
  "amount": 100.00,
  "description": "Invoice #42"
}
```

The transfer executes atomically and publishes an event after a successful database commit.

---

### Transaction History

```http
GET /api/v1/accounts/{accountId}/transactions?page=0&size=20
```

Returns a paginated ledger ordered chronologically.

---

# Pagination

Transaction history is retrieved using Spring Data JPA server-side pagination.

Example:

```http
GET /api/v1/accounts/{accountId}/transactions?page=0&size=20
```

Benefits include:

* Reduced memory consumption
* Faster response times
* Efficient processing of large transaction histories

---

# Local Development

## Prerequisites

* Java 21
* Docker
* Docker Compose

---

## Start Infrastructure

```bash
docker compose up -d
```

This command starts:

* PostgreSQL
* RabbitMQ

---

## Run the Application

```bash
./mvnw spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

During startup, sample accounts are automatically inserted through `data.sql`.

---

# Future Improvements

The current implementation focuses on delivering a reliable and consistent transactional ledger while keeping the architecture extensible.

Potential future enhancements include:

* Transactional Outbox Pattern
* Idempotency keys for transfer requests
* Distributed tracing with OpenTelemetry
* Micrometer metrics with Prometheus and Grafana
* JWT authentication and authorization
* Multi-currency support
* Account statement export (PDF/CSV)
* Kafka as an alternative event broker
* Integration tests using Testcontainers
* Concurrency stress testing
* Dead-letter queues and retry policies for message processing

---

# License

This project is intended for educational and portfolio purposes. It demonstrates architectural patterns and engineering practices commonly applied in transactional financial systems, including Clean Architecture, Domain-Driven Design, concurrency control, and event-driven integration.
