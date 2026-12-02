<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <b>日本語</b> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center">
  <img src="../../docs/assets/icon.png" width="160" alt="ZyNova">
</p>

# ZyNova

> 📌 **Current release: 28.5.0** · [Changelog](../../meta/CHANGELOG.md) · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.0-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.0)

---

Android 向けの **Minecraft: Java Edition** ランチャー。ZalithLauncher2 のソースから独立して開発・配布しています（公式ビルドではありません）。

方針は「**タップを減らす**」。設定を並べて選ばせるのではなく、まずこちらで判断し、判断できないときだけ一度聞く。ゲームの導入、MOD の依存解決、クラッシュログの読解までを AI に任せられます。

## ✨ 最近の変更

**28.5.0**（最新）の主な変更点：

- **26.4 系の起動クラッシュを修正**：Vulkan レンダリング経路で起動を押した直後に Minecraft 26.4 系がクラッシュする問題を修正しました。同梱の shaderc ネイティブライブラリが LWJGL 3.4.1 と一致していなかったため、一致するビルドに差し替えています。このコンポーネントを導入済みの端末では、アップデート後に一度だけ再展開します（約 15MB）。LWJGL 3.3.3 の旧バージョンは影響を受けません。
- **「MOD API ロック」スイッチ**：設定 → 詳細設定の最下部に新設、既定はオン。オフにすると Fabric / Quilt / Legacy Fabric の前提 API を自動で補わなくなり、インストール画面は引き続き最新の前提 API を既定でチェックしますが、自分で外せます。前提 API は通常の MOD と同じように検索・手動インストール・削除・無効化ができます。
- **上流同期**：同じバージョンの MOD に更新通知が繰り返し出る問題、ワールドのプレイ時間表示のずれ、ウィンドウサイズ変更後にフローティングボールが画面外に出る問題、ルール判定のヌルポインタ、JRE 25 コンポーネントが再展開必要と誤判定される問題、MOD 読み込み失敗時の文言にスタイルが欠ける問題を修正しました。内蔵 Turnip ドライバーの表示名は実際のバージョン Turnip 24.3.4 になりました。
- **セキュリティ**：影響のある x86_64 ランタイムで Base64 intrinsics を無効化しました（arm64 端末は影響を受けません）。
- **キー設定とコントロールレイアウト**：上流と同じ形式（editorVersion 12）を維持し、双方で書き出したレイアウトファイルを相互にインポートできます。上流のレイアウト保存時のアトミック書き込み、画面サイズ変更後のポインタ処理、ジョイスティックのドラッグ最小サイズ、新しいジョイスティックの既定 Ctrl ロックを同期し、内蔵の既定レイアウトも上流の現行バージョンに合わせました。
- 画面の見た目は 28.4.0 のままです。

**28.4.0**（正式版）の主な変更点：

- ホーム画面を刷新：最近のワールド＋全ワールド一覧＋カスタムホーム情報。
- 「パーソナライズ」ページを廃止、レンダラー詳細のタイトルを修正、Discord リンクを更新。
- バージョン削除を全画面の確定進捗表示に。
- ホーム中央の旧・インスタンス別ワールドカードを削除（#100）。
- ホームの空状態の誤判定を修正：全インスタンス非表示のとき、ダウンロードを促さない。
- 28.3.2 で一部のリソース管理画面が落ちる原因になった変更を戻す（リストキャッシュ／アイコンのグローバルキャッシュ／プラグインの非同期読み込み）。バージョン削除の全画面修正だけを残す。

> 見た目は 28.3.0 のまま。動くガラス・屈折・マグネット効果は含みません。

**28.3.0**（正式版）の主な変更点です：

本版はこれまでのプレリリースの内容をすべて統合した正式版です（プレリリース版は削除済み）。

- **複数のダウンロードとインストールを同時に実行可能**：ゲーム本体、MODパック、リソースをまとめて開始でき、進捗・速度・キャンセルはタスクごとに独立します。同じ対象をもう一度押した場合はメッセージが出て、何も起きずに終わることはありません。
- **ホーム画面のカード並べ替えを安定化**：長押ししてドラッグしても画面がちらつかず、クラッシュもしません。素早くドラッグしても 1 枚ずつ入れ替わり、横向きのドラッグにも対応します。
- **音楽プレーヤーを拡充**：同名の `.lrc` を自動で読み込み、ページから歌詞をインポートできます。通知には前の行と現在の行を表示。上部バーにミニプレーヤー（曲名＋再生／一時停止＋曲送り）を追加しました。一時停止中も再生位置と長さが正しく表示され、横画面や高さの低い画面でもレイアウトがはみ出しません。
- **「ゲームに戻る」を修正**：ゲーム終了後は入り口がすぐ消え、消える直前に押してもクラッシュしません。
- **AI を強化**：ゲーム本体を同時に複数インストールでき、音楽操作用のツールを追加しました（ツールは合計 53 個）。
- **ゲーム内メニューに「マルチプレイ」を追加**：メニューを閉じてランチャーに戻り、マルチプレイ画面を直接開きます。ゲームは終了せず、バックグラウンドで動き続けます。

すべての変更: [CHANGELOG.md](../../meta/CHANGELOG.md)。

## 🛠️ 主な機能

- **AI Agent**：既定は DeepSeek。ゲーム本体・MOD パック・MOD の導入、設定変更、ログ閲覧、起動まで実行
- **レンダラー**：自動 / MobileGlues / Ironized Zink / GL4ES / LTW（実験的）
- **リソース基盤**：Modrinth / CurseForge 検索、依存解決、ダウンロード、検証、導入
- **お気に入りと保管**：オンラインのお気に入り + アプリ専用領域の保管（SHA-256 で重複排除）
- **Fabric API の保護**：導入手順からのみ追加され、手動での重複導入・検索・削除はできません

## 📱 動作環境と用語メモ

- Android 8.0 以上（minSdk 26）。ビルドは JDK 17 + Android SDK / NDK
- **MOD**＝ゲームに追加する改造、**MOD パック**＝その詰め合わせ、**影 MOD／シェーダー**＝光影表現
- レンダラーは端末に合わせて自動選択。描画が乱れるときは手動で切り替えを

## 📦 ダウンロードとビルド

- ダウンロード：<https://github.com/zzy89216-gif/ZyNova/releases>（常に最新版を）
- ビルド：`./gradlew ZalithLauncher:assembleRelease`
- 注意：初回起動時にコンプライアンス手続きが表示されます。詳細は [docs/en/licenses.md](../../docs/en/licenses.md)

## 📚 ドキュメント

> 📚 ドキュメントは中国語と英語の 2 系統（各 78 記事）。このページは日本語の紹介です。

| 内容 | ファイル |
|---|---|
| ドキュメント一覧 | [docs/en/README.md](../../docs/en/README.md) |
| インストール / 使い方 / エクスポート | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| レンダラー / ログイン / お気に入り / AI | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| トラブルシューティング / FAQ / データとプライバシー | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| ビルド / 更新履歴 | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| 引き継ぎ / 第三者ライセンス / ライセンス | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 サポート

- 不具合報告：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- メール：<ZyNovaLauncher@outlook.com>
- 公式 X：<https://x.com/ZyNovaProject>
- 支援：<https://afdian.com/a/hizzy>

## ⚖️ ライセンス

GPL-3.0。プロジェクトはオープンソースのままです。第三者コンポーネントと各ライセンスは
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) と [docs/en/licenses.md](../../docs/en/licenses.md) に記載。

> ⚠️ **Terracotta（マルチプレイ）は AGPL-3.0** で他より厳しい条件です。本プロジェクトはバイナリを
> 未改変のまま配布しています。改変して再配布する場合は、AGPL-3.0 §13 に従って対応するソースコードを
> 公開する必要があります。

---

**ZyNova — Context First. Less Steps.**
