# iosid-backend

Spring Boot + MySQL backend for the shared Apple ID frontend.

## Features

- JWT account/password login; first login creates the account, later logins verify the password
- Apple account list with masked emails
- AES-GCM encrypted credential storage
- 2 RMB order creation
- Payment webhook that grants 24-hour access after paid status
- Protected credential endpoint with access log records
- Startup demo Apple account seed data

## Requirements

- Java 8
- Maven 3.6+
- MySQL 8+

## Database

Create the database first:

```sql
CREATE DATABASE iosid DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Edit [application.yml](src/main/resources/application.yml) or override environment variables for production secrets:

```powershell
$env:APP_JWT_SECRET="replace-with-a-strong-32-byte-secret"
$env:APP_CREDENTIAL_SECRET="replace-with-another-strong-32-byte-secret"
```

The application uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically on startup.
For an existing database created before password login, run [db/20260517_user_password_login.sql](db/20260517_user_password_login.sql) once.

## Run

```powershell
mvn spring-boot:run
```

Default API base URL:

```text
http://localhost:8080/api
```

## Main API

Login:

```http
POST /api/auth/login
Content-Type: application/json

{"account":"user001","password":"test123456"}
```

List accounts:

```http
GET /api/apple-accounts
Authorization: Bearer <token>
```

Create order:

```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json

{"paymentChannel":"mock"}
```

Create Alipay face-to-face payment order:

```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json

{"paymentChannel":"alipay"}
```

The response contains `qrCode`; render it as a QR code on the website and let the user scan it with Alipay.

Mock payment callback:

```http
POST /api/payments/webhook
Content-Type: application/json

{"orderNo":"<orderNo>","status":"PAID","channelTradeNo":"mock-trade-no"}
```

Alipay async notify endpoint:

```http
POST /api/payments/alipay/notify
Content-Type: application/x-www-form-urlencoded
```

Configure this full public URL in Alipay Open Platform and in the admin page.

View credential:

```http
GET /api/apple-accounts/1/credential
Authorization: Bearer <token>
```

## Frontend integration notes

The frontend should replace `localStorage`-only access control with backend state:

- Store the returned `token` after `/api/auth/login`.
- Call `/api/access/current` or use the `access` object returned by `/api/apple-accounts`.
- Only call `/api/apple-accounts/{id}/credential` when copying an Apple ID or password.
- Never treat frontend payment success as final; wait for order status `PAID` or current access becoming valid.

## Admin page

Start the backend and open:

```text
http://localhost:8080/admin.html
```

Default admin password is `admin123456`. Override it before production:

```powershell
$env:APP_ADMIN_PASSWORD="replace-with-a-strong-password"
```

Use this page to set Alipay face-to-face payment configuration:

- APPID
- Application private key
- Alipay public key
- Gateway URL
- Notify URL
- RSA/RSA2 sign type
- Sandbox / production switch

Private keys are encrypted before being stored in MySQL.
