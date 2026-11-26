# Phase 1 passenger report

`./gradlew :app:testDebugUnitTest --tests ao.ridehailing.passenger.phase1.PassengerPhase1Test` passed: 4 tests, 0 failures. The ride path in the app still uses the existing mock for requesting a ride. This report counts only what that test locks.

## Use cases covered by the test

1. A `ride.payment.cash_received` notice yields the fare string. Any other type yields nothing.
2. An invoice job in `VALIDATED` shows “Recibo validado”. Any other status, including `PENDING_SUBMISSION`, shows “Recibo pendente”. The app does not call AGT.
3. The no-show sentence is built from `pickupWaitMinutes` and `noShowMetres`. The test uses 5 and 100 only as values the backend already returned.
4. A blocked passenger sees the block, including the end instant when the backend sends one.

## MQTT

The passenger listens on `passenger/{id}/ride-status`.

```json
{"type":"ride.payment.cash_received","messageId":"m3","payload":{"rideId":"R1","driverId":"D1","passengerId":"P1","fare":"13850.00"}}
```

A ride request stays the existing `ride.request` envelope. No REST ride-request API was added.

## REST

The account fields `pickupWaitMinutes`, `noShowMetres`, `blocked`, and `blockedUntil` come from the backend. The passenger client does not call them yet.

## Not done

- PR-53 to PR-57 are on the home row (Corrida, Entrega, Encomenda, Mercado) and the catalogue screen: search, masked chat, delivery state, and merchant rating. The same rules are on `GET /v1/catalogue` and the listing, order, chat, and rating endpoints. Other PR and PUC items are not all implemented.
- The request screen switches only between cash and Multicaixa reference. Card and wallet are not offered there. The Multicaixa reference flow itself was not built.
- The receipt address is `receiptBaseUrl` from the account payload. The dev and test value is `http://localhost:8083`. The receipt text still follows the invoice job status. No new receipt path was invented.
- Address geocoding is not built. The real AGT client is not called. The voice connection of a call is not built.
- Nothing has been run on a phone. The commands are in `docs/phase1-smoke-test.md`.
