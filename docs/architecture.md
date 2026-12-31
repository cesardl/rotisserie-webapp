# Architecture

One Spring Boot application with one PostgreSQL database. It serves the pages and the API, so there is a single thing to
build, run and secure. The code is split into modules by business capability.

```mermaid
flowchart LR
    Browser["Pages<br/>static HTML, CSS, JS"] -->|JSON over HTTP| API
    subgraph API["Spring Boot application"]
        ordering --> catalog
        ordering --> customer
        customer --> identity
    end
    API --> DB[(PostgreSQL)]
```

## Modules

| Package | Responsibility |
|---|---|
| `identity` | Accounts, roles, password hashing, login lookup, creation of the first administrator |
| `customer` | Registration, the customer's own profile, and whom to contact about an order |
| `catalog` | Categories, items and variants: the public menu (`MenuService`) and its maintenance (`CatalogAdministrationService`) |
| `ordering` | Placing orders, their amounts and each customer's history (`OrderService`), and every order for the administrator (`OrderAdministrationService`) |
| `config` | Security rules and the API description |
| `shared` | Error format and the password rule, used by several modules |

Inside a module, packages follow the layers:

- `controller`: HTTP only. Reads the request, calls one service, returns a DTO.
- `service`: business rules and transactions.
- `repository`: Spring Data interfaces.
- `model`: JPA entities, which never leave their module.
- `dto`: records that go in and out, with their validation.

### Rules between modules

- A module uses another one only through its services and DTOs, never through its repositories or entities.
- Entities refer to other modules by id. The foreign keys exist in the database.
- Dependencies go one way, as in the diagram.

Services are concrete classes, because each has a single implementation. If one ever needs a second, such as another way
to notify an order, that is the moment to extract an interface.

## Security

- `SecurityConfig` denies everything that it does not list. A new endpoint cannot become public by accident.
- There is one login for both roles. The session lives on the server and ends after 30 minutes without activity.
- `/api/admin/**` needs `ADMIN`; `/api/orders/**` and the customer's profile need `CUSTOMER`. The administrator does not
  place orders.
- Pages are public files without data. They hide what a role cannot use, but only the API decides.
- Another customer's order answers 404, the same as one that does not exist.
- Every POST and PUT carries a CSRF token.
- Passwords are stored with bcrypt. A wrong password and an unknown email get the same answer.
- The Content Security Policy only allows the application's own scripts and styles. Inline ones do not run.
- The application speaks plain HTTP. In development and in the container only this computer can reach it, and other devices
  come in over HTTPS through an Nginx gateway, kept outside this repository, whose `X-Forwarded-Proto` header it trusts.
- There is no limit on login attempts yet. Add one, in the proxy or here, before opening the site to the Internet.

## Orders and prices

1. The browser keeps the cart in `localStorage`, as variant ids and quantities.
2. It sends only those. Any price in the request is ignored.
3. `OrderService` asks the catalog for the current name and price of each variant. If any has left the menu, nothing is
   sold and the answer is 409.
4. `Order` calculates the subtotals and the total with exact decimals.
5. The order keeps a copy of the names and prices, so later changes to the menu do not alter it.

The administrator sees every order with its items and the customer's name and phone number, but cannot change it.

Orders have one status, `RECEIVED`. The next ones belong to whoever builds the kitchen's side.

## Pages

They live in `src/main/resources/static`. Each page loads one JavaScript module, and there is no build step.

| Folder | Content |
|---|---|
| `js/api/api-client.js` | The only place that calls `fetch`: CSRF, JSON and errors |
| `js/auth`, `js/catalog`, `js/cart`, `js/orders`, `js/admin` | One folder per capability |
| `js/dom.js`, `js/form.js`, `js/format.js`, `js/layout.js` | Creating elements, submitting forms, money and dates, header and footer |

`el()` in `dom.js` inserts text as text, never as HTML, so names from the database cannot run scripts.

The header greets whoever is signed in. The session only has the role and the email, because names belong to `customer`.
So the header asks for the profile of customers, and greets administrators by their email.

The colors are the sauces on the table, declared at the top of `css/styles.css`: yellow for *ají amarillo* and green for
*huacatay*.

Code, comments and documentation are in English; what users read is in Spanish.

## Tests

- `@IntegrationTest` starts the whole application with a real PostgreSQL. All these classes share it, so adding one costs
  little.
- Tables are emptied before each test. There is no surrounding transaction, because it would hide lazy loading errors.
- `RestaurantTest` goes through all the modules: the administrator changes the menu while a customer orders.
- `StaticPagesTest` follows every script, style and image of the pages, and fails if one is missing or not public.
- Page behavior in the browser has no automated tests.
