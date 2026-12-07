<div align="center">

# SCUS: Simple Cricket Umpire Scorer

**Score local cricket matches one ball, run, or wicket at a time with live overs, run rates, chase targets, and match history on Android and iOS.**

[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20iOS-1b6b46?style=flat-square)](#for-developers)
[![Framework](https://img.shields.io/badge/Compose-Multiplatform-3b4cca?style=flat-square)](#what-it-does)
[![License: MIT](https://img.shields.io/badge/License-MIT-d97706?style=flat-square)](LICENSE)

[Download](../../releases)

</div>

<p align="center">
  <img src="docs/screenshots/dashboard.png" width="31%" alt="Match list" />
  <img src="docs/screenshots/create-match.png" width="31%" alt="Create match" />
  <img src="docs/screenshots/scoring.png" width="31%" alt="Live scoring" />
</p>

<p align="center">
  <img src="docs/screenshots/match-complete.png" width="31%" alt="Match result" />
  <img src="docs/screenshots/empty.png" width="31%" alt="Empty state" />
  <img src="docs/screenshots/delete-confirm.png" width="31%" alt="Delete confirmation" />
</p>

---

## What It Does

- **Quick match setup:** Enter team names, overs per innings, toss winner, and batting order in a few taps, or copy a past match for an instant rematch.
- **One-handed live scoring:** Large buttons for runs, legal balls, and wickets sit at the bottom of the screen with instant undo, automatic over counts, and live current and required run rates.
- **Clear chase progress:** An innings progress bar changes color when the chasing side falls behind the required rate, with animations on wickets and every 50-run milestone.
- **Saved match history:** Browse won, lost, drawn, and active matches offline, inspect full innings summaries, and switch between light, dark, and system themes.
- **Quick theme switch:** A sun/moon button on the match list changes light or dark at once with a circular reveal, and matches animate into the screens they open.

---

## For Developers

<details>
<summary>Build from source &amp; developer notes</summary>

```bash
./gradlew :androidCMP:assembleDevDebug      # Android debug APK
./gradlew :androidCMP:assembleProdRelease   # Android release APK (requires signing config)
bash scripts/ci-local.sh                    # ktfmt + compile check
```

Modules: `composeApp` (shared Compose Multiplatform UI and scoring logic), `androidCMP`, and `iosApp`. Coding agents start at [AGENTS.md](AGENTS.md).

</details>

---

## Support

My apps and tools are free and open source. If one saves you time, you can support the work:

| India (UPI) | International (GitHub Sponsors) |
| :---: | :---: |
| <a href="https://raghavsatyadev.github.io/donate/"><img src="https://raghavsatyadev.github.io/donate/upi-qr.png" width="136" alt="UPI QR code for satyadev@goaxb" /></a><br />`satyadev@goaxb` · [Open donate page](https://raghavsatyadev.github.io/donate/) | [![Sponsor on GitHub](https://img.shields.io/badge/Sponsor_on_GitHub-raghavsatyadev-1b6b46?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/raghavsatyadev)<br />One-time or monthly via GitHub Sponsors |

## License

Licensed under the [MIT License](LICENSE).
