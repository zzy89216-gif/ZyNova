<p align="center"><img src="../../docs/assets/icon.png" width="96" alt="ZyNova"></p>

# ZyNova

<p align="center"><sub>🌐 <a href="../../README.md">简体中文</a> · <a href="../../README_EN.md">English</a> · <b>日本語</b> · <a href="../ko/README.md">한국어</a> · <a href="../zh-Hant/README.md">繁體中文</a></sub></p>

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
  <a href="https://zynova-launcher.pages.dev/"><img src="../../docs/assets/readme/banner-milestones.svg" width="1000" alt="推定累計インストール 6,000+；80% が ZyNova をメインランチャーとして使用"></a>
</p>

<p align="center"><sub>推定累計インストール 6,000+ は各配布チャネルの記録に基づくメンテナーの推定で、正確な統計ではありません；80% は 2026-12-27 のユーザー300人調査です。</sub></p>

> 28.9.5（versionCode 2895000）は正式版です。メインダウンロードは 28.9.5 の汎用 APK です。28.9.8 はベータ版（プレリリース、Discord 待機ステータスを Playing タイプに変更して表示、実機未検証）で、Release 資産のみです。

> 📌 **最新安定版：28.9.5**（ユニバーサル APK、Android 8.0+）· [ダウンロード](https://github.com/zzy89216-gif/ZyNova/releases/download/v28.9.5/ZyNova-28.9.5.apk)

Android 向けの **Minecraft: Java Edition** ランチャー。ZalithLauncher2 のソースから独立して開発・配布しています（公式ビルドではありません）。

<details>
<summary>ZalithLauncher2 との完全な比較（20 項目、上流が優れている項目を含む）</summary>

| 機能 / 特性 | ZyNova | ZalithLauncher2（上流） |
| --- | --- | --- |
| 位置付け | 上流を大幅に改変し、名称・パッケージ・リポジトリ・配布は独立、非公式；GPL-3.0 + 追加条項 | 上流オリジナル；GPL-3.0 + 追加命名条項 |
| AI アシスタント | 53 ツールでバージョン確認、リソース導入、設定変更、クラッシュ解析；API Key は自前 | 内蔵 AI Agent なし |
| MOD 前提 | クイックインストール、お気に入り高速ダウンロード、AI 導入は必須前提を再帰取得；詳細ページは選択分のみ、前提は手動 | ダウンロード画面で必須前提が初期チェックされ再帰導入 |
| リソース来源 | Modrinth / CurseForge / BBSMC 実験的（すべてでは非表示、BBSMC をソースに選ぶ必要あり；来源表示；BBSMC のクラウドドライブ包はクラウドドライブへ移動してダウンロード後にローカル導入、推薦や許諾を意味しません） | Modrinth / CurseForge |
| お気に入りとアーカイブ | リソースお気に入り + 高速ダウンロード；ローカルアーカイブ、SHA-256 重複排除 | リソースお気に入り + 高速ダウンロード；ローカルアーカイブなし |
| レンダラー | 6 種：MobileGlues / Ironized Zink / GL4ES / LTW-Turbo（実験）/ Krypton Wrapper / MobileGL（実験） | 7 種：Krypton Wrapper / GL4ES / Kopper Zink など、レンダラープラグイン可 |
| Vulkan ドライバ | Turnip / PanVK / PurpleVK 内蔵 | Turnip 24.3.4 内蔵；他はドライバプラグイン経由 |
| マルチプレイ | 陶瓦、桜 frp（正式）；PCL、紅石（実験） | 陶瓦のみ |
| プラグイン | レンダラー / ドライバ / Native / FFmpeg プラグイン + 汎用拡張（実験）：現状は主に入口カードと階層付けで、ホスト中核への実接続・置換は未了、工房 0 件、Starling 非内蔵 | レンダラー / ドライバ / Native / FFmpeg プラグイン；汎用拡張工房なし |
| 音楽 | 汎用プレーヤー：MP3 / AAC / FLAC / OGG / Opus / WAV + LRC 歌詞；NBS 非対応 | Note Weaver 音符ブロックプレーヤー、NBS のみ |
| ホームとキャラクター | グラスモーフィズム、新旧ホーム切替、FCL アニメーションプリセット、長押し設定 | カード式ホーム、メニュー左右切替、PetLib 描画 |
| コンテンツ管理 | MOD / リソースパック / ワールド / シェーダー / スクリーンショット管理（旧バックエンド） | 同種管理 + 統一コンテンツ管理バックエンド |
| クラッシュとログ | クラッシュ解析ヒント + ログ | ログ解析ハイライト + ログ共有 |
| 初回起動と遵守 | 開始ページ、3 つの宣言、年齢 / 地域確認、お知らせ（実験） | 歓迎 / 展開 / 同意；年齢確認なし |
| システム適応 | 高リフレッシュレート要求、各ブランドのゲーム空間入口 | 高リフレッシュレート要求；ゲーム空間入口なし |
| ゲーム内メニュー | FPS + メモリ表示が初期オン、音楽操作 | FPS 初期オン、メモリ初期オフ、Note Weaver パネル |
| データディレクトリ | 公開ディレクトリ `/ZyNova/.Minecraft`、全ファイルアクセス権限が必要 | 既定はアプリ外部ディレクトリ、ゲームディレクトリ選択可 |
| Java ランタイム | 8 / 17 / 21 / 25 内蔵 | 8 / 17 / 21 / 25 内蔵、2.9 から更新 |
| アカウントと鍵 | Microsoft / オフライン / サードパーティ + ワードローブ；鍵は Android Keystore で暗号化 | Microsoft / オフライン / サードパーティ + ワードローブ；トークンは Room DB |
| ドキュメントと言語 | 中英ドキュメント各 86 篇、言語紹介 5 ページ、公式サイト中英日 | README 中文 / 英文 / 繁体中文、翻訳は Weblate |

用途で選ぶ：バニラ / MOD パックは安定版ユニバーサル APK；MOD を多く入れるならクイックインストール / お気に入りダウンロード；マルチはまず陶瓦 / 桜；いじりたい人は実験的機能へ。最新安定版：28.9.5。

</details>

<p align="center"><sub>実際の製品をご確認ください。</sub></p>

<p align="center"><sub>📜 <a href="../../LICENSE">GPL-3.0 + Section 7 Additional Terms</a> · <a href="../../TRADEMARK.md">Trademark</a> · Based on <a href="https://github.com/ZalithLauncher/ZalithLauncher2">ZalithLauncher2</a> · <a href="../../meta/THIRD_PARTY_NOTICES.md">Third-party notices</a></sub></p>

## Contributors

- [@zzy89216-gif](https://github.com/zzy89216-gif)：メンテナー。
- [@chalkyduke-dot](https://github.com/chalkyduke-dot)：LWJGL 3.4.1 ネイティブライブラリ更新（main にマージ済み）。
- [@Zynova-Dev](https://github.com/Zynova-Dev)：過去の開発コミット。
- [@MuseAiBot](https://github.com/MuseAiBot)：AI エージェントのコミット名義（メンテナーの指示・確認後にマージ）。

この一覧にはマージ記録のある人のみを載せます（マージ済み PR、公開プラグイン、翻訳・ドキュメントのマージ）。実機での不具合報告やテスト版の検証はリリースノートで感謝し、スポンサーは別途感謝します（称号とは交換しません）。

<a href="https://github.com/zzy89216-gif/ZyNova/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=zzy89216-gif/ZyNova" alt="ZyNova contributors" />
</a>

## ⭐ スター履歴

<p align="center">
  <a href="https://www.star-history.com/#zzy89216-gif/ZyNova&Date">
    <img src="https://api.star-history.com/svg?repos=zzy89216-gif/ZyNova&type=Date" width="720" alt="ZyNova Star History" />
  </a>
</p>

**ZyNova — Context First. Less Steps.**
