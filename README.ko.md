<p align="center">
  <img src="https://raw.githubusercontent.com/newkayak12/phantom-libs/main/brand/phantom-black.png" alt="Phantom" width="180">
</p>

<h1 align="center">Phantom</h1>

<p align="center">JVM 백엔드 개발을 위한 가벼운 IDE. 언어 중립인 코어에 Java, Kotlin, Gradle, Maven 지원을 플러그인으로 설치한다.</p>

<p align="center">
  <a href="README.md">English</a> | 한국어<br>
  <a href="#설치와-업데이트">다운로드</a> · <a href="#왜-phantom인가">왜 Phantom인가</a> · <a href="#스크린샷">스크린샷</a> · <a href="#기능">기능</a> · <a href="#faq">FAQ</a> · <a href="BUILDING.ko.md">빌드</a>
</p>

<p align="center">
  <a href="LICENSE.txt"><img alt="License: Apache 2.0" src="https://img.shields.io/badge/license-Apache%202.0-blue"></a>
  <a href="https://github.com/newkayak12/Phantom/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/newkayak12/Phantom"></a>
  <a href="#설치와-업데이트"><img alt="Platforms: macOS arm64, Windows x64" src="https://img.shields.io/badge/platforms-macOS%20arm64%20%7C%20Windows%20x64-lightgrey"></a>
</p>

<p align="center">
  <img src=".github/assets/screenshots/editor-plugin-suggestion.png" alt="Phantom Dark 테마로 Spring PetClinic 샘플을 열고 프로젝트에 맞는 플러그인을 추천하는 화면" width="900">
</p>

Phantom은 Java, Kotlin, Spring Boot, JPA로 하는 JVM 백엔드 개발을 위한 IDE다. 코어는 특정 언어를 모르고, 프로젝트에 필요한 기능은 플러그인으로 들어온다. 플러그인은 프로젝트를 열 때 필요한 것만 추천한다.

## 왜 Phantom인가

![타 IDE와 비교: 실행 1.72초 대 5.14초, RSS 298MB 대 807MB, 힙 120MB 대 257MB, 플러그인 47개 대 162개](.github/assets/benchmark.ko.svg)

- **프로젝트가 열리기까지 약 3배 빠름.** 같은 플랫폼 버전의 타 IDE 5.14초, Phantom 1.72초
- **메모리 약 60% 적게 사용.** 상주 메모리 807MB 대 298MB, 로드되는 플러그인 162개 대 47개
- **쓰는 플러그인만 설치.** Java, Kotlin, Gradle, Maven, Spring, JPA, HTTP 요청, 데이터베이스는 프로젝트에 필요할 때 설치
- **기본적으로 조용함.** 사용 통계와 홍보 없음, 타사 서비스로 가는 자동 호출은 꺼져 있음
- **GitHub에서 업데이트.** Phantom GitHub 릴리스를 확인하고, macOS에서는 앱을 제자리에서 교체

| | 타 IDE | Phantom |
|---|---|---|
| 실행부터 프로젝트 열림까지 | 5.14초 | 1.72초 |
| 상주 메모리(RSS) | 807MB | 298MB |
| 강제 GC 후 힙 | 257MB | 120MB |
| 로드된 플러그인 | 162개 | 47개 |
| 인덱싱 | 4.8초 | 5.6초 |

콜드 스타트를 한 대의 머신에서 한 번씩 잰 값이다. 인덱싱은 Phantom이 더 느리다. 측정 방법과 한계는 [PERFORMANCE.ko.md](PERFORMANCE.ko.md)에 정리되어 있다.

## 스크린샷

| 시작 화면 | Phantom 저장소의 플러그인 |
|---|---|
| ![Welcome to Phantom 화면](.github/assets/screenshots/welcome.png) | ![Settings의 Plugins, Marketplace 탭에 newkayak12/Phantom-plugins 저장소가 보이는 화면](.github/assets/screenshots/settings-plugins.png) |

맨 위의 편집기 스크린샷은 플러그인 추천 화면이다. 프로젝트를 열면 파일을 바탕으로 필요한 플러그인을 알려 주고(여기서는 `docker-compose.yml` 때문에 Docker), 클릭 한 번으로 설치한다. 스크린샷은 새 프로필에서 공개 샘플 [spring-petclinic](https://github.com/spring-projects/spring-petclinic)을 열어 찍었다.

## 설치와 업데이트

[GitHub Releases](https://github.com/newkayak12/Phantom/releases/latest)에서 받는다. Intel Mac, Linux 빌드는 없다.

| 플랫폼 | 파일 |
|---|---|
| macOS, Apple Silicon | `phantom-<YYMMDD>.<N>-aarch64.dmg` |
| Windows x64 | `phantom-<YYMMDD>.<N>.exe`(설치 프로그램) 또는 `.win.zip` |

> [!WARNING]
> 공인 인증서로 서명하지 않은 빌드다. macOS 앱은 공증(notarize)을 받지 않아 브라우저로 받은 DMG를 Gatekeeper가 막고, Windows는 알 수 없는 게시자 경고를 띄울 수 있다. 해결 방법은 [FAQ](#faq)를 참고한다.

**macOS:** DMG를 열고 Phantom을 Applications로 옮깁니다. 이 저장소를 클론해 둔 경우 `./phantom-install.sh --release`로 최신 DMG를 격리 표시 없이 받아 `/Applications/Phantom.app`을 바꾸고 다시 실행할 수 있습니다(`gh auth login` 또는 `GH_TOKEN` 필요).

**Windows:** 설치 프로그램을 실행하거나 zip을 풉니다.

**업데이트.** Phantom은 최신 GitHub 릴리스에 새 빌드가 있는지 확인한다. macOS에서는 업데이트 창에 Update and Restart가 나온다. DMG를 받아 GitHub에 올라간 sha256과 비교하고, IDE가 종료된 뒤 앱을 바꾼다. 중간에 실패하는 경우 기존 앱이 그대로 남는다. Windows에서는 업데이트 창이 릴리스 페이지를 열어 주고, 새 버전은 직접 설치해야 한다.

## 처음 실행

1. 프로젝트 폴더를 엽니다. 처음에는 언어 플러그인이 하나도 없습니다.
2. 프로젝트에 필요한 플러그인(Java, Kotlin, Gradle, Maven, Spring 등)을 추천합니다. 알림에서 바로 설치하거나 나중에 Settings | Plugins에서 설치합니다.
3. 설정은 `PhantomIDEA` 폴더에 저장되어 Phantom 버전이 바뀌어도 그대로 이어집니다.

## 기능

### 고스트 모드

AI 에이전트가 코드를 고치는 동안 쓰는 스위치다. 켜면 색칠, 문법 오류, 자동 완성, 이동은 그대로 두고 인스펙션과 백그라운드 분석을 멈춘다. Code Vision, 인레이 힌트, VCS 주석 미리 불러오기도 끈다. 끄면 강조 수준을 이전 값으로 되돌린다. View 메뉴, 메인 툴바의 고스트 버튼, 상태 표시줄 위젯, 편집기 배너(Turn off)에서 켜고 끈다. 기본값은 꺼짐이다(레지스트리 `phantom.ghost`).

Spring 프로젝트에서 잰 값이다(Phantom 26.11.30, 편집기에 연 900줄 Java 파일을 에이전트처럼 1초마다 고쳐 저장하기를 30초 반복).

| 항목 | 고스트 끔 | 고스트 켬 | 차이 |
|---|---|---|---|
| CPU 평균 | 18.6% | 12.4% | -33% |
| CPU 최고 | 333% | 101% | -70% |
| 실제 메모리(footprint) | 3.5GB | 3.5GB | 거의 없음 |
| 자바 힙 사용 | 1.23GB | 0.90GB | -330MB |

유휴 CPU: 같은 프로젝트에서 시작 후 약 20분 뒤 아무것도 편집하지 않을 때 약 3분간 잰 자바 스레드 CPU 시간 합계다.

| 항목 | v26.11.30.1 | v26.12.02.1 | 차이 |
|---|---|---|---|
| 유휴 CPU | 약 28% | 약 5.6% | -80% |
| 자바 힙 사용 | 590MB | 518MB | -72MB |
| 실제 메모리(footprint) | 3.5GB | 2.6GB | -0.9GB |

### 필요할 때 설치하는 플러그인

백엔드 기능은 별도 저장소 [Phantom-plugins](https://github.com/newkayak12/Phantom-plugins)에 있고, 모든 Phantom 빌드가 이 저장소를 플러그인 저장소로 등록해 둔다. 프로젝트에 필요한 경우 한 번만 추천하고, 지금 IDE와 호환되는 최신 릴리스를 보여 준다.

| 플러그인 | 내용 |
|---|---|
| Support for Java, Kotlin, Gradle, Apache Maven | 언어와 빌드 도구 지원 |
| `spring` | Bean, 주입 지점 이동, autowiring 검사 |
| `spring-boot` | `application.yml`/`.properties` 자동 완성과 문서 |
| `jpa` | `@Query`의 JPQL, 파생 쿼리 검사 |
| `db` | JDBC 데이터 소스, SQL 콘솔, 스키마 트리 |
| `http-client` | `.http` 요청 파일 |
| `lombok`, `decompiler`, `coverage`, `junit`, `testng` | Java 도구 |

GitHub 저장소(`owner/repo`)라면 어떤 것이든 플러그인 저장소로 추가할 수 있다. 비공개 저장소는 토큰(`GH_TOKEN`, `GITHUB_TOKEN`, `gh auth token`)으로 읽는다.

### 테마

기본 테마는 Phantom Dark와 Phantom Light이고, 각각에 맞는 에디터 색 구성표가 같이 들어 있다.

### Backup and Sync

Backup and Sync는 사용자가 가진 git 저장소로 백업한다. 저장소 이름만 지정하면 되고, 타사 계정으로는 아무것도 보내지 않는다.

### gh로 GitHub 로그인

GitHub 로그인은 타사 계정 서비스를 거치지 않는다. `gh auth token`을 그대로 쓴다(토큰 로그인 창의 From gh CLI 버튼).

## 개인정보

Phantom과 플러그인은 아무것도 수집하지 않고, Phantom 서버도 없다. 사용 통계는 꺼져 있고, 타사 서비스로 가는 자동 요청(오류 리포트, 로그 업로드, 설문, 플러그인 추천 등)은 `-Dphantom.jetbrains.services=true`로 실행하지 않는 한 나가지 않는다. 업데이트와 플러그인 때문에 GitHub에는 접속하고, 사용자가 직접 요청하는 경우(JDK 다운로드, Grazie 언어 추가 등) 다른 곳에도 접속한다. 전체 목록은 [PRIVACY.ko.md](PRIVACY.ko.md)를 참고한다.

## FAQ

**macOS에서 "열 수 없습니다" 또는 "손상되었습니다"라고 나오는 경우**

공증을 받지 않은 앱이라 생기는 문제다. Applications로 옮긴 뒤 아래와 같이 격리 표시를 지웁니다.

```bash
xattr -dr com.apple.quarantine /Applications/Phantom.app
```

또는 시스템 설정 | 개인정보 보호 및 보안에서 "그래도 열기"를 누릅니다. `phantom-install.sh --release`로 설치하면 처음부터 격리 표시가 붙지 않는다.

**Windows에서 알 수 없는 게시자 경고가 나오는 경우**

서명하지 않은 파일이라 그렇다. SmartScreen 창에서 "추가 정보"를 누르고 "실행"을 누릅니다.

**플러그인 설치가 실패하는 경우**

플러그인은 GitHub 릴리스에서 받기 때문에 github.com에 접속되는지 먼저 확인합니다. Settings | Plugins에 Phantom-plugins 저장소가 있는지 보고, 설치 후에는 IDE를 다시 시작합니다. 그래도 안 되면 아래의 로그를 이슈에 첨부합니다.

**다른 IDE의 설정을 가져올 수 있나요?**

기존 IDE에서 설정을 zip으로 내보낸 뒤 Phantom에서 File | Manage IDE Settings | Import Settings로 가져옵니다. 첫 실행 가져오기 마법사는 들어 있지 않다. 이전 Phantom 버전의 설정은 자동으로 이어진다.

**로그는 어디에 있나요?**

Help | Show Log in Finder(Windows는 Explorer)로 폴더를 열 수 있다. 보통 macOS는 `~/Library/Logs/Phantom/PhantomIDEA`, Windows는 `%LOCALAPPDATA%\Phantom\PhantomIDEA\log`이고 파일 이름은 `idea.log`다.

**문제는 어떻게 알리나요?**

[GitHub Issues](https://github.com/newkayak12/Phantom/issues)에 이슈를 남깁니다. Phantom 버전(Help | About), OS, 재현 순서, `idea.log`를 같이 적어 주시면 됩니다.

## 소스에서 빌드

Apple Silicon macOS에서 빌드한다. 준비물, 빌드 순서, 코드 작업 관련 내용은 [BUILDING.ko.md](BUILDING.ko.md)에 정리되어 있다. 릴리스별 변경 사항은 [CHANGELOG.md](CHANGELOG.md)에 있다.

## 업스트림과 상표

> Phantom는 JetBrains와 제휴하지 않았으며 JetBrains의 보증을 받지 않았다. IntelliJ와 IntelliJ IDEA는 JetBrains s.r.o.의 상표다.

[JetBrains/intellij-community](https://github.com/JetBrains/intellij-community) 태그 `idea/262.10968.63`을 기준으로 한다. 첫 커밋은 업스트림 트리(업스트림 README와 히스토리는 빠짐)이고, Phantom 변경은 그 뒤부터다.

## 라이선스

업스트림 프로젝트와 같은 Apache License 2.0이다. [LICENSE.txt](LICENSE.txt)와 [NOTICE.txt](NOTICE.txt)를 본다.
