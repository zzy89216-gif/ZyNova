<p align="center"><img src="https://img.shields.io/badge/%F0%9F%8E%89-6%2C000-gold?style=for-the-badge" alt="🎉 6,000"></p>

<h2 align="center">🎉 <b>ZyNova の累計インストール数が 6,000 を突破しました。すべてのユーザーの皆さま、ありがとうございます。</b> 🎉</h2>

<p align="center"><b>ユーザー調査（300人）：80%が ZyNova をメインのランチャーとして使っています。</b></p>

<p align="center"><sub>
<a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <b>日本語</b> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **最新安定版：28.9.0**（ユニバーサル APK、Android 8.0+）· [ダウンロード](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Stable-28.9.0-blue)](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk)

Android 向けの **Minecraft: Java Edition** ランチャー。ZalithLauncher2 のソースから独立して開発・配布しています（公式ビルドではありません）。


## ダウンロードとインストール手順

1. 最新安定版 **28.9.0** のユニバーサル APK をダウンロード：<https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.0/ZyNova-28.9.0.apk>（Android 8.0 以降）
2. APK をそのままインストールします（不明なアプリのインストール許可を求められたら許可してください）。
3. 初回起動時は画面の案内に従い、初期設定・年齢区分の確認・共通ストレージ権限・リソース展開を完了します。
4. Microsoft アカウントでログインし、バージョンを選んで「ゲームを起動」を押します。Minecraft: Java Edition の所有が別途必要です。

安定版 28.9.0 の起動ボタンはバージョンカード右側の丸いボタンです。バージョン欄を長押しするとバージョンを選べます。公式サイトとこのページの主ダウンロードは安定版です。

## 完全比較：ZalithLauncher2 との全ての違い

| | ZyNova | ZalithLauncher2（上流） |
|---|---|---|
| 位置付け | 上流を深く改造した独立版。名称・パッケージ・リポジトリ・配布が別で非公式。GPL-3.0 + 追加条項 | 上流オリジナル。GPL-3.0 + 追加命名条項 |
| AI アシスタント | 53 ツールでバージョン確認・リソース導入・設定変更・クラッシュ解析。API Key は自前、料金は提供元次第 | 内蔵 AI Agent なし |
| MOD 前提 | クイック導入（バージョン管理から入った場合）、お気に入りクイックダウンロード、AI 導入は必須前提を再帰的に自動導入。通常の詳細ページ導入は選んだファイルのみで、前提はダイアログから開いて手動導入 | 通常ダウンロードのダイアログで必須前提が初期チェック済み（導入済みは外れる）、任意前提は未チェックで、本体と一緒に再帰導入。クイックダウンロードも必須前提を自動同伴 |
| お気に入りと保管 | リソースお気に入り + クイックダウンロード（バージョン管理から入った場合のみ表示）。ローカル保管は私有領域へ取り込み SHA-256 重複排除 | リソースお気に入り + クイックダウンロード。ローカル保管なし |
| レンダラー | 6 種：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo（実験的、arm64）/ Krypton Wrapper（arm64）/ MobileGL（実験的、arm64）。起動時にゲームバージョンと端末で自動フォールバック | 7 種：Krypton Wrapper / GL4ES / Kopper Zink / MobileGlues / VirGL / Freedreno (Adreno) / Panfrost (Mali)。レンダラープラグインも可 |
| Vulkan ドライバ | Turnip / PanVK / PurpleVK 内蔵、GPU 不一致時はシステムドライバへ戻る | Turnip 24.3.4 内蔵。PanVK 等は FCL ドライバプラグイン経由、システムドライバ選択可 |
| マルチプレイ | Terracotta（テラコッタ）と桜 frp（正式）。PCL / 紅石マルチプレイ（実験的） | Terracotta（テラコッタ） |
| プラグイン | レンダラー / ドライバ / Native / FFmpeg プラグイン + 汎用拡張プラグイン（実験的、公開されているプラグインはまだ0件、有効化時に警告とパスワード確認） | レンダラー / ドライバ / Native / FFmpeg プラグイン。汎用拡張ワークショップなし |
| 音楽 | 汎用プレイヤー：MP3 / AAC / FLAC / OGG / Opus / WAV + LRC 歌詞、ゲーム内操作可。NBS 非対応 | Note Weaver 音符ブロック再生、NBS のみ。汎用音楽プレイヤーなし |
| ホームとモデル | ガラス UI、新旧ホーム切替、FCL アニメーションプリセットと小ネタ、モデル長押し設定 | カード式ホーム、ドラッグで左右移動できる操作メニュー、PetLib GPU モデル描画 |
| コンテンツ管理 | MOD / リソースパック / セーブ / シェーダー / スクリーンショット管理（旧バックエンド） | 同カテゴリ + 統合コンテンツマネージャ（並び順を記憶、小操作で全体更新しない） |
| クラッシュとログ | クラッシュ解析ヒント（前提不足 / MOD / Java / メモリ / レンダラー等）+ ログ | ログ解析・ハイライト + ログ共有。クラッシュ解析なし |
| 初回起動と法令 | 起動画面、3 種の告知、年齢 / 地域確認、お知らせ（実験的） | ようこそ / 展開 / 規約同意（公式ビルド）、初心者ガイド。年齢確認とお知らせなし |
| システム適応 | 高リフレッシュレート要求、ゲームスペースへのショートカット | 高リフレッシュレート要求。ゲームスペースへのショートカットなし |
| ゲーム内メニュー | FPS + メモリ表示が初期 ON、音楽操作 | FPS 初期 ON、メモリ初期 OFF、Note Weaver パネル |
| データ保存先 | 公開フォルダ `/ZyNova/.Minecraft`、全ファイルアクセスが必要、アンインストールしてもゲームデータ保持 | 既定はアプリ外部ファイル領域、ゲームフォルダ選択可 |
| Java ランタイム | 8 / 17 / 21 / 25 内蔵（上流 2.9 の内蔵 JRE 更新分は未同期） | 8 / 17 / 21 / 25 内蔵、2.9 から内蔵版を更新 |
| アカウントと秘密情報 | Microsoft / オフライン / サードパーティ + 衣装。アカウント・AI・桜の秘密情報は Android Keystore でフィールド暗号化 | Microsoft / オフライン / サードパーティ + 衣装。アカウントトークンは Room データベース保存（フィールド暗号化なし） |
| ドキュメントと言語 | 中英ユーザー文書各 85 ページ、23 言語の紹介ページ（日本語ランディング含む）。アプリ言語は上流と同じ | README は中国語 / 英語 / 繁体字中国語、アプリ翻訳は Weblate |

**用途別おすすめ**：バニラ／MODパック中心なら安定版の既定設定で十分。MOD を多く入れるならバージョン管理からのクイック導入／お気に入りクイックダウンロード（必須前提を自動同伴）、マルチプレイはまずTerracotta（テラコッタ）／桜、実験的機能は慣れてから。

**AI の費用とプライバシー**：API キーは各自で用意して入力します。ランチャーはキーを提供せず、料金も請求しません。利用料は選択した事業者の料金体系であなたの口座に課金され、AI を使わなければ費用はかかりません。使用時は会話とツール結果（関連設定やログの抜粋など）が、あなたが設定した事業者へ送信されます。会話と監査ログは保存前にマスキングされ、アカウントトークンや API キーがプラグインに渡ることはありません。気になる場合は AI をオフのままにしてください。他の機能はそのまま使えます。

## 主な機能（安定機能）

- **AI Agent**：53 ツール。ゲームのインストール、設定変更、ログ確認、起動を一文で。既定は DeepSeek、API キーは各自用意。
- **レンダラー**：MobileGlues（既定）/ Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL（後三者は arm64 のみ）。ゲームバージョンと端末能力で自動フォールバック。Vulkan ドライバ Turnip / PanVK / PurpleVK 内蔵。
- **必須前提の自動ダウンロード（クイック経路）**：バージョン管理からのクイック導入、お気に入りクイックダウンロード、AI 導入は必須前提を再帰的に自動解決・ダウンロード。通常の詳細ページ導入は選んだファイルのみで、前提はダイアログから開いて手動導入します。
- **コンテンツとマルチプレイ**：お気に入り、ローカルアーカイブ、音楽プレイヤー。Terracotta（テラコッタ） / 桜マルチプレイ。
- **ホーム画面**：大きなキャラクターモデルとアカウント／バージョンカード（バージョンカード右側の丸い起動ボタン、バージョン欄長押しで選択）。
- **データ**：ゲームデータは共通ストレージの `/ZyNova/.Minecraft` にあり、アンインストールしても残ります。ローカルアーカイブはアプリ専用フォルダに SHA-256 重複排除で保存され、アンインストールで消えます。
- **完全無料、広告なし。**

> ⚠️ **実験的機能（安定機能とは分けて考えてください）**：PCL / 紅石マルチプレイ、プラグイン（別プロセス拡張、ホームカードとテーマ。有効化には警告とロック画面認証が必要。アカウントトークンと API キーはプラグインに渡りません。公開されているプラグインはまだ0件、プロトコル未凍結。正式版 28.9.0 には Plugin API v2（10 のインターフェース面への入口カード、ダウンロードミラー／起動引数フック）が含まれます）、LTW-Turbo / MobileGL レンダラー。不安定だったりバージョンで変わる場合があります。大事なセーブは先にバックアップしてください。

## インストールパッケージの検証

Release APK は常に同じ証明書で署名されています。`apksigner verify --print-certs ZyNova-<バージョン>.apk`（SDK がない場合は `keytool -printcert -jarfile`）で証明書の SHA-256 を確認してください：

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

指紋が一致しない場合はインストールしないでください。リリースページに SHA256SUMS がある場合は、APK の SHA-256 も併せて照合できます。

## ドキュメント

[ドキュメント（英語）](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## サポート

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTApYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## 📜 License

This project's code is licensed under **GPL-3.0 with Additional Terms under Section 7 (see LICENSE)** — see [LICENSE](../../LICENSE) for the full text.

**Additional terms** (adopted under [GPLv3 §7](https://www.gnu.org/licenses/gpl-3.0.html#section7)):

1. **Disclaimer (§7(a))**: the software is provided "as is" without warranty; you use it at your own risk, including risks to your accounts, saved games and device.
2. **Preserve notices (§7(b))**: redistribution must keep the copyright notices, license text and attributions; the legal notices in the app's About / Open source & compliance section and the original authors' attribution lines must not be removed.
3. **Modified versions (§7(c))**: must not include "zynovalauncher" or "ZNL" or a confusingly similar name; must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova （是zynova非官方修改版）; must not present themselves as the official version, must not connect to the official update source, and must change the package name and update address.
4. **No endorsement (§7(d))**: without permission, do not use the authors' names or the ZyNova name to endorse or promote a modified version or imply official cooperation.
5. **Trademark reserved (§7(e))**: rights in the "ZyNova" / "zynovalauncher" / "ZNL" names and icon are reserved; no trademark rights are granted; modified versions must change the icon. See [TRADEMARK.md](../../TRADEMARK.md) — note several unrelated products/companies in other fields also use the name "ZyNova"; this project is not affiliated with them and claims no worldwide exclusive rights.
6. **Indemnification (§7(f))**: if you offer your own warranty or assume liability when redistributing, you bear it yourself and indemnify the original authors.

The Additional Terms apply only to this project's original material; upstream ZalithLauncher2 and third-party components remain under their own licenses.



**Referenced open-source projects**

- Based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) (GPL-3.0); portions originating from upstream remain available under GPL-3.0 from their original sources.
- Third-party components and their licenses: [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) (including Terracotta: AGPL-3.0).

## Contributors

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ スター履歴とダウンロード数

<p align="center">
  <a href="https://www.star-history.com/#zzy89216-gif/ZyNova&Date">
    <img src="https://api.star-history.com/svg?repos=zzy89216-gif/ZyNova&type=Date" alt="ZyNova Star History" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/zzy89216-gif/ZyNova/releases">
    <img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/total?style=for-the-badge&label=Downloads" alt="GitHub Downloads" />
  </a>
  <a href="https://github.com/zzy89216-gif/ZyNova/releases/latest">
    <img src="https://img.shields.io/github/downloads/zzy89216-gif/ZyNova/latest/total?style=for-the-badge&label=Latest%20Release%20Downloads" alt="Latest Release Downloads" />
  </a>
  <a href="https://github.com/zzy89216-gif/ZyNova/stargazers">
    <img src="https://img.shields.io/github/stars/zzy89216-gif/ZyNova?style=for-the-badge" alt="GitHub Stars" />
  </a>
</p>

**ZyNova — Context First. Less Steps.**
