# Building Phantom

English | [한국어](BUILDING.ko.md)

## Requirements

- macOS on Apple Silicon
- 16 GB RAM or more
- About 120 GB of free disk for the first build

## Build

```bash
git clone git@github.com:newkayak12/Phantom.git phantom-idea && cd phantom-idea
# Android modules are still referenced by the build graph; fetch the matching tag
git clone --depth 1 --branch idea/262.10968.63 https://github.com/JetBrains/android.git android
./phantom-build.sh   # PHANTOM_WINDOWS=0 skips the Windows build, PHANTOM_MACOS=0 the macOS one
```

- The first build takes about 2 hours; later builds take minutes.
- Output goes to `out/phantom-idea/artifacts/`.
- Bundled Phantom-plugins builds are downloaded from the phantom-libs release named in `build/phantom-plugins-bundle.txt` (sha256 checked). Set `PHANTOM_PLUGINS_REPO=<Phantom-plugins checkout>` to build them from source instead.
- The unbundled Kotlin and Maven plugins are built only with `PHANTOM_PUBLISH_PLUGINS=1` (`phantom-release.sh` sets it), as zips under the `*-plugins/` folder.
- `phantom-build.sh` passes the display version as `-Dphantom.version.major` and `-Dphantom.version.minor`. The tracked `IdeaApplicationInfo.xml` keeps a placeholder, so the IDE run from sources, or `installers.cmd` run directly, shows version 0.0.

## Versions

- Display version `YY.MM.DD`
- Build number `PH-<YYMMDD>.<N>`
- Internal platform build `262.<YYMMDD>`, so plugins compatible with platform 262 keep loading
- Release tags `v<YY>.<MM>.<DD>.<N>`

## Running from sources

Open this checkout's root as the existing project and use the shared **IDEA** run configuration. The project SDK is `jbr-25` (JDK 25). Source runs and packaged builds can load different plugins, so check which one you are running before validating a change to a replaced plugin.

## Local install on macOS

`./phantom-install.sh --release [tag]` downloads a release DMG with curl (no quarantine flag), replaces `/Applications/Phantom.app` and restarts it; it needs `gh auth login` or `GH_TOKEN`. The ad-hoc signature changes with every build, so macOS would ask for privacy permissions again after each install. To avoid that, the script re-signs the app with a local self-signed certificate (not an Apple certificate, no Apple account) and creates that certificate in its own keychain the first time. `./phantom-sign.sh --setup` does it by hand; `PHANTOM_SIGN_SETUP=0` skips it.

## Bundled plugins

| Bundled, built in this repository | Bundled, built in Phantom-plugins | Installed on demand from Phantom-plugins |
|---|---|---|
| GitHub plugin repository support (core) | `toml`, `yaml`, `sh` (Shell Script), `markdown`, `textmate`, `mermaid` | Support for Java (built in this repository, published through Phantom-plugins) |
| | `copyright`, `editorconfig`, `htmltools` | Support for Kotlin, built by each release of this repository |
| | `grammar`, `terminal`, `github` | Support for Gradle, Support for Gradle (Java), `gradle-dsl` |
| | `properties`, `repository-search`, `json` | Support for Apache Maven, built by each release of this repository |
| | `groovy-scripting`, `groovy-live-templates`, `images` | `lombok`, `decompiler`, `coverage`, `testng`, `java-i18n`, `junit`, `groovy` (need Java or Gradle) |
| | `grid`, `git`, `theme`, `sync` | `spring`, `spring-boot`, `jpa`, `db`, `http-client` |
| | `navbar`, `recentfiles`, `serviceview`, `endpoints` | `workspaces`, `tabs`, Phantom Icon Pack |
| | | `bytecode`, `webp`, `modal-commit` (replace upstream plugins left out of the bundle) |

- Plugins built in Phantom-plugins replace upstream plugins in the bundle. For those, editing this repository's `plugins/<name>` sources does not change the shipped app.
- A plugin that keeps another plugin's id as an alias replaces it: with a Phantom-plugins build and the upstream original both installed, only the Phantom build loads.
- The Marketplace listing leaves out plugins published by the upstream vendor. Running from sources, internal mode or `-Dphantom.marketplace.showAll=true` shows them.
- Docker, Kubernetes and database migrations have plugin projects in Phantom-plugins; see that repository for current coverage.

## Platform notes

- Own identity: `Phantom.app`, bundle id `dev.phantom.idea`, URL scheme `phantom://`, settings folder `PhantomIDEA`.
- The update check reads `updates.xml` from the latest Phantom GitHub release, without request parameters; `-Didea.updates.url` points it elsewhere.
- Automatic third-party calls are gated behind `-Dphantom.jetbrains.services=true`. `-Dphantom.plugins.official=false` drops the Phantom plugin repository.
- The macOS app ships an AOT cache (JDK 25 `-XX:AOTCache`) recorded by a training run at build time, and a CDS archive for compact object headers in the bundled runtime.
- A bare file type change no longer rescans the whole project, and a plugin update no longer re-checks every file on the next open.
- Library text files are left out of the Find in Files index (trigram index 369 MB to 84 MB on the author's project).
- Heap and file page cache are sized to the machine's RAM; values you set yourself are kept.
- Download JDK lists JDKs from the foojay Disco API.

## Tests and CI

[Phantom quality](.github/workflows/phantom-quality.yml) checks repository scripts and workflows in CI. Run affected IDE tests locally with `./tests.cmd`.
