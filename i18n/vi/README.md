<p align="center"><sub>
<a href="../../README.md">English</a> · <a href="../../README_ZH.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <b>Tiếng Việt</b> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
<br>
<a href="../uk/README.md">Українська</a> · <a href="../pl/README.md">Polski</a> · <a href="../pt-BR/README.md">Português (Brasil)</a> · <a href="../ar/README.md">العربية</a> · <a href="../fa/README.md">فارسی</a> · <a href="../id/README.md">Bahasa Indonesia</a> · <a href="../it/README.md">Italiano</a> · <a href="../el/README.md">Ελληνικά</a> · <a href="../ml/README.md">മലയാളം</a> · <a href="../ur-Latn/README.md">Roman Urdu</a> · <a href="../ro/README.md">Română</a> · <a href="../bg/README.md">Български</a> · <a href="../lzh/README.md">文言</a>
</sub></p>

<p align="center"><sub><a href="https://zzy89216-gif.github.io/ZyNova/web/vi/">Web version</a></sub></p>

<p align="center"><img src="../../docs/assets/icon.png" width="160" alt="ZyNova"></p>

# ZyNova

> 📌 **Current release: 28.6.1** · [Releases](https://github.com/zzy89216-gif/ZyNova/releases/latest)

[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen)](https://developer.android.com/)
[![Release](https://img.shields.io/badge/Release-28.6.1-purple)](https://github.com/zzy89216-gif/ZyNova/releases/tag/v28.6.1)

Trình khởi chạy **Minecraft: Java Edition** trên Android, phát triển độc lập từ mã nguồn ZalithLauncher2. Đây không phải bản dựng chính thức.

**Cập nhật 28.6.1**: bản sửa lỗi an toàn và ổn định: cơ sở dữ liệu tài khoản và nhật ký kiểm toán AI không còn bị sao lưu đám mây mang ra khỏi thiết bị; phạm vi ghi của công cụ tệp AI được thu hẹp, thao tác xóa chuyển vào thùng rác; nhật ký kiểm toán và frpc được che thông tin nhạy cảm; giới hạn 2 MB khi tải nhật ký đã hoạt động; dịch vụ authlib cục bộ chỉ lắng nghe loopback; tải trang web kiểm tra lại từng lần chuyển hướng; giải nén có giới hạn dung lượng và số mục.

## Tải về

- <https://github.com/zzy89216-gif/ZyNova/releases> (luôn dùng bản mới nhất)

Android 8.0 trở lên; cài trực tiếp APK và trong lần mở đầu tiên, làm theo hướng dẫn trên màn hình.

## Tính năng

- **Trợ lý AI**: mặc định DeepSeek — cài game, modpack và mod, đổi cài đặt, đọc log, khởi chạy game
- **Bộ kết xuất**: Tự động / MobileGlues / Ironized Zink / GL4ES / LTW (thử nghiệm)
- **Lõi tài nguyên**: tìm trên Modrinth / CurseForge, phân giải phụ thuộc, tải, kiểm tra, cài đặt
- **Yêu thích và lưu trữ**: yêu thích trực tuyến + kho riêng, chống trùng bằng SHA-256
- **Bảo vệ API Fabric**: Fabric API / Quilted Fabric API / Legacy Fabric API do trình cài thêm — không nhân bản, không tìm thấy, không xoá được

## Xác minh gói cài đặt

APK phát hành luôn được ký bằng cùng một chứng chỉ; kiểm tra SHA-256 của chứng chỉ bằng `apksigner verify --print-certs ZyNova-<phiên bản>.apk` (không có SDK thì dùng `keytool -printcert -jarfile`):

`8A:DA:D0:D5:A3:6A:B1:87:19:A2:33:18:46:A2:C3:37:31:23:CA:E8:B7:7C:86:B6:9F:55:6C:7A:34:2D:09:1D`

Nếu dấu vân tay không khớp, đừng cài đặt; nếu trang phát hành có SHA256SUMS, hãy đối chiếu thêm SHA-256 của APK.

## Tài liệu

[Tài liệu](../../docs/en/README.md) · [CHANGELOG](../../meta/CHANGELOG.md)

## Ủng hộ

[Issues](https://github.com/zzy89216-gif/ZyNova/issues) · [Discord](https://discord.gg/dbHTAPYNYJ) · [X](https://x.com/ZyNovaProject) · <ZyNovaLauncher@outlook.com> · [Afdian](https://afdian.com/a/hizzy)

## Giấy phép

GPL-3.0 · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) · Terracotta: AGPL-3.0

**ZyNova — Context First. Less Steps.**
