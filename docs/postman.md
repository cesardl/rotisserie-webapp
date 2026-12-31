# Testing the API with Postman

Twenty-three requests that cover the whole API, in an order that works. [api.md](api.md) explains sessions and errors.

They use the address of the HTTPS gateway. Without it, replace `https://rotisserie.lab.cesardl.dev` with
`http://localhost:8286`.

**They write to the database of the running application, and the API has no DELETE.** The customer, orders, category and
product created here stay there. The category, product and variant are inactive, so the menu does not show them.

## The token

Every POST and PUT must repeat the value of the `XSRF-TOKEN` cookie in the header `X-XSRF-TOKEN`; without it, the answer
is 403. The server generates the token. In the browser, the JavaScript of the pages copies it into the header; in
Postman, a script does.

- Request 1 brings the first token.
- Signing in replaces the token.
- Signing out deletes it, and does not bring another. **Send request 1 before every login.**

Postman stores and sends the cookies, including the one of the session, without any setup.

## Set up the collection

The quick way is to import [rotisserie.postman_collection.json](rotisserie.postman_collection.json), which has every
request and script below:

1. In **Variables** of the collection, fill in `customerEmail` and `adminEmail`.
2. In Postman Vault, add `customerPassword` (at least 8 characters) and `adminPassword`.
3. In each folder, send the requests from top to bottom. The first one is always request 1.

To build it by hand instead:

1. Create a collection. In **Variables**, add `customerEmail`, `customerPassword` (at least 8 characters), `adminEmail`
   and `adminPassword`. Do not share or export the collection with the passwords in it.
2. In **Scripts > Post-response** of the collection, save the token after every answer:

   ```js
   pm.collectionVariables.set('xsrf', pm.cookies.get('XSRF-TOKEN') || '');
   ```

3. Import each request below and save it inside the collection. The script does not run for requests outside it.

The script only saves the token. Each POST and PUT also needs the header `X-XSRF-TOKEN` with the value `{{xsrf}}`: the
curls include it, but a request typed by hand does not.

Requests 7, 16, 19 and 21 also have a script of their own, which saves the new id for the requests after them.

## Public

### 1. Get the token (200)

Also tells who is signed in.

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/auth/session'
```

### 2. Menu categories (200)

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/catalog/categories'
```

### 3. Menu products (200)

An order uses the `id` of an element of `variants`, not the one of the product.

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/catalog/items'
```

## Customer

Send request 1, then 4 to 10. After 8, send 7 again, so that the administrator has an order to work with.

### 4. Register (201)

Once per email: the second time, the answer is 409. It does not sign in.

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/customers' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "firstName": "Ana",
    "lastName": "Prueba",
    "phoneNumber": "999 888 777",
    "email": "{{customerEmail}}",
    "password": "{{customerPassword}}"
}'
```

### 5. Sign in as the customer (204)

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/auth/login' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--data-urlencode 'username={{customerEmail}}' \
--data-urlencode 'password={{customerPassword}}'
```

### 6. My profile (200)

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/customers/me'
```

### 7. Place an order (201)

It has no prices: the server applies the current ones.

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/orders' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "items": [
        { "variantId": 1, "quantity": 2 }
    ]
}'
```

**Scripts > Post-response** of this request:

```js
pm.collectionVariables.set('orderId', pm.response.json().id);
```

### 8. Reject my order (200)

It is final, and only possible before paying.

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/orders/{{orderId}}/rejection' \
--header 'X-XSRF-TOKEN: {{xsrf}}'
```

### 9. My orders (200)

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/orders'
```

### 10. Sign out (204)

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/auth/logout' \
--header 'X-XSRF-TOKEN: {{xsrf}}'
```

## Administrator

Send request 1 again, then 11 to 23. To repeat 16 or 19, change the name: one that already exists gives 409.

### 11. Sign in as the administrator (204)

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/auth/login' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--data-urlencode 'username={{adminEmail}}' \
--data-urlencode 'password={{adminPassword}}'
```

### 12. All orders (200)

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/admin/orders'
```

### 13. Change the status of an order (200)

The one of the last request 7. After `PROCESSING` come `DELIVERED` and `PAID`, and before paying it can also be `REJECTED`.
Any other step gives 409.

```shell
curl --request PUT 'https://rotisserie.lab.cesardl.dev/api/admin/orders/{{orderId}}/status' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "status": "PROCESSING"
}'
```

### 14. Figures of the dashboard (200)

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/admin/orders/statistics'
```

### 15. All categories (200)

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/categories'
```

### 16. Create a category (201)

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/categories' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "name": "Prueba Postman",
    "description": "Solo para pruebas",
    "displayOrder": 99,
    "active": false
}'
```

**Scripts > Post-response** of this request:

```js
pm.collectionVariables.set('categoryId', pm.response.json().id);
```

### 17. Update the category (200)

A PUT replaces every field.

```shell
curl --request PUT 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/categories/{{categoryId}}' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "name": "Prueba Postman 2",
    "description": "Solo para pruebas",
    "displayOrder": 99,
    "active": false
}'
```

### 18. All products (200)

```shell
curl --request GET 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/items'
```

### 19. Create a product (201)

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/items' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "categoryId": {{categoryId}},
    "name": "Plato de prueba",
    "description": "Creado desde Postman",
    "imageUrl": null,
    "displayOrder": 99,
    "active": false
}'
```

**Scripts > Post-response** of this request:

```js
pm.collectionVariables.set('itemId', pm.response.json().id);
```

### 20. Update the product (200)

```shell
curl --request PUT 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/items/{{itemId}}' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "categoryId": {{categoryId}},
    "name": "Plato de prueba 2",
    "description": "Editado desde Postman",
    "imageUrl": null,
    "displayOrder": 99,
    "active": false
}'
```

### 21. Add a variant with its price (201)

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/items/{{itemId}}/variants' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "name": "Personal",
    "description": "Para una persona",
    "price": 15.50,
    "active": false
}'
```

**Scripts > Post-response** of this request:

```js
pm.collectionVariables.set('variantId', pm.response.json().id);
```

### 22. Update the variant (200)

```shell
curl --request PUT 'https://rotisserie.lab.cesardl.dev/api/admin/catalog/variants/{{variantId}}' \
--header 'X-XSRF-TOKEN: {{xsrf}}' \
--header 'Content-Type: application/json' \
--data '{
    "name": "Personal",
    "description": "Para una persona",
    "price": 17.90,
    "active": false
}'
```

### 23. Sign out (204)

```shell
curl --request POST 'https://rotisserie.lab.cesardl.dev/api/auth/logout' \
--header 'X-XSRF-TOKEN: {{xsrf}}'
```

## When a request fails

| Status | Usual reason |
|---|---|
| 401 | Not signed in, the session ended, or the password is wrong |
| 403 | On a POST or PUT, first check the token: send request 1 and try again. Otherwise, the account has another role |
| 409 | The name or email is taken, a product left the menu, or the order cannot take that step |
