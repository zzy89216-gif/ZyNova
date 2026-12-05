<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <b>한국어</b> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.5.3** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.3-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.3)

Android용 **Minecraft: Java Edition** 런처입니다. ZalithLauncher2 소스에서 독립적으로 개발·배포하며 공식 빌드가 아닙니다.

**28.5.3 업데이트**: 홈 페이지 가져오기가 "카드 가져오기"로 바뀌었습니다. "설정 → 기본 설정 → 홈 → 뉴스 카드 관리"에서 로컬 파일이나 링크를 가져오면 새 카드가 뉴스 영역 맨 위에 고정됩니다. 홈 유형은 "빈 화면 / 카드 홈" 두 가지만 남았으며, 기존 로컬 / 웹 홈 내용은 자동으로 가져온 카드 한 장으로 이전됩니다.

## 다운로드

- <https://github.com/zzy89216-gif/ZyNova/releases> (항상 최신 버전)

Android 8.0 이상. APK를 바로 설치하고 첫 실행 시 화면 안내를 따르세요.

## 주요 기능

- **AI Agent**: 기본 DeepSeek — 게임 본체·모드팩·모드 설치, 설정 변경, 로그 확인, 실행까지 수행
- **렌더러**: 자동 / MobileGlues / Ironized Zink / GL4ES / LTW(실험적)
- **리소스 코어**: Modrinth / CurseForge 검색, 의존성 해석, 다운로드, 검증, 설치
- **즐겨찾기와 보관**: 온라인 즐겨찾기 + 앱 전용 저장소(SHA-256 중복 제거)
- **Fabric API 보호**: 설치 흐름에서만 추가되며 수동 중복 설치·검색·삭제가 불가능합니다

## 설치 패키지 검증

Release APK는 항상 같은 인증서로 서명됩니다. `apksigner verify --print-certs ZyNova-<버전>.apk`(SDK가 없으면 `keytool -printcert -jarfile`)로 인증서 SHA-256을 확인하세요:

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

지문이 일치하지 않으면 설치하지 마세요. 릴리스 페이지에 SHA256SUMS가 있으면 APK의 SHA-256도 함께 대조할 수 있습니다.

## 문서

[문서](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## 지원

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 라이선스

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
