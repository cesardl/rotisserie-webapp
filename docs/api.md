# API

The full description of each field is generated from the code: <http://localhost:8286/swagger-ui/index.html>, or as
OpenAPI at `/v3/api-docs`. To try the protected operations there, sign in on `/login.html` first, in the same browser.

| Method and path | Who | Purpose |
|---|---|---|
| `GET /api/catalog/categories` | anyone | Active categories |
| `GET /api/catalog/items` | anyone | Items on the menu, each with its variants and prices |
| `POST /api/customers` | anyone | Register |
| `GET /api/customers/me` | customer | Own profile: what they registered, except the password |
| `GET /api/auth/session` | anyone | Who is signed in |
| `POST /api/auth/login` | anyone | Sign in |
| `POST /api/auth/logout` | anyone | Sign out |
| `POST /api/orders` | customer | Place an order |
| `GET /api/orders` | customer | Own orders, from the newest |
| `GET /api/orders/{id}` | customer | One of the own orders |
| `GET /api/admin/orders` | administrator | Every order with its items and customer, from the newest |
| `GET`, `POST /api/admin/catalog/categories` | administrator | List all, create |
| `PUT /api/admin/catalog/categories/{id}` | administrator | Update, show or hide |
| `GET`, `POST /api/admin/catalog/items` | administrator | List all with their variants, create |
| `PUT /api/admin/catalog/items/{id}` | administrator | Update, show or hide |
| `POST /api/admin/catalog/items/{id}/variants` | administrator | Add a variant |
| `PUT /api/admin/catalog/variants/{id}` | administrator | Update, reprice, show or hide |

There is no DELETE: setting `active` to `false` takes something off the menu. A PUT replaces every field.

## Sessions

Login takes form fields, `username` (the email) and `password`, and answers 204 with a session cookie. Everything else
uses JSON.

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
| 404 | It does not exist, or it is another customer's order |
| 409 | The name or email is taken, or a product left the menu |
| 500 | Unexpected. The details are only in the server log |
