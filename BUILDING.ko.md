# Phantom 빌드

[English](BUILDING.md) | 한국어

## 준비물

- Apple Silicon macOS
- RAM 16GB 이상
- 첫 빌드 기준 여유 디스크 약 120GB

## 빌드

```bash
git clone git@github.com:newkayak12/Phantom.git phantom-idea && cd phantom-idea
# 빌드 그래프가 아직 Android 모듈을 참조하므로 같은 태그를 받는다
git clone --depth 1 --branch idea/262.10968.63 https://github.com/JetBrains/android.git android
./phantom-build.sh   # PHANTOM_WINDOWS=0은 Windows 빌드, PHANTOM_MACOS=0은 macOS 빌드를 건너뜀
```

- 첫 빌드는 약 2시간, 그 뒤로는 몇 분 걸린다.
- 결과물은 `out/phantom-idea/artifacts/`에 생긴다.
- 번들되는 Phantom-plugins 빌드는 `build/phantom-plugins-bundle.txt`에 적힌 phantom-libs 릴리스에서 받는다(sha256 확인). 소스에서 빌드하려는 경우 `PHANTOM_PLUGINS_REPO=<Phantom-plugins 체크아웃>`을 지정한다.
- 번들하지 않는 Kotlin, Maven 플러그인은 `PHANTOM_PUBLISH_PLUGINS=1`일 때만 빌드한다(`phantom-release.sh`가 지정). 결과는 `*-plugins/` 폴더 아래 zip이다.
- 표시 버전은 `phantom-build.sh`가 `-Dphantom.version.major`, `-Dphantom.version.minor`로 넘긴다. 저장소의 `IdeaApplicationInfo.xml`에는 자리 표시 값만 있어서 소스에서 실행하거나 `installers.cmd`를 직접 돌리면 버전이 0.0으로 보인다.

## 버전

- 표시 버전 `YY.MM.DD`
- 빌드 번호 `PH-<YYMMDD>.<N>`
- 내부 플랫폼 빌드 `262.<YYMMDD>` (플랫폼 262 호환 플러그인이 계속 로드되도록)
- 릴리스 태그 `v<YY>.<MM>.<DD>.<N>`

## 소스에서 실행

이 체크아웃의 루트를 기존 프로젝트로 열고 공유 실행 구성 **IDEA**를 사용한다. 프로젝트 SDK는 `jbr-25`(JDK 25)다. 소스 실행과 패키징된 빌드는 로드하는 플러그인이 다를 수 있으므로, 교체한 플러그인을 확인하는 경우 지금 어느 쪽을 실행 중인지 먼저 확인한다.

## macOS 로컬 설치

`./phantom-install.sh --release [tag]`는 릴리스 DMG를 curl로 받고(격리 표시 없음) `/Applications/Phantom.app`을 바꾼 뒤 다시 실행한다. `gh auth login` 또는 `GH_TOKEN`이 필요하다. ad-hoc 서명은 빌드마다 바뀌어서 설치할 때마다 macOS가 개인정보 권한을 다시 묻는다. 이를 막으려고 스크립트가 로컬 자체 서명 인증서(Apple 인증서 아님, Apple 계정 불필요)로 앱을 다시 서명하고, 처음 한 번은 전용 키체인에 인증서를 만든다. 직접 하려면 `./phantom-sign.sh --setup`, 건너뛰려면 `PHANTOM_SIGN_SETUP=0`을 사용한다.

## 번들 플러그인

| 번들, 이 저장소에서 빌드 | 번들, Phantom-plugins에서 빌드 | Phantom-plugins에서 필요할 때 설치 |
|---|---|---|
| GitHub 플러그인 저장소 지원(코어) | `toml`, `yaml`, `sh`(Shell Script), `markdown`, `textmate`, `mermaid` | Support for Java(이 저장소에서 빌드, Phantom-plugins로 배포) |
| | `copyright`, `editorconfig`, `htmltools` | Support for Kotlin, 이 저장소의 릴리스마다 빌드 |
| | `grammar`, `terminal`, `github` | Support for Gradle, Support for Gradle (Java), `gradle-dsl` |
| | `properties`, `repository-search`, `json` | Support for Apache Maven, 이 저장소의 릴리스마다 빌드 |
| | `groovy-scripting`, `groovy-live-templates`, `images` | `lombok`, `decompiler`, `coverage`, `testng`, `java-i18n`, `junit`, `groovy`(Java 또는 Gradle 필요) |
| | `grid`, `git`, `theme`, `sync` | `spring`, `spring-boot`, `jpa`, `db`, `http-client` |
| | `navbar`, `recentfiles`, `serviceview`, `endpoints` | `workspaces`, `tabs`, Phantom Icon Pack |
| | | `bytecode`, `webp`, `modal-commit`(번들에서 뺀 업스트림 플러그인 대체) |

- Phantom-plugins에서 빌드한 플러그인이 번들의 업스트림 플러그인을 대신한다. 이런 플러그인은 이 저장소의 `plugins/<name>` 소스를 고쳐도 배포되는 앱이 바뀌지 않는다.
- 다른 플러그인의 id를 별칭으로 가진 플러그인은 그 플러그인을 대체한다. Phantom-plugins 빌드와 업스트림 원본이 같이 설치된 경우 Phantom 빌드만 로드한다.
- Marketplace 목록에서 JetBrains가 배포하는 플러그인은 빠진다. 소스 실행, internal 모드, `-Dphantom.marketplace.showAll=true`에서는 보인다.
- Docker, Kubernetes, 데이터베이스 마이그레이션은 Phantom-plugins에 플러그인 프로젝트가 있다. 현재 기능 범위는 그 저장소를 참고한다.

## 플랫폼 관련 참고

- 고유 식별자: `Phantom.app`, 번들 id `dev.phantom.idea`, URL scheme `phantom://`, 설정 폴더 `PhantomIDEA`
- 업데이트 확인은 최신 Phantom GitHub 릴리스의 `updates.xml`을 요청 파라미터 없이 읽는다. `-Didea.updates.url`로 다른 곳을 지정할 수 있다.
- JetBrains로 가는 자동 호출은 `-Dphantom.jetbrains.services=true`일 때만 나간다. `-Dphantom.plugins.official=false`는 Phantom 플러그인 저장소를 뺀다.
- macOS 앱에는 빌드 때 학습 실행으로 기록한 AOT 캐시(JDK 25 `-XX:AOTCache`)와, 번들 런타임의 compact object headers용 CDS 아카이브가 들어 있다.
- 파일 형식 변경만으로 프로젝트 전체를 다시 스캔하지 않고, 플러그인 업데이트 후 다음에 열 때 모든 파일을 다시 확인하지 않는다.
- 라이브러리 텍스트 파일은 Find in Files 인덱스에서 뺀다(작성자 프로젝트 기준 trigram 인덱스 369MB에서 84MB).
- 힙과 파일 페이지 캐시는 머신 RAM에 맞춰 잡는다. 사용자가 정한 값은 덮어쓰지 않는다.
- Download JDK는 foojay Disco API에서 JDK 목록을 가져온다.

## 테스트와 CI

[Phantom quality](.github/workflows/phantom-quality.yml)가 CI에서 저장소 스크립트와 워크플로를 검사한다. 영향받는 IDE 테스트는 로컬에서 `./tests.cmd`로 실행한다.
