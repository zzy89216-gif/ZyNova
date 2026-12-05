<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <b>Español</b> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.5.3** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.3-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.3)

Un lanzador de **Minecraft: Java Edition** para Android, mantenido de forma independiente a partir del código de ZalithLauncher2. No es una compilación oficial.

**Novedades de 28.5.3**: la importación de la página de inicio pasa a ser importación de tarjetas: en «Ajustes → Ajustes básicos → Inicio → Gestionar tarjetas de noticias» importa un archivo local o un enlace y la nueva tarjeta queda fijada arriba de la sección de noticias. Solo quedan dos tipos de inicio, «En blanco / Inicio con tarjetas», y el contenido local / web existente se migra automáticamente a una tarjeta importada.

## Descarga

- <https://github.com/zzy89216-gif/ZyNova/releases> (siempre la última versión)

Android 8.0 o superior; instala el APK directamente y en el primer inicio sigue las indicaciones en pantalla.

## Funciones

- **Agente de IA**: DeepSeek por defecto — instala el juego, modpacks y mods, cambia ajustes, lee registros y lanza el juego
- **Renderizadores**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (experimental)
- **Núcleo de recursos**: búsqueda en Modrinth / CurseForge, resolución de dependencias, descarga, verificación e instalación
- **Favoritos y archivo**: favoritos en línea más archivo privado con deduplicación SHA-256
- **Protección de la API de Fabric**: Fabric API / Quilted Fabric API / Legacy Fabric API los añade el instalador; no se pueden duplicar, buscar ni borrar

## Verificar el APK

Los APK de Release siempre se firman con el mismo certificado; comprueba el SHA-256 del certificado con `apksigner verify --print-certs ZyNova-<versión>.apk` (o `keytool -printcert -jarfile` sin SDK):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Si la huella no coincide, no lo instales; si la página de la versión ofrece SHA256SUMS, compara también el SHA-256 del APK.

## Documentación

[Documentación](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Apoyo

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## Licencia

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
