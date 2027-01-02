<p align="right">
  <sub>🌐 <a href="README.md">English</a> · <a href="README_CN.md">简体中文</a> · <a href="README_RU.md">Русский</a> · <b>فارسی</b> · <a href="README_JA.md">日本語</a></sub>
</p>

<p align="center">
  <img src=".github/assets/poster_FA.png" alt="استراتا — مدیر فایل رایگان و متن‌باز برای اندروید" width="100%">
</p>

<p align="center">
  <a href="https://github.com/disbishxb/Strata/actions/workflows/build.yml"><img src="https://github.com/disbishxb/Strata/actions/workflows/build.yml/badge.svg" alt="ساخت"></a>
  <a href="https://github.com/disbishxb/Strata/releases"><img src="https://img.shields.io/github/v/release/disbishxb/Strata?color=0F3D2E&label=release" alt="آخرین انتشار"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-0F3D2E" alt="مجوز: AGPL-3.0"></a>
  <a href="https://github.com/disbishxb/Strata"><img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+"></a>
</p>

# استراتا Strata

**استراتا** یک مدیر فایل رایگان و متن‌باز برای اندروید است که ابزارهای مورد نیاز کاربران حرفه‌ای را ارائه می‌دهد: دو پنل، آرشیوها، ویرایش APK و DEX، ویرایشگر کد، فضای ذخیره‌سازی شبکه‌ای و گاوصندوق رمزنگاری‌شده. بدون تبلیغات، بدون حساب کاربری، بدون ردیابی.

**نگهداری توسط یک نفر** → این فورک در حال حاضر توسط یک نفر نگهداری می‌شود و همکاری با او مورد استقبال است. فورکی از پروژه اصلی [Strata](https://github.com/CluvexStudio/Strata). گزارش مشکلات و درخواست‌های ادغام در همین مخزن پذیرفته می‌شوند.

از مشارکت شما استقبال می‌کنیم — این پروژه در حال حاضر توسط یک نفر نگهداری می‌شود، بنابراین کمک در نگهداری، گزارش مشکل، Pull Request و ترجمه بسیار ارزشمند است. جزئیات را در [CONTRIBUTING.md](CONTRIBUTING.md) ببینید.

## امکانات

- **فایل‌ها**: دو پنل کنار هم، مرتب‌سازی جداگانهٔ هر قاب، جزئیات مکان فایل‌های ورودی و کنش خروج، کشیدن و رها کردن فایل‌ها روی پوشه‌ها، دسترسی root و Shizuku، سطل بازیافت، جستجو بر اساس نام (ساده، glob یا regex) یا محتوا، تغییر نام گروهی، نشانک‌ها، مجوزها، پیوندهای نمادین، تقسیم و ادغام، چک‌سام‌ها، رمزنگاری فایل
- **انتقال فایل**: ارسال مستقیم محتوا به دستگاه‌های Strata نزدیک در همان Wi-Fi — کشف خودکار دستگاه‌ها یا وارد کردن نشانی IP خصوصی؛ انتخاب فایل با انتخابگر داخلی یا سیستمی، و همچنین عکس، ویدیو و صدا، برنامه‌های نصب‌شده، متن یا محتوای کلیپ‌بورد و پوشه‌های بسته‌بندی‌شده؛ پذیرش یا رد انتقال ورودی و مشاهده پیشرفت؛ نام دستگاه دلخواه، بازگردانی پوشهٔ دریافت پیش‌فرض و ادامهٔ انتقال در پس‌زمینه با اعلان، نوار کناری وظایف و پنجرهٔ شناور
- **آرشیوها**: باز کردن و استخراج ZIP، 7z، RAR، TAR، GZ، XZ، ZST، LZ4 و بیشتر؛ ساخت آرشیو ZIP، 7z و TAR (بدون فشرده‌سازی، GZ، BZ2، XZ یا ZST)، با رمز عبور برای ZIP و 7z؛ ویرایش فایل‌های داخل ZIP بدون استخراج
- **ابزارهای APK**: جزئیات برنامه، نصب split APK، امضا (v1 تا v3) با کلیدهای ذخیره‌شده یا واردشده، کلون با نام و نماد جدید، ویرایش DEX و smali، دی‌کامپایل Java، ویرایش Manifest و منابع
- **برنامه‌ها**: فهرست برنامه‌های نصب‌شده با توقف اجباری، غیرفعال‌سازی، پنهان‌سازی و تعلیق از طریق root، Shizuku یا Dhizuku (بسته به آنچه گوشی اجازه می‌دهد)
- **ویرایشگرها و نمایشگرها**: ویرایشگر کد با برجسته‌سازی نحو، ویرایشگر hex، خواننده PDF، نمایشگر تصویر، پخش‌کننده موسیقی و ویدیو، نمایشگر فونت، پیش‌نمایش Markdown، ویرایشگر 9-patch، انتخابگر رنگ، مقایسه فایل
- **شبکه**: FTP، SFTP، SMB و WebDAV مستقیماً در پنل‌ها، به‌همراه اشتراک‌گذاری با Wi-Fi از طریق سرور FTP یا مدیر فایل در مرورگر، و انتقال مستقیم محتوا بین دستگاه‌های Strata
- **اجرای کد**: اجرا و ساخت کد در زبان‌های متعدد از طریق Termux
- **حریم خصوصی**: گاوصندوق رمزنگاری‌شده که با رمز عبور یا اثر انگشت باز می‌شود، قفل برنامه، صفحه امن؛ فایل‌ها بدون ارسال شما از گوشی خارج نمی‌شوند
- **زبان‌ها**: انگلیسی، فارسی (راست‌به‌چپ کامل)، روسی، چینی (ساده‌شده) و ژاپنی
- **طراحی**: Material 3 Expressive با رنگ‌های پویا از تصویر پس‌زمینه، سبک‌های پالت، پوسته روشن و تیره و حالت سیاه مطلق

## دانلود

- [GitHub Releases](https://github.com/disbishxb/Strata/releases) — نسخه‌های انتشار امضاشده
- [آخرین نسخه دیباگ CI](https://github.com/disbishxb/Strata/actions/workflows/build.yml) — با هر push ساخته می‌شود

## پیش‌نیازها

اندروید 7.0 (API 24) یا جدیدتر، روی arm64-v8a، armeabi-v7a یا x86_64. APKهای آماده را CI می‌سازد: نسخه دیباگ با هر push و نسخه انتشار امضاشده با برچسب‌های `v*`.

## مستندات

- [پسوندهای نوع فایل (`.stgx`)](docs/stgx/stgx.md)
- [افزونه‌ها (`.strp`)](docs/plugin/plugin.md)
- [یادداشت‌های انتشار](docs/release-notes/)
- معماری و مسیریابی: [English](docs/routing/en/00-overview.md) · [简体中文](docs/routing/zh-rCN/00-overview.md)

## ساخت

به Android SDK همراه با NDK، Rust با هدف‌های اندروید و `cargo-ndk` و JDK 17 نیاز دارید. `native/fetch-pdfium.sh` فایل PDFium را دانلود و SHA-256 آن را بررسی می‌کند.

اسکریپت‌های shell زیر در Linux، macOS یا WSL اجرا می‌شوند. هدف‌های Android را بر اساس ABI مورد نیاز اضافه کنید.

```bash
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
cargo install cargo-ndk
native/fetch-pdfium.sh
native/build.sh
./gradlew :app:assembleDebug
```

ساخت‌های انتشار کلید را از `keystore.properties` می‌خوانند؛ بدون آن Gradle با کلید دیباگ امضا می‌کند. افزودن `-Pstrata.splitApks=true` برای هر ABI یک APK جدا می‌سازد.

## حمایت از توسعه‌دهنده

استراتا رایگان و متن‌باز است. اگر برای شما در زمان صرفه‌جویی می‌کند و می‌خواهید به رشد آن کمک کنید، می‌توانید کمک مالی خود را به آدرس زیر ارسال کنید. از هر حمایتی سپاسگزاریم. متشکریم!

| روش پرداخت | آدرس |
|---|---|
| Alipay | `https://qr.alipay.com/fkx194307kvvcomtlpvu67a` |
| QR تقدیر | در اپلیکیشن: **تنظیمات → حمایت از توسعه‌دهنده** |

همین لینک در برنامه به‌صورت کد QR نمایش داده می‌شود: **تنظیمات → حمایت از توسعه‌دهنده → نگهدارنده فورک**. در همان صفحه، آدرس‌های کیف‌پول نویسنده اصلی (TRX/USDT، BNB Smart Chain و TON) نیز فهرست شده‌اند.

## قدردانی

استراتا بر پروژه‌ها و دارایی‌های شخص ثالثی بنا شده که در **تنظیمات → درباره استراتا** فهرست شده‌اند، از جمله:

- **رابط کاربری و پایه** — Jetpack Compose، AndroidX و Material 3؛ Kotlin، kotlinx.coroutines و kotlinx.serialization؛ MaterialKolor؛ Coil؛ Telephoto؛ Media3 (ExoPlayer).
- **ویرایشگرها و ابزارهای APK/DEX** — sora-editor و language-textmate؛ Oniguruma؛ jadx؛ smali و baksmali؛ dex2jar؛ D8 (پروژه R8) با ASM، Guava، fastutil و kotlinx-metadata؛ apksig؛ ARSCLib.
- **آرشیوها، رمزنگاری و قالب‌های فایل** — Bouncy Castle؛ Apache Commons Compress و Commons Net؛ XZ for Java؛ zstd-jni؛ zip4j؛ UnRAR؛ dshz-archive (ظرف DSHZ و پشتیبانی بازیابی آن)؛ [gshz-java](https://github.com/disbishxb/gshz-java) و [gshz-archive](https://github.com/disbishxb/gshz-archive) (قالب بایگانی نمایه‌ای GSHZ و کتابخانه جاوا آن).
- **شبکه** — sshj؛ smbj؛ smbj-rpc (dcerpc)؛ OkHttp و okhttp-digest؛ dnsjava؛ Apache FtpServer و MINA؛ Ktor.
- **انتقال فایل** — [LocalSend](https://localsend.org/) (Apache-2.0)، الهام‌بخش تجربه انتقال فایل در نزدیکی.
- **یکپارچگی اندروید و رسانه** — libsu؛ Shizuku؛ Dhizuku؛ Multiplatform Markdown Renderer؛ PDFium (ساخت pdfium-binaries)؛ صداهای رابط و تصاویر (ElevenLabs).

هر مؤلفه مجوز خود را حفظ می‌کند؛ فهرست کامل و مجوزها در برنامه نمایش داده می‌شوند.

سپاس ویژه از [LocalSend](https://localsend.org/) برای الهام انتقال فایل، [BiliPai](https://github.com/jay3-yy/BiliPai) برای الهام بخش مشارکت‌کنندگان، [MT Manager](https://mt2.cn/) برای الهام‌بخشی به بسیاری از کارکردهای پیشرفته استراتا، از پروژه [Strata](https://github.com/CluvexStudio/Strata) و مشارکت‌کنندگانش، و از همه کسانی که مشکل گزارش می‌دهند، ترجمه می‌کنند یا به این فورک کمک می‌کنند.

## مجوز

استراتا تحت [GNU AGPL v3.0 یا بالاتر](LICENSE) منتشر شده است. اجزای شخص ثالث مجوزهای خود را حفظ می‌کنند؛ آن‌ها در برنامه در بخش **تنظیمات → درباره استراتا** فهرست شده‌اند.
