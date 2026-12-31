# API

The endpoints, their fields and who can use them are described by the code itself:
<http://localhost:8286/swagger-ui/index.html>, or as OpenAPI at `/v3/api-docs`. To try the protected operations there,
sign in on `/login.html` first, in the same browser.

There is no DELETE: setting `active` to `false` takes something off the menu. A PUT replaces every field.

Dates have the time of Peru and its offset: `2026-12-30T20:15:38-05:00`.

## Sessions

`POST /api/auth/login` takes form fields, `username` (the email) and `password`, and answers 204 with a session cookie.
`POST /api/auth/logout` ends the session, also with 204. Everything else uses JSON.

Every POST and PUT must repeat the value of the `XSRF-TOKEN` cookie in the header `X-XSRF-TOKEN`. Any GET to the API sets
that cookie. Without it the answer is 403.

## Errors

All errors have the same format, `application/problem+json` (RFC 9457). `detail` is a text for the user, in Spanish.
`errors` lists the invalid fields by name.

```json
{
  "status": 400,
  "title": "Bad Request",
  "detail": "Revisa los datos ingresados.",
  "errors": { "price": "debe ser mayor que 0" }
}
```

| Status | When |
|---|---|
| 400 | A field is missing or invalid |
| 401 | Not signed in, or wrong credentials |
| 403 | The role does not allow it, or the CSRF token is missing |
| 404 | It does not exist |
| 409 | The name or email is taken, a product left the menu, or the order [cannot take that step](architecture.md#order-statuses) |
| 500 | Unexpected. The details are only in the server log |
