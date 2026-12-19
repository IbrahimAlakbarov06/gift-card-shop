# Gift Card Shop — Saga + JWT

| Service | Port | H2 console (JDBC URL) |
|---|---|---|
| order-service | 8081 | http://localhost:8081/h2-console (`jdbc:h2:mem:orders`) |
| payment-service | 8082 | http://localhost:8082/h2-console (`jdbc:h2:mem:payments`) |
| notification-service | 8083 | http://localhost:8083/h2-console (`jdbc:h2:mem:notifications`) |

H2 login: user `sa`, empty password.

## Run

order-service and payment-service need the **same** `JWT_SECRET`, taken from the environment (it is not in Git):

```bash
export JWT_SECRET=$(openssl rand -base64 32)      # IntelliJ: Run configuration -> Environment variables

cd notification-service && mvn spring-boot:run
cd payment-service      && mvn spring-boot:run
cd order-service        && mvn spring-boot:run
```

Users: `anna / anna123` (USER), `bob / bob123` (USER), `admin / admin123` (ADMIN).

## Test cases

| Case | Request (with Anna's token) | Result |
|---|---|---|
| Happy path | `POST /api/orders {"customerEmail":"anna@mail.az","amount":50}` | COMPLETED |
| Payment declined | amount `5000` | CANCELLED, "Payment failed" |
| Code not sent | e-mail `bob@fail.test` | CANCELLED, payment REFUNDED |
| Notification down | stop notification-service, normal order | CANCELLED, payment REFUNDED |
| Timeout | amount `777` | COMPLETED, one payment (with `app.saga.retry-on-timeout=false`: CANCELLED but CHARGED, the bug of 6.1) |
| Choreography | same bodies to `POST /api/orders/choreography` | same statuses |

Everything is also in `GiftCardShop.postman_collection.json`. Run **Auth** first: the login requests store the tokens in collection variables.
