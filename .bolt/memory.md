# Project memory

## Product intent & audience

- BitComms (dev.bitmystic.bitcomms) is an Android app with a phone/settings area including an "Emergency Bypass" feature that lets chosen contacts ring through Silent/Vibrate modes.
- Users select contacts for Emergency Bypass via a system contact picker; the app must work on OEM Android skins (e.g., OxygenOS 13, SDK 33) where contact-app intent resolution differs.

## Brand personality & voice

- Inferred: practical, safety/utility-focused tone; user-facing messages are short, plain, and actionable (e.g., "No contacts app available to pick a contact").

## Visual design & UX direction

- Graceful-degradation pattern preferred for system integrations: primary intent → fallback intent → non-blocking Toast on total failure.
- App copy is maintained in English string resources rather than hardcoded literals.

## Decisions, constraints & rationale

- Contact picker (Emergency Bypass): primary `Intent.ACTION_PICK` uses `ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE` as its type — required for OxygenOS 13 to resolve the intent and avoid `ActivityNotFoundException`.
- Launcher `.launch(...)` is wrapped in try/catch: fallback to `Intent(ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)`, then a Toast if that also throws.
- Picker result handling already tolerates contacts without phone numbers (possible when using the fallback contacts-list URI), so no crash there.
- Constraint: no INTERNET permission may be added; changes are kept minimal.
- Workflow constraint: no Gradle builds or dependency downloads inside the sandbox; changes are source-level only and unverified on device.

## Open questions & assumptions

- Fix is unverified on an actual OxygenOS 13 device; needs manual confirmation via Settings > Phone > Emergency Ring contacts.
- Assumed only one contact-picker launch site exists (in the phone settings screen); other picker usages may need the same treatment if discovered.
- Whether the fallback Toast string should be localized beyond English is undecided.