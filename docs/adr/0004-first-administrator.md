# 4. The first administrator comes from the environment

Accepted, December 2026.

## Context

Someone must be the administrator before anyone can sign in as one. A default password in the code or in a migration ends up
in production.

## Decision

On start, if there is no administrator, create one from `POLLERIA_ADMIN_EMAIL` and `POLLERIA_ADMIN_PASSWORD`. The password
needs 12 characters or more. Without the variables the application starts and logs a warning. Public registration only
creates customers.

## Consequences

- There is no secret in the repository and no default password.
- The variables can be removed after the first start. They never change an existing account.
- There is no screen yet to change the password or add administrators.
