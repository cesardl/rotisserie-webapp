# Database

PostgreSQL 18. Flyway creates and changes the schema. Hibernate only validates that the entities match it, and the
application does not start when they differ.

```mermaid
erDiagram
    role ||--o{ app_user : has
    app_user ||--o| customer : "signs in as"
    customer ||--o{ orders : places
    orders ||--|{ order_item : contains
    menu_category ||--o{ menu_item : groups
    menu_item ||--o{ menu_item_variant : "is sold as"
    menu_item_variant ||--o{ order_item : "sold in"
```

## Tables

| Table | Content | Rules in the database |
|---|---|---|
| `role` | `ADMIN` and `CUSTOMER` | Unique name |
| `app_user` | Email, password hash, role, enabled | Email unique and in lowercase |
| `customer` | Names and phone of an account | One per account |
| `menu_category` | Name, description, order on the menu, active | Unique name |
| `menu_item` | A product: name, description, image address, order, active | Name unique within its category |
| `menu_item_variant` | What is sold: size or kind, and price | Name unique within its item; price above 0 |
| `orders` | Customer, status, total, dates | Total above 0 |
| `order_item` | Variant, quantity, and a copy of the names and price | Quantity above 0; subtotal = price × quantity |

- Amounts are `NUMERIC`, in soles.
- Dates are `TIMESTAMP WITH TIME ZONE`, which stores exact moments. The local database shows them in Peru time.
- The status of an order is `RECEIVED`, `PROCESSING`, `DELIVERED`, `PAID` or `REJECTED`. The code decides
  [which can follow which](architecture.md#order-statuses).
- An item is on the menu when it, its category and at least one of its variants are active.
- The menu is never deleted, only deactivated, because orders refer to it.
- `app_user` and `orders` have those names because `user` and `order` are reserved words.

## Migrations

| Script | Content |
|---|---|
| `db/migration/V1__identity_and_customer.sql` | Roles, accounts and customers |
| `db/migration/V2__catalog.sql` | Categories, items and variants |
| `db/migration/V3__ordering.sql` | Orders |
| `db/sample/R__sample_menu.sql` | Sample menu, only in development |

To change the schema:

1. Add `V4__<description>.sql`, or the next free number, in `db/migration`. Never edit one that has been released.
2. Change the entities to match.
3. Run `mvn test`. It applies all the scripts to an empty database and validates the entities.
4. Start the application, which applies the new script to your local database.

The sample menu loads only with the profile `dev`, which `mvn spring-boot:run` activates. Flyway runs it again when the
file changes. It adds what is missing and keeps what the administrator changed.

To look inside the local database:

```powershell
docker exec -it polleria-postgres psql -U polleria
```

## The old schema

The previous application had a MySQL schema, and an unfinished move to Cloud Datastore. Its data were samples, so none were
migrated. This is where each concept went:

| Before | Now |
|---|---|
| `carta` | `menu_category` |
| `variedades` | `menu_item`, with its prices in `menu_item_variant` |
| `usuario` | `app_user` for access, `customer` for the person |
| `usuario.clave`, in plain text | `app_user.password_hash` |
| `usuario.dni`, `direccion`, `telefono_fijo`, `confirmado` | Dropped: nothing in this release needs them |
| `compra` | `orders`; `fecha` and `hora` are now `created_at`, and `entregado` is `status` |
| `detalle_compra` | `order_item`; `importe` is now `subtotal` |
