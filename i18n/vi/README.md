<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <a href="../tr/README.md">Türkçe</a> · <a href="../ru/README.md">Русский</a> · <b>Tiếng Việt</b> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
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

Trình khởi chạy **Minecraft: Java Edition** trên Android, phát triển độc lập từ mã nguồn ZalithLauncher2. Đây không phải bản dựng chính thức.

Ý tưởng gọn lại một câu: **ít chạm hơn**. Thay vì bày ra hai chục cài đặt, trình khởi chạy tự quyết trước và chỉ hỏi khi thật sự không quyết được.

## ✨ Thay đổi gần đây

**28.5.0** (mới nhất): thay đổi chính:

- **Sửa lỗi thoát khi khởi chạy 26.4**: Đã sửa lỗi dòng Minecraft 26.4 thoát ngay sau khi nhấn khởi chạy trên đường render Vulkan: thư viện gốc shaderc đi kèm không khớp với LWJGL 3.4.1 và đã thay bằng bản dựng khớp; máy đã cài thành phần này sẽ giải nén lại một lần sau khi cập nhật (khoảng 15 MB). Các phiên bản cũ dùng LWJGL 3.3.3 không bị ảnh hưởng.
- **Công tắc «khoá API mod»**: ở cuối Cài đặt → Cài đặt nâng cao, bật theo mặc định. Khi tắt, API tiên quyết của Fabric / Quilt / Legacy Fabric không còn được tự động bổ sung; trang cài đặt vẫn tích sẵn API tiên quyết mới nhất nhưng bạn có thể bỏ tích; API tiên quyết có thể tìm kiếm, cài thủ công, xoá hoặc vô hiệu hoá như mod thường.
- **Đồng bộ thượng nguồn**: đã sửa việc nhắc cập nhật lặp lại cho cùng một phiên bản mod, hiển thị lệch thời gian chơi của bản lưu, bóng nổi chạy ra ngoài màn hình sau khi đổi kích thước cửa sổ, con trỏ null khi xét quy tắc, thành phần JRE 25 bị nhận nhầm là cần giải nén lại và văn bản lỗi tải mod thiếu định dạng; tên hiển thị của trình điều khiển Turnip tích hợp nay là phiên bản thực Turnip 24.3.4.
- **Bảo mật**: tắt Base64 intrinsics trên các môi trường chạy x86_64 bị ảnh hưởng (thiết bị arm64 không bị ảnh hưởng).
- **Phím và bố cục điều khiển**: cùng định dạng với thượng nguồn (editorVersion 12); tệp bố cục xuất từ bên nào cũng nhập được ở bên kia; đã đồng bộ các bản sửa của thượng nguồn: ghi nguyên tử khi lưu bố cục, xử lý con trỏ sau khi đổi kích thước màn hình, kích thước kéo nhỏ nhất của cần điều khiển và khoá Ctrl mặc định cho cần điều khiển mới; bố cục mặc định tích hợp nay khớp với phiên bản hiện tại của thượng nguồn.
- Giao diện giữ như 28.4.0.

**28.4.0** (bản chính thức): thay đổi chính:

- Trang chủ làm mới: thế giới gần đây + danh sách đầy đủ + bảng tin tùy chỉnh.
- Bỏ trang «Cá nhân hóa», sửa tiêu đề chi tiết renderer, cập nhật liên kết Discord.
- Xoá phiên bản giờ hiển thị tiến trình xác định toàn màn hình.
- Bỏ các thẻ thế giới cũ nhóm theo phiên bản ở giữa trang chủ (#100).
- Sửa lỗi nhận diện trạng thái trống: khi mọi phiên bản bị ẩn, không còn gợi ý tải xuống.
- Hoàn nguyên các thay đổi của 28.3.2 gây thoát một số màn hình quản lý tài nguyên (bộ nhớ đệm danh sách / bộ nhớ đệm biểu tượng toàn cục / tải plugin bất đồng bộ); chỉ giữ bản sửa toàn màn hình khi xoá phiên bản.

> Giao diện giữ như 28.3.0 — không có kính động, khúc xạ hay hiệu ứng từ tính.

**28.3.0** (bản chính thức): các thay đổi chính.

Bản chính thức này tổng hợp toàn bộ nội dung của các bản phát hành trước (các bản đó đã được gỡ bỏ).

- **Tải và cài nhiều thứ cùng lúc**: phiên bản game, modpack và tài nguyên có thể chạy song song; mỗi tác vụ có tiến độ, tốc độ và nút hủy riêng. Nhấn lại cùng một mục giờ sẽ hiện thông báo thay vì không phản ứng gì.
- **Kéo thả thẻ ở trang chính ổn định hơn**: nhấn giữ rồi kéo không còn nhấp nháy hay thoát ứng dụng; kéo nhanh vẫn đổi từng thẻ một, và kéo ngang cũng được hỗ trợ.
- **Trình phát nhạc được bổ sung**: tự động tải lời bài hát `.lrc` cùng tên và cho phép nhập lời ngay trên trang; thông báo hiển thị dòng trước và dòng hiện tại. Thanh trên cùng có thêm mini player (tên bài + phát/tạm dừng + chuyển bài). Vị trí và thời lượng hiển thị đúng cả khi tạm dừng, giao diện không còn tràn ở chế độ ngang hoặc màn hình thấp.
- **Sửa «Quay lại game»**: mục này biến mất ngay khi game đóng, và nhấn ngay trước lúc đó không còn gây thoát ứng dụng.
- **AI mạnh hơn**: có thể cài nhiều phiên bản game cùng lúc; thêm công cụ điều khiển nhạc (tổng cộng 53 công cụ).
- **Thêm mục «Nhiều người chơi» trong menu trong game**: menu đóng lại, trình khởi chạy mở thẳng trang Nhiều người chơi; game không thoát mà tiếp tục chạy nền.

Toàn bộ thay đổi: [CHANGELOG.md](../../meta/CHANGELOG.md).

## 🛠️ Tính năng

- **Trợ lý AI**: mặc định DeepSeek — cài game, modpack và mod, đổi cài đặt, đọc log, khởi chạy game
- **Bộ kết xuất**: Tự động / MobileGlues / Ironized Zink / GL4ES / LTW (thử nghiệm)
- **Lõi tài nguyên**: tìm trên Modrinth / CurseForge, phân giải phụ thuộc, tải, kiểm tra, cài đặt
- **Yêu thích và lưu trữ**: yêu thích trực tuyến + kho riêng, chống trùng bằng SHA-256
- **Bảo vệ API Fabric**: Fabric API / Quilted Fabric API / Legacy Fabric API do trình cài thêm — không nhân bản, không tìm thấy, không xoá được

## 🚀 3 bước để chơi

1. Tải APK ở [Releases](https://github.com/zzy89216-gif/ZyNova/releases) và cài (Android 8.0+)
2. Lần đầu mở: đọc hết ba tài liệu, tích từng cái, chọn nhóm tuổi
3. Đăng nhập Microsoft → chọn hoặc cài phiên bản → khởi chạy

## 📦 Tải về và tự build

- Tải về: <https://github.com/zzy89216-gif/ZyNova/releases> (luôn dùng bản mới nhất)
- Tự build: JDK 17 + Android SDK / NDK, sau đó `./gradlew ZalithLauncher:assembleRelease`
- Lưu ý: lần mở đầu tiên sẽ có quy trình tuân thủ; chi tiết ở [docs/en/licenses.md](../../docs/en/licenses.md)

## 📚 Tài liệu

> 📚 Tài liệu hiện có bản tiếng Trung và tiếng Anh (78 bài mỗi bộ); trang này là phần giới thiệu tiếng Việt.

| Nội dung | Tệp |
|---|---|
| Mục lục tài liệu | [docs/en/README.md](../../docs/en/README.md) |
| Cài đặt / sử dụng / xuất dữ liệu | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| Kết xuất / đăng nhập / AI | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| Xử lý sự cố / FAQ / dữ liệu và quyền riêng tư | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| Tự build / nhật ký thay đổi | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| Bàn giao / giấy phép bên thứ ba / giấy phép | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 Ủng hộ

- Báo lỗi：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- Email：<ZyNovaLauncher@outlook.com>
- X chính thức：<https://x.com/ZyNovaProject>
- Ủng hộ dự án：<https://afdian.com/a/hizzy>

## ⚖️ Giấy phép

GPL-3.0 — dự án giữ mã nguồn mở. Thành phần bên thứ ba và giấy phép tương ứng nằm trong
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) và [docs/en/licenses.md](../../docs/en/licenses.md).

> ⚠️ **Terracotta (chơi nhiều người) dùng AGPL-3.0**, chặt hơn phần còn lại: phân phối nguyên bản.
> Nếu bạn sửa rồi phát hành lại, Điều 13 AGPL-3.0 buộc bạn phải công bố mã nguồn tương ứng.

---

**ZyNova — Context First. Less Steps.**
