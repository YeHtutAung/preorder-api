# Preorder API

Spring Boot 3 / Java 21 multi-tenant preorder API.

## Requirements
- Java 21
- Maven 3.9+
- PostgreSQL 14+

## Configuration
The app reads configuration from `application.yml` (or env overrides).

Key settings:
- `SERVER_PORT` (defaults to 8081)
- `SPRING_DATASOURCE_URL` (e.g. `jdbc:postgresql://localhost:5432/preorder_db`)
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` (e.g. `http://localhost:9000`)
- `APP_CORS_ALLOWED_ORIGINS` (e.g. `http://localhost:3000`)
- `APP_OWNER_SUBJECTS` (comma-separated JWT subject allowlist)

Example (PowerShell):

```powershell
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/preorder_db'
$env:SPRING_DATASOURCE_USERNAME='preorder'
$env:SPRING_DATASOURCE_PASSWORD='preorder'
$env:SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI='http://localhost:9000'
$env:APP_CORS_ALLOWED_ORIGINS='http://localhost:3000'
$env:APP_OWNER_SUBJECTS='user-sub-1,user-sub-2'
```

## Run

```bash
mvn spring-boot:run
```

## Tests
Requires Docker (Testcontainers starts a PostgreSQL container).

```bash
mvn test
```

## API Docs
If `springdoc-openapi` is enabled, browse:
- http://localhost:8081/swagger-ui/index.html

## Sample Requests

Health:
```bash
curl http://localhost:8081/health
```

List products:
```bash
curl http://localhost:8081/api/t/demo-shop/products
```

Get product:
```bash
curl http://localhost:8081/api/t/demo-shop/products/vibe-coding
```

Create order (guest):
```bash
curl -X POST http://localhost:8081/api/t/demo-shop/orders \
  -H "Content-Type: application/json" \
  -d '{"productSlug":"vibe-coding","customerName":"John","customerEmail":"john@example.com"}'
```

Check order status (guest, rate-limited):
```bash
curl http://localhost:8081/api/t/demo-shop/orders/by-code/PO-ABC123XYZ0
```

Admin list orders (JWT required):
```bash
curl http://localhost:8081/api/t/demo-shop/admin/orders?page=0&size=20 \
  -H "Authorization: Bearer <token>"
```

Admin create product (JWT required):
```bash
curl -X POST http://localhost:8081/api/t/demo-shop/admin/products \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"slug":"new-product","title":"New Product","description":"Demo","priceAmount":12345,"currency":"USD","active":true}'
```

Platform list tenants (owner JWT required):
```bash
curl http://localhost:8081/api/platform/tenants \
  -H "Authorization: Bearer <token>"
```

Self-serve tenant creation (JWT required):
```bash
curl -X POST http://localhost:8081/api/tenants/self-serve \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"slug":"my-shop","name":"My Shop"}'
```
