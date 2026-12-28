# Ticket System

[![CI](https://github.com/KJoelMubuuke/ticket-system/actions/workflows/ci.yml/badge.svg)](https://github.com/KJoelMubuuke/ticket-system/actions/workflows/ci.yml)

A console application for a call centre. Agents record customers' requests as tickets, search them and follow each one until it is closed.

**Java 17 · Hibernate 6.5 · MySQL 8 · JUnit 5 · Maven**

```
Choose an option: 1
Title: No internet
Description: Router is down
Category (TECHNICAL/BILLING/GENERAL/COMPLAINT): technical
Priority (LOW/MEDIUM/HIGH/URGENT): high
Created: #1 No internet [OPEN, HIGH, TECHNICAL] 15 Jan 2026 09:00
   Router is down
```

## Life of a ticket

```mermaid
stateDiagram-v2
    [*] --> OPEN
    OPEN --> IN_PROGRESS
    OPEN --> CLOSED
    IN_PROGRESS --> OPEN
    IN_PROGRESS --> RESOLVED
    RESOLVED --> IN_PROGRESS: not fixed
    RESOLVED --> CLOSED
    CLOSED --> [*]
```

A closed ticket is final and cannot be edited.

## Run it

You need Java 17, Maven and MySQL 8. The database and table are created on the first run.

```bash
export DB_PASSWORD='your MySQL password'
mvn compile exec:java
```

`DB_USER` (default `root`) and `DB_URL` (default `localhost:3306/call_center_tickets`) can be set the same way.

## Architecture

| Package | Responsibility |
|---|---|
| `domain` | `Ticket` and its rules, and the `TicketRepository` interface |
| `application` | `TicketService`, one method per use case |
| `infrastructure` | Hibernate implementation of the repository |
| `console` | Menu and input checking |

Dependencies point inwards, towards `domain`. `ArchitectureTest` fails the build if that changes, and `Main` connects the parts.

The JPA annotations sit on `Ticket` itself. A separate persistence class would be purer, but is not worth the extra code here.

## Tests

```bash
mvn verify
```

The tests cover the ticket rules, the layers, and the whole application by typing into the real console with an in-memory database.
