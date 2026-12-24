# 3. Server-side sessions, not tokens

Accepted, December 2026.

## Context

The only client is a set of pages served by the application itself. It has two roles, customer and administrator.

## Decision

Use Spring Security sessions with an HTTP-only cookie, CSRF tokens, and one login for both roles.

## Consequences

- Scripts cannot read the session, and signing out ends it at once. With JWT, both need extra work.
- Little code of our own: Spring Security provides login, logout and CSRF.
- Sessions live in memory: a restart signs everyone out, and a second server would need shared sessions.
- A mobile application would probably need another mechanism next to this one.
