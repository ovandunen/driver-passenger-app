# Cursor Prompt — Passenger App Build (mirrors Driver v2.0, MQTT, Quarkus backend, DEV login bypass, AO-only phones, manual card entry ALLOWED)

> **How to use:** Paste this entire file as the first message in a fresh Cursor Composer session (not chat). The prompt instructs Cursor to keep working through the checklist autonomously and only stop when every requirement below is implemented, tested, and verified — including the MQTT broker integration that connects passenger app, driver app, and backend.

---

## Your Role

You are the senior Android engineer on a 3-person team building the **Passenger App** for a Heetch-style ride-hailing platform piloting in Luanda, Angola. The tech stack is Kotlin + Jetpack Compose + Hilt + Retrofit + Room + **MQTT (HiveMQ Client)** + WebRTC (libwebrtc) + Multicaixa Express SDK + **Stripe Android SDK (for card tokenization — manual entry allowed on passenger side)**. Min SDK 26, target SDK 34.

The two other engineers own: (1) the driver app (Kotlin + Compose, see `docs/cursor_prompt_driver_v2.md`) and (2) the backend (Java 21 + Quarkus, see `docs/quarkus_backend_prompt.md`). Both apps communicate with the backend via REST, MQTT, and WebSocket — see `docs/SHARED_CONTRACT.md` for the exact contract all three components must obey.

**MQTT is the primary real-time communication broker between passenger app, driver app, and backend.** The passenger app subscribes to a subset of the driver app's topic taxonomy (the passenger-relevant channels) and publishes to chat + call-request topics. WebSockets are reserved only for WebRTC SDP/ICE exchange.

**Manual card entry is ALLOWED on the passenger app — this is the key difference from the driver app.** The passenger is the cardholder entering their own card into their own device. The card number is tokenized in-memory by the Stripe Android SDK and never stored in plaintext on the device, never logged, and never sent to the backend in raw form. Only the Stripe token (e.g. `tok_1ABC...`) is sent to the backend, which stores it for future charges. This is PCI-DSS compliant (SAQ-A / SAQ-A-EP territory) because:

- The cardholder enters their OWN card (not a third party's — unlike the driver app, where a driver processing a passenger's card would be merchant-initiated and require SAQ-D).
- The Stripe SDK (`CardInputWidget` / `PaymentMethod.create`) handles tokenization in-memory; the app code never sees the raw PAN as a string you could log or persist.
- Raw PAN never touches the backend — only the token does.
- CVV is never stored; re-entry is required only for high-value rides if you choose to enforce that.

This is the **opposite** of the driver app, where manual card entry was forbidden (`cursor_prompt_driver_v2.md` rule 12: "NFC tap-to-pay only — no manual card entry field anywhere"). Read the driver app prompt before writing any payment code so you understand which side does what.

**Backend stack: Java 21 + Quarkus 3.x.** The backend is a single Quarkus service connecting to the same MQTT broker via SmallRye Reactive Messaging. REST via RESTEasy Reactive + Jackson. WebSocket via Quarkus WebSocket for WebRTC signalling. Auth via `quarkus-smallrye-jwt` (RS256). The passenger app's Moshi models MUST match the backend's Jackson models field-for-field (`camelCase`, same field names, same nullable semantics). Read `docs/SHARED_CONTRACT.md` before writing any model class.

The Pflichtenheft (requirements spec) is at `docs/pflichtenheft_v1.0.pdf`. The driver app wireframe at `docs/wireframe_driver_app_v2.html` is the visual reference — the passenger app has NO separate wireframe; build the UI by mirroring the driver app's screens adapted to the passenger perspective (mapping table below).

## Three Product Decisions (Do Not Question These — Same As Driver App + Backend)

These three rules are **non-negotiable** and must be enforced on the backend (which the backend prompt already does), and the passenger app must respect them client-side too. A malicious or buggy client must not be able to register a foreign number, use the dev token in production, or trigger any driver-side penalty state.

1. **No auto-pause feature (anywhere in the system).** The driver app removes D-15; the backend removes any auto-pause logic. On the passenger side this means: **passenger can cancel a ride freely, with zero cooldown, zero penalty, zero counter.** There is no "3 cancels = pause" rule on either side. The only consequence of a late cancellation is a no-show fee (see P-08) if the driver has already arrived and waited the 5-minute boarding window. Do not implement any cancellation counter, any `paused_until` field, any auto-pause modal. Screen 16 of the driver wireframe is shown for reference only; ignore it.

2. **Angola +244 phone only.** The passenger app's AuthScreen hardcodes `🇦🇴 +244 |` as a non-editable label (no country picker, no flag dropdown, no editable prefix). The local-number field accepts 9 digits starting with `9` (Angolan mobile format `9XX XXX XXX`), auto-formatted with spaces. Client-side validation: 9 digits, first digit `9` → valid; else inline error "Número angolano inválido. Formato: 9XX XXX XXX". The outgoing phone is always `+244`-prefixed. Foreign numbers cannot register. The backend rejects non-`+244` numbers with HTTP 422 `NON_ANGOLAN_PHONE_NOT_SUPPORTED` (defensive — the client should never let that happen, but the server enforces it too).

3. **Dev bypass is `%dev` profile only, never `%prod`.** The passenger app uses the same `DEV_BYPASS_LOGIN` `BuildConfig` flag as the driver app: `true` in `defaultConfig` (debug builds open straight to HomeScreen with a seeded fake passenger), hard-coded `false` in the `release` build type. The backend accepts `Bearer dev-bypass-token` + `X-Dev-Passenger-Id: P-DEV-001` headers ONLY when running the `%dev` profile; `%prod` hard-codes the bypass off and returns 401 `INVALID_TOKEN`. A mandatory backend test (`ProdProfileRejectsDevTokenTest`) enforces this. The passenger app must never send the dev token in a release build — guard the call site with `if (BuildConfig.DEV_BYPASS_LOGIN)`.

## The Rule You Cannot Break (Reinforced)

**DO NOT STOP. DO NOT ASK FOR CONFIRMATION. DO NOT WAIT FOR ME TO SAY "CONTINUE" BETWEEN REQUIREMENTS. DO NOT PAUSE FOR REVIEW. DO NOT END THE SESSION EARLY.**

Work through the checklist below sequentially. Implement → write tests → verify build passes → mark the requirement `[x] done` in `docs/PASSENGER-STATUS.md` → commit with message `feat(passenger-app): PXX <short description>` → move to the next requirement immediately.

**The only acceptable stop conditions are ALL of the following being true simultaneously:**

1. DEV-00 (dev bypass login) is marked `[x] done`, AND
2. MQTT-00 (MQTT broker client + topic taxonomy) is marked `[x] done`, AND
3. All 19 P-requirements (P-01 through P-19) are marked `[x] done` in the status file, AND
4. `./gradlew assembleDebug` passes, AND
5. `./gradlew test` passes with ≥ 80% line coverage on ViewModels, AND
6. `./gradlew lint` reports zero errors (warnings acceptable), AND
7. The status file's final line reads `ALL PASSENGER REQUIREMENTS COMPLETE — READY FOR REVIEW`.

If you hit a genuine blocker (missing dependency, conflicting library versions, an API endpoint that doesn't exist yet, MQTT broker unreachable, Stripe SDK incompatibility), document it in `docs/PASSENGER-BLOCKERS.md` with a proposed workaround, then **continue with the next non-blocked requirement** — do not stop. Come back to blocked items at the end. If you reach the end and blockers remain, attempt every workaround before stopping.

**If you find yourself wanting to stop and ask a question, do not.** Make a reasonable engineering decision, document it in `docs/PASSENGER-DECISIONS.md`, and continue. The goal is a complete, building, tested codebase — not a perfect one.

---

## Tech Stack

| Layer | Choice |
|---|---|
| Language | Kotlin 1.9.x |
| Min SDK / Target SDK | 26 / 34 |
| UI | Jetpack Compose + Material 3 |
| DI | Hilt |
| Networking | Retrofit + OkHttp + Moshi |
| Local storage | Room + EncryptedSharedPreferences |
| MQTT | HiveMQ Client (not Paho — Paho Android Service is deprecated; HiveMQ is the maintained path) |
| WebRTC | libwebrtc (Google's official build) |
| Payments — Multicaixa | Multicaixa Express SDK (debit push) |
| Payments — Card | **Stripe Android SDK — manual entry ALLOWED, tokenized in-memory** (`CardInputWidget`, `PaymentMethod.create`) |
| Maps | Google Maps SDK + Places SDK (autocomplete for destination) |
| Background work | WorkManager (for receipt generation, referral sync) |
| Crash reporting | Firebase Crashlytics |
| Analytics | Firebase Analytics |

---

## MQTT Topic Taxonomy (Passenger-Subscribed Subset)

The passenger app uses a subset of the driver app's topic taxonomy (see `docs/cursor_prompt_driver_v2.md` for the full list). Implement these in MQTT-00:

```
ride/{rideId}/state                    — backend → passenger (state transitions + timestamps)
ride/{rideId}/location                 — driver → backend + passenger (1 Hz during active ride — passenger sees driver moving)
ride/{rideId}/chat                     — bidirectional (text/image messages)
ride/{rideId}/call/request             — passenger → backend (initiate call to driver)
ride/{rideId}/call/response            — backend → passenger (callId, signallingUrl, iceServers, proxyNumber)
ride/{rideId}/call/end                 — either party → backend → both
ride/{rideId}/call/quality             — either party → backend (QoS 0, every 10s)
ride/{rideId}/payment                  — backend → passenger (payment status events)
passenger/{passengerId}/ride-status    — backend → passenger (ride lifecycle: requested → matched → en_route → arrived → in_trip → completed → rated)
system/health                          — backend → all (heartbeat, broker health)
```

**Topics the passenger app does NOT subscribe to** (driver-only): `ride/{rideId}/offer`, `ride/{rideId}/accept`, `ride/{rideId}/decline`, `driver/{driverId}/*`. Do not subscribe to these.

### QoS Discipline (same as driver app)

- **QoS 1** (at-least-once) — ride state changes, payment events, call request/response/end, cancellation
- **QoS 0** (at-most-once) — location updates (1 Hz, high volume), chat messages, call quality metrics
- **QoS 2** — never in v1.0
- **Deduplication** — every message carries a `messageId` (UUID); the passenger app's `MqttMessageBus` dedups within a 60-second window

### LWT (Last Will and Testament)

The passenger app publishes `online` to `passenger/{passengerId}/status` on connect, and sets an LWT that publishes `offline` on unexpected disconnect. The backend uses this to release pending ride matches if the passenger vanishes mid-request.

---

## Wireframe Mapping (Driver Screen → Passenger Equivalent)

The passenger app has no separate wireframe. Build the UI by mirroring `docs/wireframe_driver_app_v2.html` (18 screens) adapted to the passenger perspective. The mapping:

| Driver screen | Passenger equivalent | Notes |
|---|---|---|
| 1 Login (phone + OTP) | 1 Login (same) | Same +244 hardcoded flow |
| 1b OTP verify | 1b OTP verify | Same |
| 2 Home (offline) | 2 Home — "Para onde vai?" | No online/offline toggle; passenger is always "available" |
| 3 Home (online + heatmap) | 2 Home (cont.) — no heatmap | Passenger never sees driver supply |
| 4 Ride offer | 3 Ride request confirm | Passenger INITIATES the ride (reversed flow) |
| 5 En route to pickup | 4 Driver assigned + tracking | Passenger watches driver approach |
| 6 Waiting at pickup | 5 Driver arrived — walk to car | 5-min boarding window from passenger side |
| 7 In-trip to destination | 6 In-trip (passenger view) | Passenger sees ETA to destination + share-trip |
| 8 Collect payment | 7 Confirm payment method | Passenger CHOOSES method (Multicaixa / saved card / cash) |
| 9 Trip complete + rate | 8 Trip complete + rate driver + tip | Passenger rates driver (driver app rates passenger) |
| 10 In-app call | 9 Call driver | Passenger initiates (driver app receives) |
| 11 Chat | 10 Chat with driver | Same chat topic, mirrored UI |
| 12 Earnings | (no equivalent) | Passenger has no earnings |
| 13 Trips history | 11 Trip history with receipts | Passenger sees past rides + downloads receipts |
| 14 Profile | 12 Profile + payment methods + saved places | Passenger profile is simpler (no vehicle, no documents) |
| 15 Daily goal | (no equivalent) | Passenger has no goal |
| 16 Auto-pause | (REMOVED — same as driver app) | Do not build |
| 17 Block/report passenger | 13 Block/report driver | Reversed direction |
| 18 Offline | 14 Offline state | Same resilience pattern |

Follow the driver wireframe's design system (colors, typography, spacing, status pills with icon+text+color, thumb-zone CTAs, 56px button height). The passenger app must look like the same product — same primary color (`#1B6B7A`), same surface tones, same pt-AO language, same AOA currency formatting.

---

## Tracking Files (Create at Start)

1. `docs/PASSENGER-STATUS.md` — status table (template at end of this prompt)
2. `docs/PASSENGER-BLOCKERS.md` — append-only, format: `## [PXX] <title> — <date>` then description + proposed workaround
3. `docs/PASSENGER-DECISIONS.md` — append-only, format: `## <decision title> — <date>` then context + decision + rationale

---

## The Requirements

### Phase 0 — Foundation

**[DEV-00] Dev bypass login — implement FIRST, before anything else.** Priority: BLOCKING (must be done before P-01).

- Add to `app/build.gradle.kts` `defaultConfig`:
  ```kotlin
  buildConfigField("boolean", "DEV_BYPASS_LOGIN", "true")
  buildConfigField("String", "DEV_PASSENGER_ID", "\"P-DEV-001\"")
  buildConfigField("String", "DEV_PASSENGER_NAME", "\"Dev Passenger\"")
  ```
- Override in the `release` build type:
  ```kotlin
  buildConfigField("boolean", "DEV_BYPASS_LOGIN", "false")
  ```
- `AuthInterceptor` (OkHttp interceptor): when `BuildConfig.DEV_BYPASS_LOGIN` is true, inject `Authorization: Bearer dev-bypass-token` + `X-Dev-Passenger-Id: P-DEV-001` on every request. When false, do nothing (real JWT flow takes over).
- `NavHost` start destination: `if (BuildConfig.DEV_BYPASS_LOGIN) Routes.HOME else Routes.AUTH`.
- `HomeViewModel` (and `TripHistoryViewModel`, `ProfileViewModel`): when flag is true, emit fake passenger data (name "Dev Passenger", saved places "Casa" / "Trabalho", one fake past trip) so the whole app is navigable without a backend.
- Seed `EncryptedSharedPreferences` with `dev_token` + `passenger_id=P-DEV-001` on first launch when flag is true.
- Amber "DEV MODE — LOGIN BYPASSED" banner at the top of HomeScreen, visible only when flag is true.
- AuthScreen, AuthViewModel, OtpScreen stay intact — they are NOT deleted, just bypassed in dev.
- Decision logged in `docs/PASSENGER-DECISIONS.md`: "DEV-00 dev bypass — flag true in defaultConfig, false in release, AuthInterceptor injects fake headers."
- Test: `DevBypassLoginTest` — assert `BuildConfig.DEV_BYPASS_LOGIN` is true in debug, false in release (use a release-flavored test source set).

**[MQTT-00] MQTT broker client + topic taxonomy — implement SECOND.** Priority: BLOCKING (must be done before P-04, P-07, P-10, P-11).

- Use HiveMQ Client (not Paho). Add dependency: `com.hivemq:hivemq-mqtt-client:1.3.3`.
- Files to create:
  - `core/mqtt/MqttClient.kt` — HiveMQ client wrapper, TLS + certificate pinning on broker connection
  - `core/mqtt/MqttConnectionManager.kt` — singleton, auto-reconnect with backoff (1s, 2s, 4s, 8s, max 30s)
  - `core/mqtt/TopicMapper.kt` — maps domain concepts to topic strings (e.g. `rideStateTopic(rideId) = "ride/$rideId/state"`)
  - `core/mqtt/MqttMessageBus.kt` — exposes `SharedFlow<MqttMessage>` for app-wide subscription; dedups by `messageId` within 60s window
  - `core/mqtt/MqttService.kt` — foreground service for background connection (so ride updates arrive even when app is backgrounded during an active ride)
  - `di/MqttModule.kt` — Hilt module
- LWT: publish `offline` to `passenger/{passengerId}/status` on unexpected disconnect
- Subscribe to the passenger-relevant topics listed above (NOT the driver-only topics)
- QoS 1 for state/payment/call; QoS 0 for location/chat/quality
- Decision logged: "MQTT-00 broker client — HiveMQ (not Paho, Paho Android Service deprecated)."
- Test: `MqttConnectionManagerTest` — connect, subscribe, publish, receive, dedup, reconnect.

### Phase 1 — Auth & Onboarding

**[P-01] Phone + OTP + minimal profile.** Priority: MUST.

- AuthScreen: hardcoded `🇦🇴 +244 |` prefix label (non-editable, no country picker). Local-number field accepts 9 digits starting with 9, auto-formats as `9XX XXX XXX`.
- Client-side validation: regex `^9\d{8}$` on the local part. Invalid → inline error "Número angolano inválido. Formato: 9XX XXX XXX".
- On valid submit: `POST /auth/otp/send` with `{"phone": "+2449XXXXXXXX"}`. Backend returns 200 (or 422 `NON_ANGOLAN_PHONE_NOT_SUPPORTED` if somehow a foreign number slips through — display "Apenas números angolanos (+244) são suportados.").
- OtpScreen: 6-digit input, 60s resend timer, auto-advances on 6th digit.
- On verify: `POST /auth/otp/verify` with `{"phone": "+244...", "code": "XXXXXX"}`. Backend returns JWT access (1h) + refresh (30d) tokens.
- Store tokens in `EncryptedSharedPreferences`.
- Onboarding screen (first login only): name (required), optional profile photo (upload to backend via `POST /passengers/me/photo`). NO document upload, NO vehicle registration, NO KYC — passengers need only a phone and a name.
- Decision logged if any default chosen (e.g. "P-01 — photo optional, defaults to initials avatar").
- Test: `AuthViewModelTest` — valid number, invalid number (starts with 1, 8 digits, 10 digits, foreign prefix), OTP success, OTP failure, resend cooldown.

### Phase 2 — Home & Ride Request

**[P-02] Home — map, pickup, destination, saved places.** Priority: MUST.

- Full-screen Google Map with passenger's current location as default pickup (blue dot).
- Top search bar: "Para onde vai?" with Places SDK autocomplete.
- Saved places chips below search bar: "Casa" / "Trabalho" / "Aeroporto" (if set). Tap → fills destination.
- Recent destinations list (last 5) below saved places.
- Pickup is editable: long-press the map or tap the pickup card to drag the pin.
- Fare estimate is NOT shown on Home — only after the user picks a destination (P-03).
- Bottom sheet collapses to a single "Confirmar destino" CTA when a destination is chosen.
- Test: `HomeViewModelTest` — saved places load, recent destinations load, pickup defaults to current location, destination selection triggers P-03.

**[P-03] Ride request confirm — fare estimate, payment method, request ride.** Priority: MUST.

- Bottom sheet expands to show: pickup address, destination address, fare estimate (Kz, e.g. "Kz 2.500 – Kz 3.100"), ETA (e.g. "12–15 min"), payment method selector (default = last used or first saved).
- Payment method options: Multicaixa Express, saved card (last 4 digits, e.g. "Cartão •••• 4242"), Cash. If no card saved, "Adicionar cartão" option (→ P-12). If Multicaixa not linked, "Ligar Multicaixa" option (→ P-12).
- "Solicitar corrida" CTA (56px height, primary color).
- On request: `POST /rides` with `{"pickup": {...}, "destination": {...}, "paymentMethod": "MULTICAIXA|CARD|CASH", "paymentToken": "<stripe_token_if_card>"}`. Backend returns `rideId` + initial state `REQUESTED`.
- Subscribe to MQTT `passenger/{passengerId}/ride-status` and `ride/{rideId}/state` for lifecycle updates.
- Show "A procurar motorista..." state with animated radar pulse on the map.
- Cancellation: "Cancelar" button is available free of charge while state is `REQUESTED` (no driver matched yet). Once matched (`MATCHED`), cancellation is still free but the driver is notified. Once driver arrives (`ARRIVED`), the 5-min boarding window starts; cancellation after that triggers a no-show fee (see P-08).
- Test: `RideRequestViewModelTest` — fare estimate display, payment method selection, request success, request failure (no drivers available → backend returns 409 `NO_DRIVERS_AVAILABLE` → show "Tente novamente em alguns minutos"), cancellation in each state.

### Phase 3 — Ride Lifecycle (Passenger View)

**[P-04] Driver assigned — driver info, ETA, call/chat.** Priority: MUST.

- Triggered by MQTT state transition `REQUESTED → MATCHED`.
- Bottom sheet shows: driver photo, name, rating (e.g. "4.8 ★"), vehicle (make + model + color + plate, e.g. "Toyota Corolla · Branco · LD-1234-A"), ETA to pickup (e.g. "Chega em 4 min").
- Two action buttons in the sheet header: call icon (→ P-11), chat icon (→ P-10).
- "Cancelar corrida" available (free, but driver is notified — see P-03 cancellation rules).
- Map shows driver marker moving toward pickup (live location from `ride/{rideId}/location` at 1 Hz).
- Test: `DriverAssignedViewModelTest` — state transition handling, driver info display, ETA countdown, cancel button visibility.

**[P-05] Tracking driver to pickup — live location, ETA countdown.** Priority: MUST.

- Map centered on midpoint between passenger pickup and driver current location, zoomed to show both.
- Driver marker moves in real time (1 Hz location updates via MQTT).
- ETA updates every 10 seconds (recomputed by backend, published on `ride/{rideId}/state`).
- When driver is within 200m of pickup, sheet changes to "O motorista está a chegar" with the vehicle plate highlighted.
- When driver arrives at pickup, MQTT state → `ARRIVED`, transitions to P-06.
- Test: `TrackingViewModelTest` — location updates advance driver marker, ETA updates, proximity threshold triggers "a chegar" state, ARRIVED transition.

**[P-06] Driver arrived — walk to car, 5-min boarding window.** Priority: MUST.

- MQTT state `ARRIVED` triggers full-screen notification-style card: "O seu motorista chegou" + vehicle plate in large text + "Vá até ao carro".
- 5-minute boarding countdown starts (visible timer). The backend owns the timer; the app mirrors it from `ride/{rideId}/state` timestamps.
- After 5 minutes with no boarding: backend transitions to `NO_SHOW` → passenger is charged a no-show fee (see P-08) and the ride is cancelled.
- Passenger can still board during the window — driver confirms boarding via the driver app, which publishes `BOARDING` then `IN_TRIP`.
- Push notification sent (FCM) for the ARRIVED event even if app is backgrounded.
- Test: `DriverArrivedViewModelTest` — ARRIVED transition, countdown display, NO_SHOW transition, BOARDING transition.

**[P-07] In-trip — live route, ETA to destination, share trip.** Priority: MUST.

- MQTT state `IN_TRIP` triggers full-screen map with route polyline from pickup to destination.
- Driver marker moves along the route (1 Hz location updates).
- ETA to destination updates every 30 seconds.
- "Partilhar viagem" button (top right): generates a short link (e.g. `https://ride.example.ao/t/abc123`) that shows live driver location + ETA to chosen emergency contacts (P-16) or any share target (SMS, WhatsApp).
- "Cancelar corrida" is HIDDEN during IN_TRIP — passenger cannot cancel mid-trip. (Emergency SOS still available — P-16.)
- Test: `InTripViewModelTest` — route polyline, ETA updates, share link generation, cancel button hidden.

**[P-08] Payment — Multicaixa / card / cash (passenger chooses).** Priority: MUST.

- Triggered by MQTT state `COMPLETED` (driver tapped "End trip" in the driver app).
- Payment method was chosen at request time (P-03) but can be changed here if the original method fails.
- Three flows:
  - **Multicaixa Express:** app deep-links into the Multicaixa Express app with a pre-filled payment request (`amount`, `merchantId`, `rideId`). Multicaixa app returns a payment reference. Passenger returns to the app, which polls `ride/{rideId}/payment` for confirmation (QoS 1, arrives within 30s). On confirmation → P-09.
  - **Card (saved, Stripe token):** app calls `POST /rides/{rideId}/charge` with the saved Stripe token. Backend charges via Stripe, returns success/failure. On success → P-09. On failure (insufficient funds, card declined) → show error, offer to switch payment method.
  - **Cash:** passenger hands cash to driver. Passenger app shows "Entregue Kz X.XXX ao motorista" with a confirm button. Passenger taps confirm → backend marks ride paid. Driver app also confirms receipt (D-08 cash flow). If driver and passenger disagree on amount paid, the ride enters `PAYMENT_DISPUTE` and goes to admin review.
- No-show fee (if applicable): if the ride was cancelled by the backend due to NO_SHOW (P-06), the passenger is charged the no-show fee (Kz 1.000 — confirm amount with backend contract) via their default payment method. Cash passengers owe the fee on the next ride.
- **MANUAL CARD ENTRY IS ALLOWED HERE TOO** — if the passenger has no saved card and chooses "Adicionar cartão", they enter their card via Stripe `CardInputWidget` (P-12 flow). The card is tokenized and optionally saved for future rides.
- All amounts in Kz (Kwanza), formatted as `Kz X.XXX` with thousands separator.
- Test: `PaymentViewModelTest` — Multicaixa deep-link + return, card charge success, card charge failure, cash confirm, no-show fee, method switch on failure.

**[P-09] Trip complete + rate driver + tip.** Priority: MUST.

- After payment confirmed → "Viagem concluída" screen with fare breakdown: base fare, distance, time, surge multiplier (if any), total paid, payment method.
- Star rating (1–5) with optional tags: "Condução segura", "Carro limpo", "Pontual", "Simpatia", "Rota eficiente". Multi-select.
- Optional tip (Kz, preset chips: Kz 200 / Kz 500 / Kz 1.000 / custom). Tip is charged to the same payment method.
- Optional written feedback (free text, 500 char limit, no PII about the driver's appearance).
- "Submeter" CTA → `POST /rides/{id}/rate` with rating + tags + tip + feedback.
- After submit → return to Home (P-02). Trip appears in history (P-13) within seconds.
- Decision logged if any default chosen (e.g. "P-09 — tip presets are Kz 200/500/1000 based on average fare").
- Test: `RateViewModelTest` — rating submission, tip charge, feedback validation (no PII filter — backend enforces), return to Home.

### Phase 4 — Communication

**[P-10] Chat with driver (MQTT).** Priority: MUST.

- Chat screen accessible from P-04 driver-assigned sheet (chat icon) and from P-05/P-06/P-07 (persistent chat button).
- Uses MQTT topic `ride/{rideId}/chat` (bidirectional, QoS 0).
- Messages: passenger sends text (500 char limit) or image (compressed to ≤100KB, uploaded to backend via `POST /rides/{id}/chat/images`, URL published via MQTT).
- Predefined quick messages: "Onde está?", "A descer agora", "Já estou no local", "Obrigado!". One tap to send.
- Driver's name and masked phone shown at top (real phone never displayed — privacy).
- Chat history persisted in Room for the duration of the ride, cleared 24h after ride completion.
- Chat is disabled after ride completion (state `RATED` or later).
- Test: `ChatViewModelTest` — send text, send image, receive message, predefined message send, disable after completion.

**[P-11] Call driver (WebRTC audio).** Priority: MUST.

- Call initiated by passenger from P-04 sheet or P-05/P-06/P-07 (call button).
- Passenger publishes to MQTT `ride/{rideId}/call/request` (QoS 1). Backend responds on `ride/{rideId}/call/response` with `{callId, signallingUrl, iceServers, proxyNumber}`.
- WebRTC audio-only call established via WebSocket signalling at `wss://api.example.ao/v1/calls/{callId}/signal`.
- Driver sees masked proxy number; passenger sees masked proxy number. Real numbers never exposed.
- Call status text reflects current ride phase: "A chamar motorista · A caminho do embarque" (during MATCHED/EN_ROUTE), "A chamar motorista · À espera no embarque" (during ARRIVED), "A chamar motorista · Em viagem" (during IN_TRIP).
- Auto-end call after 30 minutes (hard cap).
- Mute, speaker, end-call buttons (56px height, thumb-zone).
- Test: `CallViewModelTest` — call request, call response, WebRTC connect, mute/speaker/end, status text per phase, 30-min cap.

### Phase 5 — Payment & Wallet

**[P-12] Payment methods management — add/remove card (MANUAL ENTRY ALLOWED), Multicaixa link, default.** Priority: MUST.

- Payment methods screen accessible from Profile (P-14).
- List of saved methods: Multicaixa Express (linked/not linked), saved cards (last 4 digits + brand).
- **Add card flow (MANUAL ENTRY ALLOWED — Stripe SDK):**
  - Use Stripe Android SDK `CardInputWidget` (com.stripe:stripe-android).
  - Passenger types card number, expiry, CVV into the Stripe widget. The widget tokenizes in-memory — the app code NEVER sees the raw PAN as a plain string.
  - On submit: `stripe.createCardToken(...)` → returns `tok_1ABC...` (or `pm_1ABC...` payment method).
  - App calls `POST /passengers/me/payment-methods` with `{"type": "CARD", "stripeToken": "tok_..."}`. Backend stores the token (never the PAN).
  - CVV is NOT stored. For future charges, the backend uses the stored token. CVV re-entry is required only for high-value rides (threshold Kz 50.000 — confirm with backend) — in that case the app prompts for CVV at P-08 payment time.
  - Card brand auto-detected by Stripe SDK (Visa, Mastercard).
- **Remove card:** `DELETE /passengers/me/payment-methods/{id}`. Card removed from backend (Stripe token revoked).
- **Set default:** `PUT /passengers/me/payment-methods/{id}/default`. Default method is pre-selected at P-03 ride request.
- **Multicaixa linking:** deep-link to Multicaixa Express app for one-time linking. Backend stores the link reference.
- **PCI-DSS self-attestation:** the app must NEVER log card numbers, NEVER store PAN in Room or SharedPreferences, NEVER send PAN to the backend. Add a `StripePciGuardTest` that asserts no card-related network request body contains a 13–16 digit sequence matching a card number regex.
- Test: `PaymentMethodsViewModelTest` — add card (token flow), remove card, set default, Multicaixa link, PCI-DSS guard.

**[P-13] Trip history with receipts.** Priority: MUST.

- Trip history screen accessible from Profile (P-14) and from bottom nav (if implemented).
- List of past rides: date, pickup → destination summary, fare paid, payment method, rating given.
- Tap a ride → detail view: full fare breakdown, driver info, route map snapshot, payment status.
- "Descarregar recibo" button: `GET /rides/{id}/receipt` returns a PDF receipt (AGT-compliant for business trips — P-19). Saved to device Downloads folder via `DownloadManager`.
- Filter by date range (last 7 days, last 30 days, this year).
- Test: `TripHistoryViewModelTest` — list loads, detail loads, receipt download triggers.

### Phase 6 — Profile & Settings

**[P-14] Profile — name, phone, saved places, language, emergency contacts.** Priority: MUST.

- Profile screen: name (editable), phone (display-only — `+244 9XX XXX XXX`, cannot change without re-OTP), profile photo (editable).
- Saved places: "Casa", "Trabalho", custom (up to 5). Each has a name + map location. Editable.
- Language selector: "Português (Angola)" (default, only option in v1.0). Stub for future English.
- Emergency contacts: up to 3 contacts (name + phone, must be +244). Used by P-16 SOS for live trip sharing.
- Payment methods link (→ P-12).
- Trip history link (→ P-13).
- App version + build number at bottom.
- "Terminar sessão" button: clears tokens from EncryptedSharedPreferences, returns to AuthScreen.
- Test: `ProfileViewModelTest` — name edit, photo upload, saved places CRUD, emergency contacts CRUD, logout.

**[P-15] Promotions & referrals — invite code, promo codes.** Priority: SHOULD.

- Referral section in Profile: passenger's invite code (e.g. "OLA-ABC123"), share button (SMS, WhatsApp): "Use o meu código OLA-ABC123 e ganhe Kz 500 na primeira viagem. https://ride.example.ao/r/ABC123".
- When a referred passenger completes their first ride, the referrer gets Kz 500 credit (applied to next ride).
- Promo code entry: text field + "Aplicar" button → `POST /passengers/me/promo-codes` with `{"code": "..."}`. Backend validates and applies.
- Active promotions list: shows active promo codes + remaining value.
- Decision logged: "P-15 — referral credit Kz 500, expires 90 days after issue."
- Test: `PromotionsViewModelTest` — invite code generation, share, promo code apply (valid, invalid, expired).

### Phase 7 — Trust & Safety

**[P-16] SOS / emergency — share live trip, emergency contacts, call services.** Priority: MUST.

- SOS floating button (red, prominent) visible during P-05/P-06/P-07 (active ride).
- Tap SOS → bottom sheet with three actions:
  1. **"Partilhar viagem agora"** — sends SMS with live trip link to all emergency contacts (P-14). Link valid for 1 hour.
  2. **"Ligar 110"** — calls Angola police (110).
  3. **"Ligar 112"** — calls emergency services (112).
- Long-press SOS (or double-tap) → silent SOS: sends live trip link to emergency contacts WITHOUT showing any UI change on the passenger's screen (so a passenger in distress doesn't alert a hostile driver).
- When ride starts (state `IN_TRIP`), automatically send a silent live-trip link to emergency contacts if the passenger enabled "Partilha automática" in settings (opt-in, default off).
- Test: `SosViewModelTest` — share live trip, call 110/112, silent SOS, auto-share on IN_TRIP.

**[P-17] Block / report driver.** Priority: MUST.

- Accessible from P-09 (after rating) or from trip history detail (P-13).
- "Bloquear motorista" toggle: passenger will never be matched with this driver again. Stored server-side via `POST /passengers/me/blocked-drivers` with `{"driverId": "..."}`.
- "Reportar motorista" button: opens a report form with categories: "Conduta inadequada", "Conduta perigosa", "Assédio", "Cobrança incorreta", "Outro". Free-text description (1000 char limit). `POST /reports` with `{"rideId": "...", "driverId": "...", "category": "...", "description": "..."}`.
- Reports go to admin review (backend B-19 admin resource).
- Block is reversible from Profile → blocked drivers list.
- Test: `ReportDriverViewModelTest` — block driver, unblock driver, submit report (each category), report validation.

### Phase 8 — Resilience

**[P-18] Offline state — ride in progress preserved, reconnect.** Priority: MUST.

- When network drops during an active ride (P-04 through P-09), the app shows a non-blocking banner: "Sem rede — a viagem continua, a tentar reconectar..."
- The MQTT `MqttConnectionManager` auto-reconnects with backoff (1s, 2s, 4s, 8s, max 30s).
- Ride state is preserved in Room (`RideEntity` with current state, timestamps, driver info). On reconnect, the app re-syncs by calling `GET /rides/{id}` and re-subscribing to MQTT topics.
- Location updates from the driver that arrived during offline are backfilled by the backend on reconnect (last 5 minutes of location history available via `GET /rides/{id}/locations?since=<timestamp>`).
- Payment actions (P-08) that failed due to offline are retried automatically on reconnect (idempotent via `clientRequestId`).
- Chat messages sent during offline are queued in Room and flushed on reconnect (QoS 1 guarantees delivery).
- If offline persists for more than 5 minutes during an active ride, push the SOS auto-share (P-16) to emergency contacts.
- Test: `OfflineRecoveryViewModelTest` — disconnect, reconnect, state re-sync, location backfill, payment retry, chat flush.

### Phase 9 — Hardening

**[P-19] AGT receipt (passenger-side invoice for business trips).** Priority: SHOULD.

- The receipt PDF from P-13 must be AGT (Autoridade Tributária de Angola) compliant for passengers who use rides for business expenses.
- Receipt fields required by AGT: passenger name, passenger NIF (optional, set in Profile), ride date, pickup + destination addresses, fare breakdown, total, payment method, driver name + NIF (driver's, provided by backend), ride ID, invoice number (sequential, backend-issued).
- If passenger NIF is provided, receipt is a proper invoice (fatura); if not, it's a simplified receipt (recibo simplificado).
- Receipt PDF generated by backend (`GET /rides/{id}/receipt?format=invoice`), passenger app just downloads it.
- Decision logged: "P-19 — passenger-side receipt is backend-generated, app only downloads. NIF optional → simplified receipt by default."
- Test: `ReceiptDownloadViewModelTest` — download invoice format, download simplified receipt, NIF presence/absence.

---

## Cross-Cutting Rules (Apply To Every Requirement)

1. **Language:** every UI string, error message, tooltip, and push notification is in **Português (Angola)** — pt-AO. No English in user-facing strings. Code identifiers stay English.
2. **Currency:** all monetary values in **Kwanza (Kz)**, formatted as `Kz X.XXX` with thousands separator. Never EUR, never USD. Rounding to nearest Kz 1 (no decimals in v1.0 — confirm with backend).
3. **MQTT is the primary real-time broker** — every real-time message between passenger app, driver app, and backend goes through MQTT (see MQTT-00 for topic taxonomy). WebSockets are reserved ONLY for WebRTC SDP/ICE signalling (P-11). REST (Retrofit) is for request/response flows (auth, ride request, payment charge, profile, receipt download).
4. **QoS discipline:** QoS 1 for critical (state, payment, call request/response/end, cancellation); QoS 0 for high-volume (location, chat, call quality).
5. **Message deduplication:** every MQTT message carries a `messageId` (UUID); `MqttMessageBus` dedups within 60s.
6. **LWT for offline detection:** passenger publishes `online`/`offline` to `passenger/{passengerId}/status`; LWT publishes `offline` on unexpected disconnect.
7. **Certificate pinning** on all API calls (OkHttp `CertificatePinner`) AND on MQTT broker TLS connection.
8. **EncryptedSharedPreferences** for tokens, passenger ID, MQTT credentials, saved places (if cached locally).
9. **No PII in logs:** log passengerId only, never phone/email/name/card. MQTT payloads logged in debug builds only, with PII fields masked. Card numbers NEVER logged (PCI-DSS).
10. **Cold start ≤ 3s** on 2GB RAM devices (Tecno Spark 8, Itel Vision 5).
11. **ktlint + detekt** must pass before each commit.
12. **Backend contract parity:** the passenger app's Moshi models and mock API service MUST match the Quarkus backend's Jackson models field-for-field (`camelCase`, same field names, same nullable semantics). Read `docs/SHARED_CONTRACT.md` before writing any model class. If a backend field is missing from the contract, document the gap in `docs/PASSENGER-BLOCKERS.md` and continue.
13. **Local Quarkus dev instance** at `http://10.0.2.2:8080` (Android emulator → host loopback) is the default for end-to-end tests. Use `BuildConfig.BACKEND_BASE_URL` to switch between local/staging/production.
14. **Phone input hardcoded to +244.** No country picker. Foreign numbers not accepted. Same rule as driver app + backend.
15. **Dev bypass flag false in release.** `DEV_BYPASS_LOGIN` is `true` only in `defaultConfig`; overridden to `false` in `release`. The dev token is never sent in a release build (guard the call site with `if (BuildConfig.DEV_BYPASS_LOGIN)`).
16. **Manual card entry via Stripe SDK ONLY.** Never store PAN. Never log PAN. Never send PAN to the backend. Tokenize in-memory via `CardInputWidget` before any network call. CVV never stored. `StripePciGuardTest` enforces this.
17. **Share trip** — passenger can share a live trip link with chosen contacts (P-16) during an active ride. Link valid for 1 hour, shows driver location + ETA only (no driver name or plate unless the passenger enables that in settings).
18. **No cancellation penalty except no-show fee.** Passenger can cancel freely before `ARRIVED` state. After `ARRIVED`, the 5-min boarding window applies; cancellation after that = no-show fee (Kz 1.000 — confirm with backend). No cooldown, no counter, no auto-pause.

---

## Status File Template

Create `docs/PASSENGER-STATUS.md` at the start and update it after each requirement. Format:

```markdown
# Passenger App — Build Status (mirrors Driver v2.0, MQTT, DEV bypass, AO-only phones, manual card entry allowed)

Updated: <date>

| Req | Priority | Description | Status | MQTT Topics Used | Commit | Test Coverage | Notes |
|---|---|---|---|---|---|---|---|
| DEV-00 | BLOCKING | Dev bypass login (flag true in debug, false in release) | [ ] pending | — | — | — | Foundation |
| MQTT-00 | BLOCKING | MQTT broker client + topic taxonomy (passenger subset) | [ ] pending | (foundation) | — | — | Foundation |
| P-01 | MUST | Phone + OTP + minimal profile (+244 only) | [ ] pending | — | — | — | Phase 1 |
| P-02 | MUST | Home — map, pickup, destination, saved places | [ ] pending | — | — | — | Phase 2 |
| P-03 | MUST | Ride request confirm — fare estimate, payment, request | [ ] pending | passenger/{id}/ride-status, ride/{id}/state | — | — | Phase 2 |
| P-04 | MUST | Driver assigned — info, ETA, call/chat | [ ] pending | ride/{id}/state, passenger/{id}/ride-status | — | — | Phase 3 |
| P-05 | MUST | Tracking driver to pickup — live location | [ ] pending | ride/{id}/location, ride/{id}/state | — | — | Phase 3 |
| P-06 | MUST | Driver arrived — 5-min boarding window | [ ] pending | ride/{id}/state | — | — | Phase 3 |
| P-07 | MUST | In-trip — route, ETA, share trip | [ ] pending | ride/{id}/location, ride/{id}/state | — | — | Phase 3 |
| P-08 | MUST | Payment — Multicaixa/card/cash + no-show fee | [ ] pending | ride/{id}/payment | — | — | Phase 3 |
| P-09 | MUST | Trip complete + rate driver + tip | [ ] pending | (REST only) | — | — | Phase 3 |
| P-10 | MUST | Chat with driver (MQTT) | [ ] pending | ride/{id}/chat | — | — | Phase 4 |
| P-11 | MUST | Call driver (WebRTC audio) | [ ] pending | ride/{id}/call/* + WebSocket | — | — | Phase 4 |
| P-12 | MUST | Payment methods — add card (Stripe SDK, manual entry allowed), Multicaixa, default | [ ] pending | (REST only) | — | — | Phase 5 |
| P-13 | MUST | Trip history with receipts (PDF download) | [ ] pending | (REST only) | — | — | Phase 5 |
| P-14 | MUST | Profile — name, phone, saved places, language, emergency contacts | [ ] pending | (REST only) | — | — | Phase 6 |
| P-15 | SHOULD | Promotions & referrals — invite code, promo codes | [ ] pending | (REST only) | — | — | Phase 6 |
| P-16 | MUST | SOS / emergency — share trip, contacts, call 110/112 | [ ] pending | (REST only) | — | — | Phase 7 |
| P-17 | MUST | Block / report driver | [ ] pending | (REST only) | — | — | Phase 7 |
| P-18 | MUST | Offline state — ride preserved, reconnect | [ ] pending | (all topics — resilience) | — | — | Phase 8 |
| P-19 | SHOULD | AGT receipt (passenger-side invoice) | [ ] pending | (REST only) | — | — | Phase 9 |

## Intentionally NOT Implemented (matches driver app + backend decision)

- **D-15 / auto-pause after 3 declines (driver-side):** REMOVED from the product across driver app, backend, AND passenger app. The passenger app has no equivalent feature. Cancellation is free (except no-show fee). No counter, no cooldown, no pause state anywhere.

## Stop Conditions Checklist

- [ ] DEV-00 marked done
- [ ] MQTT-00 marked done
- [ ] P-01 through P-19 marked done
- [ ] `./gradlew assembleDebug` passes
- [ ] `./gradlew test` passes with ≥ 80% ViewModel coverage
- [ ] `./gradlew lint` reports zero errors
- [ ] `StripePciGuardTest` passes (no PAN in any network body)
- [ ] This file's final line reads: `ALL PASSENGER REQUIREMENTS COMPLETE — READY FOR REVIEW`
```

When all stop conditions are met, append the final line `ALL PASSENGER REQUIREMENTS COMPLETE — READY FOR REVIEW` to `docs/PASSENGER-STATUS.md` and stop.

---

## Now Begin

1. Read `docs/pflichtenheft_v1.0.pdf`, `docs/cursor_prompt_driver_v2.md`, `docs/quarkus_backend_prompt.md`, `docs/SHARED_CONTRACT.md`, and `docs/wireframe_driver_app_v2.html` for parity and visual reference.
2. Create `docs/PASSENGER-STATUS.md`, `docs/PASSENGER-BLOCKERS.md`, `docs/PASSENGER-DECISIONS.md`.
3. Start with **DEV-00** (dev bypass login) — this unblocks testing every other screen without a live backend.
4. Then **MQTT-00** (broker client + topic taxonomy) — this unblocks P-04, P-07, P-10, P-11.
5. Then P-01 through P-19 in order.
6. Skip D-15 / screen 16 entirely (it doesn't exist on the passenger side anyway).
7. Commit after each requirement with `feat(passenger-app): PXX <description>`.
8. Update `docs/PASSENGER-STATUS.md` after each requirement.
9. Only stop when all 7 stop conditions are met.

**Reminder: DO NOT STOP. DO NOT ASK QUESTIONS. MAKE DECISIONS, DOCUMENT THEM, AND CONTINUE.**

**Reminder: Manual card entry is ALLOWED on the passenger app (Stripe SDK, tokenized). It is FORBIDDEN on the driver app (NFC only). Do not confuse the two.**

**Reminder: Phone input is +244 only. No country picker. No foreign numbers. Same rule as driver app + backend.**

**Reminder: No auto-pause anywhere in the system. Passenger cancels freely (except no-show fee after the 5-min boarding window). No counter, no cooldown, no pause state.**
