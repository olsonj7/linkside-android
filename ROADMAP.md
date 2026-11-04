# Android → iOS parity roadmap

Goal: every user-facing feature in `linkside-ios` ships on Android, delivered in batches that are each built, tested on device, and released to Play.

Feature-by-feature status lives in [BRONZE_PARITY.md](./BRONZE_PARITY.md). This file is the delivery plan.

**Scope:** ~95 iOS screens vs ~40 Android screens. Everything is free (subscriptions flag off on both apps), so "Silver/Gold" features are in scope.
**Out of scope:** Invite Contest (admin-site driven), in-app purchases / upsells, GolfNow "Find Tee Times" (shelved on iOS), Brand Kit export (dev-only).

## Silver & Gold features

The whole iOS app is free today, and Android matches that. **Paid gates stay in the code.** Every Silver/Gold feature checks `user.hasTier(...)` and shows `TierUpsellSheet` when it fails. With `FeatureFlags.SUBSCRIPTIONS_ENABLED = false`, those checks pass for everyone.

When we turn paid tiers on later, existing users can be grandfathered (keep their current access) and new users can be charged. Flip the iOS flag, the Android flag, and the backend `SUBSCRIPTIONS_ENABLED` env var together. Play Billing is a separate project at that point.

| Tier feature (iOS tier matrix) | Android |
|---|---|
| **Silver:** AI weather summary | ✅ Done |
| **Silver:** Unlimited friend groups | ✅ Done |
| **Silver:** AI-written invite texts (tee times and trips) | ✅ Automatic (backend) |
| **Silver:** Add to Calendar / directions | ✅ Done (gated; unlocked while flag is off) |
| **Silver:** Hole-by-hole score entry, AI scorecard scan, AI round recap | Batch 2 |
| **Silver:** Create and manage golf trips | Batch 5 |
| **Silver:** AI Swing Check | Batch 10 |
| **Gold:** Tournament creation and management | Batches 7–8 |
| **Gold:** Leagues | Not built on iOS yet |

## How each batch runs

1. **Re-scan iOS first.** `git log` on `linkside-ios` since the last batch; add any new iOS work to that batch or the backlog.
2. **Build on `develop`** against the dev backend (debug build).
3. **Test on device** with the batch's checklist (add it to `INTERNAL_QA_CHECKLIST.md`). Test on the dev backend, then once on production with the release build.
4. **Release:** bump `versionCode` / `versionName`, build the bundle, upload to open testing, then promote to production.
5. **Update** `BRONZE_PARITY.md` statuses.

Backend changes, if any, go in `linkside-ios/linkside-sms-backend` (`develop` → `main`) and must deploy before the Android release.

## Batches

Sizes: S ≈ ½ day · M ≈ 1–2 days · L ≈ 3–5 days. A batch is roughly one week.

### Batch 1 — Quick wins (no new infrastructure)
| Item | iOS reference | Size |
|------|---------------|------|
| Convert idea thread → tee time | ✅ |
| RSVP notes (tee times + trips) | ✅ |
| Add to Calendar + course directions (Silver-gated) | ✅ |
| Local 24h / 1h tee-time reminders | ✅ |
| Change phone number | ✅ |
| Team name on trip tee times | ✅ |
| Trip invitee avatars | ✅ |
| Course photo fallback + search filtering | Already on Android / backend |
| Glow Golf waitlist | ✅ |
| Handicaps on tee times (`GET …/handicaps`) | Moved to Batch 2 with scoring |

### Batch 2 — Scoring & stats
| Item | iOS reference | Size |
|------|---------------|------|
| Hole-by-hole score entry + delete scorecard | `HoleByHoleEntryView`, `…/scorecards/manual`, `DELETE …/scorecards/{id}` | L |
| Course specs / tee selection | `CourseSpecsReviewSheet`, `/courses/specs*` | M |
| AI scorecard scan (camera / photo → backend) | `TeeTimeScorecardView`, `…/scorecards/scan`, `/scorecard/scan*` | M |
| Generate AI round recap | `POST /tee-times/{id}/recap` | S |
| Previous Rounds screen | `PreviousRoundsView` | S |
| Stats + Linkside handicap index | `StatsView`, `/me/stats`, `/me/handicap-index` | M |
| Scorecard / recap share cards parity | `ScorecardShareCard`, `RecapShareCard` | S |

### Batch 3 — App shell + Outings
| Item | iOS reference | Size |
|------|---------------|------|
| Tabs: Home · Simulators · Trips · Tourneys · Profile (Golfers moves into Home / Profile) | `ContentView`, `HomeActionCards` | M |
| Home action cards (Book / Plan / Organize / Crew / Track) | `HomeActionCards` | M |
| Outings: create, Home section, detail, RSVP, assign, edit, push route | `CreateTeeTimeView(isOuting:)`, `OutingDetailView`, `EditOutingView`, `/outings/*` | L |

Simulators / Trips / Tourneys tabs can show their existing content or a placeholder until their batches land.

### Batch 4 — Payments foundation + Simulator rentals
| Item | iOS reference | Size |
|------|---------------|------|
| Stripe Android SDK PaymentSheet + Google Pay (shared component) | `StripePaymentSheet` usage | M |
| Rentals landing, catalog, packages, add-ons, service-area note | `SimulatorRentalsView` | M |
| Availability calendar, travel quote, weather, discount codes | `SimulatorAvailabilityCalendarView`, `/simulator/*` | M |
| Booking + deposit payment, balance checkout | `SimulatorBookingView`, `…/payment-sheet`, `…/balance-checkout` | L |
| My Bookings + booking detail | `SimulatorMyBookingsView`, `SimulatorBookingDetailView` | M |

Needs: Stripe publishable key per environment in `build.gradle.kts`.

### Batch 5 — Trip hosting
| Item | iOS reference | Size |
|------|---------------|------|
| Trips list tab (hosted + invited, organized like iOS) | `GolfTripsListView` | S |
| Create / edit / delete trip | `CreateGolfTripView`, `EditGolfTripView` | L |
| Manage trip invitees, invite access, status updates | `ManageTripInviteesView` | M |
| Trip payments (Stripe) + payment info | `GolfTripDetailView`, `…/payment-intent` | M |
| Trip tee time detail parity (roster auto-assign, team name, order) | `TripTeeTimeDetailView` | M |
| Delete trip photos | `DELETE …/photos/{id}` | S |

### Batch 6 — Tournaments for players
| Item | iOS reference | Size |
|------|---------------|------|
| Join flow parity: products, playing group pick, `?group=` links | `TournamentJoinView` | L |
| Entry fee payment (Stripe) | `TournamentJoinView` | M |
| My Team + team invites | `TournamentMyTeamView` | M |
| Tournament weather card, announcements, prize holes, sponsors (view) | `TournamentWeatherCard`, `TournamentDetailView` | M |

### Batch 7 — Tournament hosting I
| Item | iOS reference | Size |
|------|---------------|------|
| Create tournament + setup wizard, edit, cancel | `CreateTournamentView`, `TournamentSetupWizardView`, `EditTournamentView` | L |
| Products / entries | `ManageProductsView`, `AddProductView`, `CreateTournamentEntryView` | M |
| Manage participants, manual entry, payments / refunds | `ManageTournamentParticipantsView`, `ManualParticipantEntrySheet` | L |
| Stripe Connect onboarding / status | `AccountView`, `/stripe/connect/*` | M |

### Batch 8 — Tournament hosting II
| Item | iOS reference | Size |
|------|---------------|------|
| Groups / carts board, auto-assign | `TournamentGroupsView` | L |
| Check-in desk | `TournamentCheckInView` | M |
| Sponsors, prize holes, announcements (host) | `TournamentSponsorsView`, `AddEditSponsorView`, `TournamentPrizeHolesView`, `TournamentAnnouncementSheet` | M |
| Player tracking | `TournamentPlayerTrackingView` | M |
| Cart signs PDF + QR codes, send invites | `CartSignsPDF`, `QRCode` | M |

### Batch 9 — Host power tools
| Item | iOS reference | Size |
|------|---------------|------|
| Invite Autopilot + friend-group reorder | `CreateTeeTimeView` autopilot, `PUT /friend-groups/reorder`, `…/disable-autopilot` | L |
| Invite & Earn (referrals, no contest) | `ReferralView`, `InviteEarnPromoSheet` | M |
| Expo prize card + `linkside://expo` link | `ExpoCardView`, `ExpoViewModel` | M |

### Batch 10 — AI Swing Check, admin, extras
| Item | iOS reference | Size |
|------|---------------|------|
| AI Swing Check (video capture, pose via ML Kit, `/swing/analyze`, history) | `SwingAnalysisView`, `SwingResultDetail`, `SwingAnalysisViewModel` | L |
| Staff admin hub + simulator admin (bookings, delivery signature, add-ons) | `AdminSimulatorView`, `/admin/simulator/*` | M |
| Crash report upload | `/internal/crash-report` | S |
| Apple / guest sign-in (optional on Android) | `AppleSignInButton`, `/auth/guest` | M |

## Risks & decisions

- **Payments:** simulator rentals, tournament fees and trip costs are real-world services, so Stripe (not Play Billing) is allowed. Batch 4 builds one shared payment component reused by Batches 5–7.
- **Swing Check** depends on on-device pose detection (iOS uses Apple Vision); Android needs ML Kit and is the riskiest item, so it is last.
- **iOS keeps moving.** Re-scan at the start of each batch; small iOS changes ride along with the matching batch.
- **Subscriptions:** stay off. If paid tiers return, Play Billing is a separate project (see `BRONZE_PARITY.md`).
