# Passenger App — Cursor Implementation Correction Rules

> **STATUS: MANDATORY.** The current GUI implementation does NOT match the approved wireframe (`wireframe_passenger_app_v1.html`). This document is the single source of truth. Every value below is EXACT — copy it verbatim. Do not round, approximate, "improve," or substitute. If a value is not listed here, it is not in the design system and must NOT be invented.

---

## 0. How to use this file

1. Place this file at `.cursor/rules/passenger-ui.mdc` (or paste into the Cursor chat as the first message before any implementation work).
2. Before writing ANY UI code, read sections 1–3 in full. They define the token system and component library.
3. When implementing a screen, open section 4 to that screen's number and follow the DOM structure, class names, and content character-for-character.
4. After implementing each screen, run the verification checklist in section 6. Do not move to the next screen until the current one passes.
5. If you are tempted to deviate from any value here, STOP. The wireframe was approved by the UX lead. Deviation = bug.

**Tech stack assumption:** React Native (Expo) or Flutter. The tokens map directly to either. Component class names below are semantic — map them to your framework's equivalent (StyleSheet / styled / Tailwind / ThemeData).

---

## 1. Design Tokens — EXACT (Section 1)

### 1.1 Color palette (CSS custom properties → theme constants)

```css
--primary:       #1B6B7A   /* teal — main brand color, primary CTAs */
--primary-dark:  #134F5A   /* darker teal — ride header background */
--primary-light: #E6F3F5   /* tinted teal — selected states, active nav */
--surface:       #F8FAFB   /* app background behind cards */
--card:          #FFFFFF   /* card / sheet / input background */
--text:          #0F172A   /* primary text — near-black slate */
--text-2:        #475569   /* secondary text — labels, descriptions */
--text-3:        #94A3B8   /* tertiary text — hints, timestamps, placeholders */
--border:        #E2E8F0   /* all borders, dividers, unselected outlines */
--success:       #10B981   /* online, confirmed, payment success */
--success-bg:    #ECFDF5   /* success tinted backgrounds */
--warning:       #F59E0B   /* driver arrived, boarding countdown */
--warning-bg:    #FFFBEB   /* warning tinted backgrounds */
--danger:        #DC2626   /* SOS, cancel, delete, errors */
--danger-bg:     #FEF2F2   /* danger tinted backgrounds */
--info:          #2563EB   /* in-ride state, chat, links */
--info-bg:       #EFF6FF   /* info tinted backgrounds */
```

**Forbidden colors:** Do NOT use `#000000`, `#FFFFFF` with opacity hacks, Material Design default colors, Tailwind defaults, or any hex not listed above. The only non-token hex values permitted are:
- `#1E293B` — phone frame border + status bar notch (mockup only, not in production UI)
- `#F1F5F9` — wireframe page background (mockup only)
- `#0F172A` — call screen full-bleed background (same as `--text`, used as bg)
- `#064E3B`, `#065F46`, `#047857`, `#A7F3D0` — success-variant greens inside `.fare-box` only
- `#92400E`, `#FDE68A` — warning-variant browns inside `.offline-banner` / arrived state only
- `#991B1B`, `#FECACA` — danger-variant reds inside `.offline-banner` only
- `#1E40AF`, `#BFDBFE` — info-variant blues inside status pills only
- `#64748B`, `#94A3B8` — call screen muted text

### 1.2 Shadows

```
--shadow:    0 1px 3px rgba(15,23,42,0.08), 0 1px 2px rgba(15,23,42,0.04)
--shadow-lg: 0 10px 30px rgba(15,23,42,0.12)
```

`--shadow` = cards, search bars, inputs (subtle).
`--shadow-lg` = phone mockup frame only. In production, use `--shadow` for elevated sheets and `0 -4px 20px rgba(0,0,0,0.08)` for bottom cards (the top-edge shadow that lifts the sheet off the map).

### 1.3 Typography

```
font-family: -apple-system, BlinkMacSystemFont, 'Inter', 'Segoe UI', Roboto, sans-serif
line-height: 1.45 (body default)
```

**Font sizes used across the app (exhaustive list — do not introduce others):**

| Size | Weight | Usage |
|------|--------|-------|
| 32px | 800 | `.fare-value` (the big Kz number) |
| 26px | 700 | Page H1 (mockup title only) |
| 24px | 800 | `.call-name`, boarding ETA |
| 22px | 800 | `.avatar.lg` initials |
| 20px | 800 | Section titles (login, OTP, onboarding) |
| 20px | 700 | `.timer-ring` countdown number |
| 18px | 800 | `.kpi-value`-equivalent large numbers |
| 18px | 700 | `.list-right .amount` (trip fare in history) |
| 16px | 700 | `.header-title`, `.empty-title` |
| 15px | 700 | `.btn` label |
| 15px | 400 | `.input-field` text, `.search-text` |
| 14px | 600/700 | `.route-address`, `.list-title`, `.pay-name`, `.sheet-title` |
| 13px | 400/600 | `.chat-msg`, `.list-sub`-equivalent, body text |
| 12px | 600/700 | `.screen-label`, `.chip`, `.list-right`, `.receipt-line` |
| 11px | 400/600/700 | Labels, hints, timestamps, `.route-label` |
| 10px | 600/700 | `.status-pill`, `.fare-label`, `.kpi-label`, uppercase micro-labels |
| 9px | 600/700 | `.call-btn-label`, QR caption |

**Font weights used:** 400 (regular), 500 (nav labels), 600 (semi-bold), 700 (bold), 800 (extra-bold). No 300, no 900.

### 1.4 Spacing scale

The wireframe uses these padding/gap values. Stick to this scale:
```
2, 3, 4, 6, 8, 10, 12, 14, 16, 18, 20, 24, 32
```
Common patterns:
- Screen edge padding: `16px` horizontal
- Card padding: `14px` or `16px`
- Bottom card padding: `20px 16px 16px` (top larger for grabber)
- Component gaps: `8px` (default), `12px` (medium), `6px` (tight)
- Section spacing: `16px` between blocks, `32px` between major sections

### 1.5 Border radius scale

```
4px  — small badges, QR codes
6px  — plate box, nav icons, small tags
8px  — OTP-adjacent small elements, call-loc-banner
10px — input fields, star-btn, tip-chip, list-icon, kpi-tile, card-input-box corners
12px — cards, pay-method, bottom cards (top corners), changelog, receipt container
14px — .btn (primary CTA radius)
16px — chat-msg, tag, chip
20px — bottom-card top corners, chat input
36px — phone frame (mockup only)
50% — avatars, icon-btn, dots, radar circles, toggles knob
```

### 1.6 Dimensions (fixed-size elements)

```
Phone mockup:        320 × 640 px (mockup only — real app is full screen)
Status bar:          height 32px
Bottom nav:          height 60px
Primary button:      height 56px, full width, border-radius 14px
Small button (.btn-sm): height 40px, font 13px, radius 10px
Input field:         height 52px, radius 12px, border 1.5px
Search bar:          padding 12px 14px, radius 12px, border 1.5px
Avatar (default):    38 × 38px
Avatar (lg):         64 × 64px (profile), 80 × 80px (onboarding), 96 × 96px (call)
Icon button:         40 × 40px circle
SOS FAB:             52 × 52px circle
Timer ring:          72 × 72px
Star button:         44 × 44px
Call button:         60 × 60px (mute/speaker), 72 × 72px (end call)
OTP box:             40 × 48px
Plate box:           inline, padding 4px 12px, border 2px, font 18px
Pay icon:            40 × 40px, radius 10px
List icon:           36 × 36px (default), 28 × 28px (compact list), 44 × 44px (sheet)
Nav icon:            22 × 22px, radius 6px
Status pill dot:     6 × 6px
```

---

## 2. Global Layout Structure

Every screen follows this skeleton (in React Native / Flutter, map to View / Column):

```
<PhoneFrame>                          ← full screen
  <StatusBar />                       ← 32px, time left, signal/battery right
  <ScreenBody>                        ← flex:1, column, background: --surface
    [optional] <OfflineBanner />      ← only on active-ride screens when disconnected
    [optional] <RideHeader />         ← dark teal bar (screens 5,6,8,15)
    [optional] <SearchBar />          ← only on home (screen 2)
    <Content>                         ← flex:1 — map, list, or form
    [optional] <BottomCard />         ← white sheet with top shadow + grabber
    [optional] <BottomNav />          ← 60px, only on Home/History/Profile
  </ScreenBody>
</PhoneFrame>
```

### Status bar
- Height `32px`, white background (`--card`)
- Flex row, space-between, align flex-end
- Left: time string (`09:41` format), font 11px, weight 600, color `--text`
- Right: icons row (`📶 4G 🔋` equivalent — use emoji or your icon lib), font 10px
- On call screen (screen 14): background `#0F172A`, text white, icons muted

### Screen body
- `flex: 1`, `overflow: hidden`, `flex-direction: column`, `background: --surface`

---

## 3. Component Library — EXACT specs

Build these as reusable components FIRST, before any screen. Every screen composes from these.

### 3.1 Button (`.btn`)

```
height: 56px, width: 100%, border: none, border-radius: 14px
font-size: 15px, font-weight: 700
display: flex, align-items: center, justify-content: center, gap: 6px
active state: transform scale(0.98)

Variants:
  .btn-primary   → background: --primary, color: white
  .btn-success   → background: --success, color: white
  .btn-danger    → background: --danger, color: white
  .btn-outline   → background: --card, color: --text, border: 1.5px solid --border
  .btn-outline.danger → color: --danger, border: 1.5px solid --danger
  .btn-ghost     → background: transparent, color: --primary

  .btn-sm        → height: 40px, font-size: 13px, border-radius: 10px
  .btn-row       → display: flex, gap: 10px; children get flex:1

  When disabled: opacity: 0.4 (do NOT change background color)
  Auto-width variant: width: auto, padding: 0 24px (for inline buttons in bottom cards)
```

**Forbidden:** Do not use Material `Button`, `RaisedButton`, or `ElevatedButton` defaults. Build a custom `PrimaryButton`, `OutlineButton`, `GhostButton` that maps exactly to the above. No elevation/shadow on buttons except `:active` scale.

### 3.2 Input field (`.input-field`)

```
height: 52px, width: 100%
border: 1.5px solid --border
border-radius: 12px
padding: 0 14px
background: --card
font-size: 15px, color: --text
display: flex, align-items: center, gap: 8px

focus state: border-color: --primary

.prefix (phone country code):
  font-size: 14px, font-weight: 700, color: --text
  padding-right: 8px, border-right: 1px solid --border
  display: flex, align-items: center, gap: 4px
  .flag → font-size: 16px (emoji flag 🇦🇴)

input child: border: none, outline: none, flex: 1, font-size: 15px, background: transparent

.input-label → font-size: 11px, font-weight: 600, color: --text-2, text-transform: uppercase, letter-spacing: 0.3px, margin-bottom: 6px
.input-hint  → font-size: 11px, color: --text-3, margin-top: 4px
.input-error → font-size: 11px, color: --danger, margin-top: 4px
```

### 3.3 OTP boxes (`.otp-box`)

```
width: 40px, height: 48px
border: 1.5px solid --border
border-radius: 10px
display: flex, align-items: center, justify-content: center
font-size: 20px, font-weight: 700, color: --text
background: --card

.filled → border-color: --primary, background: --primary-light
.active → border-color: --primary, border-width: 2px (shows cursor)

Row: .otp-row → display: flex, gap: 8px, justify-content: center, margin: 20px 0
Count: exactly 6 boxes
```

### 3.4 Avatar (`.avatar`)

```
border-radius: 50%
background: --primary
color: white
display: flex, align-items: center, justify-content: center
font-weight: 700

Sizes:
  default: 38 × 38px, font-size: 13px
  .lg:     64 × 64px, font-size: 22px  (profile header, rating screen)
  80px:    80 × 80px, font-size: 28px  (onboarding — add photo circle, dashed border)
  96px:    96 × 96px, font-size: 32px  (call screen — gradient bg)

In .ride-header: background: rgba(255,255,255,0.2) (over dark teal)
In call screen: background: linear-gradient(135deg, --primary, --primary-dark), border: 3px solid rgba(255,255,255,0.1)
Content: 1-2 letter initials (first name initial), uppercase
```

### 3.5 Status pill (`.status-pill`)

```
display: inline-flex, align-items: center, gap: 4px
padding: 3px 8px
border-radius: 12px
font-size: 10px, font-weight: 600

.dot → width: 6px, height: 6px, border-radius: 50%

Variants:
  .online    → background: --success-bg, color: #065F46, dot: --success
  .searching → background: --info-bg, color: #1E40AF, dot: --info
  .in-ride   → background: --info-bg, color: #1E40AF, dot: --info
  .arrived   → background: --warning-bg, color: #92400E, dot: --warning
```

### 3.6 Map (`.map`)

```
flex: 1 (fills available space)
background: repeating-linear-gradient(45deg, #EFF6FF, #EFF6FF 12px, #DBEAFE 12px, #DBEAFE 13px)
position: relative, overflow: hidden

(In production, replace the striped placeholder with your map SDK — Mapbox/Google Maps.
 The striped pattern is the WIREFRAME placeholder. Keep the same container behavior:
 flex:1, relative positioning for overlay markers.)
```

Map overlay markers (absolute-positioned children):
- `.passenger-marker` → 18×18px, bg `--info`, 3px white border, circular, shadow
- `.driver-marker` → 22×22px, bg `--primary`, 3px white border, circular, shadow
- `.pickup-pin` → CSS triangle (border trick), 18px tall, color `--success`, drop-shadow
- `.dest-pin` → CSS triangle, 18px tall, color `--danger`, drop-shadow
- `.route-line-map` → 3px dashed `--primary`, rotated to connect markers
- `.map-label` → centered absolute, white 90% bg, dashed border, font 10px, color `--text-3`
- `.sos-fab` → see 3.13

### 3.7 Radar (searching animation, `.radar`)

```
Container: 120×120px, centered absolute in map
Three concentric circles + center dot:
  .radar-circle.r3 → 120×120px, border 2px solid --primary, opacity 0.15
  .radar-circle.r2 → 80×80px, border 2px solid --primary, opacity 0.3
  .radar-circle.r1 → 40×40px, border 2px solid --primary, opacity 0.6
  .radar-dot       → 16×16px, bg --primary, circular

Animate: pulsing expansion (opacity fade + scale). In production, use a Lottie or
animated ring that expands outward every 1.5s. The visual is "sonar/radar seeking."
```

### 3.8 Bottom card / sheet (`.bottom-card`)

```
background: --card
border-radius: 20px 20px 0 0 (top corners only)
padding: 20px 16px 16px (top padding larger for grabber)
box-shadow: 0 -4px 20px rgba(0,0,0,0.08) (shadow lifts sheet off map)
position: relative

::before (grabber handle):
  content: '', position: absolute
  top: 8px, left: 50%, transform: translateX(-50%)
  width: 36px, height: 4px
  background: --border, border-radius: 2px
```

### 3.9 Bottom nav (`.bottom-nav`)

```
height: 60px
background: --card
border-top: 1px solid --border
display: flex, justify-content: space-around, align-items: center

.nav-item:
  display: flex, flex-direction: column, align-items: center, gap: 3px
  font-size: 10px, color: --text-3, font-weight: 500, flex: 1

.nav-item.active → color: --primary, font-weight: 700

.nav-icon:
  width: 22px, height: 22px, border-radius: 6px
  background: --border
  display: flex, align-items: center, justify-content: center
  font-size: 12px

.nav-item.active .nav-icon → background: --primary-light, color: --primary

Standard tabs: Início (🏠) | Histórico (📋) | Perfil (👤)
Only show on: Home (screen 2), History (screen 16), Profile (screen 18)
Active tab matches the screen.
```

### 3.10 Fare box (`.fare-box`)

```
background: --success-bg
border: 1.5px solid #A7F3D0
border-radius: 12px
padding: 14px 16px
text-align: center

.fare-label   → font-size: 10px, color: #065F46, uppercase, weight 700, letter-spacing: 0.5px
.fare-value   → font-size: 32px, font-weight: 800, color: #064E3B
.fare-currency→ font-size: 16px, font-weight: 600, color: #065F46
.fare-note    → font-size: 10px, color: #047857
.fare-range   → font-size: 18px, font-weight: 700, color: #064E3B (for "Kz 2.500 – Kz 3.100")
```

### 3.11 Route visualization (`.route`)

```
display: flex, gap: 12px, padding: 4px 0

.route-dots → flex column, align center, padding-top: 4px
.route-dot  → 12×12px, border-radius: 50%, border: 3px solid
  .pickup → border-color: --success, background: white
  .dest   → border-color: --danger, background: white
.route-line → width: 2px, flex: 1, background: --border, margin: 2px 0, min-height: 20px

.route-info → flex: 1, padding-bottom: 12px
.route-label   → font-size: 10px, color: --text-3, uppercase, letter-spacing: 0.3px
.route-address → font-size: 14px, font-weight: 600, color: --text, margin-top: 2px
.route-meta    → font-size: 11px, color: --text-2, margin-top: 2px
```

### 3.12 Ride header (dark teal bar, `.ride-header`)

```
background: --primary-dark
color: white
padding: 12px 16px
display: flex, align-items: center, gap: 12px

Children:
  .avatar (with rgba bg override)
  .ride-header-info (flex: 1)
    .ride-header-name → font-size: 14px, font-weight: 700
    .ride-header-sub  → font-size: 11px, color: rgba(255,255,255,0.7), margin-top: 1px
  .ride-header-actions → display: flex, gap: 8px
    .icon-btn.chat → bg --info, color white, 40×40 circle, font 16px (💬)
    .icon-btn.call → bg --success, color white, 40×40 circle, font 16px (📞)
```

### 3.13 SOS floating button (`.sos-fab`)

```
position: absolute (in map container)
bottom: 16px, right: 16px
width: 52px, height: 52px, border-radius: 50%
background: --danger, color: white
display: flex, flex-direction: column, align-items: center, justify-content: center
font-size: 11px, font-weight: 800
box-shadow: 0 4px 12px rgba(220,38,38,0.4)
z-index: 10

Inner span: font-size: 16px, line-height: 1 (the "SOS" text — 3 chars stacked or inline)

Appears on: screens 5, 6, 8 (driver assigned, tracking, in-trip)
Does NOT appear on: searching (4), arrived (7), payment, rating, or any non-ride screen.
```

### 3.14 Timer ring (boarding countdown, `.timer-ring`)

```
width: 72px, height: 72px, border-radius: 50%
background: conic-gradient(--warning 0deg, --border 0deg)  ← animate the first stop
display: flex, align-items: center, justify-content: center, position: relative, margin: 0 auto

::after → position: absolute, inset: 5px, background: --card, border-radius: 50%
  (creates the ring effect — colored arc on outside, white circle inside)

span (the time) → position: relative, z-index: 1, font-size: 20px, font-weight: 800, color: --warning

Content format: "M:SS" (e.g. "4:32")
Animates from 5:00 → 0:00. At 0:00, trigger no-show fee flow.
```

### 3.15 Payment method row (`.pay-method`)

```
display: flex, align-items: center, gap: 12px
padding: 14px
border: 1.5px solid --border
border-radius: 12px
margin-bottom: 8px

.selected → border-color: --primary, background: --primary-light

.pay-icon → 40×40px, border-radius: 10px, flex center, font-size: 18px
  .ref  → background: --warning-bg   (Multicaixa 🏦)
  .card → background: --info-bg      (card 💳)
  .cash → background: --success-bg   (cash 💵)

.pay-info → flex: 1
  .pay-name → font-size: 13px, font-weight: 600, color: --text
  .pay-desc → font-size: 11px, color: --text-3, margin-top: 1px

.pay-radio → 20×20px, border: 2px solid --border, border-radius: 50%
  .selected → border-color: --primary, background: --primary, box-shadow: inset 0 0 0 3px white
```

### 3.16 Card input (Stripe-style, `.card-input-box`)

```
background: white
border: 1.5px solid --border
border-radius: 12px
padding: 14px
margin-bottom: 12px

.focused → border-color: --info, box-shadow: 0 0 0 3px --info-bg

.card-row → display: flex, align-items: center, gap: 10px
.card-num-dots → flex: 1, font-size: 16px, letter-spacing: 2px, font-weight: 600, color: --text
.card-brand → font-size: 11px, font-weight: 700, color: --info, background: --info-bg, padding: 2px 8px, border-radius: 4px

.card-meta → display: flex, gap: 16px, margin-top: 10px, font-size: 13px, color: --text-2
  .label → font-size: 10px, color: --text-3, uppercase
  .value → font-weight: 600, color: --text

IMPORTANT: Use the real Stripe SDK CardInputWidget / PaymentSheet.CardField in production.
This spec defines the VISUAL container. The Stripe widget renders the secure input fields
inside this container. Do NOT build custom card number input — PCI-DSS requires Stripe's widget.
```

### 3.17 List item (`.list-item`)

```
display: flex, align-items: center, gap: 12px
padding: 14px 16px
border-bottom: 1px solid --border
background: --card

:last-child → border-bottom: none

.list-icon → 36×36px, border-radius: 10px, background: --surface, flex center, font-size: 16px
  (compact variant: 28×28px for in-list mini icons)
.list-body → flex: 1, min-width: 0
  .list-title → font-size: 14px, font-weight: 600, color: --text
  .list-sub   → font-size: 11px, color: --text-3, margin-top: 1px
.list-right → font-size: 12px, color: --text-2, text-align: right
  .amount    → font-size: 14px, font-weight: 700, color: --text
.list-chevron → color: --text-3, font-size: 14px (the "›" arrow)
```

### 3.18 Trip history item (`.trip-item`)

```
background: --card
border-radius: 12px
padding: 14px
margin-bottom: 8px
border: 1px solid --border

.trip-item-head → display: flex, justify-content: space-between, align-items: flex-start, margin-bottom: 8px
  .trip-date → font-size: 11px, color: --text-3, font-weight: 600
  .trip-fare → font-size: 14px, font-weight: 700, color: --text

.trip-route → display: flex, gap: 8px, align-items: flex-start
  .dots → flex column, align center, padding-top: 3px, gap: 2px
    .dot-s → 6×6px circle
      .pickup → background: --success
      .dest   → background: --danger
    .line-s → width: 2px, height: 14px, background: --border
  .addrs → flex: 1
    .addr     → font-size: 12px, color: --text, font-weight: 500
    .addr-sub → font-size: 10px, color: --text-3

Footer row: flex, justify-between, font-size: 11px
  Left: "João ★ 5 · Dinheiro" (color: --text-3)
  Right: "📄 Recibo" (color: --primary, font-weight: 600)
```

### 3.19 Chat (`.chat-list`, `.chat-msg`, `.chat-input-bar`)

```
.chat-list:
  flex: 1, overflow-y: auto, padding: 12px 16px
  display: flex, flex-direction: column, gap: 8px

.chat-msg:
  max-width: 75%, padding: 10px 14px, border-radius: 16px
  font-size: 13px, line-height: 1.35

  .in  → background: --card, color: --text, border: 1px solid --border
         border-bottom-left-radius: 4px, align-self: flex-start
  .out → background: --primary, color: white
         border-bottom-right-radius: 4px, align-self: flex-end

  .chat-time → font-size: 9px, margin-top: 3px
    .in  → color: --text-3
    .out → color: rgba(255,255,255,0.7)

.chat-quick-row → display: flex, gap: 6px, overflow-x: auto, padding: 8px 16px
.chat-quick → flex-shrink: 0, padding: 6px 12px, background: --primary-light, color: --primary,
              border-radius: 16px, font-size: 12px, font-weight: 600, white-space: nowrap
  Standard quick messages: "Onde está?", "A descer agora", "Já cheguei", "Obrigado!"

.chat-input-bar → background: --card, border-top: 1px solid --border, padding: 8px 12px,
                  display: flex, align-items: center, gap: 8px
  .chat-input → flex: 1, height: 40px, border: 1.5px solid --border, border-radius: 20px,
                padding: 0 14px, font-size: 13px, background: --surface
  .chat-send  → 40×40px circle, background: --primary, color: white, font-size: 16px (➤)
  .chat-attach → 36×36px circle, background: --surface, color: --text-2, font-size: 18px (📎)
```

### 3.20 Call screen (`.call-screen`)

```
Full-bleed: flex: 1, background: #0F172A, color: white
display: flex, flex-direction: column, align-items: center, justify-content: center
padding: 24px, text-align: center

.call-avatar → 96×96px circle, gradient bg, border 3px rgba(255,255,255,0.1), margin-bottom: 20px
.call-name → font-size: 24px, font-weight: 700
.call-status-text → font-size: 13px, color: #94A3B8, margin-top: 4px
  (second line, smaller: font-size: 11px, color: #64748B — ride phase context)
.call-timer → font-size: 16px, color: --success, margin-top: 8px, font-weight: 600, tabular-nums
.call-encrypted → inline-flex, gap: 4px, font-size: 11px, color: #94A3B8,
                  background: rgba(255,255,255,0.05), padding: 4px 10px, border-radius: 12px, margin-top: 12px
  Text: "🔒 Número mascarado · não visível"

.call-actions → display: flex, gap: 24px, margin-top: 40px
  .call-btn → 60×60px circle (end: 72×72px), flex column center, font-size: 20px (end: 24px)
    .call-btn-mute → background: rgba(255,255,255,0.1), color: white (🎤 / 🔊)
    .call-btn-end  → background: --danger, color: white (📞)
  .call-btn-label → font-size: 9px, margin-top: 2px, font-weight: 600, color: white

.call-privacy-note → font-size: 10px, color: #64748B, margin-top: 20px, max-width: 220px, text-align: center
  Text: "A chamada é gravada para segurança. O seu número real não é partilhado com o motorista."
```

### 3.21 Rating stars (`.stars`, `.star-btn`)

```
.stars → display: flex, justify-content: center, gap: 6px, margin: 12px 0
.star-btn → 44×44px, border-radius: 10px, background: --surface,
            border: 1.5px solid --border, flex center, font-size: 22px, color: --text-3
.active → background: --warning-bg, border-color: --warning, color: --warning

Count: exactly 5 stars.
Interaction: tap to select 1-5, fills all stars up to tapped index.
```

### 3.22 Tags + Tip chips

```
.tag-row → display: flex, flex-wrap: wrap, gap: 6px, justify-content: center, margin: 10px 0
.tag → padding: 6px 12px, background: --surface, border: 1px solid --border,
       border-radius: 16px, font-size: 11px, color: --text-2
.active → background: --primary-light, border-color: --primary, color: --primary, font-weight: 600

Rating tags: "Condução segura", "Pontual", "Carro limpo", "Simpatia", "Rota eficiente"

.tip-row → display: flex, gap: 6px, justify-content: center, margin: 10px 0
.tip-chip → padding: 8px 14px, background: --surface, border: 1.5px solid --border,
            border-radius: 10px, font-size: 13px, font-weight: 700, color: --text
.active → background: --primary-light, border-color: --primary, color: --primary
Tip values: Kz 0, Kz 200, Kz 500, Kz 1.000
```

### 3.23 Receipt / breakdown lines

```
.receipt-line → display: flex, justify-content: space-between, padding: 6px 0, font-size: 13px
  .label → color: --text-2
  .value → font-weight: 600, color: --text
.total → border-top: 1px solid --border, margin-top: 6px, padding-top: 10px
  .label → font-weight: 700, color: --text
  .value → font-size: 16px, font-weight: 800, color: --text

.breakdown-line → same structure, font-size: 12px (smaller variant for in-card breakdowns)
```

### 3.24 Modal / bottom sheet rows (`.sheet-row`)

```
display: flex, align-items: center, gap: 14px, padding: 16px, border-bottom: 1px solid --border
:last-child → border-bottom: none

.sheet-icon → 44×44px, border-radius: 12px, flex center, font-size: 20px
  .danger → background: --danger-bg, color: --danger
  .info   → background: --info-bg, color: --info
  .warn   → background: --warning-bg, color: --warning

.sheet-body → flex: 1
  .sheet-title → font-size: 14px, font-weight: 600, color: --text
  .sheet-desc  → font-size: 11px, color: --text-3, margin-top: 2px
```

### 3.25 Toggle (`.toggle`)

```
width: 52px, height: 30px, background: --text-3, border-radius: 15px, position: relative
.on → background: --success
::after → position: absolute, top: 3px, left: 3px, width: 24px, height: 24px,
          background: white, border-radius: 50%, box-shadow: 0 1px 3px rgba(0,0,0,0.2)
.on::after → left: 25px (animate transition)
```

### 3.26 Offline banner (`.offline-banner`)

```
background: --danger-bg, color: #991B1B
padding: 10px 16px, font-size: 12px, font-weight: 600
display: flex, align-items: center, gap: 8px
border-bottom: 1px solid #FECACA

.spinner → 14×14px, border: 2px solid #FECACA, border-top-color: --danger,
           border-radius: 50%, animation: spin 1s linear infinite
@keyframes spin → to { transform: rotate(360deg) }
```

### 3.27 Chips (saved places, `.chip`)

```
.chip-row → display: flex, gap: 8px, padding: 8px 16px, overflow-x: auto
.chip → flex-shrink: 0, display: flex, align-items: center, gap: 6px,
        padding: 8px 14px, background: --card, border: 1.5px solid --border,
        border-radius: 20px, font-size: 12px, font-weight: 600, color: --text
  .chip-icon → font-size: 14px
Standard chips: 🏠 Casa, 💼 Trabalho, ✈️ Aeroporto
```

### 3.28 Search bar (`.search-bar`)

```
margin: 8px 16px 4px, background: --card, border: 1.5px solid --border,
border-radius: 12px, padding: 12px 14px, display: flex, align-items: center, gap: 10px,
box-shadow: --shadow

.search-icon → font-size: 16px, color: --text-3 (🔍)
.search-text  → flex: 1, font-size: 14px, color: --text-3 ("Para onde vai?")
```

### 3.29 PCI badge, plate box, tabs

```
.pci-badge → inline-flex, gap: 4px, background: --success-bg, color: #065F46,
             padding: 4px 8px, border-radius: 6px, font-size: 10px, font-weight: 700
  Text: "🔒 PCI-DSS"

.plate-box → display: inline-block, background: --card, border: 2px solid --text,
             border-radius: 6px, padding: 4px 12px, font-size: 18px, font-weight: 800,
             letter-spacing: 1px, color: --text
  Large variant (screen 7): font-size: 24px, padding: 6px 18px
  Format: "LD-1234-A" (LD = Luanda province)

.tabs → display: flex, background: --card, border-bottom: 1px solid --border
.tab → flex: 1, text-align: center, padding: 14px 8px, font-size: 13px,
       color: --text-3, font-weight: 600, border-bottom: 2px solid transparent
.active → color: --primary, border-bottom-color: --primary
```

### 3.30 Empty / loading state

```
.empty-state → flex: 1, display: flex, flex-direction: column, align-items: center,
               justify-content: center, padding: 24px, text-align: center, gap: 8px
.empty-icon  → font-size: 48px, opacity: 0.3
.empty-title → font-size: 16px, font-weight: 700, color: --text
.empty-desc  → font-size: 12px, color: --text-3, max-width: 220px
```

---

## 4. Screen-by-Screen Implementation Guide

For each screen: the exact content, layout structure, and required elements. Language is **Portuguese (Angola, pt-AO)** throughout. Currency is **Kz (AOA)**.

### Screen 1 — Login (Telefone)

```
Layout: full-screen centered column, white background (--card)
Top: app logo (🚗 emoji, 48px) + "Boa Viagem" (22px, weight 800, color --primary) + "Luanda, Angola" (13px, --text-3)
Center: input group
  Label: "Número de telefone" (uppercase, 11px, --text-2)
  Input field with prefix: 🇦🇴 +244 | [9XX XXX XXX]
    Prefix is NON-EDITABLE (flag + "+244", separated by right border)
    Input accepts only digits, formats as "9XX XXX XXX"
    Placeholder: "923 456 789"
  Hint below: "Apenas números angolanos (+244)" (11px, --text-3)
Button: "Continuar" (btn-primary, full width)
Footer: "Ao continuar, aceita os Termos e a Política de Privacidade" (11px, --text-3, centered)

FORBIDDEN: country code selector dropdown, email login, social login, "remember me" checkbox.
The +244 prefix is ALWAYS shown and NEVER editable.
```

### Screen 1b — Verificação OTP

```
Layout: column, white bg
Back button: ← (32px circle, --surface bg)
Title: "Introduza o código" (20px, weight 800)
Subtitle: "Enviámos um código por SMS para" + bold "+244 923 456 789" (13px, --text-2)
OTP row: 6 boxes (40×48px each, gap 8px, centered, margin 20px 0)
  Filled boxes (first 3): show digit, --primary border, --primary-light bg
  Active box (4th): shows "|" cursor, 2px --primary border
  Empty boxes (5th, 6th): show "—", --border border
Resend: "Reenviar código em 00:47" (12px, --text-3, centered, countdown)
  When countdown hits 0: becomes "Reenviar código" link (--primary, tappable)
Button: "Verificar (3/6)" — DISABLED (opacity 0.4) until all 6 digits entered
  When enabled: "Verificar" (btn-primary)

Auto-advance: typing a digit moves focus to next box. Backspace moves to previous.
Resend cooldown: 60 seconds. Max resends: 3 before rate-limit lockout (15 min).
```

### Screen 1c — Onboarding

```
Layout: column, white bg
Title: "Bem-vindo!" (20px, weight 800)
Subtitle: "Como se chama?" (13px, --text-2)
Photo circle: 80×80px, dashed 2px --primary border, --primary-light bg, 📷 icon centered
  Caption: "Foto opcional" (11px, --text-3)
  Tappable → opens camera/photo picker (optional, can skip)
Input: "Nome" label + input field, placeholder "O seu nome", value "Ana Silva"
Button: "Começar" (btn-primary, margin-top: auto pushes to bottom)

FORBIDDEN: document upload, NIF field, address requirement, terms checkbox (accepted at login).
```

### Screen 2 — Início (Home)

```
Layout: column, --surface bg
Top: search bar (margin 8px 16px 4px)
  🔍 "Para onde vai?" (--text-3 placeholder)
  Tappable → opens destination search (full-screen overlay, not in this wireframe)
Middle: map (flex: 1)
  Striped placeholder bg (production: Mapbox/Google)
  passenger-marker (--info, 18px) at current location
  pickup-pin (--success triangle) at search origin
Chip row: 🏠 Casa | 💼 Trabalho | ✈️ Aeroporto (horizontal scroll)
Bottom section (padding 0 16px 12px):
  Label: "Recentes" (11px, weight 700, --text-3, uppercase)
  List items (compact, 28px icons, 8px padding):
    📍 Belas Shopping — "Via S8, Luanda"
    📍 Museu de História Natural — "R. Fredwick Welwitsch, Luanda"
NO bottom nav on this screen in the wireframe (map fills). 
  Actually — YES show bottom nav with "Início" active.

FORBIDDEN: online/offline toggle, driver-mode switch, "earnings" card, surge multiplier display.
```

### Screen 3 — Confirmar Destino

```
Layout: column
Top: map (flex: 0.8)
  pickup-pin (green) bottom-left, dest-pin (red) top-right
  dashed route line connecting them
  map-label: "Rota · 8.2 km"
Bottom card (rounded sheet):
  Route visualization:
    Origin: green dot → "Talatona · Rua Comandante Valódia"
    Destination: red dot → "Aeroporto 4 de Fevereiro"
    Meta: "8.2 km · ~18 min"
  Fare box (success-variant):
    Label: "Estimativa"
    Value: "Kz 2.500 – Kz 3.100" (fare-range, 18px)
    Note: "Preço fixo · sem surtos"
  Payment method (selected): 💵 Dinheiro — "Pagar ao motorista no fim"
    (compact: padding 10px 12px)
  Button: "Solicitar corrida" (btn-primary)

FORBIDDEN: surge pricing multiplier, "schedule for later" option, ride type selector
  (Economy/Comfort/Premium — this app has ONE fare class).
```

### Screen 4 — A procurar (Searching)

```
Layout: column
Top: map (flex: 1)
  Radar animation centered (120×120px):
    3 concentric --primary circles (opacity 0.6 / 0.3 / 0.15)
    center dot (16px, --primary)
  pickup-pin at origin
Bottom card (centered text):
  Status pill: "● A PROCURAR MOTORISTA" (searching variant)
  Title: "A encontrar o seu motorista" (16px, weight 700)
  Subtitle: "Estimativa: Kz 2.800 · ~18 min" / "Aeroporto 4 de Fevereiro" (12px, --text-2)
  Button: "Cancelar (grátis)" (btn-outline danger, btn-sm)

Cancel is FREE here — no driver assigned yet. No penalty.
Radar animates continuously until match or cancel.
```

### Screen 5 — Motorista Atribuído

```
Layout: column
Top: ride-header (dark teal bar)
  Avatar "J" (rgba white bg) | "João Manuel ★ 4.8" / "Toyota Corolla · Branco · LD-1234-A"
  Actions: 💬 (chat, --info) | 📞 (call, --success)
Map (flex: 1):
  driver-marker (--primary) top-left
  pickup-pin (--success) bottom-right
  dashed route line
  SOS FAB (bottom-right, 52px, --danger)
  map-label: "Motorista a 4 min"
Bottom card:
  Left: "Chega em" (10px label) / "4 min" (24px, weight 800, --primary)
  Right: "Viatura" (10px label) / plate-box "LD-1234-A"
  Button: "Cancelar corrida (grátis)" (btn-outline danger, btn-sm)

Cancel still free at this stage (driver en route but no-show fee only applies AFTER driver arrives + 5 min).
```

### Screen 6 — Motorista a Caminho

```
Same structure as screen 5, with differences:
  map-label: "A 200m · a chegar"
  driver-marker closer to pickup-pin (top: 45%, left: 42%)
  Bottom card status pill: "● A CHEGAR · 200m" (arrived variant, --warning)
  ETA: "2 min"
  Helper text (right side): "Reconheça o carro:" / bold "Toyota Corolla Branco"
  No cancel button at this stage (driver almost there — cancellation would need
    the full cancel-with-reason flow, not a simple button).
```

### Screen 7 — Motorista Chegou

```
Layout: column
Top banner (warning-bg, border-bottom --warning):
  "⚠ O SEU MOTORISTA CHEGOU" (11px, weight 700, #92400E, uppercase)
Center (white bg, flex column center):
  Timer ring (72px): "4:32" (counting down from 5:00)
  Label below: "janela de embarque" (12px, --text-3)
  Title: "Vá até ao carro" (18px, weight 700)
  Helper: "Procure:" (12px, --text-2)
  Plate box LARGE: "LD-1234-A" (24px, 2px border, padding 6px 18px)
  Vehicle: "Toyota Corolla · Branco" (13px, weight 600)
  Warning: "Após 5 min sem embarque: taxa de no-show Kz 1.000" (11px, --text-3, max-width 220px)
  Button: "💬 Mensagem ao motorista" (btn-primary, btn-sm, auto-width, padding 0 24px)

The 5-min countdown is MANDATORY. When it hits 0:00, app transitions to no-show fee screen
(not in wireframe — driver cancels, passenger charged Kz 1.000).
NO map on this screen — passenger should be looking at the real car, not the phone.
NO SOS FAB here — ride hasn't started, SOS is for in-trip safety only.
```

### Screen 8 — Em Viagem

```
Layout: column
Top: ride-header (dark teal)
  Avatar "J" | "Em viagem · João ★ 4.8" / "Aeroporto 4 de Fevereiro"
  Actions: 💬 | 📞
Map (flex: 1):
  driver-marker mid-route
  dest-pin (--danger) ahead
  dashed route line to destination
  SOS FAB (bottom-right)
  map-label: "Rota · 6.1 km restantes"
Bottom card:
  Left: "Chegada ao destino" (label) / "14 min" (24px, weight 800, --primary)
  Right: "Comissão" (label) / "Kz 2.800" (14px, weight 700)
  Button row:
    "📍 Partilhar viagem" (btn-outline, btn-sm)
    "💬 Chat" (btn-outline, btn-sm)

NO cancel button — trip in progress. Cancellation during trip requires support intervention.
"Partilhar viagem" generates a live tracking link sent to emergency contacts.
```

### Screen 9 — Pagamento Multicaixa

```
Layout: column, white bg
Header: centered "Pagamento" (header-title)
Center (flex column center):
  Multicaixa icon: 🏦 (80×80px, --warning-bg, radius 20px, 36px font)
  Title: "Multicaixa Express" (18px, weight 700)
  Subtitle: "A abrir a app Multicaixa Express... Confirme Kz 2.800 lá." (13px, --text-2, max-width 220px)
  Fare box: "A pagar" / "2.800 Kz"
  Loading: spinner (16px) + "A aguardar confirmação (≤30s)" (12px, --text-3)
Button: "Mudar método de pagamento" (btn-outline, btn-sm)

Deep-link to Multicaixa Express app (mcx:// or universal link).
Poll backend for confirmation (≤30s timeout). If timeout → show "Mudar método" prominently.
NO manual confirmation by passenger — backend webhook from Multicaixa confirms.
```

### Screen 10 — Pagamento Cartão

```
Layout: column, white bg
Header: centered "Pagamento"
Content (padding 20px 16px):
  Fare box: "Total a pagar" / "2.800 Kz"
  Section label: "Cartão guardado" (11px, uppercase, --text-2)
  Pay method (selected): 💳 Visa •••• 4242 / "Expira 09/27"
  Info banner (--info-bg, border-radius 10px, padding 12px, 11px, #1E40AF):
    "💡 Tokenizado via Stripe. O seu número de cartão não é armazenado."
Button: "Confirmar e pagar Kz 2.800" (btn-primary, margin-top auto)
Link button: "+ Adicionar novo cartão" (btn-ghost, btn-sm)

Charge flow: backend calls Stripe with saved token → confirmation → receipt generation.
NO CVV re-entry for saved cards (Stripe handles re-auth if required).
```

### Screen 11 — Adicionar Cartão

```
Layout: column, white bg
Header: back ← + "Adicionar cartão"
Content (padding 20px 16px):
  Card input box (focused state — --info border + glow):
    Label: "Número do cartão" (10px, uppercase, --text-3)
    Card row: "4242 4242 4242 ••••" (16px, letter-spacing 2px) + "VISA" badge
    Meta: "Validade: 09 / 27" | "CVV: •••"
  PCI badge row: 🔒 PCI-DSS + "Tokenizado via Stripe. PAN nunca sai do dispositivo." (11px, --text-2)
  Security notes (11px, --text-3, line-height 1.5, 4 bullet points):
    • O número é tokenizado em memória pelo Stripe SDK
    • Apenas o token é enviado ao backend
    • CVV nunca armazenado
    • Pode remover o cartão a qualquer momento
  Save toggle row (--surface bg, radius 10px, padding 12px):
    Toggle ON + "Guardar para próximas viagens" (12px, weight 600)
Button: "Adicionar cartão" (btn-primary, margin-top auto)

CRITICAL: Use Stripe SDK CardInputWidget / PaymentSheet.CardField. Do NOT build custom
card number input. This screen is the ONLY place manual card entry happens (passenger is
cardholder). Driver app FORBIDS manual entry — passenger app ALLOWS it.
```

### Screen 12 — Pagamento Dinheiro

```
Layout: column, white bg
Header: centered "Pagamento"
Content:
  Fare box: "Entregar ao motorista" / "2.800 Kz" / note "Dinheiro · Kz exato se possível"
  Change calculator (--surface, radius 10px, padding 14px):
    Label: "Troco a receber" (11px, uppercase, --text-3)
    Row: "Se pagar com Kz 5.000" → "Kz 2.200" (16px, weight 700, --success)
  Warning text (12px, --text-2, line-height 1.5):
    "⚠ Após entregar o dinheiro, confirme abaixo. O motorista também confirma a receção.
     Em caso de divergência, a corrida entra em disputa e é revista pela equipa de apoio."
Button: "✓ Confirmei — entreguei Kz 2.800" (btn-success, margin-top auto)

Double-confirm: both passenger AND driver must confirm. If only one confirms within 5 min,
auto-dispute opens. The button text includes the exact amount.
```

### Screen 13 — Avaliar Motorista

```
Layout: column, white bg, text-align center
Content (padding 24px 20px):
  Label: "Viagem concluída" (11px, --text-3, uppercase, weight 700)
  Amount: "Kz 2.800 pagos" (20px, weight 800)
  Route summary: "Talatona → Aeroporto · 18 min" (12px, --text-2)
  Avatar lg "J" (64px, centered)
  Question: "Como foi a viagem com João?" (14px, weight 700)
  Stars: 5 star buttons (44px), all 5 active (default 5-star)
  Tags (wrap, centered): "Condução segura" (active), "Pontual" (active), "Carro limpo",
    "Simpatia", "Rota eficiente"
  Tip label: "Gorjeta (opcional)" (11px, uppercase, weight 700, --text-2)
  Tip chips: Kz 0 | Kz 200 | Kz 500 (active) | Kz 1.000
Button: "Submeter avaliação" (btn-primary, margin-top auto)

Rating is OPTIONAL — user can skip (add "Saltar" ghost link below button).
Tip is added to the charge if card payment, or handed to driver if cash.
```

### Screen 14 — Chamada In-App

```
FULL-BLEED dark screen (#0F172A)
Status bar: dark bg, white text, muted icons
Call screen (flex column center):
  call-avatar "J" (96px, gradient)
  call-name: "João Manuel" (24px, weight 700)
  call-status-text: "Passageiro · A chamar motorista" (13px, #94A3B8)
  Second line (11px, #64748B): "A caminho do embarque" (ride phase context)
  call-timer: "02:14" (16px, --success, tabular-nums)
  call-encrypted pill: "🔒 Número mascarado · não visível" (11px)
  Actions (gap 24px, margin-top 40px):
    🎤 Mudo (60px, rgba white bg)
    📞 Desligar (72px, --danger bg)
    🔊 Altifalante (60px, rgba white bg)
    Each with 9px label below (white)
  Privacy note: "A chamada é gravada para segurança. O seu número real não é partilhado
    com o motorista." (10px, #64748B, max-width 220px, centered, margin-top 20px)

WebRTC audio call. Number masking MANDATORY — passenger never sees driver's real number,
driver never sees passenger's real number. Recording indicator should show if recording active.
```

### Screen 15 — Chat

```
Layout: column
Top: ride-header (dark teal)
  back ← (rgba bg) | "Motorista · João" / "Número mascarado · LD-1234-A"
Chat list (flex 1, scrollable):
  Messages alternating in/out:
    in:  "Boa tarde! Estou a caminho." (09:44)
    out: "Obrigada! Qual a matrícula?" (09:45)
    in:  "LD-1234-A · Toyota Corolla branco" (09:45)
    out: "✅ Já estou no ponto de encontro" (09:46)
  Each msg: max-width 75%, padding 10px 14px, radius 16px (one corner squared)
  Timestamp: 9px, below message
Quick messages row (horizontal scroll, padding 8px 16px):
  "Onde está?" | "A descer agora" | "Já cheguei" | "Obrigado!"
Input bar (bottom):
  📎 attach | [input field, "Escrever mensagem..."] | ➤ send

MQTT bidirectional. Messages persist offline (queued, sent on reconnect).
Name masking: header shows "Motorista · João" not real name/number.
Attachment: opens photo picker, sends as image message.
```

### Screen 16 — Histórico de Viagens

```
Layout: column, --surface bg
Header: "Histórico de viagens"
Tabs: "7 dias" (active) | "30 dias" | "Este ano"
List (scrollable, padding 12px 16px):
  Trip items (each: --card, radius 12px, 1px border, padding 14px):
    Trip 1 (today):
      Head: "Hoje · 10:08" | "Kz 2.800"
      Route: green dot "Talatona" → red dot "Aeroporto 4 de Fevereiro"
      Footer: "João ★ 5 · Dinheiro" | "📄 Recibo" (--primary)
    Trip 2 (yesterday):
      Head: "Ontem · 18:32" | "Kz 1.450"
      Route: "Miramar" → "Belas Shopping"
      Footer: "Pedro ★ 4 · Cartão •••• 4242" | "📄 Recibo"
    Trip 3 (12 Nov):
      Head: "12 Nov · 08:15" | "Kz 3.200"
      Route: "Casa" → "Trabalho (Talatona)"
Bottom nav: Histórico active

"📄 Recibo" tappable → opens screen 17 (trip detail + receipt).
Empty state: if no trips, show empty-state component ("Sem viagens ainda" + desc).
```

### Screen 17 — Detalhe + Recibo

```
Layout: column, --card bg
Header: back ← + "Detalhe da viagem"
Content (scrollable):
  Section 1 (padding 16px, border-bottom):
    Date: "15 Nov 2026 · 09:43 → 10:08" (11px, --text-3)
    Route visualization:
      green dot "Talatona" / "Rua Comandante Valódia"
      red dot "Aeroporto 4 de Fevereiro" / "Terminal de Partidas"
  Section 2 (padding 16px, border-bottom):
    Label: "Motorista" (uppercase, 11px)
    Avatar "J" + "João Manuel ★ 4.8" / "Toyota Corolla · LD-1234-A"
  Section 3 (padding 16px, border-bottom) — Receipt:
    Label: "Recibo"
    Lines:
      Tarifa base: Kz 1.500
      Distância (8.2 km): Kz 980
      Tempo (25 min): Kz 320
      Total: Kz 2.800 (bold, border-top)
    Footer: "NIF: 5417...301 · Recibo AGT #{{AGT-CODE}}" / "Pago: Dinheiro"
  Section 4 (padding 16px):
    Button: "📄 Descarregar recibo (PDF)" (btn-outline)

The AGT code is populated from the backend (e-invoice confirmation code).
PDF download saves to device. NIF masked in UI for privacy.
```

### Screen 18 — Perfil

```
Layout: column
Header: "Perfil"
Profile section (centered, padding 20px 16px, border-bottom):
  Avatar lg "A" (64px)
  Name: "Ana Silva" (16px, weight 700)
  Phone: "+244 923 456 789" (12px, --text-3)
  Button: "Editar perfil" (btn-outline, btn-sm, auto-width)
Section: "Lugares guardados" (uppercase label, 12px)
  🏠 Casa — "Talatona · Rua Comandante Valódia" ›
  💼 Trabalho — "Talatona · Convention Centre" ›
  + Adicionar lugar (--primary)
Section: "Contactos de emergência" (--surface bg label)
  👤 Maria Silva — "+244 912 345 678 · Mãe" ›
  + Adicionar contacto — "2 de 3"
Other items:
  💳 Métodos de pagamento — "1 cartão · Dinheiro" ›
  🌐 Idioma — "Português (Angola)" ›
  ↪ Terminar sessão (--danger text)
Bottom nav: Perfil active

Emergency contacts max 3. When SOS triggered, all emergency contacts get live trip link.
```

### Screen 19 — Métodos de Pagamento

```
Layout: column, --card bg
Header: back ← + "Métodos de pagamento"
Content (padding 16px):
  Section: "Padrão" (uppercase, 11px)
    Pay method (selected): 💳 Visa •••• 4242 / "Expira 09/27 · Padrão"
  Section: "Outros"
    🏦 Multicaixa Express / "Conta BAI · Ligada"
    💵 Dinheiro / "Pagar ao motorista"
  Button: "+ Adicionar cartão" (btn-outline)
  PCI badge row (--success-bg, radius 10px, padding 12px):
    🔒 PCI-DSS + "Tokenizado via Stripe. PAN nunca armazenado." (10px, #065F46)

Default method has the radio selected. Tapping another makes it default.
"Adicionar cartão" → screen 11.
```

### Screen 20 — SOS / Emergência

```
Layout: column
Top banner (--danger bg, white text, padding 16px, centered):
  "⚠ EMERGÊNCIA" (11px, uppercase, weight 700, opacity 0.9)
  "Viagem em curso" (18px, weight 800)
  "João · LD-1234-A · Talatona → Aeroporto" (12px, opacity 0.85)
Sheet rows (--card bg):
  📍 (info) Partilhar viagem agora — "Enviar link vivo a 2 contactos de emergência" ›
  📞 (danger) Ligar 110 — "Polícia Nacional de Angola" ›
  📞 (danger) Ligar 112 — "Emergência médica" ›
  🤫 (warn) SOS silencioso — "Partilha localização sem alterar o ecrã (toque longo)" ›
Footer (padding 16px):
  "Partilha automática ativada para Maria Silva quando a viagem começou." (11px, --text-3, centered)

SOS silent: long-press (3s) triggers without changing screen — appears normal to driver.
110 = Polícia Nacional (Angola). 112 = medical emergency (Angola).
This screen is reachable from the SOS FAB during active rides.
```

### Screen 21 — Bloquear / Reportar

```
Layout: column, --card bg
Header: back ← + "Reportar motorista"
Content (padding 16px):
  Driver summary (--surface, radius 10px, padding 12px):
    Avatar "J" + "João Manuel ★ 4.8" / "Viagem de hoje · 10:08"
  Section: "Motivo" (uppercase, 11px)
  Tags (left-aligned wrap):
    "Conduta inadequada" (active) | "Conduta perigosa" | "Assédio" |
    "Cobrança incorreta" | "Outro"
  Input: "Descrição (opcional)" label + textarea (height 80px, align top)
  Block toggle (--danger-bg, radius 10px, padding 12px):
    Toggle ON + "Bloquear motorista" (13px, weight 600, #991B1B) /
      "Não voltar a fazer match com João" (11px, --text-2)
  Button: "Submeter reporte" (btn-danger)

Block = permanent (unless unblocked in settings). Report goes to support team.
Required: at least one tag selected. Description optional but recommended.
```

### Screen 22 — Sem Rede

```
Layout: column
Offline banner (--danger-bg, #991B1B):
  spinner (14px, --danger) + "Sem rede — a viagem continua, a tentar reconectar..."
Ride header (dark teal):
  Avatar "J" | "Em viagem · João" / "Aeroporto 4 de Fevereiro"
Map (flex 1, grayscale 0.5 filter):
  map-label: "Rota guardada offline"
  driver-marker, dest-pin, route line (last known positions)
Bottom card:
  Label: "Estado guardado" (11px, uppercase, --text-3)
  Status (14px, weight 600):
    ✓ Localização do motorista (última: 09:57)
    ✓ Rota preservada
    ✓ Mensagens por enviar (1)
    ✓ Pagamento pendente (será cobrado ao reconectar)
  Footer: "A reconectar automaticamente (1s, 2s, 4s, 8s...)" (11px, --text-3)

Exponential backoff reconnect: 1s, 2s, 4s, 8s, 16s, 32s (max).
All state preserved: ride continues, messages queue, payment defers.
Map shows grayscale to visually signal offline.
```

### Screen 23 — Recibo AGT

```
Layout: column, --card bg
Header: back ← + "Recibo"
Content (padding 20px 16px):
  Receipt container (1.5px border, radius 12px, padding 16px):
    Header (centered):
      "Boa Viagem" (14px, weight 800, --primary)
      "NIF 5417...301 · Luanda" (10px, --text-3)
    AGT code section (dashed top+bottom border, padding 8px 0, centered):
      "Recibo AGT" (10px, uppercase, --text-3)
      "#AGT-2026-11-15-02847" (16px, weight 800, monospace)
    Lines:
      Passageiro: Ana Silva
      Data: 15/11/2026 10:08
      Motorista: João Manuel
      Viatura: LD-1234-A
      Percurso: 8.2 km · 25 min
      Total: Kz 2.800 (bold, border-top)
      Pagamento: Dinheiro
    QR code (80×80px, --text bg, white text "QR CODE" placeholder):
      "Verifique em sifp.minfin.gov.ao" (10px, --text-3)
  Button: "📄 Guardar PDF" (btn-primary)
  Link: "📧 Enviar por email" (btn-outline, btn-sm)

AGT code is the official Angolan tax authority confirmation code.
QR code encodes the AGT verification URL. NIF masked in display.
This receipt is legally valid only with the AGT code present.
```

### Screen 24 — Promoções

```
Layout: column, --card bg
Header: back ← + "Promoções"
Content (padding 16px):
  Referral card (gradient --primary → --primary-dark, radius 14px, padding 16px, white text):
    "Convide amigos" (11px, opacity 0.85, uppercase)
    "Ganhe Kz 500 por amigo" (16px, weight 700)
    "Na primeira viagem de cada amigo convidado" (12px, opacity 0.85)
    Code box (rgba white bg, dashed border, radius 8px, padding 8px 12px, centered):
      "OLA-ABC123" (18px, weight 800, letter-spacing 1px)
    Button: "Partilhar código" (btn-ghost, white text, bordered)
  Section: "Promoções ativas"
    List item (bordered card):
      ✓ (success icon) "Bem-vindo" / "Kz 500 de desconto · expira 15/12" → "Kz 500"
  Section: "Tem um código?"
    Input field (placeholder "OLAPROMO")
    Button: "Aplicar código" (btn-primary, btn-sm)
```

---

## 5. Hard Rules — DO NOT

These are the deviations that broke the previous implementation. Each is a hard rule.

### Colors
- **DO NOT** use Material Design default colors (`#6200EE`, `#03DAC6`).
- **DO NOT** use Tailwind default palette (`blue-500`, `gray-200`) — map them to the tokens above.
- **DO NOT** use pure black (`#000000`) for text — use `--text` (`#0F172A`).
- **DO NOT** use opacity hacks on white for backgrounds — use the defined `*-bg` tokens.

### Typography
- **DO NOT** use Roboto alone — the stack starts with `-apple-system` for iOS native feel.
- **DO NOT** use font weight 300 (light) or 900 (black) anywhere.
- **DO NOT** introduce font sizes not in the table in section 1.3.
- **DO NOT** use italic except for legal disclaimers (none in this design).
- **DO NOT** justify text — left-align everything (paragraphs, lists).

### Components
- **DO NOT** use the framework's default `Button`, `TextInput`, `Card` without overriding to match specs.
- **DO NOT** add drop shadows to buttons (only `:active` scale transform).
- **DO NOT** add elevation to cards unless they are bottom sheets (top-edge shadow only).
- **DO NOT** use Material `Switch` default colors — map to `--text-3` (off) / `--success` (on).
- **DO NOT** use rounded `border-radius: 8px` everywhere — use the scale in section 1.5.
- **DO NOT** use hamburger menus — navigation is via bottom nav (3 tabs) and back arrows.

### Screens
- **DO NOT** add an online/offline toggle to the passenger home screen (that's the driver app only).
- **DO NOT** add a ride type selector (Economy/Comfort/Premium) — one fare class only.
- **DO NOT** add surge pricing display — this app uses fixed pricing ("sem surtos").
- **DO NOT** add a "schedule for later" option — this is on-demand only.
- **DO NOT** show the passenger's real phone number anywhere — always masked.
- **DO NOT** add a driver-side manual card entry screen — that's forbidden (PCI-DSS). Passenger app only.
- **DO NOT** add page transitions longer than 250ms — snappy, not cinematic.
- **DO NOT** use modals/dialogs for screen-level navigation — use full screen pushes.
- **DO NOT** add a splash screen with logo animation longer than 1s.
- **DO NOT** add dark mode in v1 — the wireframe is light-mode only.

### Content
- **DO NOT** use English text in the UI — everything is pt-AO Portuguese.
  - "Login" → "Entrar" (but we use "Continuar")
  - "Confirm" → "Confirmar"
  - "Cancel" → "Cancelar"
  - "Settings" → "Definições" (but we use "Perfil")
  - "Payment" → "Pagamento"
  - "Receipt" → "Recibo"
- **DO NOT** use `$` or `€` — currency is always `Kz` (AOA), formatted with thousands separator (dot, not comma): "Kz 2.800" not "Kz 2,800".
- **DO NOT** use 12-hour AM/PM — Angola uses 24-hour: "09:41", "18:32".
- **DO NOT** use `mm/dd/yyyy` — Angola uses `dd/mm/yyyy`: "15/11/2026".
- **DO NOT** use emoji as the ONLY icon — they are placeholders in the wireframe. In production, replace with proper SVG icons (Lucide / Material Symbols / Phosphor) that visually match. Keep the semantic meaning.

### Data
- **DO NOT** store PAN (card number) — always tokenize via Stripe.
- **DO NOT** store CVV — never.
- **DO NOT** show the full NIF in the UI — mask middle digits: "5417...301".
- **DO NOT** show real phone numbers in chat/call — always masked.
- **DO NOT** hardcode driver/passenger data — all from API. The wireframe values ("João Manuel", "LD-1234-A", "Ana Silva") are EXAMPLES for visual reference only.

---

## 6. Verification Checklist

After implementing EACH screen, verify ALL of the following. If any fails, fix before moving on.

### Visual token check
- [ ] Every color used is from the token list (section 1.1). No off-palette hex.
- [ ] Font family is the exact stack (section 1.3). No Roboto-only.
- [ ] Font sizes are from the table. No invented sizes.
- [ ] Font weights are 400/500/600/700/800 only.
- [ ] Border radius values are from the scale (section 1.5).
- [ ] Spacing uses the scale (section 1.4). No random values.

### Component check
- [ ] Buttons are 56px tall (or 40px for btn-sm), radius 14px (or 10px), no elevation.
- [ ] Input fields are 52px tall, radius 12px, 1.5px border.
- [ ] Avatars are circular, correct size per context (38/64/80/96px).
- [ ] Bottom cards have the grabber handle (36×4px, centered, 8px from top).
- [ ] Bottom nav is 60px tall, 3 items, active item uses --primary.
- [ ] Status pills are 10px font, 3px 8px padding, radius 12px, with 6px dot.
- [ ] Fare boxes use the success-variant green palette (not generic green).

### Screen-specific check
- [ ] Login: +244 prefix is non-editable, no country selector.
- [ ] OTP: exactly 6 boxes, auto-advance works, resend countdown 60s.
- [ ] Home: NO online/offline toggle, search bar at top, map fills.
- [ ] Confirm destination: fare RANGE shown (not single price), fixed pricing note.
- [ ] Searching: radar animation visible, cancel is free.
- [ ] Driver assigned: ride-header dark teal, plate visible, call+chat icons.
- [ ] Arrived: timer ring counts down from 5:00, plate is LARGE, no map.
- [ ] In-trip: SOS FAB visible, no cancel button, share trip option.
- [ ] Add card: Stripe widget used (not custom input), PCI badge visible.
- [ ] Cash payment: double-confirm required, change calculator present.
- [ ] Rating: 5 stars, tags wrap, tip chips present, skip option.
- [ ] Call: full-bleed dark, number masking noted, recording note present.
- [ ] Chat: messages alternate sides, quick replies scroll horizontally.
- [ ] History: tabs work, each trip has receipt link, empty state handled.
- [ ] Receipt: AGT code present, NIF masked, QR code placeholder, PDF download.
- [ ] SOS: 110 and 112 numbers, silent SOS option, emergency contacts noted.
- [ ] Offline: banner visible, state preserved list, grayscale map, backoff noted.

### Content check
- [ ] All text is pt-AO Portuguese (no English except "SOS", "PDF", "QR", "Visa").
- [ ] Currency is "Kz" with dot thousands separator: "Kz 2.800".
- [ ] Time is 24-hour: "09:41", "18:32".
- [ ] Date is dd/mm/yyyy: "15/11/2026".
- [ ] Phone numbers masked: "+244 9•• ••• •••" in display contexts.
- [ ] No placeholder text left ("Lorem ipsum", "TODO", "XXX", "【】").

### Interaction check
- [ ] Button `:active` scales to 0.98 (not a color change).
- [ ] Disabled buttons use opacity 0.4 (not gray background).
- [ ] Inputs focus to --primary border (not generic blue).
- [ ] Transitions ≤ 250ms.
- [ ] No loading spinner > 2s without feedback text.
- [ ] Pull-to-refresh where lists exist.
- [ ] Haptic feedback on: star rating, OTP digit entry, SOS long-press, toggle.

---

## 7. Implementation Order

Build in this order to maximize reuse and catch issues early:

1. **Theme setup** — define all tokens as theme constants / StyleSheet / Tailwind config. (Section 1)
2. **Core components** — Button, Input, Avatar, StatusPill, BottomCard, BottomNav, FareBox, RouteViz, RideHeader, ListItem, Toggle. (Section 3.1–3.18)
3. **Screen 1 (Login)** — validates input + button components.
4. **Screen 1b (OTP)** — validates OTP component.
5. **Screen 2 (Home)** — validates map + search bar + chips + bottom nav.
6. **Screen 3 (Confirm)** — validates route viz + fare box + payment method row.
7. **Screen 5 (Driver assigned)** — validates ride header + SOS FAB + plate box.
8. **Screen 7 (Arrived)** — validates timer ring + warning banner.
9. **Screen 13 (Rating)** — validates stars + tags + tip chips.
10. **Screen 11 (Add card)** — validates Stripe integration + PCI badge.
11. **Screen 14 (Call)** — validates WebRTC + dark full-bleed layout.
12. **Screen 15 (Chat)** — validates MQTT + chat bubbles + quick replies.
13. **Remaining screens** — compose from existing components.

---

## 8. Reference

- **Wireframe source of truth:** `wireframe_passenger_app_v1.html` (26 screens, approved)
- **Driver app wireframe (for design system parity):** `wireframe_driver_app_v2.html`
- **Language:** Portuguese (Angola), `pt-AO`
- **Currency:** AOA, symbol `Kz`, dot thousands separator
- **Timezone:** Africa/Luanda (WAT, UTC+1)
- **Date format:** dd/mm/yyyy
- **Time format:** 24-hour

If any instruction in this file conflicts with the wireframe HTML, the **wireframe HTML wins** — open it in a browser and match what you see. This file documents what the wireframe contains; the wireframe is the visual truth.
