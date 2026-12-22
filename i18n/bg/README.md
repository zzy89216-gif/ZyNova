<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <b>Български</b> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.7.2** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.7.2-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.2)

Лаунчер за **Minecraft: Java Edition** на Android, поддържан независимо на базата на кода на ZalithLauncher2. Не е официална сборка.

## Изтегляне

- <https://github.com/zzy89216-gif/ZyNova/releases> (винаги най-новата версия)

Android 8.0 или по-нов; инсталирайте APK директно и при първо стартиране следвайте указанията на екрана.

## Какво прави

- **AI агент**: по подразбиране DeepSeek — инсталира играта, модпакове и модове, променя настройки, чете логове, стартира играта
- **Рендерери**: Авто / MobileGlues / Ironized Zink / GL4ES / LTW (експериментален)
- **Ядро за ресурси**: търсене в Modrinth / CurseForge, решаване на зависимости, изтегляне, проверка, инсталиране
- **Любими и архив**: онлайн любими + частен архив с дедупликация по SHA-256
- **Защита на Fabric API**: добавят се само от процеса на инсталиране — без дублиране, без търсене, без изтриване

## Проверка на пакета

APK файловете винаги са подписани със същия сертификат; проверете SHA-256 на сертификата с `apksigner verify --print-certs ZyNova-<версия>.apk` (или `keytool -printcert -jarfile` без SDK):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Ако отпечатъкът не съвпада, не инсталирайте; ако страницата на изданието предлага SHA256SUMS, сравнете и SHA-256 на APK.

## Документация

[Документация](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Подкрепа

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## Лиценз

GPL-3.0 + NO CLAUDE (GPLNC-1.0) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**License: GPL-3.0 + NO CLAUDE (GPLNC-1.0).** Everyone except Anthropic may use this project under GPL-3.0. Anthropic, its affiliates, personnel, and automated systems (including Claude and Claude Code) receive no rights and may not crawl, train on, fine-tune, distill from, or evaluate this code. Modified versions must not use the name "zynovalauncher" or "ZNL" or a confusingly similar name, and must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova. See [LICENSE](../../LICENSE). Not an OSI-approved open source license; legal effect untested.

**ZyNova — Context First. Less Steps.**
