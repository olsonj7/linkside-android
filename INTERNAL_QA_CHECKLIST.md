# Internal testing QA checklist (Android)

Use with Play **Internal testing** or a debug APK on a real device / emulator. Mark pass/fail; send screenshots for fails.

Parity is vs the **iOS app** only (`Linkside/Linkside/`). Marketing site and web app screens are not Android QA items.

**Build / package**
- [ ] Debug Studio install: `com.linkside.app.debug`
- [ ] Play internal: `com.linkside.app`
- [ ] Google Cloud has Android OAuth client for the package + SHA-1 you’re testing
- [ ] Home screen icon is the white **LS** mark (not the old green flag)
- [ ] JVM regression: `./gradlew testDebugUnitTest` (Batches 2–11 behavior tests; device steps below still required)

---

## Automated coverage (JVM)

`./gradlew :app:testDebugUnitTest` on the Batch 11 tip. Covers scoring/stats, catch-up, outings, simulator booking rules, trip filters, tournament join/hosting math, Autopilot JSON, Expo/admin ViewModels, Swing history, and `linkside://` deep links. There is no `androidTest` source set yet — camera, Stripe PaymentSheet, ML Kit pose, signature pad, and FCM still need the device checklists below.

---

## Auth
- [ ] Phone OTP: request code → verify → lands in app
- [ ] Email register + login
- [ ] **Continue with Google** shows account picker (not “No credentials”)
- [ ] New Google user → onboarding / name if needed
- [ ] OAuth/email user without phone → phone link gate appears
- [ ] Sign out → sign back in with same Google account restores session

## Home
- [ ] Bottom tabs: Home · Simulators · Trips · Tourneys · Profile (no Golfers tab)
- [ ] Action cards: Book / Plan / Organize / My Crew / Track & Improve
- [ ] Empty Upcoming / Golf Trips blocks are hidden
- [ ] No Glow Golf card
- [ ] Declined tee time does **not** appear under Upcoming
- [ ] Next Up shows when a tee time is within ~48h
- [ ] Create Tee Time opens and can save (course, date, invites)
- [ ] Open tee time / trip / idea thread / notifications from home
- [ ] Back from a detail returns to Home (no blank green screen)

## Golfers
- [ ] List shows **On Linkside** / **Not on Linkside**
- [ ] Search filters by name/phone
- [ ] Swipe right (or send icon) on Not on Linkside → SMS compose with invite body
- [ ] Swipe left removes golfer
- [ ] Import from contacts / add manual works
- [ ] Friend groups create/edit (no 3-group cap while subscriptions are off)

## Tee times (standalone)
- [ ] Non-host sees **Your RSVP** (Yes / Maybe / No)
- [ ] Host can edit tee time (pencil), including past rounds — confirm “in the past” then Save Anyway
- [ ] Creating a tee time dated in the past asks “Are you sure?” then saves
- [ ] Group chat send/receive
- [ ] Photo upload appears in grid
- [ ] My Score save works
- [ ] Declining (No) removes from Home Upcoming

## Profile — declined
- [ ] After declining, Profile shows **Declined Tee Times** (if upcoming)
- [ ] Open declined → detail → change to Yes → returns to Home Upcoming
- [ ] Declined disappears from profile list after Yes

## Trip tee times
- [ ] No RSVP buttons on trip tee time detail
- [ ] Shows **N of M assigned** / Assigned list (no Yes/Maybe pills)
- [ ] No personal My Score entry
- [ ] Round Scores board appears after hole-by-hole / scan scores are saved
- [ ] Group chat / photos still work

## Trips (invitee)
- [ ] Trip on Home → detail
- [ ] RSVP In / Maybe / Out
- [ ] Tap **Paid / Unpaid** on your deposit row updates (and host can toggle others)
- [ ] Trip chat + photo upload
- [ ] Linked trip tee times open correctly

## Smoke / polish
- [ ] Course photo shows on cards when available
- [ ] Course conditions card on upcoming tee (within window)
- [ ] Dark mode toggle on Profile
- [ ] App survives process kill and restores session

---

## Batch 1 — test this next
- [ ] **Idea thread Book It:** as creator, tap Book It → course/date/time → lands on new tee time; invitees get a push; reopening the thread shows the converted banner + View
- [ ] **Leave thread:** as a non-creator, Leave → confirm → thread gone from Home
- [ ] **RSVP notes (tee time):** tap In / Maybe / Out → optional note + “notify when others say yes” → note appears in tee-time chat
- [ ] **RSVP notes (trip):** same sheet without the notify toggle → note in trip chat
- [ ] **Add to Calendar / Directions:** upcoming tee time shows both buttons; calendar intent opens; maps opens for the course. Upcoming trips/tournaments show calendar only
- [ ] **Reminders:** create a tee time ~25 hours out (and one ~70 minutes out); after Home loads, you should get “tomorrow” / “in 1 hour” local notifications. Sign out cancels pending ones
- [ ] **Change phone:** Profile → Edit Profile → Change → OTP → number updates
- [ ] **Team name:** open a trip tee time as an assigned golfer or host → set a team name → it persists after leaving the screen
- [ ] **Trip avatars:** trip golfer rows show profile photos when the user has one

## Batch 2 — scoring & stats
- [ ] **Enter Scores:** tee time detail → Enter Scores → pick a YES player → type hole scores → Save. Score appears on the round scoreboard and View Full Scorecards
- [ ] **Totals:** front 9 / back 9 / total update as you type; total override replaces the hole tally
- [ ] **Course specs:** if pars aren’t known, course/tee pickers appear; choosing tees fills pars + rating/slope
- [ ] **Scan card for pars:** Enter Scores → Scan card for pars → photo of a scorecard fills pars/rating/slope (Plus-gated; unlocked while subscriptions are off)
- [ ] **Delete scorecard:** View Full Scorecards → Delete on a card you uploaded → it disappears
- [ ] **AI scan:** Scorecards → Scan Scorecard → pick a photo → review dialog → Save. Players land on the scoreboard
- [ ] **AI recap:** Share Round → Generate AI Recap → blurb appears on the share card
- [ ] **Handicaps:** YES golfers with a stored handicap show **HCP n** on the invite list
- [ ] **My Stats:** Profile → My Stats → handicap index (or “n more rounds”) plus scoring tiles after you have hole-by-hole rounds
- [ ] **Previous Rounds:** Profile list opens past tee times; empty state says “No previous rounds yet”
- [ ] **Share card:** Round Summary share image includes course, ranked scores, and recap when present

## Batch 3 — catch-up on shipped screens (re-QA)
- Implemented on `cursor/android-batch-3-parity`. Mark pass/fail on device:
- [ ] **Group size 1–20:** Create Tee Time stepper/chips go to 20 (not just 2–4)
- [ ] **Push-off banner:** deny notifications → Home shows a banner that opens system settings; turning them on and returning re-registers the device
- [ ] **Course local time:** tee time in another timezone shows the course-local time
- [ ] **Year on dates:** tee-time cards, chat, and recap show the year
- [ ] **Chat unread:** send a message from another account → Group Chat row shows a badge; opens and clears
- [ ] **Idea thread Members:** Members opens a list of host + invitees
- [ ] **Delete thread:** as creator, delete from the idea-thread list
- [ ] **Trip notify-on-yes:** RSVP In on a trip shows “Notify me when golfers say yes” (on by default); turning it off sticks
- [ ] **Trip Allow invite:** host grants CAN INVITE; that golfer sees Invite
- [ ] **Trip announcements:** host can edit and delete an announcement
- [ ] **Trip roster:** golfer list starts as an avatar strip, expands
- [ ] **Trip balance:** host/self can toggle Paid / Unpaid on the balance row
- [ ] **Deep links:** `linkside://trip/<id>` opens the trip; `linkside://tournament/<id>?group=Blue` prefills the group
- [ ] **Share with a friend:** Profile share uses getlinkside.com/get
- [ ] **Delete photo:** host/uploader can remove a tee-time or trip photo

## Batch 4 — app shell + outings
- Implemented on `cursor/android-batch-4-shell-outings` (stacks on Batch 3). Mark pass/fail on device:
- [ ] **Tabs:** Home · Simulators · Trips · Tourneys · Profile. Golfers is under Home → My Crew, not a tab
- [ ] **Action cards:** Book / Plan / Organize / My Crew / Track & Improve. Book Tee Time is coming soon (not GolfNow). No Glow Golf card
- [ ] **Empty Home blocks:** with no upcoming tee times / trips, those sections are hidden (not empty-state cards)
- [ ] **Simulators tab:** placeholder copy, no booking flow
- [ ] **Trips tab:** invited trips list; tap opens trip detail
- [ ] **Tourneys tab:** existing tournament list as the tab root
- [ ] **Create outing:** Organize → Golf Outing → 1–12 tee times, shared date, Save creates the outing
- [ ] **Outing Home row:** upcoming outings show `{n} tee times · {in}/{needed} in`
- [ ] **Outing detail:** slots, waitlist, roster In/Maybe/Out; host Edit / Add / reassign / cancel
- [ ] **Outing RSVP:** invitee can tap In / Maybe / Out
- [ ] **Finished outings** leave Home and appear under Profile Previous Rounds as “Golf outing · date”
- [ ] **Push / deep link:** `outingId` FCM extra and `linkside://outing/<id>` open the outing

## Batch 5 — payments + simulator rentals
- Implemented on `cursor/android-batch-5-simulators` (stacks on Batch 4). Mark pass/fail on device:
- [ ] **Simulators tab:** catalog landing — “Bring the simulator to your event”, Twin Cities note, package cards (POPULAR / COMING SOON)
- [ ] **Coming soon package** is not tappable; bookable packages open the booking flow
- [ ] **My Bookings** toolbar list: empty state, then rows with status + balance-due pill
- [ ] **Calendar:** green / yellow / red dots; days before min lead are disabled; copy “Online bookings need at least N days' notice…”
- [ ] **Slots:** Morning / Evening / Full day; booked slot shows “That slot is already booked.”; full day “8 hrs · 10% off” + AM/PM start
- [ ] **Travel quote:** Twin Cities ZIP is serviceable; out-of-area ZIP blocks Reserve
- [ ] **Weather:** forecast on a date within ~16 days; chilly day offers heater add-on
- [ ] **Discount code:** valid code updates Price; invalid shows error
- [ ] **Agreement:** signature + “I authorize charges for documented damages…” required before Reserve
- [ ] **Deposit:** Reserve opens Stripe PaymentSheet with Google Pay; success goes to “You're booked!”
- [ ] **Balance:** booking detail “Pay now, or we'll charge your card 24–48 hours before your event.” opens hosted Checkout
- [ ] **Dev without Stripe:** booking may auto-bypass deposit and still confirm

## Batch 6 — trip hosting
- Implemented on `cursor/android-batch-6-trip-hosting` (stacks on Batch 5 → 4 → 3). Mark pass/fail on device:
- [ ] **Trips tab:** Upcoming / Past / Declined filters; hosted and invited trips; resort photo on cards
- [ ] **Create trip:** plus / Home Organize → Golf Trip; location search; dates; optional cost/deposit/Venmo; invites; SMS draft for off-app golfers
- [ ] **Silver gate:** plus still shows the Plus upsell if subscriptions are on and the user is Bronze
- [ ] **Edit / delete:** host pencil on trip detail; Cancel Trip confirms and notifies
- [ ] **Manage golfers:** host Edit on GOLFERS → add / remove / In-Out-Maybe / send SMS; invite-access still on the roster
- [ ] **Delegate invite:** golfer with invite access sees Invite and can add people
- [ ] **Stripe:** host “Set up payments” opens Connect onboard; confirmed invitee Pay deposit then balance via PaymentSheet (delayed methods allowed)
- [ ] **Venmo:** invitee Pay Host via Venmo when a handle is set
- [ ] **Trip tee times:** assign only from trip roster; team name; host can delete their uploaded photos

## Batch 7 — tournament player flows
- Implemented on `cursor/android-batch-7-tournaments` (stacks on Batch 6 → 5 → 4 → 3). Mark pass/fail on device:
- [ ] **Join:** Register on tournament detail opens join; pick ticket + add-ons; optional playing group / team; `?group=` deep link pre-selects the group
- [ ] **Pay:** paid entry opens Stripe PaymentSheet (Google Pay + delayed methods); free / external payment registers without Stripe; processing fee shown
- [ ] **Waitlist:** full tournament offers Join Waitlist; waitlisted users can leave the waitlist
- [ ] **Invited teammate:** teammate with a teamId confirms for free (no ticket / no pay)
- [ ] **My Team:** registered player with a team opens My Team; add teammates; Text Teammate SMS for off-app golfers
- [ ] **Player extras:** weather card (forecast ≤16 days; AI caddie if Silver); sponsor logos; prize holes; announcements

## Batch 8 — tournament hosting I
- Implemented on `cursor/android-batch-8-tournament-hosting` (stacks on Batch 7 → 6 → 5 → 4 → 3). Mark pass/fail on device:
- [ ] **Create:** Tourneys + opens create; Guided Setup vs Start from Scratch; Gold gate
- [ ] **Wizard:** 4 field steps + review; Open for Registration vs Save as Draft; course search
- [ ] **Formats:** Stroke Play / Scramble / Best Ball only (no Match Play / Skins)
- [ ] **Edit / cancel:** host sees edit pencil; Cancel Tournament removes it
- [ ] **Products:** Manage Products add/delete; required vs optional; amounts in dollars
- [ ] **Participants:** Manage Golfers add from golfers / manual / add self; send invites; register / resend; mark paid / unpaid; refund (Stripe-paid only); remove
- [ ] **Stripe Connect:** host row Connect to Stripe / Stripe Connected; onboarding URL opens browser

## Batch 9 — tournament hosting II
- Implemented on `cursor/android-batch-9-tournament-hosting-ii` (stacks on Batch 8 → 7 → 6 → 5 → 4 → 3). Mark pass/fail on device:
- [ ] **Teams & Carts:** assign golfers to holes/carts; rename team; group label; Auto-Assign All; Save
- [ ] **Check In:** search by name; confirm Check In; progress count
- [ ] **Sponsors:** add/edit/delete; logo from photos; generate payment link; copy / text thanks
- [ ] **Prize holes:** add/edit/delete; presets + custom; winner name on edit
- [ ] **Announcements:** host Post on detail; 1000-char limit; participants notified
- [ ] **Player Tracking:** filters; mark paid/unpaid; Stripe refund confirm
- [ ] **Cart Signs:** team/group toggles; Print / Share PDF (one page per cart, starting hole footer)

## Batch 10 — Invite Autopilot + Expo
- Implemented on `cursor/android-batch-10-autopilot-expo` (stacks on Batch 9 → 8 → 7 → 6 → 5 → 4 → 3). Mark pass/fail on device:
- [ ] **Create tee time:** Invite Autopilot toggle (standalone only, not outing); Silver upsell when gated; empty-groups warning
- [ ] **Interval:** Wait between groups 12 hours / 1–7 days; invite order numbered from Friend Groups
- [ ] **Save & Invite** with zero golfers allowed when Autopilot is on and at least one group exists
- [ ] **Save without inviting** never arms Autopilot
- [ ] **Detail:** host + future + ON banner; Disable → Turn Off Autopilot? Keep On / Turn Off
- [ ] **Friend Groups:** Silver + 2+ groups → Edit + up/down reorder persists (`PUT /friend-groups/reorder`)
- [ ] **Expo:** `linkside://expo?event=` opens Home prize card; join + progress circles; Get My Spin Token when qualified

## Batch 11 — Swing Check + admin
- Implemented on `cursor/android-batch-11-swing-admin` (stacks on Batch 10 → … → 3). Mark pass/fail on device:
- [ ] **AI Swing Check:** Home Track card; Plus gate; Record (camera) and Choose from Library
- [ ] Extracting frames progress + 8 thumbnails; Analyzing copy; results (confidence, strengths, fixes)
- [ ] Save Result → SAVED SWINGS list; open detail; delete
- [ ] **Staff Admin:** Profile → STAFF → Admin only when `isAdmin`; Simulator bookings list
- [ ] Booking detail: delivery handoff, signature pad, save; re-capture when already signed
- [ ] Change booking remains web-admin only (same as current iOS)

## Known gaps (don’t file as new bugs)
- Glow Golf waitlist — removed from Android for now (still coming soon on iOS)
- Invite Contest / Invite & Earn — not on Android (contest still on iOS; Invite & Earn deleted on iOS)
- Simulator change booking / discount codes / blackouts — web admin only (not in the iOS app)
- Tournament hosting II — shipped Batch 9; device QA on that checklist
- Invite Autopilot / Expo — shipped Batch 10; device QA on that checklist
- AI Swing Check / staff admin — shipped Batch 11; device QA on that checklist
- Marketing site / web app features that are not in the iOS app

## Newly shipped (re-QA)
- [ ] Host: Cancel tee time (confirm dialog)
- [ ] Host: Manage Invitees (add/remove); SMS draft for off-app invites
- [ ] View Full Scorecards (hole-by-hole)
- [ ] Home CURRENT ROUND (≤5h past)
- [ ] Tournaments on Home → register + participants
- [ ] Forgot password (email auth)
- [ ] Profile: Link Email & Password / Link Google
- [ ] Decline tee time → Profile Declined Tee Times appears without app restart
- [ ] Decline trip → hides from Home; Profile Declined Trips appears without app restart
- [ ] Re-RSVP Yes from declined tee time / trip returns it to Home
