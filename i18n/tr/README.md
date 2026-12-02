<p align="center"><sub>
<a href="../../README_EN.md">English</a> · <a href="../../README.md">简体中文</a> · <a href="../zh-Hant/README.md">繁體中文</a> · <a href="../ja/README.md">日本語</a> · <a href="../ko/README.md">한국어</a> · <b>Türkçe</b> · <a href="../ru/README.md">Русский</a> · <a href="../vi/README.md">Tiếng Việt</a> · <a href="../th/README.md">ไทย</a> · <a href="../de/README.md">Deutsch</a> · <a href="../es/README.md">Español</a> · <a href="../fr/README.md">Français</a>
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

Android için **Minecraft: Java Edition** başlatıcısı. ZalithLauncher2 kaynağından bağımsız olarak geliştirilip yayımlanıyor; resmî bir yapı değil.

Fikir tek: **daha az dokunuş**. Yirmi ayarı önüne dökmek yerine önce kendisi karar veriyor, gerçekten karar veremediğinde soruyor.

## ✨ Son değişiklikler

**28.5.0** (en yeni): önemli değişiklikler:

- **26.4 çökmesi düzeltildi**: Vulkan render yolunda başlatmaya basıldıktan hemen sonra Minecraft 26.4 serisinin çökmesi düzeltildi: paketle gelen shaderc yerel kitaplığı LWJGL 3.4.1 ile eşleşmiyordu, eşleşen derlemeyle değiştirildi; bu bileşeni daha önce kurmuş cihazlar güncellemeden sonra bir kez daha paketi açar (yaklaşık 15 MB). LWJGL 3.3.3'teki eski sürümler etkilenmez.
- **«Mod API kilidi» anahtarı**: Ayarlar → Gelişmiş ayarlar'ın en altında, varsayılan olarak açık. Kapatıldığında Fabric / Quilt / Legacy Fabric için gerekli API'ler artık otomatik tamamlanmaz; kurulum sayfası en güncel gerekli API'yi yine varsayılan olarak işaretler ama siz kaldırabilirsiniz; gerekli API'ler normal modlar gibi aranabilir, elle kurulabilir, silinebilir veya devre dışı bırakılabilir.
- **Upstream eşitlemesi**: aynı mod sürümü için tekrarlanan güncelleme uyarısı, kayıtlarda oyun süresinin kaymış gösterimi, pencere boyutu değişince ekran dışına çıkan yüzen top, kural denetimindeki boş gösterici, JRE 25 bileşeninin yeniden paket açması gerekiyormuş gibi yanlış görülmesi ve mod yükleme hatası metnindeki eksik stil düzeltildi; yerleşik Turnip sürücüsünün görünen adı artık gerçek sürümü olan Turnip 24.3.4.
- **Güvenlik**: etkilenen x86_64 çalışma zamanlarında Base64 intrinsics devre dışı bırakıldı (arm64 cihazlar etkilenmez).
- **Tuş atamaları ve kontrol düzenleri**: upstream ile aynı biçim (editorVersion 12); iki tarafta dışa aktarılan düzen dosyaları karşılıklı içe aktarılabilir; düzen kaydederken atomik yazma, ekran boyutu değiştikten sonra işaretçi işleme, joystick sürüklemede en küçük boyut ve yeni joystick'lerde varsayılan Ctrl kilidi upstream düzeltmeleriyle eşitlendi; yerleşik varsayılan düzen artık upstream'in güncel sürümüyle aynı.
- Görünüm 28.4.0 ile aynı.

**28.4.0** (kararlı sürüm): önemli değişiklikler:

- Ana sayfa yenilendi: son dünyalar + tam dünya listesi + özel ana sayfa akışı.
- «Kişiselleştirme» sayfası kaldırıldı, oluşturucu ayrıntıları başlığı düzeltildi, Discord bağlantısı güncellendi.
- Sürüm silme artık tam ekranda belirli ilerleme gösteriyor.
- Ana sayfanın ortasındaki sürüme göre gruplanmış eski dünya kartları kaldırıldı (#100).
- Ana sayfanın boş durum yanlış tespiti düzeltildi: tüm sürümler gizliyken artık indirme önerilmiyor.
- 28.3.2’de bazı kaynak yönetimi ekranlarının çökmesine yol açan değişiklikler geri alındı (liste önbelleği / genel simge önbelleği / eklentilerin eşzamansız yüklenmesi); yalnızca sürüm silmenin tam ekran düzeltmesi korundu.

> Görünüm 28.3.0 ile aynı — dinamik cam, kırılma veya manyetik efekt yok.

**28.3.0** (kararlı sürüm): öne çıkan değişiklikler.

Bu kararlı sürüm, önceki ön sürümlerin tüm içeriğini bir araya getirir (o sürümler kaldırıldı).

- **Birden çok indirme ve kurulum aynı anda**: oyun sürümleri, mod paketleri ve kaynaklar paralel başlatılabilir; her görevin ilerlemesi, hızı ve iptali bağımsızdır. Aynı öğeye yeniden basıldığında artık sessiz kalmak yerine bir uyarı gösterilir.
- **Ana sayfadaki kartları sıralama daha kararlı**: uzun basıp sürüklerken ekran titremiyor ve uygulama kapanmıyor; hızlı sürüklemede kartlar tek tek yer değiştirir, yatay sürükleme de desteklenir.
- **Müzik oynatıcı geliştirildi**: aynı adlı `.lrc` dosyaları otomatik yüklenir ve sayfadan şarkı sözü içe aktarılabilir; bildirimde önceki satır ve geçerli satır görünür. Üst çubukta mini oynatıcı (şarkı adı + oynat/duraklat + parça değiştir) eklendi. Konum ve süre duraklatılmışken de doğru görünür, yatay ve kısa ekranlarda arayüz taşmaz.
- **«Oyuna dön» düzeltildi**: oyun kapanınca giriş hemen kaybolur ve kaybolmadan hemen önce dokunmak artık çökme yaratmaz.
- **Yapay zekâ güçlendirildi**: aynı anda birden çok oyun sürümü kurulabilir; müzik denetimi araçları eklendi (toplam 53 araç).
- **Oyun içi menüye «Çok oyunculu» eklendi**: menü kapanır, launcher doğrudan Çok oyunculu sayfasını açar; oyun kapanmaz, arka planda çalışmaya devam eder.

Tüm değişiklikler: [CHANGELOG.md](../../meta/CHANGELOG.md).

## 🛠️ Neler yapabilir

- **Yapay zekâ ajanı**: varsayılan DeepSeek — oyunu, mod paketlerini ve modları kurar, ayarları değiştirir, günlükleri okur, oyunu başlatır
- **Görüntüleyiciler**: Otomatik / MobileGlues / Ironized Zink / GL4ES / LTW (deneysel)
- **Kaynak çekirdeği**: Modrinth / CurseForge araması, bağımlılık çözümleme, indirme, doğrulama, kurulum
- **Favoriler ve arşiv**: çevrim içi favoriler + özel arşiv, SHA-256 ile tekilleştirme
- **Fabric API koruması**: Fabric API / Quilted Fabric API / Legacy Fabric API yalnızca kurulum akışıyla eklenir — çoğaltılamaz, aranamaz, silinemez

## 🚀 Hızlı başlangıç

1. [Releases](https://github.com/zzy89216-gif/ZyNova/releases) sayfasından APK'yı indirip kurun (Android 8.0+)
2. İlk açılışta üç belgeyi sonuna kadar okuyup her birini işaretleyin, yaş grubunu seçin
3. Microsoft hesabıyla giriş yapın, sürüm seçin veya kurun, başlatın

## 📦 İndirme ve derleme

- İndirme: <https://github.com/zzy89216-gif/ZyNova/releases> (her zaman en son sürüm)
- Kendiniz derlemek için: JDK 17 + Android SDK / NDK, ardından `./gradlew ZalithLauncher:assembleRelease`
- Not: ilk açılışta uyum akışı çıkar; ayrıntılar [docs/en/licenses.md](../../docs/en/licenses.md) içinde

## 📚 Belgeler

> 📚 Belgeler şu an Çince ve İngilizce (her biri 78 makale); bu sayfa Türkçe tanıtım.

| İçerik | Dosya |
|---|---|
| Belge dizini | [docs/en/README.md](../../docs/en/README.md) |
| Kurulum / kullanım / dışa aktarma | [docs/en/install.md](../../docs/en/install.md) · [docs/en/usage.md](../../docs/en/usage.md) |
| Görüntüleyici / giriş / yapay zekâ | [docs/en/renderers.md](../../docs/en/renderers.md) · [docs/en/login.md](../../docs/en/login.md) · [docs/en/ai-agent.md](../../docs/en/ai-agent.md) |
| Sorun giderme / SSS / veri ve gizlilik | [docs/en/troubleshooting.md](../../docs/en/troubleshooting.md) · [docs/en/faq.md](../../docs/en/faq.md) · [docs/en/data-and-privacy.md](../../docs/en/data-and-privacy.md) |
| Derleme / sürüm notları | [docs/en/build.md](../../docs/en/build.md) · [CHANGELOG.md](../../meta/CHANGELOG.md) |
| Devir / üçüncü taraf lisansları / lisans | [HANDOFF.md](../../meta/HANDOFF.md) · [THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) · [LICENSE](../../LICENSE) |

## 💖 Destek

- Sorun bildir：<https://github.com/zzy89216-gif/ZyNova/issues>
- Discord：<https://discord.gg/dbHTApYNYJ>
- E-posta：<ZyNovaLauncher@outlook.com>
- Resmî X：<https://x.com/ZyNovaProject>
- Destek ol：<https://afdian.com/a/hizzy>

## ⚖️ Lisans

GPL-3.0 — proje açık kaynak kalır. Üçüncü taraf bileşenler ve lisansları
[THIRD_PARTY_NOTICES.md](../../meta/THIRD_PARTY_NOTICES.md) ile [docs/en/licenses.md](../../docs/en/licenses.md) içinde.

> ⚠️ **Terracotta (çok oyunculu) AGPL-3.0 altında** ve diğerlerinden daha katı: değiştirilmeden dağıtılır.
> Değiştirip yeniden dağıtırsanız AGPL-3.0 §13 uyarınca ilgili kaynak kodu yayımlamanız gerekir.

---

**ZyNova — Context First. Less Steps.**
