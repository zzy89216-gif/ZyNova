/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — 三份声明的正文（按语言）
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 *
 * ⚠️ 这是**用户可见的正式告知**。改正文时必须：
 *   1. 六种语言同步改（少一种就会有一部分用户看到旧条款）；
 *   2. 判断是否需要提升 [OnboardingState.CURRENT_LEGAL_VERSION]；
 *   3. 同步 docs/zh 与 docs/en 里的说明。
 */
package com.movtery.zalithlauncher.onboarding

// ─────────────────────────────────────────────────────────────────
//  ① 最终用户许可协议 + 隐私政策
// ─────────────────────────────────────────────────────────────────

internal val TERMS_ZH = """
《最终用户许可协议 + 隐私政策》

一、协议接受
你安装、复制或使用 ZyNova Launcher（下称「本软件」），即表示已阅读、理解并同意本协议全部内容；不同意请立即停止使用并卸载。

二、许可与开源
本软件以 GPL-3.0 + 第七条附加条款分发，源码公开。任何人均可按 GPL-3.0 使用、修改与再分发；附加条款（免责、保声明、改版标注、名称宣传限制、商标保留、赔偿）仅适用于本项目原创材料。修改版本不得在名称中包含 “zynovalauncher” 或 “ZNL” 及相近混淆名称，并须在启动页面或主界面明显标注“是zynova非官方修改版”（LICENSE 附加条款第 3 条）。再分发须附带许可证与版权声明、公开相应源码，并原样保留附加条款。本软件是**非官方**第三方启动器，与 Mojang Studios、Microsoft、网易及其关联公司无隶属、代理、赞助或背书关系；「Minecraft」是 Mojang Synergies AB 的商标。

三、账号与游戏文件
本软件不提供、不出售、不共享 Minecraft 账号。你需自备合法账号，或使用仅针对你自己合法持有游戏文件的离线模式。游戏本体、模组、整合包、资源包、光影的版权归各自权利人所有。

四、无担保与免责
本软件按「现状」提供，不作任何明示或默示担保。在适用法律允许的最大范围内，作者与贡献者不对因使用或无法使用本软件造成的任何直接、间接、附带、特殊或后果性损失负责，包括存档 / 世界 / 配置丢失、设备发热卡顿、账号被封、第三方服务变更或停服。请自行备份重要存档。

五、使用限制
不得利用本软件从事违法活动、侵犯他人权益、攻击他人网络与设备，或规避任何平台的服务条款与未成年人保护措施。

六、第三方服务与费用
AI 对话、联网搜索、内网穿透、联机等功能依赖第三方服务，可能需要自备密钥并消耗其额度；相关费用与条款由你与该服务商解决。

七、隐私政策
1. 默认不收集、不上传个人信息；账号、实例、配置、日志只保存在本机。
2. 只有你主动启用以下功能时数据才会离开设备：AI（对话与工具参数发给你配置的模型服务商）、联网搜索（查询词发给搜索引擎）、内网穿透（密钥与隧道信息发给服务节点）、日志上传（仅你手动点击时）。
3. 不收集、不要求填写、不上传身份证号、人脸、手机号等敏感信息；若将来需要年龄核验，只在内存中计算，不落盘、不上传。
4. 权限用途：存储（读写游戏目录、导出日志）、通知（下载与隧道进度）、网络（下载、AI、联机）；不申请麦克风与摄像头。
5. 你可以随时查看、导出、删除本地数据，或卸载应用清除全部本地数据。

八、协议变更与终止
本软件可能随版本更新调整本协议；**只有条款内容实质变更时**才会提升条款版本并要求重新同意。违反本协议时授权自动终止，你应立即停止使用并删除全部副本。

九、其他
部分条款无效不影响其余条款效力；与本地区强制性法律规定冲突时，以法律规定为准。
""".trimIndent()

internal val TERMS_ZH_TW = """
《最終用戶授權協議 + 隱私政策》

一、協議接受
你安裝、複製或使用 ZyNova Launcher（下稱「本軟體」），即表示已閱讀、理解並同意本協議全部內容；不同意請立即停止使用並卸載。

二、授權與開源
本軟體以 GPL-3.0（附加条款见 LICENSE）發佈，原始碼公開。任何人均可按 GPL-3.0 使用、修改與再發佈；附加條款（免責、保聲明、改版標註、名稱宣傳限制、商標保留、賠償）僅適用於本專案原創材料。修改版本不得在名稱中包含 “zynovalauncher” 或 “ZNL” 及相近混淆名稱，並須在啟動頁面或主介面明顯標註“是zynova非官方修改版”（LICENSE 附加條款第 3 條）。再發佈須附上授權條款與版權聲明、公開相應原始碼，並原樣保留附加條款。本軟體是**非官方**第三方啟動器，與 Mojang Studios、Microsoft、網易及其關聯公司無隸屬、代理、贊助或背書關係；「Minecraft」是 Mojang Synergies AB 的商標。

三、帳號與遊戲檔案
本軟體不提供、不出售、不共享 Minecraft 帳號。你需自備合法帳號，或使用僅針對你自己合法持有遊戲檔案的離線模式。遊戲本體、模組、整合包、資源包、光影的版權歸各自權利人所有。

四、無擔保與免責
本軟體按「現狀」提供，不作任何明示或默示擔保。在適用法律允許的最大範圍內，作者與貢獻者不對因使用或無法使用本軟體造成的任何直接、間接、附帶、特殊或後果性損失負責，包括存檔 / 世界 / 設定遺失、裝置發熱卡頓、帳號被封、第三方服務變更或停止服務。請自行備份重要存檔。

五、使用限制
不得利用本軟體從事違法活動、侵害他人權益、攻擊他人網路與裝置，或規避任何平台的服務條款與未成年人保護措施。

六、第三方服務與費用
AI 對話、聯網搜尋、內網穿透、聯機等功能依賴第三方服務，可能需要自備金鑰並消耗其額度；相關費用與條款由你與該服務商解決。

七、隱私政策
1. 預設不收集、不上傳個人資訊；帳號、實例、設定、日誌只保存在本機。
2. 只有你主動啟用以下功能時資料才會離開裝置：AI（對話與工具參數發給你設定的模型服務商）、聯網搜尋（查詢詞發給搜尋引擎）、內網穿透（金鑰與通道資訊發給服務節點）、日誌上傳（僅你手動點擊時）。
3. 不收集、不要求填寫、不上傳身分證號、人臉、手機號等敏感資訊；若將來需要年齡核驗，只在記憶體中計算，不寫入磁碟、不上傳。
4. 權限用途：儲存（讀寫遊戲目錄、匯出日誌）、通知（下載與通道進度）、網路（下載、AI、聯機）；不申請麥克風與相機。
5. 你可以隨時檢視、匯出、刪除本機資料，或解除安裝以清除全部本機資料。

八、協議變更與終止
本軟體可能隨版本更新調整本協議；**只有條款內容實質變更時**才會提升條款版本並要求重新同意。違反本協議時授權自動終止，你應立即停止使用並刪除全部副本。

九、其他
部分條款無效不影響其餘條款效力；與本地區強制性法律規定衝突時，以法律規定為準。
""".trimIndent()

internal val TERMS_JA = """
《エンドユーザーライセンス契約 + プライバシーポリシー》

一、契約への同意
本ソフトウェア（ZyNova Launcher）をインストール、複製、または使用した時点で、本契約のすべてを読み、理解し、同意したものとみなします。同意できない場合は直ちに使用を中止し、アンインストールしてください。

二、ライセンスとオープンソース
本ソフトウェアは GPL-3.0 with Additional Terms under Section 7 (see LICENSE) で配布され、ソースコードは公開されています。GPL-3.0 を守る限り、使用・改変・再配布は自由です。再配布時はライセンスと著作権表示を添付し、対応するソースコードを公開してください。追加の制限は認められません。本ソフトウェアは**非公式**のサードパーティ製ランチャーであり、Mojang Studios、Microsoft、NetEase およびその関連会社とは提携・代理・スポンサー・推奨の関係にありません。「Minecraft」は Mojang Synergies AB の商標です。

三、アカウントとゲームファイル
本ソフトウェアは Minecraft アカウントを提供・販売・共有しません。正規のアカウントを自身で用意するか、自身が合法的に保有するゲームファイルに対するオフラインモードを使用してください。ゲーム本体、Mod、Modpack、リソースパック、シェーダーの著作権は各権利者に帰属します。

四、無保証と免責
本ソフトウェアは「現状のまま」提供され、明示・黙示を問わずいかなる保証も行いません。適用法が許す最大限の範囲で、作者と貢献者は本ソフトウェアの使用または使用不能に起因する直接的・間接的・付随的・特別・結果的損害について責任を負いません。セーブデータ / ワールド / 設定の消失、端末の発熱・動作不良、アカウントの停止、第三者サービスの変更・終了などを含みます。重要なセーブデータはご自身でバックアップしてください。

五、利用の制限
違法行為、他者の権利侵害、他者のネットワークや端末への攻撃、各プラットフォームの利用規約や未成年者保護措置の回避に本ソフトウェアを使用してはなりません。

六、第三者サービスと費用
AI 対話、ウェブ検索、トンネル、マルチプレイなどは第三者サービスに依存し、API キーや利用枠が必要な場合があります。費用と契約条件は利用者と各サービス提供者との間で解決するものとします。

七、プライバシーポリシー
1. 既定では個人情報を収集・送信しません。アカウント、インスタンス、設定、ログは端末内にのみ保存されます。
2. 次の機能を自ら有効にした場合に限り、データが端末外へ送信されます：AI（対話内容とツール引数を設定したモデル提供者へ）、ウェブ検索（検索語を検索エンジンへ）、トンネル（キーとトンネル情報をサービスノードへ）、ログ送信（手動で押した場合のみ）。
3. 身分証明書番号、顔画像、電話番号などの機微情報は収集・入力要求・送信しません。将来年齢確認が必要になった場合も、メモリ上での計算のみで、保存も送信も行いません。
4. 権限の用途：ストレージ（ゲームディレクトリの読み書き、ログ出力）、通知（ダウンロードとトンネルの進捗）、ネットワーク（ダウンロード、AI、マルチプレイ）。マイクとカメラは要求しません。
5. 端末内データはいつでも確認・書き出し・削除でき、アンインストールで全て削除されます。

八、契約の変更と終了
本契約はバージョン更新に伴い変更されることがあります。**条項の実質的な変更があった場合に限り**、条項バージョンを上げて再同意を求めます。本契約に違反した場合、ライセンスは自動的に終了し、直ちに使用を中止して全ての複製を削除する必要があります。

九、その他
一部の条項が無効でも、その他の条項の効力に影響しません。地域の強行法規と矛盾する場合は、法規が優先します。
""".trimIndent()

internal val TERMS_KO = """
《최종 사용자 라이선스 계약 + 개인정보 처리방침》

一、계약의 수락
ZyNova Launcher(이하 "본 소프트웨어")를 설치, 복제 또는 사용하는 경우 본 계약의 모든 내용을 읽고 이해하고 동의한 것으로 간주합니다. 동의하지 않으시면 즉시 사용을 중단하고 삭제하십시오.

二、라이선스와 오픈소스
본 소프트웨어는 GPL-3.0 with Additional Terms under Section 7 (see LICENSE)으로 배포되며 소스 코드는 공개되어 있습니다. GPL-3.0을 준수하는 범위에서 자유롭게 사용, 수정, 재배포할 수 있습니다. 재배포 시에는 라이선스와 저작권 고지를 포함하고 해당 소스 코드를 공개해야 하며, 추가 제한을 붙일 수 없습니다. 본 소프트웨어는 **비공식** 서드파티 런처로, Mojang Studios, Microsoft, NetEase 및 그 계열사와 제휴, 대리, 후원, 보증 관계가 없습니다. "Minecraft"는 Mojang Synergies AB의 상표입니다.

三、계정과 게임 파일
본 소프트웨어는 Minecraft 계정을 제공, 판매, 공유하지 않습니다. 정당한 계정을 직접 준비하거나, 본인이 합법적으로 보유한 게임 파일에 한해 오프라인 모드를 사용해야 합니다. 게임 본체, 모드, 모드팩, 리소스팩, 셰이더의 저작권은 각 권리자에게 있습니다.

四、무보증 및 면책
본 소프트웨어는 "있는 그대로" 제공되며 명시적·묵시적 보증을 하지 않습니다. 적용 법률이 허용하는 최대 범위에서, 작성자와 기여자는 본 소프트웨어의 사용 또는 사용 불능으로 인한 직접적·간접적·부수적·특별·결과적 손해에 대해 책임지지 않습니다. 저장 파일 / 월드 / 설정 손실, 기기 발열 및 성능 저하, 계정 정지, 서드파티 서비스 변경 또는 종료를 포함합니다. 중요한 저장 파일은 직접 백업하십시오.

五、사용 제한
불법 행위, 타인의 권리 침해, 타인의 네트워크와 기기 공격, 플랫폼 이용약관 및 청소년 보호 조치의 우회에 본 소프트웨어를 사용할 수 없습니다.

六、서드파티 서비스와 비용
AI 대화, 웹 검색, 터널, 멀티플레이는 서드파티 서비스에 의존하며 API 키와 사용량이 필요할 수 있습니다. 비용과 약관은 이용자와 해당 서비스 제공자 간에 해결합니다.

七、개인정보 처리방침
1. 기본적으로 개인정보를 수집하거나 전송하지 않습니다. 계정, 인스턴스, 설정, 로그는 기기에만 저장됩니다.
2. 다음 기능을 직접 활성화한 경우에만 데이터가 기기 외부로 전송됩니다: AI(대화 내용과 도구 인자를 설정한 모델 제공자에게), 웹 검색(검색어를 검색 엔진에), 터널(키와 터널 정보를 서비스 노드에), 로그 업로드(직접 눌렀을 때만).
3. 신분증 번호, 얼굴, 전화번호 등 민감 정보는 수집·요구·전송하지 않습니다. 향후 연령 확인이 필요해지더라도 메모리에서만 계산하며 저장하거나 전송하지 않습니다.
4. 권한 용도: 저장소(게임 디렉터리 읽기/쓰기, 로그 내보내기), 알림(다운로드 및 터널 진행률), 네트워크(다운로드, AI, 멀티플레이). 마이크와 카메라는 요청하지 않습니다.
5. 언제든지 로컬 데이터를 확인, 내보내기, 삭제할 수 있으며 앱을 삭제하면 모든 로컬 데이터가 제거됩니다.

八、계약 변경과 종료
본 계약은 버전 업데이트에 따라 변경될 수 있습니다. **조항의 실질적 변경이 있을 때만** 조항 버전을 올리고 재동의를 요구합니다. 본 계약을 위반하면 라이선스가 자동 종료되며 즉시 사용을 중단하고 모든 복제본을 삭제해야 합니다.

九、기타
일부 조항이 무효라도 나머지 조항의 효력에는 영향을 주지 않습니다. 지역의 강행 법규와 충돌하는 경우 법규가 우선합니다.
""".trimIndent()

internal val TERMS_RU = """
《Лицензионное соглашение + Политика конфиденциальности》

1. Принятие соглашения
Устанавливая, копируя или используя ZyNova Launcher («Программа»), вы подтверждаете, что прочитали, поняли и принимаете настоящее соглашение. Если вы не согласны — прекратите использование и удалите Программу.

2. Лицензия и открытый исходный код
Программа распространяется по GPL-3.0 with Additional Terms under Section 7 (see LICENSE), исходный код открыт. Вы можете использовать, изменять и распространять её при соблюдении GPL-3.0; при распространении необходимо приложить лицензию и уведомления об авторских правах, опубликовать соответствующий исходный код и не добавлять дополнительных ограничений. Программа является **неофициальным** сторонним лаунчером и не связана с Mojang Studios, Microsoft, NetEase и их аффилированными лицами отношениями подчинения, представительства, спонсорства или одобрения. «Minecraft» — товарный знак Mojang Synergies AB.

3. Аккаунты и игровые файлы
Программа не предоставляет, не продаёт и не передаёт аккаунты Minecraft. Вам нужен собственный законный аккаунт либо офлайн-режим исключительно для игровых файлов, которыми вы законно владеете. Права на игру, моды, сборки, ресурспаки и шейдеры принадлежат их правообладателям.

4. Отсутствие гарантий и ответственности
Программа предоставляется «как есть», без явных или подразумеваемых гарантий. В максимально допустимой законом степени авторы и участники не несут ответственности за любые прямые, косвенные, случайные, особые или последующие убытки, включая потерю сохранений, миров и настроек, перегрев и зависания устройства, блокировку аккаунта, изменение или прекращение работы сторонних сервисов. Делайте резервные копии сохранений самостоятельно.

5. Ограничения использования
Запрещается использовать Программу для противоправной деятельности, нарушения прав других лиц, атак на чужие сети и устройства, а также для обхода условий обслуживания платформ и мер защиты несовершеннолетних.

6. Сторонние сервисы и расходы
ИИ-диалог, веб-поиск, туннель и сетевая игра зависят от сторонних сервисов и могут требовать собственных ключей и квот. Расходы и условия решаются между вами и соответствующим поставщиком.

7. Политика конфиденциальности
1. По умолчанию персональные данные не собираются и не передаются; аккаунты, экземпляры, настройки и журналы хранятся только на устройстве.
2. Данные покидают устройство только при самостоятельном включении функций: ИИ (сообщения и параметры инструментов — поставщику модели), веб-поиск (запросы — поисковой системе), туннель (ключи и данные туннеля — узлу сервиса), выгрузка журналов (только по нажатию).
3. Номера документов, изображения лица, телефоны и иные чувствительные данные не собираются, не запрашиваются и не передаются; при необходимости проверки возраста расчёт выполняется только в памяти, без записи и передачи.
4. Разрешения: хранилище (чтение и запись каталога игры, экспорт журналов), уведомления (прогресс загрузок и туннеля), сеть (загрузки, ИИ, сетевая игра). Микрофон и камера не запрашиваются.
5. Вы можете просматривать, экспортировать и удалять локальные данные, а также удалить приложение вместе со всеми локальными данными.

8. Изменение и прекращение
Соглашение может обновляться вместе с версиями Программы; **перечитать и подтвердить его требуется только при существенном изменении условий**. При нарушении соглашения лицензия прекращается автоматически: прекратите использование и удалите все копии.

9. Прочее
Недействительность отдельных пунктов не влияет на остальные. При противоречии с императивными нормами вашего региона применяются нормы права.
""".trimIndent()

internal val TERMS_EN = """
《End User License Agreement + Privacy Policy》

1. Acceptance
By installing, copying or using ZyNova Launcher ("the Software") you confirm that you have read, understood and accepted this agreement in full. If you do not agree, stop using it and uninstall it immediately.

2. Licence and open source
The Software is distributed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE) and its source is public. Anyone may use, modify and redistribute it under GPL-3.0; the Additional Terms (disclaimer, preservation of notices, marking of modified versions, limits on use of names, no trademark license, indemnification) apply only to this project's original material. Modified versions must not include "zynovalauncher" or "ZNL" or a confusingly similar name, and must prominently state on the start page or main interface that they are an unofficial modified version of ZyNova (Additional Term 3). Redistribution must include the licence and copyright notices, publish the corresponding source, and keep the additional terms verbatim. The Software is an **unofficial** third-party launcher and is not affiliated with, authorised, sponsored or endorsed by Mojang Studios, Microsoft, NetEase or their affiliates. "Minecraft" is a trademark of Mojang Synergies AB.

3. Accounts and game files
The Software does not provide, sell or share Minecraft accounts. You must own a legitimate account, or use offline mode solely for game files you lawfully own. Copyright in the game, mods, modpacks, resource packs and shaders belongs to their respective owners.

4. No warranty, limitation of liability
The Software is provided "as is", without express or implied warranties. To the maximum extent permitted by law, the authors and contributors are not liable for any direct, indirect, incidental, special or consequential loss arising from use or inability to use the Software, including lost saves, worlds or settings, device overheating or stutter, account bans, or third-party service changes and shutdowns. Back up important saves yourself.

5. Restrictions
You may not use the Software for unlawful activity, to infringe others' rights, to attack others' networks or devices, or to circumvent any platform's terms of service or minor-protection measures.

6. Third-party services and costs
AI chat, web search, tunnelling and multiplayer depend on third-party services and may require your own keys and quota. Costs and terms are settled between you and the provider.

7. Privacy
1. No personal data is collected or uploaded by default; accounts, instances, settings and logs stay on your device.
2. Data leaves the device only when you enable these features: AI (messages and tool arguments go to the model provider you configure), web search (queries go to the search engine), tunnelling (keys and tunnel data go to the service node), log upload (only when you tap it).
3. ID numbers, facial images and phone numbers are not collected, requested or uploaded. If age verification is ever required, it is computed in memory only, never stored or uploaded.
4. Permissions: storage (read/write the game directory, export logs), notifications (download and tunnel progress), network (downloads, AI, multiplayer). Microphone and camera are not requested.
5. You may view, export and delete local data at any time, or uninstall the app to remove all of it.

8. Changes and termination
This agreement may change with releases; **re-consent is required only when the terms change substantively**. Breach terminates the licence automatically: stop using the Software and delete all copies.

9. Miscellaneous
Invalidity of any clause does not affect the others. Where mandatory local law conflicts with this agreement, the law prevails.
""".trimIndent()
