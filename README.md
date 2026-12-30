# Shopping cart and order API

A Java 21 and Spring Boot exercise using Spring MVC, JDBC and MySQL. The application is in [hclassessement2/demo](hclassessement2/demo/). It stores products, customers, cart items, orders and order lines.

## Run locally

Use JDK 21, Maven and a dedicated local MySQL database. The default JDBC URL targets `hclasess2` on port 3306. Create that database first or give the local account permission to create it.

Set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` in your shell or IDE. Override `SPRING_DATASOURCE_URL` if your database is elsewhere. Use your own local credentials.

```bash
cd hclassessement2/demo
mvn spring-boot:run
```

Spring runs [schema.sql](hclassessement2/demo/src/main/resources/schema.sql) at startup to create tables and seed products. SQL initialization is configured to continue on errors. Check the application log if the catalogue is empty.

In another terminal, try the catalogue and category endpoints.

```bash
curl http://localhost:8080/api/products
curl http://localhost:8080/api/products/categories
```

## Order flow

| Action | Endpoint |
| --- | --- |
| Register a customer | `POST /api/customers/register` |
| Add an item | `POST /api/customers/{customerId}/cart/items` |
| Inspect the cart | `GET /api/customers/{customerId}/cart` |
| Place an order | `POST /api/checkout` |
| Look up order history | `GET /api/orders?email=...` |
| Cancel an order | `POST /api/orders/{id}/cancel` |

## Backend structure

The [shop package](hclassessement2/demo/src/main/java/com/example/demo/shop/) groups the HTTP controllers, service classes, JDBC repositories and data records. Services validate customer and product changes, calculate cart totals and coordinate orders. Checkout saves the order, adjusts stock and clears the cart in one transaction. Cancellation verifies the email and order status before restoring stock.

Run `mvn clean verify` from `hclassessement2/demo` with the same environment variables and a dedicated MySQL test database. The tests run the application’s schema initialization.

The [controllers and request records](hclassessement2/demo/src/main/java/com/example/demo/shop/) define the request fields. Product writes check an `X-Admin-Key` header against a constant in the source. Keep this exercise local and use fictional customer details.
