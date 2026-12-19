# <img src="docs/icon.png" alt="" height="30" valign="middle"> KarooB54

A Hammerhead **Karoo** extension that shows your **Supernova B54** bike-light battery as
ride data fields — so on a long ride you can see, at a glance, what matters most: how much
longer the light will last at the current brightness.

> **Disclaimer:** This is an independent hobby project, not affiliated with or endorsed by
> Hammerhead or Supernova. It comes with no warranty; use it at your own risk. I accept no
> liability for any damage that may result from using this software.


---

## 1. What it does

The Karoo has no built-in support for this light. KarooB54 connects to it over Bluetooth
Low Energy and exposes its battery and related values to the Karoo's data-field system, so
you can put them on your ride screens.

By default communication is **read-only** — the extension just reads status. It never
changes the light unless you turn on one of the optional automations (see **Light control**
below).

**Data fields:**

| Field | Unit | Description |
|---|---|---|
| B54 Battery | % | Charge level |
| B54 Runtime | h | Remaining runtime in the active beam mode (H:MM) |
| B54 Light Mode | — | Active beam mode as a compact label (`LO·STD`, `HI·PWR`, `DAY`, …) |
| B54 Runtime + Battery | H:MM / % | Remaining runtime large, battery % small below — two values in one field |
| B54 Runtime + Mode | H:MM / — | Remaining runtime large, active light mode small below |
| B54 Voltage | V | Battery voltage |
| B54 Temperature | °C | Battery temperature |
| B54 Cycles | cycles | Charge cycle count |

All fields show their unit next to the value and a small B54 icon instead of a title line,
so the value gets the room — even in a small half-width field.

The top three — **battery %**, **remaining runtime** and **light mode** — are the ones most
worth putting on a ride screen; the two combined fields save a slot by showing runtime together
with battery % or the light mode. The rest are there if you want them.

**Reserve alert:** when the battery is nearly empty the light switches itself into a reserve
mode with a much longer runtime. The extension then shows a single alert ("B54 reserve mode —
Battery critical", for 30 s) with a short beep, and the Light Mode field reads `RESERVE`.
No repeats or blinking — reserve can last for hours.

![The one-time reserve alert on a Karoo ride screen](docs/karoo-reserve-alert.png)

**Light Mode labels:**

| Label | Meaning |
|---|---|
| `OFF` | Light off |
| `DAY` | Daytime running light |
| `LO·ECO` / `LO·STD` | Low beam — eco / standard |
| `HI·ECO` / `HI·STD` / `HI·PWR` | High beam — eco / standard / power |
| `LO·M1`…`LO·M3` | Low beam, adaptive (MAX) brightness steps 1–3 |
| `HI·M1`…`HI·M5` | High beam, adaptive (MAX) brightness steps 1–5 |
| `RESERVE` | Low-battery reserve mode — the light switches to it on its own near empty; the runtime field then shows its (much longer) reserve runtime |
| `CHARGE` | Charging (or charging paused: stalled / too hot / too cold) |

(The adaptive `M` steps only appear if your light uses that mode; otherwise you just see the
fixed presets above.)

A ride page with B54 Battery and B54 Runtime + Mode next to the Karoo's own fields:

![KarooB54 data fields on a Karoo ride screen](docs/karoo-datafields.png)

> **Updating from 0.2.x:** B54 Battery, Voltage, Temperature and Cycles are now drawn by
> the extension (with units, without title). The Karoo only picks that up for newly added
> fields — remove these fields from your pages and add them again once after updating,
> otherwise the old and new value overlap.

---

## 2. Installation & setup (for users)

On a **Karoo 3** you can install the extension straight from your phone with the
**Hammerhead Companion app** — no computer needed. (See Hammerhead's
[Companion App sideloading guide](https://support.hammerhead.io/hc/en-us/articles/31576497036827-Companion-App-Sideloading).)

1. **Get the APK** on your phone: open the project's **Releases** page and download the
   latest `KarooB54-*.apk` to your phone.
2. **Send it to the Karoo:** long-press the APK link (or open the downloaded file), choose
   **Share**, and pick the **Hammerhead Companion** app. A prompt appears on the Karoo —
   tap **Install**.
3. **Grant Bluetooth permissions:** open the extension's **"B54 Settings & Permissions"**
   screen (from the Karoo's Extensions library, or tap the notification shown on first
   start) and allow the Bluetooth permission. Without this the sensor scan finds nothing.
4. **If the extension doesn't show up, reboot the Karoo.** A fresh install is usually
   picked up automatically; a reboot is only needed if you replaced/upgraded the extension
   and the Karoo is still holding the old version.
5. **Pair the light:** wake the light (press its button) and make sure it is not connected
   to a phone. On the Karoo go to **Sensors → Add sensor → Extensions** and select it when
   it appears as `B54 …`.
6. **Add data fields:** edit a ride profile and add **B54 Battery** (and any of the other
   fields, e.g. **B54 Light Mode**) from the extension's category.

**Tips**
- The light only advertises for a short window after you wake it — press its button a few
  times while the scan is running.
- It allows a single BLE connection at a time, so keep phone Bluetooth off while pairing.

---

## 3. Light control (optional)

By default the extension never changes the light. Two independent automations can be turned
on in the **"B54 Settings & Permissions"** screen; each stays off until you enable it.

- **Dim while paused:** when the ride pauses (including auto-pause at a stop), the light
  drops to its lowest on-stage to save battery and avoid dazzling anyone; when you resume,
  the previous mode is restored. Off, daytime running light, and the lowest stage are left
  as they are.
- **Ambient autolight:** keeps the light's own built-in ambient-sensor mode switched on, so
  it brightens automatically in the dark. This just toggles the light's native feature.

With both off, the extension is fully read-only.

![KarooB54 settings screen with the two automation toggles](docs/karoo-settings.png)

---

## 4. Feedback & feature requests

I'd genuinely love to hear from you — whether it just works (especially with a different
B54 firmware or a different Karoo), or whether something is off or missing. You don't need
to be a developer for any of this:

- **Report or request something:** open a [GitHub issue](../../issues). A free GitHub
  account is all you need — no coding required. It helps if you mention your light model /
  firmware and Karoo, and whether pairing worked.
- **Ideas, questions & general feedback:** use [GitHub Discussions](../../discussions) if
  enabled — a lightweight forum on the repo, friendlier than the issue tracker for
  "works for me" reports and wishlist chatter.
- **Vote on an existing request:** give it a 👍 reaction so I can see what's most wanted.


---

## 5. Technical / Contributing

### Requirements
- Android SDK 36 and a JDK 17 (Android Studio, or the command-line SDK + Gradle).
- The Karoo Extension SDK (`karoo-ext`) is published on GitHub Packages, which requires
  authentication even for public packages. Put a GitHub token (a PAT with `read:packages`)
  in `~/.gradle/gradle.properties`:
  ```properties
  gpr.user=YOUR_GITHUB_USERNAME
  gpr.key=YOUR_TOKEN
  ```

### Build & test
```bash
./gradlew :app:test            # unit + Robolectric tests (JVM, no device/emulator)
./gradlew :app:assembleDebug   # -> app/build/outputs/apk/debug/app-debug.apk

# Install directly over USB during development (enable Developer options / USB debugging
# on the Karoo). End users should use the Companion app instead (see section 2).
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Demo light & UI snapshots (debug builds only)
Debug builds offer an extra **"B54 Demo"** device in the Sensors scan. Pair it like a real
light: it streams the same protocol messages, so every field and the reserve alert can be
checked at the desk, without a light (and without riding it empty). Switch its state over adb:
```bash
adb shell am broadcast -a io.github.gitgeshizzle.karoob54.DEMO --es state reserve
```
States: `normal`, `low`, `max`, `charging`, `reserve`, `disconnected`, and `auto` (cycles
through all). Release builds contain none of this code.

`tools/ui-snapshots.sh` uses it for a semi-automatic UI check: with the Karoo on USB, the demo
paired and a ride page with the B54 fields on screen, it steps through every state,
screenshots the Karoo and compares each shot against `docs/ui-reference/` (status bar masked
out). Needs ImageMagick 7 (`magick`).
```bash
tools/ui-snapshots.sh            # compare; exits 1 and writes diff images on a change
tools/ui-snapshots.sh --update   # accept the current shots as the new references
```

### Releases
Releases are automated: push a tag `vX.Y.Z` and the release workflow builds the APK and
publishes a GitHub Release with `KarooB54-vX.Y.Z.apk` attached. The app version
(`versionName`/`versionCode`) is derived from the tag, so nothing needs to be bumped by hand.

Before tagging, add a `## vX.Y.Z` section to [`CHANGELOG.md`](CHANGELOG.md) — the release
fails without one. It becomes the top of the GitHub release notes (followed by the generated
list of PRs) and the release notes the Karoo shows with the update
(`tools/release-notes.sh vX.Y.Z --plain` previews that text).
```bash
git tag v1.0.2
git push origin v1.0.2
```
The release also publishes a `manifest.json` asset; the Karoo reads it (via `MANIFEST_URL`)
to offer in-app updates when a newer release is available. Besides the version it carries
the app description, the release notes and the screenshots from `docs/`.

### How it works
KarooB54 talks to the light over the Nordic UART Service using short ASCII messages, and
reads the battery level once per second (which also keeps the connection alive), mixing in
beam-mode and info-flag reads. When an automation is enabled it also sends the two control
writes (set beam / set info). The protocol is documented in
[`docs/PROTOCOL.md`](docs/PROTOCOL.md).

### Project structure
```
app/src/main/kotlin/io/github/gitgeshizzle/karoob54/
  B54Extension.kt        KarooExtension service: data fields, scan, connect, automations
  B54Permissions.kt      SDK-dependent BLE permission selection (unit-tested)
  B54Settings.kt         Persisted automation toggles (shared with the service)
  MainActivity.kt        Settings screen: BLE permissions + automation toggles
  LightAutomation.kt     Pause-dim and ambient-autolight automations
  ReserveAlert.kt        One-time in-ride alert on entering reserve mode (tracker unit-tested)
  B54Protocol.kt         ASCII protocol decoder + command builders (unit-tested)
  ble/B54BleManager.kt   Native android.bluetooth: scan-then-connect, notify, 1 Hz keepalive,
                         high connection priority, active reconnect on drop, command sending
  ble/B54Light.kt        Device: wires BLE events to the mapper
  ble/B54EventMapper.kt  Decoded messages -> Karoo data points (stateful, unit-tested)
  ble/B54ScanFilter.kt   B54 scan-match rule (unit-tested)
  data/B54DataTypes.kt   Single-value fields (value + unit) and the Light Mode field
  data/CombinedDataTypes.kt  Runtime + battery / runtime + mode fields
  data/FieldStyle.kt     Shared field look: no header, B54 icon, units, theme, alignment
  data/ViewThrottle.kt   Redraw at most once per second (karoo-ext drops faster updates)
  data/LightMode.kt      Beam-mode labels + shared light state (unit-tested)
  data/LightReadings.kt  Shared readings state + formatting (unit-tested)
app/src/debug/.../demo/  Demo light (debug only); app/src/release has a no-op stub
app/src/test/...         JVM unit tests + Robolectric (permission flow)
tools/ui-snapshots.sh    Semi-automatic screenshot check on a Karoo (demo light)
```

### License & contributing

Licensed under the **MIT License** — see [LICENSE](LICENSE). Fork it, change it, and use
it for anything (commercial or not). Code contributions are very welcome — open a pull
request (for feedback and feature requests, see section 4). If you fork or build on this, a
link back to the source repository is appreciated.
