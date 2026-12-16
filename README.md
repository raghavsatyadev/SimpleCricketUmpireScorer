<div align="center">

# SCUS: Simple Cricket Umpire Scorer

**Score local cricket matches one ball, run, or wicket at a time with live overs, run rates, chase targets, and match history on Android and iOS.**

[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20iOS-1b6b46?style=flat-square)](#for-developers)
[![Framework](https://img.shields.io/badge/Compose-Multiplatform-3b4cca?style=flat-square)](#what-it-does)
[![License: MIT](https://img.shields.io/badge/License-MIT-d97706?style=flat-square)](LICENSE)

[Download](../../releases)

</div>

<p align="center">
  <img src="docs/screenshots/dashboard.png" width="19%" alt="Home screen with the current match" />
  <img src="docs/screenshots/dashboard-light.png" width="19%" alt="Home screen in the light theme" />
  <img src="docs/screenshots/create-match.png" width="19%" alt="Create match" />
  <img src="docs/screenshots/scoring.png" width="19%" alt="Live scoring" />
  <img src="docs/screenshots/match-complete.png" width="19%" alt="Match result" />
</p>

## In action

<p align="center">
  <img src="docs/media/demo.gif" alt="SCUS demo opening a live cricket match and scoring screen" width="260" />
</p>

---

## Install

Download the APK from **[Releases](../../releases/latest)** and install it on your Android phone. There is no iOS download yet; build `iosApp` from source. The latest release can be older than `master`, so it may not yet include everything described here.

---

## What It Does

- **First-run setup:** Pick gully or box cricket, club matches, or a tournament series to set default overs and the wide and no-ball rule, then choose haptics and keep-screen-on.
- **Quick Toss:** Start a match from your saved defaults in one tap.
- **Quick match setup:** Enter team names, overs per innings, toss winner, and batting order in a few taps, or copy a past match for an instant rematch.
- **One-handed live scoring:** Large buttons for runs, legal balls, and wickets sit at the bottom of the screen with instant undo, automatic over counts, and live current and required run rates.
- **Wide and no-ball rules:** Re-bowl with a run, re-bowl without a run, or add a run and count the ball.
- **Scorecard sharing:** Share the result, scores, overs, and venue as text from the finished match.
- **Clear chase progress:** An innings progress bar changes color when the chasing side falls behind the required rate, with animations on wickets and every 50-run milestone.
- **Saved match history:** Browse won, lost, drawn, and active matches offline, and inspect full innings summaries.
- **Light or dark:** A sun/moon button on the home screen changes the theme with a circular reveal, and matches animate into the screens they open.

---

## Privacy and Permissions

- Matches are stored on the device. The app has no ads or analytics. See the [privacy policy](https://raghavsatyadev.github.io/other-apps/scus/privacy_policy.html).
- **Internet and install apps (GitHub APK only):** lets the app update itself from GitHub Releases.
- Crash logs are optional and stay on the device.

---

## For Developers

<details>
<summary>Build from source &amp; developer notes</summary>

Build the Android debug APK:

```bash
git clone https://github.com/raghavsatyadev/SimpleCricketUmpireScorer.git
cd SimpleCricketUmpireScorer
./gradlew :androidCMP:assembleDevDebug
```

Modules: `composeApp` (shared Compose Multiplatform UI and scoring logic), `androidCMP`, and `iosApp`.

</details>

---

## Support

My apps and tools are free and open source. If one saves you time, you can support the work:

| India (UPI) | International (GitHub Sponsors) |
| :---: | :---: |
| <a href="https://raghavsatyadev.github.io/donate/"><img src="https://raghavsatyadev.github.io/donate/upi-qr.png" width="136" alt="UPI QR code for satyadev@goaxb" /></a><br />`satyadev@goaxb` · [Open donate page](https://raghavsatyadev.github.io/donate/) | [![Sponsor on GitHub](https://img.shields.io/badge/Sponsor_on_GitHub-raghavsatyadev-1b6b46?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/raghavsatyadev)<br />One-time or monthly via GitHub Sponsors |

## License

Licensed under the [MIT License](LICENSE).
