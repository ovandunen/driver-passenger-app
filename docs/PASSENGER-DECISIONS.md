# Passenger decisions

## DEV-00 dev bypass — 2026-11-14

`DEV_BYPASS_LOGIN` is true in `defaultConfig` and false in the `release` build type. `AuthInterceptor` adds `Authorization: Bearer dev-bypass-token` and `X-Dev-Passenger-Id: P-DEV-001` only inside `if (BuildConfig.DEV_BYPASS_LOGIN)`. Debug seeds `dev_token` and `passenger_id` in encrypted preferences on first launch. The dev banner text is the English string required by DEV-00 and is not shown in release. Auth and OTP screens stay in the project.

## Toolchain aligned with the driver app — 2026-11-14

The passenger prompt names Kotlin 1.9. The driver app on this machine already builds with Kotlin 2.0.21, AGP 8.7.3, compileSdk 35, and targetSdk 34. The passenger app uses that same toolchain so both apps resolve the same HiveMQ, Hilt, and Compose stack. Min SDK stays 26. Target SDK stays 34.

## MQTT broker address — 2026-11-18

The broker host and port are not build config. Launch the app with `adb shell am start -n ao.ridehailing.passenger/.MainActivity -e mqtt_host "192.168.1.10" -e mqtt_port "1883"`. Both extras are required. The host must be a dotted IPv4 address and the port an integer from 1 to 65535. The values are stored in `mqtt_endpoint` preferences and reused on the next launch. The connection is plain TCP. Username, password, and certificate pin stay in gradle properties.

## MQTT-00 broker client — 2026-11-14

HiveMQ MQTT Client 1.3.3, not Paho. The passenger app does not subscribe to `ride/{id}/offer`, `ride/{id}/accept`, `ride/{id}/decline`, or `driver/{id}/*`. QoS 0 for location, chat, and call quality. QoS 1 for everything else in the passenger subset. Dedup window is 60 seconds on `messageId`. LWT publishes `offline` to `passenger/{passengerId}/status`. Reconnect waits 1s, 2s, 4s, 8s, then caps at 30s.

## P-01 phone and profile — 2026-11-14

The local field accepts nine digits starting with 9. The prefix `+244` is not editable. A photo is optional; the avatar falls back to initials when none is uploaded. OTP length is 6 digits with a 60 second resend cooldown.

## Currency — 2026-11-14

Amounts render as `Kz X.XXX` with a dot as the thousands separator and no decimals. The driver app prints cents (`Kz 13.850,00`). The passenger prompt forbids decimals in v1.0, so this app does not follow the driver format.

## No-show fee — 2026-11-14

The fee is Kz 1.000. It applies when the passenger cancels after the 5 minute boarding window that starts at `ARRIVED`. Cancellation before that is free. There is no cancel button during `IN_TRIP`. There is no cancellation counter and no pause.

## P-09 tips — 2026-11-14

Tip presets are Kz 200, Kz 500, and Kz 1.000.

## P-12 card entry — 2026-11-14

Manual entry is allowed only through Stripe `CardInputWidget`. The ViewModel receives a token string. CVV is not stored. CVV re-entry is required when the card amount is at least Kz 50.000. The charge body has `stripeToken` and `clientRequestId` only.

## P-15 referral — 2026-11-14

Referral credit is Kz 500 and expires 90 days after issue. The dev invite code is `OLA-ABC123`.

## P-19 receipt — 2026-11-14

The passenger app downloads a receipt. The mock PDF is labeled `fatura` when the profile NIF is set and `recibo simplificado` otherwise. A real AGT PDF is produced by the backend.

## Dev ride advance — 2026-11-14

Debug builds show "Avançar estado" so a ride can move from requested to completed without a broker. Release does not show it.

## One verified snapshot — 2026-11-14

DEV-00, MQTT-00, and P-01 through P-19 land in one commit. Room, Hilt, navigation, and the shared models do not compile as separate slices. The driver app made the same choice. `./gradlew test`, `assembleDebug`, and `lint` were run on that snapshot.

## Logging — 2026-11-14

OkHttp does not log bodies. MQTT payloads are logged only in debug, after `PayloadMasker` replaces phone numbers, names, and 13–16 digit sequences.
