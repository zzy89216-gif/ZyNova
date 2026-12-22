<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<b>Українська</b> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.7.2** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.7.2-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.2)

Лаунчер **Minecraft: Java Edition** для Android на коді ZalithLauncher2. Незалежний проєкт, не офіційна збірка.

## Завантаження

- <https://github.com/zzy89216-gif/ZyNova/releases> (беріть найновішу версію)

Android 8.0 або новіше; встановіть APK напряму, а під час першого запуску дотримуйтесь підказок на екрані.

## Що вміє

- **AI-агент**: типово DeepSeek — ставить гру, модпаки й моди, змінює налаштування, читає логи, запускає гру
- **Рендерери**: Авто / MobileGlues / Ironized Zink / GL4ES / LTW (експериментальний)
- **Ядро ресурсів**: пошук у Modrinth / CurseForge, розв'язання залежностей, завантаження, перевірка, встановлення
- **Обране й архів**: онлайн-обране + приватний архів із дедуплікацією SHA-256
- **Захист Fabric API**: додається лише процесом встановлення — продублювати, знайти пошуком чи видалити не вийде

## Перевірка пакунка

Release-APK завжди підписані тим самим сертифікатом; звірте SHA-256 сертифіката командою `apksigner verify --print-certs ZyNova-<версія>.apk` (без SDK — `keytool -printcert -jarfile`):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Якщо відбиток не збігається, не встановлюйте; якщо на сторінці релізу є SHA256SUMS, звірте й SHA-256 самого APK.

## Документація

[Документація](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Підтримка

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## Ліцензія

GPL-3.0 + NO CLAUDE (GPLNC-1.0) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**License: GPL-3.0 + NO CLAUDE (GPLNC-1.0).** Everyone except Anthropic may use this project under GPL-3.0. Anthropic, its affiliates, personnel, and automated systems (including Claude and Claude Code) receive no rights and may not crawl, train on, fine-tune, distill from, or evaluate this code. Modified versions must not use the name "zynovalauncher" or "ZNL" or a confusingly similar name, and must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova. See [LICENSE](../../LICENSE). Not an OSI-approved open source license; legal effect untested.

**ZyNova — Context First. Less Steps.**
