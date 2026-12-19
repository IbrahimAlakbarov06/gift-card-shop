# ANSWERS

## Subtask 5.3

**1. Why can the notification step fail the saga here, but would only be retried in a laptop shop?**

In the gift card shop the e-mail with the code *is* the product. If the code cannot be delivered, the
customer gets nothing for the money, so the shop has to give the money back and cancel the order. In a
laptop shop the e-mail is only a confirmation. The real product (the laptop) is packed and shipped anyway.
If the confirmation fails we just send it again later, and there is no reason to refund or cancel the order.
In other words, in the gift card shop the notification is a business step that can fail. In the laptop
shop it is a step after the point of no return, which we always retry.

**2. Steps and compensations when payment-service is down**

```
T1  save order as PENDING                       OK
T2  POST /api/payments                          connection refused (ResourceAccessException)
      -> wait 1 s, POST /api/payments again     connection refused again
      -> safety refund by order id              also fails, only logged (no payment exists anyway)
C1  order.cancel("Payment failed")              order = CANCELLED
    (no C2: nothing was charged, and T3 never ran)
```

## Subtask 6.3

**Why would the retry of 6.2 be dangerous without the idempotency check of 1.3?**

A timeout does not mean that the call failed. It only means that the answer did not arrive in time. In
the 777 case payment-service has already saved the payment when order-service stops waiting. If the
second call created a new payment, the customer would be charged twice for one gift card. The check
`findByOrderId` (plus the unique constraint on `order_id`) turns the repeated call into "return the payment
that already exists". That is the only reason a retry after a timeout is safe.

## Subtask 8.4

**Anna changes `"roles":["ROLE_USER"]` to `"ROLE_ADMIN"`. Where and why is it rejected?**

A JWT is `header.payload.signature`. The signature is HMAC-SHA256 over `header.payload`, computed with
the server secret `JWT_SECRET`. When Anna edits the payload, its Base64 text changes, but the signature
stays the old one. On the next request `JwtAuthFilter` calls `JwtService.parse()`, which is
`Jwts.parser().verifyWith(key)...parseSignedClaims(token)`. jjwt computes the signature again over the
changed payload. The result does not match, so it throws a `SignatureException` (a `JwtException`). The
filter catches it and leaves the `SecurityContext` empty. The request is now anonymous, and the
`authenticationEntryPoint` answers **401**. Anna cannot create a valid new signature because she does
not know the secret. That is why the roles inside the token can be trusted at all.

**Why must the payload not contain her phone number?**

The payload is only Base64URL-encoded, not encrypted. Anyone who sees the token can read it: on
jwt.io, in browser storage, in server or proxy logs, or in a screenshot. The token is sent with every
request and to other services (payment-service). It also cannot be taken back before it expires. A token
should carry only what is needed for access decisions (`sub`, `roles`, `exp`...). Personal data stays in
the database, where access is controlled (data minimisation).

## Task 10 (bonus): orchestration vs. choreography

In the orchestrated version (`PlaceOrderSaga`), one method shows the whole flow and all the
compensations from top to bottom, so it is easy to read and debug. In the choreography version
(`ChoreographySaga` + listeners), no class knows the whole flow. Each listener only reacts to one event
and publishes the next, so steps are loosely coupled and new steps can be added without changing the
others. The cost is that the flow is spread over several classes and only visible in the logs, so with
more steps the choreography version is harder to follow and test than the orchestrator.
