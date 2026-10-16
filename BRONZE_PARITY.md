# Android ↔ iOS parity

**Source of truth for features:** `linkside-ios/Linkside/Linkside/` (Views, ViewModels, `HomeView.swift`, `ContentView.swift`, `AppDelegate.swift`)  
**Source of truth for API:** `linkside-ios/Linkside/Linkside/Services/ApiService.swift`  
**Tier matrix:** `linkside-ios/.github/copilot-instructions.md`  
**Backend (shared):** `linkside-ios/linkside-sms-backend/` — all API/DB changes go there, not in this repo.

**QA for devices:** see [INTERNAL_QA_CHECKLIST.md](./INTERNAL_QA_CHECKLIST.md)

Re-scan workflow: compare against iOS `Views/` and `ApiService.swift`, then update the status columns. Last full scan: Oct 2026 (iOS ~150 API routes, Android ~65).

Legend: ✅ done · ⚠️ partial · ❌ missing · — out of scope / skip. Size = rough Android effort (S / M / L / XL).

## Subscriptions flag

`FeatureFlags.SUBSCRIPTIONS_ENABLED` (Android), `FeatureFlags.subscriptionsEnabled` (iOS) and `SUBSCRIPTIONS_ENABLED` (backend) are all **off**. While off, `User.isSilver` / `isGold` are true for everyone and tier badges / upsell UI are hidden — every "Silver" or "Gold" feature below is effectively free. Flip all three together.

Do **not** build in-app purchases, upgrade sheets or Manage Subscription until the flag is on.

**Plan:** the whole app stays free on iOS and Android for now. If paid tiers return, existing users will be grandfathered (decided server-side, e.g. a signup cutoff) and Android will need Google Play Billing plus a backend purchase-verification endpoint (iOS already has `/purchase/verify`).

## Shell & navigation

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Tabs | Home · Simulators · Trips · Tourneys · Profile | Home · Golfers · Profile | M | iOS moved Golfers into Home cards / Account |
| Home action cards (Book / Plan / Organize / Crew / Track) | ✅ | ❌ | M | `HomeActionCards.swift` |
| Notifications inbox | ✅ | ✅ | | |
| Deep links (`linkside://tournament`, `expo`) | ✅ | ⚠️ | S | `tournament/<id>` opens the tournament; `?group=` prefill and `expo` not handled |
| Expo prize card | ✅ | ❌ | M | `ExpoCardView` |

## Auth & account

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Phone OTP / email / forgot password | ✅ | ✅ | | |
| Google Sign-In | ✅ | ⚠️ | S | Config: Android OAuth client + Play App Signing SHA-1 |
| Apple Sign-In / link Apple | ✅ | — | M | Optional on Android |
| Guest auth | ✅ | ❌ | S | `/auth/guest` |
| Name onboarding / phone setup / link email & Google | ✅ | ✅ | | |
| Avatar upload / delete | ✅ | ✅ | | |
| Delete account | ✅ | ✅ | | |
| SMS consent synced to server | ✅ | ✅ | | `/me/sms-consent` |
| Notification category prefs synced to server | ✅ | ✅ | | Profile → "What to notify me about" |
| Change phone | ✅ | ⚠️ | S | `ChangePhoneView`; Android only has the link-phone gate |

## Tee times

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Create / edit / cancel / RSVP | ✅ | ✅ | | |
| Time windows / play format / green fee | ✅ | ✅ | | |
| Manage invitees, bump, invite access, send pending | ✅ | ✅ | | |
| Group chat, reactions, mentions, photos | ✅ | ✅ | | |
| Total score, view scorecards, shared scoreboard | ✅ | ✅ | | View-only scorecards |
| Round summary / Player of the Day | ✅ | ✅ | | |
| Course conditions + AI weather summary | ✅ | ✅ | | AI summary unlocked by the flag |
| RSVP notes | ✅ | ⚠️ | S | `RSVPNoteSheet` — verify Android |
| Manual hole-by-hole scorecard entry / delete | ✅ | ❌ | L | `HoleByHoleEntryView`, `…/scorecards/manual` |
| AI scorecard scan | ✅ Silver | ❌ | L | `/scorecard/scan*`, `…/scorecards/scan` |
| Generate AI round recap | ✅ Silver | ❌ | M | `POST /tee-times/{id}/recap`; Android only views |
| Add to Calendar / directions | ✅ Silver | ❌ | M | `AddToCalendarButtons` |
| Invite Autopilot | ✅ Silver | ❌ | L | Create flow + `disable-autopilot`; needs group reorder |
| Team name / handicaps on tee time | ✅ | ⚠️ | M | `team-name`, `handicaps` APIs |
| Course specs review | ✅ | ❌ | M | `CourseSpecsReviewSheet`, `/courses/specs*` |
| Local 24h / 1h tee-time reminders | ✅ | ❌ | M | iOS `NotificationService` |
| GolfNow / Find Tee Times | shelved | — | | iOS shows "coming soon" |

## Golfers & groups

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Saved golfers, manual add, contacts import, status badges, SMS opt-in | ✅ | ✅ | | |
| Friend groups CRUD | ✅ | ✅ | | 3-group limit lifted by the flag |
| Reorder groups (Autopilot priority) | ✅ Silver | ❌ | S–M | `PUT /friend-groups/reorder` |
| Golfer avatars | ✅ | ⚠️ | S | Tee-time invitees done; trip invitees still initials (`/users/avatars`) |

## Idea threads

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Create / view / vote / chat | ✅ | ✅ | | |
| Convert thread → tee time | ✅ | ❌ | M | `POST /idea-threads/{id}/convert` |

## Outings

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Multi-slot outing create, Home section, detail, RSVP, assign, push | ✅ | ❌ | L | `CreateTeeTimeView(isOuting:)`, `OutingDetailView`, `/outings/*` |

## Trips

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Invitee: view, RSVP, chat, photos, linked tee times | ✅ | ✅ | | |
| Deposit / balance toggles, announcements, polls | ✅ | ✅ | | |
| Create / edit / delete trip, manage invitees | ✅ Silver | ❌ | L | `CreateGolfTripView`, `EditGolfTripView`, `ManageTripInviteesView` |
| Trip payments (Stripe) | ✅ Silver | ❌ | L | `…/payment-info`, `…/payment-intent` |
| Trips tab | ✅ Silver | ❌ | S | Android reaches trips from Home |

## Tournaments

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Browse / register / withdraw / participants | ✅ | ✅ | | |
| Entry products | ✅ | ⚠️ | M | |
| Pay entry fee (Stripe) | ✅ | ❌ | L | |
| Hosting suite (create, groups, check-in, sponsors, prizes, announcements, Stripe Connect) | ✅ Gold | ❌ | XL | Many `Views/Tournament*.swift`; also on linkside-web |
| Tourneys tab | ✅ Gold | ❌ | S | |

## Scoring & stats

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Previous rounds | ✅ | ⚠️ | S | Android shows them on Profile only |
| Stats / handicap index | ✅ | ❌ | M–L | `StatsView`, `/me/stats`, `/me/handicap-index` |
| AI Swing Check | ✅ Silver | ❌ | L | `SwingAnalysisView`, `/swing/analyze` |
| Share cards | ✅ | ⚠️ | S | |

## Simulator rentals

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Catalog, availability, quote, weather, discount, booking, payment, my bookings | ✅ | ❌ | L | `SimulatorRentalsView`, `SimulatorBookingView`, `/simulator/*` |
| Admin bookings + delivery signature | ✅ admin | ❌ | M | `AdminSimulatorView` |

## Profile & misc

| Feature | iOS | Android | Size | Notes |
|---------|-----|---------|------|-------|
| Edit profile, favorites, dark mode, default group size, declined lists, sign out | ✅ | ✅ | | |
| Invite & Earn (referrals, non-contest) | ✅ | ❌ | M | `ReferralView` |
| Glow Golf waitlist | ✅ | ❌ | S | `/waitlist` |
| Staff admin hub | ✅ admin | ❌ | M | `AdminHomeView` |
| Crash report upload | ✅ | ❌ | S | `/internal/crash-report` |

## Skip for now

- **Invite Contest** — removed from Android; contests are run from the admin site.
- **In-app purchases / upsells / Manage Subscription** — subscriptions flag is off.
- **GolfNow**, **Leagues**, **Brand Kit export** — shelved or dev-only on iOS.

## Build order

1. ~~Mirror the subscriptions-off flag~~ ✅
2. Google Sign-In config (S, Google Cloud console) · ~~deep links~~ · ~~server SMS consent + notification prefs~~ · ~~golfer avatars on tee times~~ (trip avatars remain)
3. Idea thread → tee time (M)
4. Manual scorecard entry + delete (L)
5. Outings (L)
6. Stats / handicap, Add to Calendar, local reminders, Glow Golf waitlist (S–M each)
7. Simulator rentals (L)
8. Trip hosting + payments, Invite Autopilot + group reorder, AI scan / recap / Swing Check (L each)
9. Tournament hosting (XL), admin tools, Apple / guest sign-in
10. In-app purchases once subscriptions are re-enabled
