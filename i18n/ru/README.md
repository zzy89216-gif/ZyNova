<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <b>Русский</b> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.7.4** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.7.4-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.7.4)

Лаунчер **Minecraft: Java Edition** для Android на исходниках ZalithLauncher2. Независимая сборка, не официальная.

**Обновление 28.7.4**: лицензия изменена на GPL-3.0 + NO CLAUDE (GPLNC-1.1); существующие пользователи повторно подтвердят три условия при обновлении (проверка возраста не повторяется).

## Загрузка

- <https://github.com/zzy89216-gif/ZyNova/releases> (берите последнюю версию)

Android 8.0 или новее; установите APK напрямую, а при первом запуске следуйте подсказкам на экране.

## Возможности

- **AI Agent**: по умолчанию DeepSeek — ставит игру, модпаки и моды, меняет настройки, читает логи, запускает игру
- **Рендереры**: Авто / MobileGlues / Ironized Zink / GL4ES / LTW (экспериментальный)
- **Ядро ресурсов**: поиск в Modrinth / CurseForge, разрешение зависимостей, загрузка, проверка, установка
- **Избранное и архив**: онлайн-избранное + приватный архив с дедупликацией по SHA-256
- **Защита Fabric API**: Fabric API / Quilted Fabric API / Legacy Fabric API добавляются только установщиком — продублировать, найти поиском или удалить их нельзя

## Проверка установочного пакета

Release-APK всегда подписаны одним и тем же сертификатом; сверьте SHA-256 сертификата командой `apksigner verify --print-certs ZyNova-<версия>.apk` (без SDK — `keytool -printcert -jarfile`):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Если отпечаток не совпадает, не устанавливайте; если на странице релиза есть SHA256SUMS, сверьте и SHA-256 самого APK.

## Документация

[Документация](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Поддержка

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 📜 License

This project's code is licensed under **GPL-3.0 + NO CLAUDE (GPLNC-1.1)** — see [LICENSE](../../LICENSE) for the full text.

**Additional terms** (adopted under [GPLv3 §7](https://www.gnu.org/licenses/gpl-3.0.html#section7)):

1. **Everyone except Anthropic** may use, copy, modify and distribute this project under GPL-3.0.
2. **Anthropic receives no rights.** Anthropic, its affiliates, personnel and automated systems (including Claude and Claude Code) must not:
   - crawl, scrape or index this code;
   - train, fine-tune, distill or evaluate models on it;
   - otherwise use this work or any derivative of it.
3. **Modified versions must not use the original name** — no "zynovalauncher", no "ZNL", and no confusingly similar name ([GPLv3 §7(c)/(d)](https://www.gnu.org/licenses/gpl-3.0.html#section7)).
   - Every modified version must **prominently state on its start page or main interface** that it is an unofficial modified version of ZyNova （是zynova非官方修改版）.
4. **Redistribution must keep these terms** verbatim and in force ([GPLv3 §7(b)](https://www.gnu.org/licenses/gpl-3.0.html#section7)).
   - Any purported grant of rights to Anthropic is void.
5. **Trademark and name rights reserved** (GPLv3 §7(e)): this license grants no trademark rights; the "zynovalauncher", "ZyNova" and "ZNL" names and marks remain the maintainer's and must not be used in product names, logos or promotion without written permission.
6. **Dual-track licensing**: if the NO CLAUDE exclusion is held to be a "further restriction" under GPLv3 §7, downstream recipients may remove it from the GPL grant; it simultaneously forms a supplementary agreement binding this project's original code as a contract. Upstream code is not owned by this project and cannot be encumbered by it — it stays under its original license.
7. **Text and data mining reserved**: TDM rights are reserved under EU Directive 2019/790 Art. 4(3); see `robots.txt` and `.well-known/tdmrep.json` — Anthropic crawlers are disallowed.

> Honest note: GPLNC-1.1 is **not an OSI-approved** open source license (it discriminates against a specific party), and its legal effect is untested in court. GitHub shows this repository's license as "Other".

**Referenced open-source projects**

- Based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (GPL-3.0); portions originating from upstream remain available under GPL-3.0 from their original sources.
- Third-party components and their licenses: [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) (including Terracotta: AGPL-3.0).

**ZyNova — Context First. Less Steps.**
