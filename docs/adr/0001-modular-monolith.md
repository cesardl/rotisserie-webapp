# 1. Rebuild as a modular monolith

Accepted, December 2026.

## Context

The original application used servlets and JSP on App Engine with Java 8, halfway through a move from MySQL to Cloud
Datastore. Only accounts were stored, passwords were in plain text, the login checked only the password, and orders were a
blank page. There were no real data.

## Decision

Replace it with one new Spring Boot application, split into modules by business capability. Remove the old code instead of
keeping both; it stays in the Git history.

## Consequences

- One build, one process and one database, which suits a single restaurant and a small team.
- An order and its prices are read and written in one transaction.
- The boundaries between modules are a convention, described in [architecture.md](../architecture.md). The compiler does
  not enforce them.
- Migrating the old code step by step was rejected: almost nothing in it worked well enough to keep.
