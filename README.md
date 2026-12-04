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

<div align="center">

<a href="https://raghavsatyadev.github.io/donate/">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://raghavsatyadev.github.io/donate/card-dark.png">
    <img src="https://raghavsatyadev.github.io/donate/card-light.png" width="720" alt="Support my work: scan the QR or copy the UPI ID satyadev@goaxb">
  </picture>
</a>

</div>

```text
satyadev@goaxb
```

<div align="center">

Outside India:

[![Sponsor on GitHub](https://img.shields.io/badge/Sponsor_on-GitHub-ea4aaa?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/raghavsatyadev)

</div>

## License

Licensed under the [MIT License](LICENSE).
