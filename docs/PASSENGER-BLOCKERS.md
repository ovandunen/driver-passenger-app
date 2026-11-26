# Passenger blockers

## Spec documents missing — 2026-11-14

`docs/pflichtenheft_v1.0.pdf`, `docs/cursor_prompt_driver_v2.md`, `docs/quarkus_backend_prompt.md`, and `docs/SHARED_CONTRACT.md` are not in this workspace or in `/Users/ola/project/driver-passenger-app`. The wireframe used is `/Users/ola/project/driver-passenger-app/docs/wireframe_driver_app_v2.html`.

Workaround: models and paths follow the passenger prompt (camelCase JSON) and the driver app already on this machine (`/Users/ola/project/driver-app`). REST paths sit under `/v1/` because that is the driver app's base URL. No contract PDF was invented.

## MQTT broker and certificate pin — 2026-11-14

`MQTT_CERT_PIN` and `API_CERT_PIN` are empty. The broker host and port are not compiled in. Pass them with `adb shell am start -n ao.ridehailing.passenger/.MainActivity -e mqtt_host "<ipv4>" -e mqtt_port "1883"`. Until that command has been run once, the MQTT service does not connect. `CertPinCheck` compares a SHA-256 pin when a certificate is supplied. There is no live Mosquitto round trip in this session.

Workaround: `MqttConnectionManagerTest` drives a fake gateway for connect, subscribe, publish, receive, dedup, and reconnect.

## Google Maps and Places keys — 2026-11-14

`MAPS_API_KEY` is empty, so Home shows a map surface instead of a tiled Google map. Destination search uses the local Luanda catalog (Casa, Trabalho, Aeroporto, Talatona). The Maps and Places artifacts are on the classpath.

## Stripe publishable key — 2026-11-14

`STRIPE_PUBLISHABLE_KEY` is `pk_test_UNCONFIGURED`. `CardInputWidget` is on the add-card screen. Tokenization goes through `Stripe.createCardTokenSynchronous` and only the `tok_` value is sent. Charges in this build use the in-memory mock.

## Firebase — 2026-11-14

No `google-services.json`. Firebase auto-init is removed from the manifest. Crashlytics, Analytics, and FCM start only when `FirebaseApp` is already initialized. ARRIVED is still a local notification path via the ride screen copy; push delivery needs the json file.

## Multicaixa Express SDK — 2026-11-14

The SDK is not on Maven. Linking and payment use `multicaixaexpress://` deep links (`MulticaixaLink`).

## WebRTC media plane — 2026-11-14

`io.github.webrtc-sdk:android` is the same artifact as the driver app. `CallViewModel` publishes the MQTT request and reads `callId`, `signallingUrl`, and `proxyNumber`. SDP/ICE stays on the WebSocket URL. A two-device handshake was not run.

## Quarkus — 2026-11-14

`USE_MOCK_API=true`. The app does not call a live Quarkus process. Remote DTOs and `PassengerApi` match the prompt's JSON fields for when the flag is turned off.
