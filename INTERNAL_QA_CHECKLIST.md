# Internal testing QA checklist (Android)

Use with Play **Internal testing** or a debug APK on a real device. Mark pass/fail; send screenshots for fails.

**Build / package**
- [ ] Debug Studio install: `com.linkside.app.debug`
- [ ] Play internal: `com.linkside.app`
- [ ] Google Cloud has Android OAuth client for the package + SHA-1 you’re testing

---

## Auth
- [ ] Phone OTP: request code → verify → lands in app
- [ ] Email register + login
- [ ] **Continue with Google** shows account picker (not “No credentials”)
- [ ] New Google user → onboarding / name if needed
- [ ] OAuth/email user without phone → phone link gate appears
- [ ] Sign out → sign back in with same Google account restores session

## Home
- [ ] Sections order: Friend groups → Upcoming tee times → Idea threads → Golf trips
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
- [ ] Friend groups create/edit (Bronze max 3)

## Tee times (standalone)
- [ ] Non-host sees **Your RSVP** (Yes / Maybe / No)
- [ ] Host can edit tee time (pencil)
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
- [ ] If host entered scorecards on iOS, Round Scores board appears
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
- [ ] **Glow Golf:** Home card → email + ZIP → “You're on the list”

## Known gaps (don’t file as new bugs)
- Hole-by-hole entry, AI scan, recap, stats — Batch 2
- Home action-card tab shell / Outings — Batch 3
- Simulator rentals, trip hosting, tournament hosting — later batches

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
