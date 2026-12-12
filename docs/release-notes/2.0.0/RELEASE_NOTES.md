> [English](#english) · [简体中文](#简体中文) · [Русский](#русский) · [فارسی](#فارسی) · [日本語](#日本語)

---

<a id="english"></a>

# Strata 2.0.0 — Plugins and polish

Strata 2.0.0 makes plugins a first-class feature and tightens LAN sharing.

## Highlights

- **Plugin packages (.strp)** — tap a package to preview and install it. Manifests declare their own credential, plugins are marked official or third-party, and duplicate credentials are rejected.
- **Declarative customization** — plugins can override strings, theme colors, the splash screen and file open handlers; add drawer shortcuts; hide drawer or settings entries; and bundle STGX grammars.
- **Safer plugin model** — plugin code is never executed. Installation previews the manifest, package size and path rules are enforced, and removing a plugin deletes only its own directory.
- **LAN sharing** — the share page now prefers the primary Wi-Fi or hotspot IPv4 address and keeps the displayed address in sync with the URL and QR code.
- **Archives** — create single-file `.xz` archives, fix the `.tar.xz` extraction crash, upgrade zstd for newer Android releases and 16 KB pages, browse `.tbz2/.txz/.tzst/.tlz4`, and scroll long format lists.
- **Sharing** — protect the browser page with a password, center the QR code, and show the FTP address on one line.
- **Open with Strata** — other apps can pick Strata in their document chooser and receive content URIs from the built-in file picker.
- **Self-update** — a new update page with changelog, ABI, checksum and direct APK download.
- **Release assets** — `SHA256SUMS.md` and direct per-ABI download links.
- **Fixes** — the plugin package sheet stays expanded after its preview loads, Markdown rendering works on Android 7/8, resource escaping is compatible with the ARM64 build tools, the last split volume opens the archive preview, Dhizuku access reports on or denied like root, and Strata no longer registers a system DocumentsUI provider.

## Notes

- Plugin format API is 2; packages built for the unreleased API 1 are not compatible.
- Requires Android 7.0 (API 24) or newer.

## Choose your ABI

Pick the build that matches your device. If unsure, use `arm64-v8a` (most phones since 2017) or `universal`.

| ABI | Best for | Download |
|---|---|---|
| `arm64-v8a` | Most modern phones | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-arm64-v8a.apk) |
| `armeabi-v7a` | Older 32-bit phones | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-armeabi-v7a.apk) |
| `x86_64` | Emulators and Chromebooks | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-x86_64.apk) |
| `universal` | Works on every ABI, larger file | [Download](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-universal.apk) |

All builds use the same signing key. Verify downloads with `SHA256SUMS.md`.

## legacy29 build

Some Android 10 devices cannot read public directories with the regular release build, so a separate `legacy29` build (targetSdk 29) is provided. Install the regular release first; only try `legacy29` if the regular build cannot read public directories. Files ending in `-legacy29.apk` are the fallback builds.

---

<a id="简体中文"></a>

# Strata 2.0.0 — 插件与打磨

Strata 2.0.0 把插件变成一等功能，并改进了局域网共享。

## 亮点

- **插件包（.strp）** — 点击包即可预览并安装。清单自带凭据，插件会标记为官方或第三方，重复凭据会被拒绝。
- **声明式自定义** — 插件可以覆盖文本、主题色、开屏和文件打开方式；增加抽屉快捷方式；隐藏抽屉或设置入口；并附带 STGX 语法。
- **更安全的插件模型** — 不执行插件代码。安装前预览清单，限制包体积和路径规则，卸载只删除插件自己的目录。
- **局域网共享** — 共享页优先使用主 Wi-Fi 或热点的 IPv4 地址，并让顶部地址与网址、二维码保持一致。
- **归档** — 支持创建单文件 `.xz`；修复 `.tar.xz` 解压崩溃；升级 zstd，兼容新版 Android 与 16 KB 页；可浏览 `.tbz2/.txz/.tzst/.tlz4`；格式下拉列表可滚动。
- **共享** — 网页可设置密码，二维码居中，FTP 地址单行显示。
- **用层韵打开** — 其他应用的文件选择器里可以选择层韵，由内置选取器返回内容 URI。
- **应用更新** — 全新更新页，展示更新日志、ABI、校验值与直链下载。
- **发布资产** — 提供 `SHA256SUMS.md` 与按 ABI 的直链下载。
- **修复** — 插件包弹窗在预览加载后保持展开；Markdown 在 Android 7/8 上正常渲染；资源转义兼容 ARM64 构建工具；分卷压缩的最后一卷也能进入预览；Dhizuku 访问状态与 Root 一样显示已开启或拒绝；不再向系统 DocumentsUI 注册提供程序。

## 说明

- 插件格式 API 为 2；为未发布的 API 1 构建的包不兼容。
- 需要 Android 7.0（API 24）或更高版本。

## 选择 ABI

请选择与设备匹配的安装包。不确定时选 `arm64-v8a`（2017 年后大多数手机）或 `universal`。

| ABI | 适用设备 | 下载 |
|---|---|---|
| `arm64-v8a` | 大多数现代手机 | [下载](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-arm64-v8a.apk) |
| `armeabi-v7a` | 较旧的 32 位手机 | [下载](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-armeabi-v7a.apk) |
| `x86_64` | 模拟器和 Chromebook | [下载](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-x86_64.apk) |
| `universal` | 所有 ABI 通用，文件更大 | [下载](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-universal.apk) |

所有安装包使用同一签名密钥。可用 `SHA256SUMS.md` 校验下载。

## legacy29 版本

个别 Android 10 设备使用常规 release 版时无法读取公共目录，因此额外提供了 `legacy29`（targetSdk 29）构建。请先安装常规 release 版；只有在常规版无法读取公共目录时，再尝试 `legacy29`。文件名以 `-legacy29.apk` 结尾的是备用构建。

---

<a id="русский"></a>

# Strata 2.0.0 — плагины и доработки

Strata 2.0.0 делает плагины полноценной функцией и улучшает общий доступ в локальной сети.

## Главное

- **Пакеты плагинов (.strp)** — нажмите на пакет, чтобы просмотреть и установить его. Манифест содержит собственные учётные данные, плагины помечаются как официальные или сторонние, повторяющиеся учётные данные отклоняются.
- **Декларативная настройка** — плагины могут заменять строки, цвета темы, экран запуска и обработчики открытия файлов; добавлять ярлыки в ящик; скрывать пункты ящика или настроек; включать грамматики STGX.
- **Более безопасная модель плагинов** — код плагинов не выполняется. Перед установкой показывается манифест, проверяются размер пакета и пути, удаление затрагивает только каталог плагина.
- **Общий доступ в локальной сети** — страница общего доступа предпочитает основной IPv4-адрес Wi-Fi или точки доступа и синхронизирует адрес с URL и QR-кодом.
- **Архивы** — создание одиночных `.xz`, исправлено падение при распаковке `.tar.xz`, обновлён zstd для новых версий Android и страниц 16 КБ, просмотр `.tbz2/.txz/.tzst/.tlz4`, прокрутка списка форматов.
- **Общий доступ** — пароль для веб-страницы, QR-код по центру, адрес FTP в одну строку.
- **Открыть в Strata** — другие приложения могут выбрать Strata в своём выборе файлов и получить content URI из встроенного средства выбора.
- **Обновление** — новая страница с журналом изменений, ABI, контрольной суммой и прямой ссылкой на APK.
- **Файлы релиза** — `SHA256SUMS.md` и прямые ссылки для каждого ABI.
- **Исправления** — панель пакета плагина остаётся раскрытой после загрузки предпросмотра, Markdown работает на Android 7/8, экранирование ресурсов совместимо с ARM64-инструментами, последний том разбитого архива открывает предпросмотр, доступ Dhizuku показывает «вкл.» или отказ как root, а Strata больше не регистрирует системный провайдер DocumentsUI.

## Примечания

- API формата плагинов — 2; пакеты для невыпущенного API 1 несовместимы.
- Требуется Android 7.0 (API 24) или новее.

## Выберите ABI

Выберите сборку для своего устройства. Если не уверены, используйте `arm64-v8a` (большинство телефонов с 2017 года) или `universal`.

| ABI | Для чего | Скачать |
|---|---|---|
| `arm64-v8a` | Большинство современных телефонов | [Скачать](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-arm64-v8a.apk) |
| `armeabi-v7a` | Старые 32-битные телефоны | [Скачать](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-armeabi-v7a.apk) |
| `x86_64` | Эмуляторы и Chromebook | [Скачать](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-x86_64.apk) |
| `universal` | Работает на всех ABI, файл больше | [Скачать](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-universal.apk) |

Все сборки подписаны одним ключом. Проверяйте загрузки через `SHA256SUMS.md`.

## Сборка legacy29

Некоторые устройства на Android 10 не читают публичные каталоги в обычной release-сборке, поэтому отдельно предоставляется сборка `legacy29` (targetSdk 29). Сначала установите обычную release-сборку; `legacy29` пробуйте только если обычная сборка не читает публичные каталоги. Файлы с суффиксом `-legacy29.apk` — это резервные сборки.

---

<a id="فارسی"></a>

# Strata 2.0.0 — افزونه‌ها و پرداخت

Strata 2.0.0 افزونه‌ها را به یک ویژگی اصلی تبدیل می‌کند و اشتراک‌گذاری در شبکه محلی را بهبود می‌دهد.

## نکات برجسته

- **بسته‌های افزونه (.strp)** — برای پیش‌نمایش و نصب روی بسته ضربه بزنید. مانیفست اعتبارنامه خود را دارد، افزونه‌ها به‌عنوان رسمی یا شخص ثالث علامت‌گذاری می‌شوند و اعتبارنامه تکراری رد می‌شود.
- **سفارشی‌سازی اعلانی** — افزونه‌ها می‌توانند رشته‌ها، رنگ‌های پوسته، صفحه شروع و بازکننده فایل را جایگزین کنند؛ میان‌بر به کشو اضافه کنند؛ ورودی‌های کشو یا تنظیمات را پنهان کنند؛ و دستور زبان STGX بیاورند.
- **مدل امن‌تر افزونه** — کد افزونه اجرا نمی‌شود. هنگام نصب مانیفست پیش‌نمایش می‌شود، اندازه بسته و قواعد مسیر بررسی می‌شوند و حذف فقط پوشه خود افزونه را پاک می‌کند.
- **اشتراک‌گذاری در شبکه محلی** — صفحه اشتراک ابتدا IPv4 اصلی Wi-Fi یا هات‌اسپات را انتخاب می‌کند و نشانی نمایش‌داده‌شده را با URL و کد QR هماهنگ نگه می‌دارد.
- **آرشیوها** — ساخت `.xz` تک‌فایل، رفع کرش استخراج `.tar.xz`، به‌روزرسانی zstd برای Androidهای جدید و صفحه‌های ۱۶ کیلوبایتی، مرور `.tbz2/.txz/.tzst/.tlz4` و اسکرول فهرست قالب‌ها.
- **اشتراک‌گذاری** — رمز برای صفحه وب، QR در مرکز و نشانی FTP در یک خط.
- **باز کردن با Strata** — برنامه‌های دیگر می‌توانند Strata را در انتخاب‌گر فایل خود ببینند و از انتخاب‌گر داخلی content URI دریافت کنند.
- **به‌روزرسانی** — صفحه تازه با تغییرات، ABI، checksum و پیوند مستقیم APK.
- **فایل‌های انتشار** — `SHA256SUMS.md` و پیوندهای مستقیم هر ABI.
- **اصلاحات** — برگه بسته افزونه پس از بارگذاری پیش‌نمایش باز می‌ماند، Markdown در Android 7/8 کار می‌کند، فرار منابع با ابزارهای ARM64 سازگار است، آخرین بخش آرشیو تقسیم‌شده پیش‌نمایش را باز می‌کند، وضعیت دسترسی Dhizuku مانند root روشن یا ردشده را نشان می‌دهد و Strata دیگر ارائه‌دهنده سیستمی DocumentsUI را ثبت نمی‌کند.

## یادداشت‌ها

- API قالب افزونه ۲ است؛ بسته‌های ساخته‌شده برای API ۱ منتشرنشده سازگار نیستند.
- به Android 7.0 (API 24) یا بالاتر نیاز دارد.

## انتخاب ABI

بستهٔ مناسب دستگاه خود را انتخاب کنید. اگر مطمئن نیستید، `arm64-v8a` (بیشتر گوشی‌های پس از ۲۰۱۷) یا `universal` را انتخاب کنید.

| ABI | مناسب برای | دانلود |
|---|---|---|
| `arm64-v8a` | بیشتر گوشی‌های مدرن | [دانلود](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-arm64-v8a.apk) |
| `armeabi-v7a` | گوشی‌های قدیمی ۳۲ بیتی | [دانلود](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-armeabi-v7a.apk) |
| `x86_64` | شبیه‌سازها و Chromebook | [دانلود](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-x86_64.apk) |
| `universal` | برای همهٔ ABIها، حجم بیشتر | [دانلود](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-universal.apk) |

همهٔ بسته‌ها با یک کلید امضا شده‌اند. دانلودها را با `SHA256SUMS.md` بررسی کنید.

## نسخهٔ legacy29

برخی دستگاه‌های Android 10 با نسخهٔ معمول release نمی‌توانند پوشه‌های عمومی را بخوانند، بنابراین نسخهٔ جداگانهٔ `legacy29` (targetSdk 29) ارائه می‌شود. ابتدا نسخهٔ معمول release را نصب کنید؛ تنها اگر آن نسخه نتوانست پوشه‌های عمومی را بخواند، `legacy29` را امتحان کنید. فایل‌هایی که به `-legacy29.apk` ختم می‌شوند نسخه‌های جایگزین هستند.

---

<a id="日本語"></a>

# Strata 2.0.0 — プラグインと仕上げ

Strata 2.0.0 はプラグインを主要機能にし、LAN 共有を改善しました。

## ハイライト

- **プラグインパッケージ（.strp）** — パッケージをタップしてプレビューし、インストールできます。マニフェストが独自の資格情報を持ち、公式または第三者として表示され、重複する資格情報は拒否されます。
- **宣言的なカスタマイズ** — 文字列、テーマ色、スプラッシュ、ファイルを開く処理を上書きし、ドロワーのショートカット追加、ドロワーや設定項目の非表示、STGX 文法の同梱ができます。
- **より安全なプラグイン模型** — プラグインのコードは実行しません。インストール前にマニフェストを表示し、パッケージサイズとパス規則を検査し、削除はプラグイン自身のディレクトリだけに限定します。
- **LAN 共有** — 共有画面はメインの Wi-Fi またはテザリングの IPv4 を優先し、表示アドレスを URL と QR コードに一致させます。
- **アーカイブ** — 単一ファイル `.xz` の作成、`.tar.xz` 展開クラッシュの修正、新しい Android と 16 KB ページ向けの zstd 更新、`.tbz2/.txz/.tzst/.tlz4` の閲覧、形式リストのスクロール。
- **共有** — ブラウザページのパスワード、QR コードを中央に、FTP アドレスを 1 行表示。
- **Strata で開く** — 他のアプリのファイル選択画面から Strata を選び、内蔵ピッカーが content URI を返します。
- **アップデート** — 変更履歴、ABI、チェックサム、APK 直リンクを備えた新しい更新ページ。
- **リリース資産** — `SHA256SUMS.md` と ABI 別の直リンク。
- **修正** — プラグインパッケージのシートがプレビュー読み込み後も展開されたままになり、Markdown は Android 7/8 で動作し、リソースのエスケープは ARM64 ビルドツールと互換になりました。分割アーカイブの最後の巻もプレビューを開けるようになり、Dhizuku のアクセス状態は root と同様にオンまたは拒否を表示し、Strata はシステムの DocumentsUI プロバイダーを登録しなくなりました。

## 注意

- プラグイン形式 API は 2 です。未公開の API 1 向けパッケージとは互換性がありません。
- Android 7.0（API 24）以上が必要です。

## ABI を選ぶ

端末に合ったビルドを選んでください。迷ったら `arm64-v8a`（2017 年以降のほとんどの端末）または `universal` を選んでください。

| ABI | 対象 | ダウンロード |
|---|---|---|
| `arm64-v8a` | ほとんどの最新端末 | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-arm64-v8a.apk) |
| `armeabi-v7a` | 古い 32 ビット端末 | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-armeabi-v7a.apk) |
| `x86_64` | エミュレーターと Chromebook | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-x86_64.apk) |
| `universal` | すべての ABI で動作、ファイルは大きめ | [ダウンロード](https://github.com/disbishxb/Strata/releases/download/{{TAG}}/Strata-v{{VERSION}}-universal.apk) |

すべて同じ署名鍵です。`SHA256SUMS.md` でダウンロードを検証できます。

## legacy29 ビルド

一部の Android 10 端末では、通常の release ビルドでパブリックディレクトリを読み取れないため、別途 `legacy29`（targetSdk 29）ビルドを用意しています。まず通常の release 版をインストールし、パブリックディレクトリを読み取れない場合にのみ `legacy29` を試してください。ファイル名が `-legacy29.apk` で終わるものが予備ビルドです。
