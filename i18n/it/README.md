<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <b>Italiano</b> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="../../docs/assets/icon.png" width="160" alt="ZyNova">
</p>

# ZyNova

> 📌 **Current release: 28.5.0** · [Changelog](../../meta/CHANGELOG.md) · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

---

Un launcher per **Minecraft: Java Edition** su Android, mantenuto in modo indipendente dai sorgenti di ZalithLauncher2. Non è una build ufficiale.

L'idea è una sola: **meno tocchi**. Invece di mostrare venti impostazioni, il launcher decide prima e chiede solo quando non può fare altrimenti.

## 🚀 In tre passi

1. Scarica l'APK da [Releases](https://github.com/zzy89216-gif/ZyNova/releases) e installalo (Android 8.0+)
2. Al primo avvio leggi i tre documenti fino in fondo, spunta ognuno e scegli la fascia d'età
3. Accedi con l'account Microsoft, scegli o installa una versione, avvia

## ✨ Modifiche recenti

**28.5.0** (ultima): modifiche principali:

- **Corretto il crash della 26.4**: Corretto il crash della serie Minecraft 26.4 subito dopo il tocco su avvia sul percorso di rendering Vulkan: la libreria nativa shaderc inclusa non corrispondeva a LWJGL 3.4.1 ed è stata sostituita con una build compatibile; i dispositivi che avevano già installato questo componente lo decomprimeranno ancora una volta dopo l'aggiornamento (circa 15 MB). Le versioni precedenti con LWJGL 3.3.3 non sono interessate.
- **Interruttore «blocco delle API dei mod»**: in fondo a Impostazioni → Impostazioni avanzate, attivo per impostazione predefinita. Se disattivato, le API prerequisite di Fabric / Quilt / Legacy Fabric non vengono più aggiunte automaticamente; la pagina di installazione continua a spuntare per impostazione predefinita l'API prerequisita più recente, ma puoi toglierla; le API prerequisite si possono cercare, installare a mano, eliminare o disattivare come un mod normale.
- **Sincronizzazione con upstream**: corretti l'avviso ripetuto di aggiornamento per la stessa versione di mod, la visualizzazione sfalsata del tempo di gioco nei salvataggi, il pallino flottante che usciva dallo schermo dopo un cambio di dimensione della finestra, un puntatore nullo nel controllo delle regole, il componente JRE 25 erroneamente segnalato come da decomprimere e lo stile mancante nel testo di errore di caricamento dei mod; il driver Turnip integrato mostra ora la versione reale, Turnip 24.3.4.
- **Sicurezza**: Base64 intrinsics disattivati sui runtime x86_64 interessati (i dispositivi arm64 non sono interessati).
- **Tasti e layout dei controlli**: stesso formato di upstream (editorVersion 12); i file di layout esportati da un lato si importano dall'altro; sincronizzate le correzioni upstream per la scrittura atomica al salvataggio del layout, la gestione del puntatore dopo un cambio di dimensione dello schermo, la dimensione minima di trascinamento del joystick e il blocco Ctrl predefinito dei nuovi joystick; il layout predefinito integrato ora corrisponde alla versione upstream attuale.
- L'aspetto resta quello di 28.4.0.

**28.4.0** (versione stabile): modifiche principali:

- Home rinnovata: mondi recenti + elenco completo dei mondi + contenuti personalizzati.
- Pagina «Personalizzazione» rimossa, titolo dei dettagli del renderer corretto, link Discord aggiornato.
- L’eliminazione di una versione mostra ora un avanzamento determinato a schermo intero.
- Rimosse le vecchie schede dei mondi raggruppate per versione dal centro della home (#100).
- Corretta l’errata rilevazione dello stato vuoto: con tutte le versioni nascoste non viene più suggerito il download.
- Annullate le modifiche della 28.3.2 che causavano crash in alcune schermate di gestione delle risorse (cache degli elenchi / cache globale delle icone / caricamento asincrono dei plugin); resta solo la correzione a schermo intero dell’eliminazione versione.

> L’aspetto resta quello di 28.3.0: niente vetro dinamico, rifrazione o effetti magnetici.

**28.3.0** (versione stabile): le novità principali.

Questa versione stabile raccoglie tutti i contenuti delle versioni preliminari precedenti (che sono state rimosse).

- **Più download e installazioni insieme**: versioni del gioco, modpack e risorse possono partire in parallelo; avanzamento, velocità e annullamento sono indipendenti per ogni attività. Toccando di nuovo lo stesso elemento ora compare un avviso, invece di non succedere nulla.
- **Riordino delle schede della home più stabile**: il trascinamento con pressione lunga non sfarfalla più e non manda in crash; anche trascinando velocemente le schede si scambiano una alla volta, e il trascinamento orizzontale è supportato.
- **Lettore musicale potenziato**: caricamento automatico dei testi `.lrc` con lo stesso nome e importazione dalla pagina; la notifica mostra la riga precedente e quella attuale. Nella barra superiore arriva una mini-barra (titolo + riproduci/pausa + cambio brano). Posizione e durata restano corrette in pausa e l'interfaccia non sborda più in orizzontale o su schermi bassi.
- **«Torna al gioco» sistemato**: la voce scompare appena il gioco si chiude e toccarla subito prima non provoca più il crash.
- **IA potenziata**: si possono installare più versioni del gioco insieme; nuovi strumenti per controllare la musica (53 strumenti in totale).
- **Nuova voce «Multigiocatore» nel menu in gioco**: il menu si chiude, il launcher apre direttamente la pagina Multigiocatore e il gioco continua in background.

Modifiche complete: [CHANGELOG.md](../../meta/CHANGELOG.md).

## 🛠️ Funzioni

- **Agente IA**: DeepSeek per impostazione predefinita — installa gioco, modpack e mod, modifica le impostazioni, legge i log, avvia il gioco
- **Renderer**: Auto / MobileGlues / Ironized Zink / GL4ES / LTW (sperimentale)
- **Nucleo risorse**: ricerca su Modrinth / CurseForge, risoluzione delle dipendenze, download, verifica, installazione
- **Preferiti e archivio**: preferiti online + archivio privato con deduplica SHA-256
- **Protezione delle API Fabric**: Fabric API / Quilted Fabric API / Legacy Fabric API arrivano solo dall'installazione — niente doppioni, non cercabili, non eliminabili

## 📦 Download e compilazione

- Download: <https://github.com/zzy89216-gif/ZyNova/releases> (sempre l'ultima versione)
- Compilare da soli: JDK 17 + Android SDK / NDK, poi `./gradlew ZalithLauncher:assembleRelease`
- Nota: al primo avvio compare la procedura di conformità; i dettagli sono in [docs/en/licenses.md](../../docs/en/licenses.md)

## 📚 Documentazione

> 📚 La documentazione è in cinese e inglese (78 articoli ciascuna); questa pagina è l'introduzione in italiano.

| Contenuto | File |
|---|---|
| Indice | [docs/en/README.md](../../docs/en/README.md) |
| Installazione / uso / esportazione | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| Rendering / accesso / IA | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| Problemi / FAQ / dati e privacy | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| Compilazione / registro modifiche | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| Passaggio di consegne / licenze di terzi / licenza | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 Supporto

- Segnala un problema：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- E-mail：<ZyNovaLauncher@outlook.com>
- X ufficiale：<https://x.com/ZyNovaProject>
- Sostieni il progetto：<https://afdian.com/a/hizzy>

## ⚖️ Licenza

GPL-3.0: il progetto resta open source. I componenti di terzi e le rispettive licenze sono in
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) e [docs/en/licenses.md](../../docs/en/licenses.md).

> ⚠️ **Terracotta (multigiocatore) è sotto AGPL-3.0**, più restrittiva del resto: viene distribuita senza
> modifiche. Se la modifichi e la ridistribuisci, l'art. 13 della AGPL-3.0 ti obbliga a pubblicare il
> codice sorgente corrispondente.

---

**ZyNova — Context First. Less Steps.**
