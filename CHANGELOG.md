# Changelog

User-facing changes per release. The release workflow takes the section of the tagged
version from this file for the GitHub release notes and for the release notes the Karoo
shows with an update, so every release needs a section here, headed `## vX.Y.Z`.

Earlier versions: see the [GitHub releases](https://github.com/GitGeshizzle/KarooB54/releases).

## v1.0.2

Changes since v0.2.1 — the last 0.2.x release — so you see everything if you update from
there. New in this version: the Karoo now shows these release notes and screenshots with the
update.

**Upgrading from 0.2.x:** B54 Battery, Voltage, Temperature and Cycles are now drawn by the
extension. The Karoo only applies that to newly added fields — remove these fields from your
ride pages and add them again once, otherwise the old and the new value overlap. Runtime,
Light Mode and the combined fields are not affected.

- Reserve mode alert: when the battery is nearly empty the light switches itself into a
  reserve mode with a much longer runtime. You get a single in-ride alert ("B54 reserve
  mode — Battery critical", 30 s, short beep), and the Light Mode field shows `RESERVE`.
- Light Mode shows `CHARGE` while the light is charging.
- Redesigned fields: no two-line title any more, a small B54 icon instead, and the unit
  next to the value (`80%`, `4:50h`, `12.1V`, `25°C`). The text scales to the field, so
  even small half-width fields are readable.
- New combined fields "B54 Runtime + Battery" and "B54 Runtime + Mode": remaining runtime
  large, battery % or light mode small below, in one slot.
- Fields no longer get stuck on "—" after start-up.
- A connection log is kept on the Karoo, to diagnose connection problems after a ride.

## v1.0.1

First stable release. Changes since v0.2.1 (v1.0.0 was tagged but never released).

**Upgrading from 0.2.x:** B54 Battery, Voltage, Temperature and Cycles are now drawn by the
extension. The Karoo only applies that to newly added fields — remove these fields from your
ride pages and add them again once, otherwise the old and the new value overlap. Runtime,
Light Mode and the combined fields are not affected.

- Reserve mode alert: when the battery is nearly empty the light switches itself into a
  reserve mode with a much longer runtime. You get a single in-ride alert ("B54 reserve
  mode — Battery critical", 30 s, short beep), and the Light Mode field shows `RESERVE`.
- Light Mode shows `CHARGE` while the light is charging.
- Redesigned fields: no two-line title any more, a small B54 icon instead, and the unit
  next to the value (`80%`, `4:50h`, `12.1V`, `25°C`). The text scales to the field, so
  even small half-width fields are readable.
- New combined fields "B54 Runtime + Battery" and "B54 Runtime + Mode": remaining runtime
  large, battery % or light mode small below, in one slot.
- Fields no longer get stuck on "—" after start-up.
- A connection log is kept on the Karoo, to diagnose connection problems after a ride.
