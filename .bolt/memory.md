# Project memory

## Product intent & audience

- BitComms (Android, Kotlin/Jetpack Compose, v1.1.2) is a phone/utility app with a Dialer/Keypad screen and a phone settings area including "Emergency Bypass" (chosen contacts ring through Silent/Vibrate via system contact picker).
- Must work across OEM Android skins (OxygenOS 13, SDK 33; Pixel, Samsung, Xiaomi, OnePlus, Oppo, Realme, Motorola) where intent resolution differs.
- Dialer now intercepts secret/OEM dialer codes locally (no call placed, no call-history entry): standard `*#*#code#*#*`, OEM hidden-apps `#code#`, OEM diagnostic `*#code#` formats, to open hidden-apps/testing/diagnostic menus.

## Brand personality & voice

- Practical, safety/utility-focused tone; short, plain, actionable copy (e.g., "No contacts app available to pick a contact").

## Visual design & UX direction

- Graceful-degradation pattern for system integrations: primary intent → fallback intent → non-blocking Toast on total failure.
- After a secret code triggers, the dialer input buffer is cleared immediately so the code doesn't linger on screen.
- App copy lives in English string resources, not hardcoded literals.

## Decisions, constraints & rationale

- Secret-code detection lives in `DialerViewModel`'s shared text field where every input change flows through; triggered via `TelephonyManager.sendDialerSpecialCode(code)` (API 26+ path, preferred over `sendBroadcast`, which modern Android restricts), wrapped in try/catch to fail silently on unsupported devices. `TelephonyManager` obtained via existing DI.
- Contact picker (Emergency Bypass): `ACTION_PICK` with `ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE` required for OxygenOS 13; `.launch(...)` in try/catch with fallback to `ContactsContract.Contacts.CONTENT_URI`, then Toast. Result handling tolerates contacts without phone numbers.
- Constraint: no INTERNET permission; minimal, tightly scoped diffs.
- Workflow constraint: no Gradle builds or dependency downloads in sandbox; changes are source-level and unverified on device.

## Open questions & assumptions

- OxygenOS 13 picker fix and secret-code trigger both unverified on real devices; manual testing suggested (e.g., `*#*#4636#*#*` should open the testing menu and clear the field).
- Assumed only one contact-picker launch site and one dialer input path exist; other usages may need the same treatment.
- Whether fallback Toast strings should be localized beyond English is undecided.