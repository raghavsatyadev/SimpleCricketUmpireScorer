<div align="center">

# 🏏 SCUS — Simple Cricket Umpire Scorer

**Tap once per ball, run, or wicket to score a local cricket match — live overs, run rates, chase targets, and match history on Android, desktop, and iOS.**

[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20Desktop%20%7C%20iOS-0f766e?style=flat-square)](#for-developers)
[![UI](https://img.shields.io/badge/UI-Material%203%20Expressive-7c3aed?style=flat-square)](#what-it-does)
[![License: MIT](https://img.shields.io/badge/License-MIT-f59e0b?style=flat-square)](LICENSE)

</div>

| Matches | New match | Scoring |
| :---: | :---: | :---: |
| ![Match list](docs/screenshots/dashboard.png) | ![Create match](docs/screenshots/create-match.png) | ![Scoring](docs/screenshots/scoring.png) |

| Result | Empty state | Safe delete |
| :---: | :---: | :---: |
| ![Match result](docs/screenshots/match-complete.png) | ![Empty state](docs/screenshots/empty.png) | ![Delete confirmation](docs/screenshots/delete-confirm.png) |

---

## What It Does

- **Fast match setup:** Enter team names, overs per innings, toss winner, and batting order in seconds — or duplicate any past match for an instant rematch.
- **One-handed live scoring:** Large buttons for runs, legal balls, and wickets with quick undo, automatic over tracking, and live current/required run rates.
- **Visual chase feedback:** An innings progress bar shifts color when the chasing team falls behind the required rate, with celebrations on wickets and every 50-run milestone.
- **Match history &amp; results:** Browse won, lost, drawn, and in-progress matches at a glance, review full team summaries, and switch cleanly between light, dark, and system themes.

---

## For Developers

<details>
<summary>Build commands &amp; project layout</summary>

```bash
./gradlew :androidCMP:assembleDebug        # Android debug APK
./gradlew :androidCMP:assembleRelease      # Android release APK (requires signing config)
./gradlew :desktopCMP:run                  # Desktop app
bash scripts/ci-local.sh                   # ktfmt + compile check
```

Modules: `composeApp` (shared Compose Multiplatform UI & scoring logic), `androidCMP`, `desktopCMP`, and `iosApp`. Coding agents start at [AGENTS.md](AGENTS.md).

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
