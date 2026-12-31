# 2. PostgreSQL, with Flyway in charge of the schema

Accepted, December 2026.

## Context

Menu, customers and orders are related data with rules between them, and orders involve money.

## Decision

Use PostgreSQL. Flyway scripts define the schema, and Hibernate only validates it. Constraints that protect data, such as
unique names and positive prices, are also in the database. Tests run against the same PostgreSQL version.

## Consequences

- The schema has a history and is the same everywhere.
- Two simultaneous registrations with one email cannot both succeed, whatever the application does.
- Every change to an entity needs a script.
- Tests and development need Docker. An in-memory database would avoid that, but would accept SQL that PostgreSQL rejects.
