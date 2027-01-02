<div align="center">

# SCUS: Simple Cricket Umpire Scorer

**Score local cricket matches one ball, run, or wicket at a time with live overs, run rates, chase targets, and match history on Android and iOS.**

[![Release](https://img.shields.io/github/v/release/raghavsatyadev/SimpleCricketUmpireScorer?style=flat-square&color=1b6b46&label=Release)](../../releases/latest)
[![Platforms](https://img.shields.io/badge/Platforms-Android%208.0%2B%20%7C%20iOS%20source-3b4cca?style=flat-square)](#install)
[![License: MIT](https://img.shields.io/badge/License-MIT-d97706?style=flat-square)](LICENSE)

[Download latest](../../releases/latest)

</div>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: light)" srcset="docs/screenshots/dashboard-light.png" />
    <img src="docs/screenshots/dashboard.png" width="23%" alt="Home screen showing an active match and two recent results" />
  </picture>
  <img src="docs/screenshots/create-match.png" width="23%" alt="Create match form with team names, overs, toss, and venue" />
  <img src="docs/screenshots/scoring.png" width="23%" alt="Live second-innings chase scoring screen with CRR, RRR, and extras button" />
  <img src="docs/screenshots/match-complete.png" width="23%" alt="Finished match result screen with scorecard share button" />
</p>

## In action

<p align="center">
  <img src="docs/media/demo.gif" alt="SCUS scoring a second-innings chase with live CRR and RRR updates before returning to Home" width="260" />
</p>

---

## Install

1. Open **[Releases](../../releases/latest)** on your Android phone (Android 8.0 / API 26 or newer).
2. Download the APK matching your phone ABI:
   - `SCUS-1.1.15-arm64-v8a.apk` for almost all modern phones.
   - `SCUS-1.1.15-armeabi-v7a.apk` for older 32-bit phones.
   - `SCUS-1.1.15-x86_64.apk` or `SCUS-1.1.15-x86.apk` for emulators.
3. Optional: check the file against `SHA256SUMS.txt` on the same release page.
4. Open the downloaded APK and install it.

There is no iOS download yet; build `iosApp` from source on macOS with Xcode. The `Git` release APKs include self-update from GitHub Releases (or track updates with [ReleaseDeck](https://github.com/raghavsatyadev/ReleaseDeck)); the `Prod` flavor disables self-update.

---

## What It Does

- **Two-page setup guide:** Opens once on first launch and can be replayed from Settings.
- **Quick Toss instant start:** One tap on the Home card creates a `Team A` vs `Team B` match using your saved default overs and venue.
- **Quick match setup and rematch copy:** Set date and time, team names, overs per innings (1 to 100, decimals supported), toss winner, batting order, and ground, or copy a past match for a rematch.
- **One-handed live scoring and landscape layout:** Large bottom buttons add runs, legal balls, and wickets with smaller minus buttons for instant undo, haptic feedback, and automatic over rollovers. Rotating to a compact height below `480 dp` switches to a two-pane landscape layout.
- **Wide and no-ball rules:** Choose between `Re-ball + 1 run`, `Re-ball only`, and `+1 run, no re-ball` in Settings; the live scoring button applies your active rule.
- **Run rates, chase progress, and milestones:** Shows CRR in both innings plus RRR and required runs/balls in the second innings. The innings progress bar glows emerald on pace and shifts to coral when the chasing side falls behind RRR. Wickets trigger a burst animation and every 50 runs plays a confetti shower.
- **Mid-match controls:** Edit total overs during the first innings, reset the current innings or the full match, and confirm before ending an innings, ending a match, or deleting history.
- **Scorecard sharing:** Share a plain-text summary of the result, scores, overs, and venue from the finished match screen.
- **Match history:** Home shows up to two recent finished matches with a `View all (N)` sheet for older results.
- **Settings and light/dark theme:** Pick default overs (`6, 8, 10, 15, 20, 50`), wide/no-ball rule, haptic feedback, keep screen on, dark or light appearance (circular reveal toggle on Home), and opt-in local crash logs.

---

## Privacy and Permissions

- Matches are stored on-device in an encrypted Room database on Android and iOS. There are no ads, accounts, or analytics. See the [privacy policy](https://raghavsatyadev.github.io/other-apps/scus/privacy_policy.html).
- **Android Auto Backup:** `ScusBackupAgent` exports and imports a JSON snapshot for Android Auto Backup and device transfer.
- **Internet and install apps (GitHub APK only):** Lets the `Git` and `Dev` builds check for and install updates from GitHub Releases. The `Prod` flavor removes `REQUEST_INSTALL_PACKAGES`.
- **Crash logs:** Disabled by default. Turning on Local crash and diagnostic logs saves traces on the device for bug reports.

---

## For Developers

<details>
<summary>Build from source &amp; developer notes</summary>

Build Android variants (signing uses `secret.properties` if present):

```bash
git clone https://github.com/raghavsatyadev/SimpleCricketUmpireScorer.git
cd SimpleCricketUmpireScorer
./gradlew :androidCMP:assembleDevDebug
./gradlew :androidCMP:assembleGitRelease
./gradlew :androidCMP:assembleProdRelease
```

Release builds split APKs by ABI (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`). `GitRelease` enables GitHub Releases self-update; `ProdRelease` disables it for Google Play packaging.

Modules: `composeApp` (shared Compose Multiplatform UI, scoring logic, Room 3 database), `androidCMP` (Android app, encrypted DB driver, backup agent, updater), and `iosApp` (Xcode project, `SCUSLib` framework).

</details>

---

## Related Projects

- [ReleaseDeck](https://github.com/raghavsatyadev/ReleaseDeck): Keeps GitHub-released apps updated on Android and desktop.
- [AppKit](https://github.com/raghavsatyadev/AppKit): Shared Kotlin and Compose Multiplatform modules used by SCUS.

## Support

My apps and tools are free and open source. If one saves you time, you can support the work:

| India (UPI) | International (GitHub Sponsors) |
| :---: | :---: |
| <a href="https://raghavsatyadev.github.io/donate/"><img src="https://raghavsatyadev.github.io/donate/upi-qr.png" width="136" alt="UPI QR code for satyadev@goaxb" /></a><br />`satyadev@goaxb` · [Open donate page](https://raghavsatyadev.github.io/donate/) | [![Sponsor on GitHub](https://img.shields.io/badge/Sponsor_on_GitHub-raghavsatyadev-1b6b46?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/raghavsatyadev)<br />One-time or monthly via GitHub Sponsors |

## License

Licensed under the [MIT License](LICENSE).
