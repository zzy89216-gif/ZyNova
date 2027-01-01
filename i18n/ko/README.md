<p align="center"><img src="../../docs/assets/icon.png" width="96" alt="ZyNova"></p>

# ZyNova

<p align="center"><sub>🌐 <a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../ja/README.md">日本語</a> · <b>한국어</b> · <a href="../zh-Hant/README.md">繁體中文</a></sub></p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/stargazers"><img src="https://img.shields.io/github/stars/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=STARS&color=e3b341" alt="Stars"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest"><img src="https://img.shields.io/github/v/release/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=RELEASE&color=0969da" alt="Latest release"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/actions/workflows/build_apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/zzy89216-gif/ZyNova/build_apk.yml?branch=main&style=for-the-badge&logo=github&label=BUILD" alt="Build status"></a>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/issues"><img src="https://img.shields.io/github/issues/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=ISSUES&color=2da44e" alt="Open issues"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/pulls"><img src="https://img.shields.io/github/issues-pr/zzy89216-gif/ZyNova?style=for-the-badge&logo=github&label=PULL%20REQUESTS&color=2da44e" alt="Open pull requests"></a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases"><img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/total?style=for-the-badge&logo=github&label=DOWNLOADS&color=2da44e" alt="GitHub downloads"></a>
  <a href="https://b23.tv/MZfxrsz"><img src="https://img.shields.io/badge/%E5%8A%A8%E6%80%81-BILIBILI-00A1D6?style=for-the-badge&logo=bilibili&logoColor=white" alt="Bilibili"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <a href="../../LICENSE"><img src="https://img.shields.io/badge/LICENSE-GPL--3.0-blue?style=for-the-badge" alt="License: GPL-3.0"></a>
</p>

<p align="center">
  <a href="https://zynova-launcher.pages.dev/"><img src="../../docs/assets/readme/banner-milestones.svg" width="1000" alt="예상 누적 설치 6,000+; 80%가 ZyNova를 주 런처로 사용"></a>
</p>

<p align="center"><sub>예상 누적 설치 6,000+는 각 채널 배포·다운로드 기록에 기반한 유지관리자 추정이며 정확한 통계가 아닙니다; 80%는 2026-12-27 사용자 300명 조사입니다.</sub></p>

> 28.9.5(versionCode 2895000)은 정식판입니다. 메인 다운로드는 28.9.5 범용 APK입니다. 28.9.8은 베타(프리릴리스, Discord 대기 상태를 Playing 타입으로 바꿔 표시, 실기기 미검증)로 Release 자산에만 있습니다.

> 📌 **Latest stable: 28.9.5** (universal APK, Android 8.0+) · [Download](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.5/ZyNova-28.9.5.apk)

Android용 **Minecraft: Java Edition** 런처입니다. ZalithLauncher2 소스에서 독립적으로 개발·배포하며 공식 빌드가 아닙니다.

## 다운로드

- **Latest stable 28.9.5 universal APK (Android 8.0+)**: <https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.5/ZyNova-28.9.5.apk>

Android 8.0 이상. APK를 바로 설치하고 첫 실행 시 화면 안내를 따르세요.

<details>
<summary>ZalithLauncher2와의 전체 비교(20개 항목, 상류가 앞서는 항목 포함)</summary>

| 기능 / 특성 | ZyNova | ZalithLauncher2(상류) |
| --- | --- | --- |
| 포지셔닝 | 상류를 대폭 수정하고 이름·패키지·저장소·배포가 독립적, 비공식; GPL-3.0 + 추가 조항 | 상류 원본; GPL-3.0 + 추가 명명 조항 |
| AI 어시스턴트 | 도구 53개로 버전 확인, 리소스 설치, 설정 변경, 크래시 분석; API Key는 직접 준비 | 내장 AI Agent 없음 |
| 모드 전제 조건 | 빠른 설치, 즐겨찾기 빠른 다운로드, AI 설치는 필수 전제를 재귀 다운로드; 상세 페이지는 선택한 것만, 전제는 수동 | 다운로드 창에서 필수 전제가 기본 선택되어 재귀 설치 |
| 리소스 출처 | Modrinth / CurseForge / BBSMC 실험적(전체에서는 표시되지 않으며 BBSMC를 출처로 선택해야 함; 출처 표시; BBSMC 클라우드 드라이브 패키지는 클라우드 드라이브로 이동해 다운로드 후 로컬 가져오기, 추천이나 허가를 의미하지 않음) | Modrinth / CurseForge |
| 즐겨찾기와 아카이브 | 리소스 즐겨찾기 + 빠른 다운로드; 로컬 아카이브, SHA-256 중복 제거 | 리소스 즐겨찾기 + 빠른 다운로드; 로컬 아카이브 없음 |
| 렌더러 | 6종: MobileGlues / Ironized Zink / GL4ES / LTW-Turbo(실험) / Krypton Wrapper / MobileGL(실험) | 7종: Krypton Wrapper / GL4ES / Kopper Zink 등, 렌더러 플러그인 가능 |
| Vulkan 드라이버 | Turnip / PanVK / PurpleVK 내장 | Turnip 24.3.4 내장; 나머지는 드라이버 플러그인 경유 |
| 멀티플레이 | 테라코타, 사쿠라 frp(정식); PCL, 레드스톤(실험) | 테라코타만 |
| 플러그인 | 렌더러 / 드라이버 / Native / FFmpeg 플러그인 + 범용 확장(실험): 현재는 주로 진입 카드와 등급 수준으로 호스트 핵심에 실제로 연결·대체되지 않았고, 워크숍 0개, Starling 미내장 | 렌더러 / 드라이버 / Native / FFmpeg 플러그인; 범용 확장 워크숍 없음 |
| 음악 | 범용 플레이어: MP3 / AAC / FLAC / OGG / Opus / WAV + LRC 가사; NBS 미지원 | Note Weaver 노트 블록 플레이어, NBS만 |
| 홈 화면과 캐릭터 | 글래스모피즘, 신/구 홈 전환, FCL 애니메이션 프리셋, 길게 눌러 캐릭터 설정 | 카드형 홈, 메뉴 좌우 전환, PetLib 렌더링 |
| 콘텐츠 관리 | 모드 / 리소스팩 / 월드 / 셰이더 / 스크린샷 관리(구 백엔드) | 같은 관리 + 통합 콘텐츠 관리자 백엔드 |
| 크래시와 로그 | 크래시 분석 힌트 + 로그 | 로그 파싱 하이라이트 + 로그 공유 |
| 첫 실행과 준수 | 시작 페이지, 선언 3종, 연령 / 지역 확인, 공지 시스템(실험) | 환영 / 압축 해제 / 동의; 연령 확인 없음 |
| 시스템 적응 | 고주사율 요청, 브랜드별 게임 공간 진입 | 고주사율 요청; 게임 공간 진입 없음 |
| 게임 내 메뉴 | FPS + 메모리 표시 기본 켜짐, 음악 제어 | FPS 기본 켜짐, 메모리 기본 꺼짐, Note Weaver 패널 |
| 데이터 디렉터리 | 공용 디렉터리 `/ZyNova/.Minecraft`, 모든 파일 접근 권한 필요 | 기본 앱 외부 디렉터리, 게임 디렉터리 선택 가능 |
| Java 런타임 | 8 / 17 / 21 / 25 내장 | 8 / 17 / 21 / 25 내장, 2.9부터 업데이트 |
| 계정과 키 | Microsoft / 오프라인 / 서드파티 + 옷장; 키는 Android Keystore로 암호화 | Microsoft / 오프라인 / 서드파티 + 옷장; 토큰은 Room DB |
| 문서와 언어 | 중·영 문서 각 85편, 언어 소개 5페이지, 공식 사이트 중·영·일 | README 중문 / 영문 / 번체중문, 번역은 Weblate |

용도별 선택: 바닐라/모드팩은 정식 범용 APK; 모드를 많이 설치하면 빠른 설치/즐겨찾기 다운로드; 멀티는 테라코타/사쿠라부터; 이것저것 만져보려면 실험 기능 참고. 최신 정식 버전: 28.9.5.

</details>

<p align="center"><sub>실제 제품을 기준으로 해주세요.</sub></p>

<p align="center"><sub>📜 <a href="../../LICENSE">GPL-3.0 + Section 7 Additional Terms</a> · <a href="../../TRADEMARK.md">Trademark</a> · Based on <a href="https://github.com/ZalithLauncher/ZalithLauncher2">ZalithLauncher2</a> · <a href="../../meta/THIRD_PARTY_NOTICES.md">Third-party notices</a></sub></p>

## Contributors

- [@zzy89216-gif](https://github.com/zzy89216-gif): 유지보수자.
- [@chalkyduke-dot](https://github.com/chalkyduke-dot): LWJGL 3.4.1 네이티브 라이브러리 업데이트(main에 병합됨).
- [@Zynova-Dev](https://github.com/Zynova-Dev): 과거 개발 커밋.
- [@MuseAiBot](https://github.com/MuseAiBot): AI 에이전트 커밋 명의(유지보수자 지시·검증 후 병합).

이 목록에는 병합 기록이 있는 사람만 올립니다(병합된 PR, 공개된 플러그인, 번역·문서 병합). 실기기 버그 제보와 테스트 버전 검증은 릴리스 노트에서 감사하고, 후원은 별도로 감사하며 칭호와 바꾸지 않습니다.

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ 스타 기록

<p align="center">
  <a href="https://www.star-history.com/#zzy89216-gif/ZyNova&Date">
    <img src="https://api.star-history.com/svg?repos=zzy89216-gif/ZyNova&type=Date" width="720" alt="ZyNova Star History" />
  </a>
</p>

**ZyNova — Context First. Less Steps.**
