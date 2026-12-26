<p align="center"><sub>
<a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <b>日本語</b> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/">官网 / Website</a></sub></p>


<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **最新安定版：28.8.0**（ユニバーサル APK、Android 8.0+）· [ダウンロード](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk)
> 🧪 **テスト版：28.8.6**（プレリリース。アーキテクチャ別パッケージは Release アセット内）· [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.6)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Stable-28.8.0-blue)](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk)

Android 向けの **Minecraft: Java Edition** ランチャー。ZalithLauncher2 のソースから独立して開発・配布しています（公式ビルドではありません）。


## ダウンロードとインストール手順

1. 最新安定版 **28.8.0** のユニバーサル APK をダウンロード：<https://github.com/zzy89216-gif/ZyNova/releases/download/v28.8.0/ZyNova-28.8.0.apk>（Android 8.0 以降。テスト版 28.8.6 は [Release](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.8.6) から）
2. APK をそのままインストールします（不明なアプリのインストール許可を求められたら許可してください）。
3. 初回起動時は画面の案内に従い、初期設定・年齢区分の確認・共通ストレージ権限・リソース展開を完了します。
4. Microsoft アカウントでログインし、バージョンを選んで「ゲームを起動」を押します。Minecraft: Java Edition の所有が別途必要です。

安定版 28.8.0 の起動ボタンは横幅いっぱいの大きなボタンです。丸い起動ボタンは 28.8.3 以降のテスト版レイアウトです。公式サイトとこのページの主ダウンロードは安定版です。

## 30 秒でわかる：ZalithLauncher2 との違い

| | ZyNova | ZalithLauncher2（上流） |
|---|---|---|
| 位置づけ | 上流を大幅改変し独立メンテナンス | 上流オリジナル |
| AI アシスタント | 53 ツール（API キーは各自用意） | 内蔵 AI なし |
| MOD 導入 | 必須前提 MOD を自動解決・ダウンロード | 前提は手動対応 |
| レンダラー | 6 種 + Vulkan ドライバ 3 種、自動フォールバック | 上流内蔵のもの |
| マルチプレイ | 陶瓦 / 桜（安定）、PCL / 紅石（実験的） | 陶瓦 |
| プラグイン | 実験的、ワークショップ 1 件 | ワークショップなし |

**用途別おすすめ**：バニラ／MODパック中心なら安定版の既定設定で十分。MOD を多く入れるなら自動前提ダウンロード、マルチプレイはまず陶瓦／桜、実験的機能は慣れてから。

**AI の費用とプライバシー**：API キーは各自で用意して入力します。ランチャーはキーを提供せず、料金も請求しません。利用料は選択した事業者の料金体系であなたの口座に課金され、AI を使わなければ費用はかかりません。使用時は会話とツール結果（関連設定やログの抜粋など）が、あなたが設定した事業者へ送信されます。会話と監査ログは保存前にマスキングされ、アカウントトークンや API キーがプラグインに渡ることはありません。気になる場合は AI をオフのままにしてください。他の機能はそのまま使えます。

## 主な機能（安定機能）

- **AI Agent**：53 ツール。ゲームのインストール、設定変更、ログ確認、起動を一文で。既定は DeepSeek、API キーは各自用意。
- **レンダラー**：MobileGlues（既定）/ Ironized Zink / GL4ES / LTW-Turbo / Krypton Wrapper / MobileGL（後三者は arm64 のみ）。ゲームバージョンと端末能力で自動フォールバック。Vulkan ドライバ Turnip / PanVK / PurpleVK 内蔵。
- **必須前提の自動ダウンロード**：MOD などの導入時に必須前提を自動解決・ダウンロード。バージョン管理から入った場合のみインスタンスへのクイックダウンロードが使え、それ以外は先にバージョンとインスタンスを選びます。
- **コンテンツとマルチプレイ**：お気に入り、ローカルアーカイブ、音楽プレイヤー。陶瓦 / 桜マルチプレイ。
- **ホーム画面**：大きなキャラクターモデルとアカウント／バージョンカード（安定版 28.8.0 は横幅いっぱいの起動ボタン、28.8.3 以降のテスト版は丸い起動ボタン）。
- **データ**：ゲームデータは共通ストレージの `/ZyNova/.Minecraft` にあり、アンインストールしても残ります。ローカルアーカイブはアプリ専用フォルダに SHA-256 重複排除で保存され、アンインストールで消えます。
- **完全無料、広告なし。**

> ⚠️ **実験的機能（安定機能とは分けて考えてください）**：PCL / 紅石マルチプレイ、プラグイン（別プロセス拡張、ホームカードとテーマ。有効化には警告とロック画面認証が必要。アカウントトークンと API キーはプラグインに渡りません。ワークショップ現在 1 件（Starling Rust 版）、プロトコル未凍結。テスト版ではプラグイン入口カードとダウンロードミラー／起動引数フックが追加されます）、LTW-Turbo / MobileGL レンダラー。不安定だったりバージョンで変わる場合があります。大事なセーブは先にバックアップしてください。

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

**ZyNova — Context First. Less Steps.**
