<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <b>العربية</b> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>
<div dir="rtl" align="right">

# ZyNova

> 📌 **Current release: 28.5.3** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.5.3-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.5.3)

مشغّل **Minecraft: Java Edition** لأندرويد، يُطوَّر ويُنشر باستقلال انطلاقًا من شيفرة ZalithLauncher2. ليس إصدارًا رسميًا.

**تحديث 28.5.3**: أصبح استيراد الصفحة الرئيسية استيراد بطاقات: من «الإعدادات ← الإعدادات الأساسية ← الصفحة الرئيسية ← إدارة بطاقات الأخبار» يمكنك استيراد ملف محلي أو رابط، وتُثبَّت البطاقة الجديدة في أعلى قسم الأخبار. لم يبق من أنواع الصفحة الرئيسية سوى «فارغة / صفحة البطاقات»، ويُنقل محتوى الصفحة الرئيسية المحلي / الشبكي القديم تلقائيًا إلى بطاقة مستوردة واحدة.

## التحميل

- <https://github.com/zzy89216-gif/ZyNova/releases> (استخدم أحدث إصدار دائمًا)

يتطلب Android 8.0 أو أحدث؛ ثبّت ملف APK مباشرة واتبع التعليمات عند أول تشغيل.

## ما يستطيعه

- **وكيل الذكاء الاصطناعي**: DeepSeek افتراضيًا — يثبّت اللعبة وحزم المودات والمودات، ويعدّل الإعدادات، ويقرأ السجلات، ويشغّل اللعبة
- **أنظمة العرض**: تلقائي / MobileGlues / Ironized Zink / GL4ES / LTW (تجريبي)
- **نواة الموارد**: البحث في Modrinth / CurseForge، وحل الاعتماديات، والتنزيل، والتحقق، والتثبيت
- **المفضلة والأرشيف**: مفضلة عبر الإنترنت + أرشيف خاص، مع إزالة التكرار بـ SHA-256
- **حماية Fabric API**: تُضاف Fabric API / Quilted Fabric API / Legacy Fabric API عبر مسار التثبيت فقط — لا تكرار ولا بحث ولا حذف

## التحقق من حزمة التثبيت

حزم APK الرسمية موقّعة دائمًا بالشهادة نفسها؛ تحقق من SHA-256 للشهادة بالأمر `apksigner verify --print-certs ZyNova-<الإصدار>.apk` (أو `keytool -printcert -jarfile` دون SDK):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

إذا لم يطابق البصمة فلا تثبّت الحزمة؛ وإذا أرفقت صفحة الإصدار ملف SHA256SUMS فيمكن مقارنة SHA-256 الخاص بـ APK معه أيضًا.

## التوثيق

[التوثيق](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## الدعم

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## الرخصة

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
</div>
