# Android → iOS parity roadmap

Goal: every user-facing feature in `linkside-ios` ships on Android, delivered in batches that are each built, tested on device, and released to Play.

Feature-by-feature status lives in [BRONZE_PARITY.md](./BRONZE_PARITY.md). This file is the delivery plan.

**Last iOS re-scan:** Dec 2, 2026 (`Linkside/Linkside/` only). Both apps use 5 tabs (Home · Simulators · Trips · Tourneys · Profile) with Home action cards. Subscriptions are off on both, so Silver/Gold features are in scope.

**Out of scope:** Invite Contest (`ContestCardView` / `linkside://contest` — still on iOS, run from the admin site), in-app purchases / upsells, GolfNow "Find Tee Times" (shelved on iOS), Brand Kit export (dev-only), Glow Golf waitlist (iOS coming-soon; hidden on Android), Apple Sign-In, guest login (iOS has the API but no Welcome button).

**Removed from this plan:** Invite & Earn / referrals — iOS deleted those screens Nov 9, 2026.

## Silver & Gold features

The whole iOS app is free today, and Android matches that. **Paid gates stay in the code.** Every Silver/Gold feature checks `user.hasTier(...)` and shows `TierUpsellSheet` when it fails. With `FeatureFlags.SUBSCRIPTIONS_ENABLED = false`, those checks pass for everyone.

When we turn paid tiers on later, existing users can be grandfathered (keep their current access) and new users can be charged. Flip the iOS flag, the Android flag, and the backend `SUBSCRIPTIONS_ENABLED` env var together. Play Billing is a separate project at that point.

| Tier feature (iOS tier matrix) | Android |
|---|---|
| **Silver:** AI weather summary | ✅ Done |
| **Silver:** Unlimited friend groups | ✅ Done |
| **Silver:** AI-written invite texts (tee times and trips) | ✅ Automatic (backend) |
| **Silver:** Add to Calendar / directions | ✅ Done (gated; unlocked while flag is off) |
| **Silver:** Hole-by-hole score entry, AI scorecard scan, AI round recap | ✅ Done (gated; unlocked while flag is off) |
| **Silver:** Create and manage golf trips | ✅ Done |
| **Silver:** AI Swing Check | Batch 11 |
| **Gold:** Tournament creation and management | ✅ Done |
| **Gold:** Leagues | Not built on iOS yet |

## How each batch runs

1. **Re-scan the iOS app first.** `git log` on `linkside-ios` **limited to `Linkside/`** since the last batch (`git log -- Linkside/`). Ignore `docs/` (marketing site) and `linkside-web/` (web app). Add only iOS-app work to that batch or the backlog.
2. **Build on `develop`** against the dev backend (debug build).
3. **Test on device** with the batch's checklist (add it to `INTERNAL_QA_CHECKLIST.md`). Test on the dev backend, then once on production with the release build.
4. **Release:** bump `versionCode` / `versionName`, build the bundle, upload to open testing, then promote to production.
5. **Update** `BRONZE_PARITY.md` statuses.

Backend changes, if any, go in `linkside-ios/linkside-sms-backend` (`develop` → `main`) and must deploy before the Android release.

## Batches

Sizes: S ≈ ½ day · M ≈ 1–2 days · L ≈ 3–5 days. A batch is roughly one week.

### Batch 1 — Quick wins — ✅ done
Convert idea thread → tee time, RSVP notes, Add to Calendar + directions, local reminders, change phone, team name, trip invitee avatars.

### Batch 2 — Scoring & stats — ✅ done
Hole-by-hole entry, course specs / tee selection, AI scorecard scan, AI recap, Previous Rounds, Stats + handicap index, share cards. Install QR / share links use `https://getlinkside.com/get`. Past tee times can be created/edited with a confirm dialog.

### Batch 3 — Catch-up on shipped screens — ✅ done
iOS kept shipping on tee times, trips, home, and threads after Android Batch 1–2. Do this before the tab-shell rewrite so existing screens match current iOS.

| Item | iOS reference | Size |
|------|---------------|------|
| Create tee time group size **1–20** (edit already allows 20; create is still 2–4 chips) | `TeeTime.golfersRange`, `CreateTeeTimeView` | S |
| Home banner when notifications are denied (open system settings; re-register on return) | `PushOffBanner` | S |
| Course local time when it differs from the phone clock | `CourseLocalTimeNote` | S |
| Year on tee-time dates (cards, chat timestamps, recap) | `TeeTimeDetailView`, share cards | S |
| Unread badge on tee-time / trip Group Chat | `ChatReadStore` | S |
| Idea thread **Members** sheet | `ThreadMembersSheet` | S |
| Idea thread **delete** (creator, from list) | `IdeaThreadsListView` | S |
| Trip RSVP: **Notify me when golfers say yes** | `GolfTripDetailView` | S |
| Trip host: **Allow invite** / CAN INVITE on roster | `POST /golf-trips/:id/invites/toggle-invite-access` | S |
| Trip host: edit + delete announcements | `GolfTripDetailView` Nov 13 | S |
| Trip golfer list collapsed to an avatar strip | `GolfTripDetailView` | S |
| Trip balance Paid/Unpaid (API already on Android, not wired) | `PATCH …/invites/balance-paid` | S |
| Deep links: `linkside://trip/<id>` + tournament `?group=` prefill | `AppRouter` | S |
| Profile: **Share Linkside with a friend** (`getlinkside.com/get`) | `AccountView` | S |
| Delete tee-time / trip photos | iOS photo grids | S |

### Batch 4 — App shell + Outings — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| Tabs: Home · Simulators · Trips · Tourneys · Profile (Golfers moves into Home / Profile) | `ContentView`, `HomeActionCards` | M |
| Home action cards (Book / Plan / Organize / Crew / Track) | `HomeActionCards` | M |
| Home: hide empty Upcoming / Golf Trips blocks; hide finished outings | `HomeView` Nov 12 | S |
| Online booking card → coming soon (do **not** build GolfNow) | `OnlineBookingComingSoonView` | S |
| Outings: create, Home section, detail, RSVP, assign, edit, cancel, push route | `CreateTeeTimeView(isOuting:)`, `OutingDetailView`, `EditOutingView`, `/outings/*` | L |
| Past outings in Profile Previous Rounds | `AccountView` `pastOutings` | S |

Simulators tab is a placeholder until Batch 5. Trips tab lists invited trips (hosting is Batch 6). Tourneys tab uses the existing player list. Glow Golf stays hidden. AI Swing Check card goes to a coming-soon screen.

### Batch 5 — Payments foundation + Simulator rentals — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| Stripe Android SDK PaymentSheet + Google Pay (shared component) | `StripePaymentSheet` usage | M |
| Rentals landing, catalog, packages, add-ons, Twin Cities service-area note | `SimulatorRentalsView` | M |
| Availability calendar, travel quote, weather, discount codes | `SimulatorAvailabilityCalendarView`, `/simulator/*` | M |
| Booking + deposit payment, balance checkout | `SimulatorBookingView`, `…/payment-sheet`, `…/balance-checkout` | L |
| 7-day notice, rental agreement, AM/PM times, remaining balance | iOS Nov 2026 simulator commits | S |
| My Bookings + booking detail | `SimulatorMyBookingsView`, `SimulatorBookingDetailView` | M |

Stripe publishable key comes from the payment-sheet API at runtime (not bundled). Admin simulator stays Batch 11.

### Batch 6 — Trip hosting — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| Trips list tab (hosted + invited, upcoming/recent, resort/course photo) | `GolfTripsListView` | S |
| Create / edit / delete trip | `CreateGolfTripView`, `EditGolfTripView` | L |
| Manage trip invitees, invite access, status updates | `ManageTripInviteesView` | M |
| Trip payments (Stripe) + payment info | `GolfTripDetailView`, `…/payment-intent` | M |
| Trip tee time detail parity (roster auto-assign, team name, order) | `TripTeeTimeDetailView` | M |
| Delete trip photos | `DELETE …/photos/{id}` | S |

### Batch 7 — Tournaments for players — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| Join flow parity: products, playing group pick, `?group=` links | `TournamentJoinView` | L |
| Entry fee payment (Stripe) | `TournamentJoinView` | M |
| My Team + team invites | `TournamentMyTeamView` | M |
| Tournament weather card, announcements, prize holes, sponsors (view) | `TournamentWeatherCard`, `TournamentDetailView` | M |

### Batch 8 — Tournament hosting I — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| Create tournament + setup wizard, edit, cancel | `CreateTournamentView`, `TournamentSetupWizardView`, `EditTournamentView` | L |
| Products / entries | `ManageProductsView`, `AddProductView`, `CreateTournamentEntryView` | M |
| Manage participants, manual entry, payments / refunds | `ManageTournamentParticipantsView`, `ManualParticipantEntrySheet` | L |
| Stripe Connect onboarding / status | `AccountView`, `/stripe/connect/*` | M |

Match Play and Skins stay hidden (coming soon on iOS).

### Batch 9 — Tournament hosting II — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| Groups / carts board, auto-assign | `TournamentGroupsView` | L |
| Check-in desk | `TournamentCheckInView` | M |
| Sponsors, prize holes, announcements (host) | `TournamentSponsorsView`, `AddEditSponsorView`, `TournamentPrizeHolesView`, `TournamentAnnouncementSheet` | M |
| Player tracking | `TournamentPlayerTrackingView` | M |
| Cart signs PDF + QR codes, send invites | `CartSignsPDF`, `QRCode` | M |

### Batch 10 — Host power tools — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| Invite Autopilot + friend-group reorder | `CreateTeeTimeView` autopilot, `PUT /friend-groups/reorder`, `…/disable-autopilot` | L |
| Expo prize card + `linkside://expo` link | `ExpoCardView`, `ExpoViewModel` | M |

### Batch 11 — AI Swing Check, admin, extras — ✅ done
| Item | iOS reference | Size |
|------|---------------|------|
| AI Swing Check (video capture, pose via ML Kit, `/swing/analyze`, local Saved Swings) | `SwingAnalysisView`, `SwingResultDetail`, `SwingHistoryStore` | L |
| Staff admin hub + simulator admin (bookings + delivery signature; change booking stays web-only, matching iOS) | `AdminHomeView`, `AdminSimulatorView`, `/admin/simulator/*` | M |
| Crash report upload | `/internal/crash-report` | S |

## Risks & decisions

- **Payments:** simulator rentals, tournament fees and trip costs are real-world services, so Stripe (not Play Billing) is allowed. Batch 5 builds one shared payment component reused by Batches 6–8.
- **Swing Check** depends on on-device pose detection (iOS uses Apple Vision); Android needs ML Kit and is the riskiest item, so it is last.
- **iOS keeps moving.** Re-scan at the start of each batch; small iOS changes ride along with the matching batch.
- **Subscriptions:** stay off. If paid tiers return, Play Billing is a separate project (see `BRONZE_PARITY.md`).
