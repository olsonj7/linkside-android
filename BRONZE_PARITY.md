# Android ↔ iOS parity

**Source of truth for features:** the **iOS app only** — `linkside-ios/Linkside/Linkside/` (Views, ViewModels, `HomeView.swift`, `ContentView.swift`, `AppDelegate.swift`).  
**Source of truth for API:** `linkside-ios/Linkside/Linkside/Services/ApiService.swift`  
**Tier matrix:** `linkside-ios/.github/copilot-instructions.md`  
**Backend (shared):** `linkside-ios/linkside-sms-backend/` — all API/DB changes go there, not in this repo.

The `linkside-ios` git repo is a monorepo. **Do not** treat these as iOS app features when scoring Android parity:

- `linkside-ios/docs/` — marketing site (getlinkside.com)
- `linkside-ios/linkside-web/` — web app
- `linkside-ios/specs/` — design notes, not shipped iOS UI

A page or waitlist on the marketing site, or a screen in the web app, is not a reason to build it on Android. Compare only what a user can do in the iOS app.

**QA for devices:** see [INTERNAL_QA_CHECKLIST.md](./INTERNAL_QA_CHECKLIST.md)

Re-scan workflow: compare against iOS `Linkside/Linkside/Views/` and `ApiService.swift` (not `docs/` or `linkside-web/`), then update the status columns. Last full scan: **Dec 2, 2026**.

Legend: ✅ done · ⚠️ partial · ❌ missing · — out of scope / skip. Size = rough Android effort (S / M / L / XL).

## Subscriptions flag

`FeatureFlags.SUBSCRIPTIONS_ENABLED` (Android), `FeatureFlags.subscriptionsEnabled` (iOS) and `SUBSCRIPTIONS_ENABLED` (backend) are all **off**. While off, `User.isSilver` / `isGold` are true for everyone and tier badges / upsell UI are hidden — every "Silver" or "Gold" feature below is effectively free. Flip all three together.

Do **not** build in-app purchases, upgrade sheets or Manage Subscription until the flag is on.

**Plan:** the whole app stays free on iOS and Android for now. If paid tiers return, existing users will be grandfathered (decided server-side, e.g. a signup cutoff) and Android will need Google Play Billing plus a backend purchase-verification endpoint (iOS already has `/purchase/verify`).

## Shell & navigation

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Tabs | Home · Simulators · Trips · Tourneys · Profile | Home · Simulators · Trips · Tourneys · Profile | M | Golfers moved into Home cards. Simulators placeholder until Batch 5 |
| Home action cards (Book / Plan / Organize / Crew / Track) | ✅ | ✅ | M | Glow Golf hidden; Create Trip coming-soon; Swing Check is live |
| Notifications inbox | ✅ | ✅ | | |
| Notifications-denied Home banner | ✅ | ✅ | | `PushOffBanner` |
| Deep links (`linkside://tournament`, `trip`, `expo`) | ✅ | ✅ | | `tournament/<id>?group=`, `trip/<id>`, `outing/<id>`, `expo?event=` |
| Expo prize card | ✅ | ✅ | M | `ExpoCardScreen` + `linkside://expo?event=` |
| Share Linkside with a friend | ✅ | ✅ | | Profile share of `getlinkside.com/get` |

## Auth & account

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Phone OTP / email / forgot password | ✅ | ✅ | | |
| Google Sign-In | ✅ | ⚠️ | S | Config: Android OAuth client + Play App Signing SHA-1 |
| Apple Sign-In / link Apple | ✅ | — | | Optional on Android; skip |
| Guest auth | API only | — | | iOS has `/auth/guest` but no Welcome button |
| Name onboarding / phone setup / link email & Google | ✅ | ✅ | | |
| Avatar upload / delete | ✅ | ✅ | | |
| Delete account | ✅ | ✅ | | |
| SMS consent synced to server | ✅ | ✅ | | `/me/sms-consent` |
| Notification category prefs synced to server | ✅ | ✅ | | Profile → "What to notify me about" |
| Change phone | ✅ | ✅ | | `ChangePhoneView`; Edit Profile → Change |

## Tee times

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Create / edit / cancel / RSVP | ✅ | ✅ | | |
| Group size 1–20 | ✅ | ✅ | | Create + edit steppers |
| Time windows / play format / green fee | ✅ | ✅ | | |
| Manage invitees, bump, invite access, send pending | ✅ | ✅ | | Tee-time invite access is done |
| Group chat, reactions, mentions, photos | ✅ | ✅ | | Unread badge + uploader can delete photos |
| Total score, view scorecards, shared scoreboard | ✅ | ✅ | | Hole-by-hole entry + scan |
| Round summary / Player of the Day | ✅ | ✅ | | Generate recap is Silver-gated |
| Course conditions + AI weather summary | ✅ | ✅ | | AI summary unlocked by the flag |
| Course local time note | ✅ | ✅ | | `CourseLocalTimeNote` |
| Year on tee-time dates | ✅ | ✅ | | Cards, chat, recap |
| RSVP notes + notify-on-yes | ✅ | ✅ | | Tee times |
| Create / edit past dates with confirm | ✅ | ✅ | | |
| Manual hole-by-hole scorecard entry / delete | ✅ | ✅ | | `HoleByHoleEntryScreen` |
| AI scorecard scan | ✅ Silver | ✅ | | Photo picker → `…/scorecards/scan` + batch save |
| Generate AI round recap | ✅ Silver | ✅ | | `POST /tee-times/{id}/recap` |
| Add to Calendar / directions | ✅ Silver | ✅ | | Silver-gated; unlocked while subscriptions flag is off |
| Invite Autopilot | ✅ Silver | ✅ | L | Create nested `autopilot` + detail disable; Silver-gated |
| Team name / handicaps on tee time | ✅ | ✅ | | `GET …/handicaps` on invite rows |
| Course specs review | ✅ | ✅ | | Specs lookup, tee picker, scan-for-pars on Enter Scores |
| Local 24h / 1h tee-time reminders | ✅ | ✅ | | WorkManager; cancelled on sign-out |
| Install QR / share download URL | ✅ | ✅ | | `https://getlinkside.com/get` |
| GolfNow / Find Tee Times | shelved | — | | iOS Home card is "coming soon" only |

## Golfers & groups

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Saved golfers, manual add, contacts import, status badges, SMS opt-in | ✅ | ✅ | | |
| Friend groups CRUD | ✅ | ✅ | | 3-group limit lifted by the flag |
| Reorder groups (Autopilot priority) | ✅ Silver | ✅ | S–M | Edit + up/down; `PUT /friend-groups/reorder` |
| Golfer avatars | ✅ | ✅ | | Tee-time and trip invitees via `/users/avatars` |

## Idea threads

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Create / view / vote / chat | ✅ | ✅ | | |
| Convert thread → tee time | ✅ | ✅ | | `POST /idea-threads/{id}/convert` |
| Leave thread (non-creator) | ✅ | ✅ | | `POST /idea-threads/{id}/leave` |
| Members sheet | ✅ | ✅ | | |
| Delete thread (creator) | ✅ | ✅ | | List delete/leave |

## Outings

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Multi-slot outing create, Home section, detail, RSVP, assign, edit, cancel, push | ✅ | ✅ | L | `CreateTeeTimeScreen(isOuting)`, `OutingDetailScreen`, `/outings/*` |
| Past outings in Profile | ✅ | ✅ | S | Merged into Previous Rounds |

## Trips

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Invitee: view, RSVP, chat, photos, linked tee times | ✅ | ✅ | | Avatar-strip roster; uploader can delete photos |
| Deposit toggle | ✅ | ✅ | | |
| Balance Paid/Unpaid | ✅ | ✅ | | |
| Announcements (view + host post) | ✅ | ✅ | | Host edit/delete |
| Polls | ✅ | ✅ | | |
| RSVP notify-on-yes | ✅ | ✅ | | Trip-level toggle, default on |
| Allow invite / CAN INVITE on trip roster | ✅ | ✅ | | Host taps a golfer |
| Create / edit / delete trip, manage invitees | ✅ Silver | ✅ | L | `CreateGolfTripView`, `EditGolfTripView`, `ManageTripInviteesView` — Batch 6 |
| Trip payments (Stripe) | ✅ Silver | ✅ | L | `…/payment-info`, `…/payment-intent`, Stripe Connect onboard — Batch 6 |
| Trips tab + list photos | ✅ Silver | ✅ | S | Upcoming / Past / Declined + resort photo + create — Batch 6 |
| Trip deep link `linkside://trip/<id>` | ✅ | ✅ | | |

## Tournaments

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Browse / register / withdraw / participants | ✅ | ✅ | | |
| Entry products | ✅ | ✅ | M | Join screen tickets + add-ons — Batch 7 |
| Pay entry fee (Stripe) | ✅ | ✅ | L | PaymentSheet + waitlist + invited-teammate confirm — Batch 7 |
| My Team | ✅ | ✅ | M | Members, add teammates, SMS — Batch 7 |
| Weather / announcements / prizes / sponsors (player view) | ✅ | ✅ | M | Batch 7 |
| Hosting suite (create, groups, check-in, sponsors, prizes, announcements, Stripe Connect, cart signs) | ✅ Gold | ✅ | XL | Batches 8–9 |
| Tourneys tab | ✅ Gold | ✅ | S | List + hosting |
| Match Play / Skins | coming soon | — | | Hidden on iOS; do not build |

## Scoring & stats

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Previous rounds | ✅ | ✅ | | Profile **Previous Rounds** + Home Track card |
| Stats / handicap index | ✅ | ✅ | | Profile → My Stats (`/me/stats`) |
| AI Swing Check + Saved Swings | ✅ Silver | ✅ | L | Record/library, ML Kit pose, `/swing/analyze`, local Saved Swings |
| Share cards | ✅ | ✅ | | Scorecard + recap + POTD; QR → `getlinkside.com/get` |

## Simulator rentals

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Catalog, availability, quote, weather, discount, booking, payment, my bookings | ✅ | ✅ | L | `SimulatorRentalsView`, `SimulatorBookingView`, `/simulator/*` — Batch 5 |
| 7-day notice, rental agreement, service-area note | ✅ | ✅ | S | Batch 5 |
| Admin bookings + delivery signature | ✅ admin | ✅ | M | Matches iOS `AdminSimulatorView`; change booking stays on web admin |

## Profile & misc

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Edit profile, favorites, dark mode, default group size, declined lists, sign out | ✅ | ✅ | | |
| Help & Support (`support@getlinkside.com`) | ✅ | ✅ | | |
| Invite & Earn (referrals) | deleted Nov 2026 | — | | Do not port |
| Glow Golf waitlist | ✅ coming soon | — | | Hidden on Android |
| Staff admin hub | ✅ admin | ✅ | M | Profile → STAFF → Admin (isAdmin) |
| Crash report upload | ✅ | ✅ | S | Uncaught exceptions → `/internal/crash-report` |

## Skip for now

- **Invite Contest** — still on iOS (`ContestCardView`, `linkside://contest`); contests are run from the admin site. Removed from Android; do not port.
- **Invite & Earn** — deleted from iOS Nov 9, 2026.
- **Glow Golf waitlist** — hidden on Android for now (coming soon on iOS).
- **In-app purchases / Manage Subscription** — subscriptions flag is off. `TierUpsellSheet` is in place so paid gates can be turned on later without rewriting screens.
- **GolfNow / online tee-time booking** — iOS shows coming soon; full GolfNow UI is unlinked.
- **Leagues, Match Play, Skins** — coming soon / hidden on iOS.
- **Brand Kit export** — DEBUG-only on iOS.
- **Apple Sign-In, guest login** — skip (guest has no iOS Welcome button).
- **Simulator change booking / discount codes / blackouts** — web admin (`docs/admin.html`) only; not in the iOS app, so not on Android.

## Build order

See [ROADMAP.md](./ROADMAP.md) for the batched release plan.

**Done:** subscriptions-off flag, Google Sign-In, tournament deep links, server SMS consent + notification prefs, golfer avatars, Batch 1 quick wins, Batch 2 scoring & stats, install URL `https://getlinkside.com/get`, Batch 3 catch-up on shipped screens, Batch 4 tab shell + outings, Batch 5 payments + simulator rentals, Batch 6 trip hosting, Batch 7 tournament player flows, Batch 8 tournament hosting I, Batch 9 tournament hosting II, Batch 10 Invite Autopilot + Expo, Batch 11 AI Swing Check + staff admin.

**Next:** none — ROADMAP batches 3–11 are shipped (merge #1→#11).
