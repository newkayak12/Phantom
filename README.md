<p align="center">
  <img src="https://raw.githubusercontent.com/newkayak12/phantom-libs/main/brand/phantom-black.png" alt="Phantom" width="180">
</p>

<h1 align="center">Phantom</h1>

<p align="center">A lean IDE for JVM backend work: a language-neutral core, with Java, Kotlin, Gradle and Maven support installed as plugins.</p>

<p align="center">
  English | <a href="README.ko.md">한국어</a><br>
  <a href="#install-and-update">Download</a> · <a href="#why-phantom">Why Phantom</a> · <a href="#screenshots">Screenshots</a> · <a href="#features">Features</a> · <a href="#faq">FAQ</a> · <a href="BUILDING.md">Build</a>
</p>

<p align="center">
  <a href="LICENSE.txt"><img alt="License: Apache 2.0" src="https://img.shields.io/badge/license-Apache%202.0-blue"></a>
  <a href="https://github.com/newkayak12/Phantom/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/newkayak12/Phantom"></a>
  <a href="#install-and-update"><img alt="Platforms: macOS arm64, Windows x64" src="https://img.shields.io/badge/platforms-macOS%20arm64%20%7C%20Windows%20x64-lightgrey"></a>
</p>

<p align="center">
  <img src=".github/assets/screenshots/editor-plugin-suggestion.png" alt="Phantom with the Spring PetClinic sample open in the Phantom Dark theme, suggesting plugins for the project" width="900">
</p>

Phantom is an IDE for JVM backend development with Java, Kotlin, Spring Boot and JPA. The core knows no language; what a project needs comes as a plugin, suggested when the project asks for it.

## Why Phantom

![Phantom against another IDE: launch 1.72 s vs 5.14 s, RSS 298 MB vs 807 MB, heap 120 MB vs 257 MB, plugins 47 vs 162](.github/assets/benchmark.svg)

- **About 3x faster to an open project.** 1.72 s against 5.14 s for another IDE on the same platform version.
- **About 60% less memory.** 298 MB resident against 807 MB, with 47 plugins loaded instead of 162.
- **Only the plugins you use.** Java, Kotlin, Gradle, Maven, Spring, JPA, HTTP requests and databases install when a project needs them.
- **Quiet by default.** No usage statistics, no promotions, and automatic calls to third-party services stay off.
- **Updates from GitHub.** The IDE checks Phantom's GitHub releases; on macOS it replaces itself in place.

| | Another IDE | Phantom |
|---|---|---|
| Launch to project opened | 5.14 s | 1.72 s |
| Resident memory (RSS) | 807 MB | 298 MB |
| Heap after a forced GC | 257 MB | 120 MB |
| Plugins loaded | 162 | 47 |
| Indexing | 4.8 s | 5.6 s |

Cold start, single runs on one machine. Indexing is slower in Phantom. Method and caveats are in [PERFORMANCE.md](PERFORMANCE.md).

## Screenshots

| Welcome screen | Plugins from the Phantom repository |
|---|---|
| ![Welcome to Phantom screen](.github/assets/screenshots/welcome.png) | ![Settings, Plugins, Marketplace tab listing the newkayak12/Phantom-plugins repository](.github/assets/screenshots/settings-plugins.png) |

The editor screenshot at the top shows the plugin suggestion: on opening a project, Phantom names the plugins its files call for (here Docker for `docker-compose.yml`) and installs them with one click. Screenshots are from a clean profile with the public [spring-petclinic](https://github.com/spring-projects/spring-petclinic) sample.

## Install and update

Download from [GitHub Releases](https://github.com/newkayak12/Phantom/releases/latest). There are no Intel Mac or Linux builds.

| Platform | File |
|---|---|
| macOS, Apple Silicon | `phantom-<YYMMDD>.<N>-aarch64.dmg` |
| Windows x64 | `phantom-<YYMMDD>.<N>.exe` (installer) or `.win.zip` |

> [!WARNING]
> Builds are not signed by a recognized authority. The macOS app is not notarized, so Gatekeeper blocks a DMG downloaded in a browser, and Windows may warn about an unknown publisher. See the [FAQ](#faq).

**macOS:** open the DMG and drag Phantom to Applications. From a clone of this repository, `./phantom-install.sh --release` downloads the latest DMG without the quarantine flag, replaces `/Applications/Phantom.app` and restarts it (needs `gh auth login` or `GH_TOKEN`).

**Windows:** run the installer, or unpack the zip.

**Updates.** Phantom checks the latest GitHub release for a newer build. On macOS the update dialog offers Update and Restart: the IDE downloads the DMG, checks its sha256 against the digest GitHub lists, and swaps the app after it quits; on any failure the old app stays. On Windows the dialog opens the release page, and you install the new release by hand.

## First run

1. Open a project folder. Phantom starts with no language plugins.
2. Phantom suggests the plugins the project needs (Java, Kotlin, Gradle, Maven, Spring and so on). Install them from the notification, or later from Settings | Plugins.
3. Settings stay in a `PhantomIDEA` folder, so they carry over from one Phantom version to the next.

## Features

### Ghost Mode

A switch for when an AI agent is editing your code. Turning it on keeps highlighting, syntax errors, completion and navigation, but stops inspections and background analysis, and turns off Code Vision, inlay hints and VCS annotation preloading. Turning it off restores the previous highlighting level. Toggle it from the View menu, the ghost button on the main toolbar, the status bar widget, or the editor banner (Turn off). It is off by default (registry key `phantom.ghost`).

Measured on a Spring project (Phantom 26.11.30, a 900-line Java file open in the editor and rewritten and saved once a second for 30 seconds, as an agent would):

| | Ghost Mode off | Ghost Mode on | Change |
|---|---|---|---|
| CPU average | 18.6% | 12.4% | -33% |
| CPU peak | 333% | 101% | -70% |
| Physical footprint | 3.5 GB | 3.5 GB | about the same |
| Java heap used | 1.23 GB | 0.90 GB | -330 MB |

Idle CPU, measured on the same project about 20 minutes after startup with nothing being edited (sum of Java thread CPU time over about 3 minutes):

| | v26.11.30.1 | v26.12.02.1 | Change |
|---|---|---|---|
| Idle CPU | about 28% | about 5.6% | -80% |
| Java heap used | 590 MB | 518 MB | -72 MB |
| Physical footprint | 3.5 GB | 2.6 GB | -0.9 GB |

### Plugins installed on demand

Backend features live in a separate repository, [Phantom-plugins](https://github.com/newkayak12/Phantom-plugins), which every Phantom build registers as a plugin repository. The IDE suggests a plugin once when a project needs it, and offers the newest release compatible with your IDE.

| Plugin | What it adds |
|---|---|
| Support for Java, Kotlin, Gradle, Apache Maven | Language and build tool support |
| `spring` | Beans, injection navigation, autowiring checks |
| `spring-boot` | `application.yml`/`.properties` completion and docs |
| `jpa` | JPQL in `@Query`, derived query checks |
| `db` | JDBC data sources, SQL console, schema tree |
| `http-client` | `.http` request files |
| `lombok`, `decompiler`, `coverage`, `junit`, `testng` | Java tooling |

Any GitHub repository (`owner/repo`) can be added as a plugin repository; private ones are read with a token (`GH_TOKEN`, `GITHUB_TOKEN` or `gh auth token`).

### Themes

Phantom Dark and Phantom Light are the default themes, with matching editor color schemes.

### Backup and Sync

Backup and Sync goes to a git repository you own. You name the repository; nothing goes to a third-party account.

### GitHub login with gh

GitHub login does not go through a third-party account service. Phantom reuses `gh auth token` (the token login dialog has a From gh CLI button).

## Privacy

Phantom and its plugins collect nothing, and there is no Phantom server. Usage statistics stay off, and automatic requests to third-party services (error reports, log upload, surveys, plugin suggestions and others) stay off unless you start the IDE with `-Dphantom.jetbrains.services=true`. Phantom still connects to GitHub for updates and plugins, and to some other hosts when you ask for something (a JDK download, a Grazie language). The full list is in [PRIVACY.md](PRIVACY.md).

## FAQ

**macOS says Phantom "cannot be opened" or "is damaged".**
The app is not notarized. Remove the quarantine flag after copying it to Applications:

```bash
xattr -dr com.apple.quarantine /Applications/Phantom.app
```

or open System Settings | Privacy & Security and click Open Anyway. `phantom-install.sh --release` avoids the flag altogether.

**Windows warns about an unknown publisher.**
The files are unsigned. In the SmartScreen dialog choose More info, then Run anyway.

**A plugin fails to install.**
Check that github.com is reachable, since plugins come from GitHub releases. In Settings | Plugins, make sure the Phantom-plugins repository is listed, and restart the IDE after installing. If it still fails, attach the log (below) to an issue.

**Can I bring my settings from another IDE?**
Export them there as a settings zip, then in Phantom use File | Manage IDE Settings | Import Settings. The first-run import wizard is not included. Settings from an earlier Phantom version carry over on their own.

**Where are the logs?**
Help | Show Log in Finder (Explorer on Windows) opens the folder. It is usually `~/Library/Logs/Phantom/PhantomIDEA` on macOS and `%LOCALAPPDATA%\Phantom\PhantomIDEA\log` on Windows; the file is `idea.log`.

**How do I report a problem?**
Open an issue in [GitHub Issues](https://github.com/newkayak12/Phantom/issues) with the Phantom version (Help | About), your OS, steps to reproduce, and `idea.log`.

## Build from source

Phantom builds on macOS with Apple Silicon. Steps, requirements and notes for working on the code are in [BUILDING.md](BUILDING.md). Changes per release are in [CHANGELOG.md](CHANGELOG.md).

## Upstream and trademarks

> Phantom is not affiliated with or endorsed by JetBrains. IntelliJ and IntelliJ IDEA are trademarks of JetBrains s.r.o.

Based on [JetBrains/intellij-community](https://github.com/JetBrains/intellij-community) tag `idea/262.10968.63`. The first commit is the upstream tree (without its README and without upstream history); Phantom changes start after it.

## License

Apache License 2.0, same as the upstream project. See [LICENSE.txt](LICENSE.txt) and [NOTICE.txt](NOTICE.txt).
