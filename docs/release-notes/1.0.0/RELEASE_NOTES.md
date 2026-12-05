> [English](#english) · [简体中文](#简体中文) · [Русский](#русский) · [فارسی](#فارسی) · [日本語](#日本語)


---

<a id="english"></a>

# Strata 1.0.0 — Community Fork

Strata is a free, open-source Android file manager for power users: dual-pane browsing, archives, APK and DEX tools, a code editor, network storage and an encrypted vault. No ads, no accounts, no tracking.

This community fork is based on upstream Strata 1.0.0 and adds the features below.

## Highlights

- **App controls** — browse installed apps with filters and sorting, then force-stop, disable/enable, hide/unhide or suspend/unsuspend them. Works through Root, Shizuku, Dhizuku, or a privileged system install; the backend is remembered per app.
- **Choose how APKs install** — use the system installer, Root, Shizuku, Dhizuku or a third-party installer. Enable several methods, order them by priority and fall back automatically. Split APKs are supported; APK details show minimum and target Android versions, and signing can use v3.
- **Restricted folders** — open `Android/data` and `Android/obb`, including Strata's own folders. Files can be opened, searched, shared, exported and installed by staging through the cache when direct access is unavailable.
- **Advanced search** — match names by Contains, Exact, Plain text, Glob or Regex, with content, type, size, date and hidden-file filters. Restricted folders are searchable too.
- **File-list export** — export folders, files and archives together with absolute or relative paths, recursive or one-level scans, encoding/BOM choice, optional archive contents and joined volume sets.
- **Safer file operations** — resolve rename conflicts by swapping names, deleting the target, or renaming the target to `.bak`; tap a `.bak` file to restore it; optionally keep a timestamped backup before saving text files.
- **Checksums and properties** — verify CRC32, MD5, SHA-1 and SHA-256 against a pasted value. Edit owner/group with searchable pickers, apply changes recursively and set modification time.
- **Archive volumes** — recognize `.zip.001` and `.7z.001` sets, create split archives by size or part count, stop treating ordinary `.001` files as archives, and keep split ZIPs read-only.
- **Sharing** — share local, Root and Shizuku paths over HTTP or FTP, including restricted folders when access allows. Browser mode shows a QR code and a 6-digit pairing code, can receive uploads, and supports HTTP Range/ETag.
- **Command runner** — run Termux commands with a chosen working directory, save favorites (name, command, auto-run), cancel runs, and hand interactive commands to Termux.
- **Markdown preview** — adjust text size, jump between headings from an outline, and handle external links, remote images and oversized files safely.
- **Custom syntax (STGX)** — import, export and delete TextMate grammars; manage built-in and external syntaxes; get icons and colors per extension.
- **Drawer storage and start folders** — stow rarely used drawer entries in a storage box, reorder them, and set separate start folders for the left and right panes.
- **In-app updates** — check GitHub Releases, compare versions, pick the APK for your ABI, download with progress and launch the installer.
- **Password memory** — optionally remember archive passwords per archive instead of reusing one password across different archives.
- **Japanese UI** — full Japanese translation; English, Simplified Chinese, Russian, Persian and Japanese are supported.

## Behavior changes

- Hidden files are shown by default.
- Root installation is now opt-in (off by default).
- Enabled install backends are tried in priority order; if none is available, Strata falls back to the system installer.

## Also improved

- Better text encoding detection (UTF-8, windows-1252, GB and others) with readable charset names.
- Icons for APK bundles and STGX syntax files.
- The support page shows fork wallet QR codes and can save them to the gallery.

## Requirements

- Android 7.0 (API 24) or newer.
- arm64-v8a, armeabi-v7a or x86_64.
- Dhizuku-based app control and installation require Android 8.0+ and a working Dhizuku setup.

## Installation

1. Download the APK for your device ABI from Releases.
2. If the upstream Strata build is installed, uninstall it first: this fork is signed with a different key. Back up your data before uninstalling.
3. Install and open.

### legacy29 build

Some Android 10 devices cannot read public directories with the regular release build, so a separate `legacy29` build (targetSdk 29) is provided. Install the regular release first; only try `legacy29` if the regular build cannot read public directories. The files ending in `-legacy29.apk` are the fallback builds.

## Links

- [All releases](https://github.com/disbishxb/Strata/releases)
- [Source code](https://github.com/disbishxb/Strata)
- [Report an issue](https://github.com/disbishxb/Strata/issues)
- Based on [upstream Strata](https://github.com/CluvexStudio/Strata) · AGPL-3.0


---

<a id="简体中文"></a>

# Strata 1.0.0 — 社区分支

Strata 是一款免费、开源的 Android 文件管理器，面向高级用户：并排双窗格、压缩包、APK 与 DEX 工具、代码编辑器、网络存储与加密保险箱。无广告、无账号、无追踪。

本社区分支基于上游 Strata 1.0.0，并加入以下功能。

## 主要新增

- **应用管控** — 浏览已安装应用并按条件筛选、排序，然后强制停止、停用/启用、隐藏/取消隐藏或挂起/取消挂起。支持 Root、Shizuku、Dhizuku，以及作为系统应用安装时的特权后端；每个应用会记住上次使用的后端。
- **自选 APK 安装方式** — 可用系统安装器、Root、Shizuku、Dhizuku 或第三方安装器。可同时启用多种方式、调整优先级并自动回退；支持拆分 APK。APK 详情显示最低与目标 Android 版本，签名支持 v3。
- **受限目录** — 可打开 `Android/data` 与 `Android/obb`，包括 Strata 自己的目录。无法直接读取时，文件会先经缓存中转，再进行打开、搜索、分享、导出和安装。
- **高级搜索** — 文件名支持包含、完全匹配、纯文本、通配符和正则，保留内容、类型、大小、日期与隐藏文件过滤；受限目录也能搜索。
- **文件表导出** — 可把文件夹、普通文件和归档放在同一张清单中导出；支持绝对/相对路径、递归或仅一级、编码/BOM、归档内容物以及串联完整分卷。
- **更安全的文件操作** — 重命名冲突时可交换文件名、删除目标，或把目标重命名为 `.bak`；点按 `.bak` 即可恢复；保存文本文件前可选保留带时间戳的备份。
- **校验值与属性** — 支持用粘贴的值核对 CRC32、MD5、SHA-1、SHA-256。属性面板可搜索用户/组、递归修改，并设置修改时间。
- **分卷压缩包** — 识别 `.zip.001`、`.7z.001` 等分卷；创建时可按大小或份数分卷；普通 `.001` 文件不再被误判为归档；分卷 ZIP 保持只读。
- **共享** — 通过 HTTP 或 FTP 共享本地、Root 与 Shizuku 路径；有权限时支持受限目录。浏览器模式显示二维码与 6 位配对码，可接收上传，并支持 HTTP Range/ETag。
- **命令运行器** — 在应用内运行 Termux 命令，可选择工作目录，保存收藏（名称、命令、自动执行），取消运行，并把交互式命令交给 Termux。
- **Markdown 预览** — 可调字号，用章节大纲在标题间跳转，并安全处理外部链接、远程图片和超大文件。
- **自定义语法（STGX）** — 导入、导出和删除 TextMate 语法；管理内置与外部语法；按扩展名显示图标和颜色。
- **侧栏收纳与起始目录** — 把不常用的侧栏入口收进收纳盒并排序；左右窗格可分别设置起始目录。
- **应用内更新** — 检查 GitHub Releases、比较版本、按 ABI 选择安装包、显示下载进度并调起安装。
- **密码记忆** — 可选按归档记住密码，避免不同归档复用同一个密码。
- **日语界面** — 完整日语翻译；现支持英语、简体中文、俄语、波斯语和日语。

## 行为变化

- 默认显示隐藏文件。
- Root 安装改为默认关闭，需要在设置中开启。
- 已启用的安装后端按优先级依次尝试；全部不可用时回退到系统安装器。

## 其他改进

- 更可靠的文本编码检测（UTF-8、windows-1252、GB 系列等），字符集名称更易读。
- APK Bundle 与 STGX 语法文件新增图标。
- 支持页新增分支维护者钱包二维码，并可保存到相册。

## 运行要求

- Android 7.0（API 24）或更高版本。
- arm64-v8a、armeabi-v7a 或 x86_64。
- Dhizuku 的应用管控与安装需要 Android 8.0+ 及可用的 Dhizuku 环境。

## 安装

1. 从 Releases 下载与设备 ABI 匹配的 APK。
2. 如果已安装上游 Strata，请先卸载：本分支使用不同签名。卸载前请备份数据。
3. 安装并打开。

### legacy29 版本

个别 Android 10 设备使用常规 release 版时无法读取公共目录，因此额外提供了 `legacy29`（targetSdk 29）构建。请先安装常规 release 版；只有在常规版无法读取公共目录时，再尝试 `legacy29`。文件名以 `-legacy29.apk` 结尾的是备用构建。

## 链接

- [全部版本](https://github.com/disbishxb/Strata/releases)
- [源码](https://github.com/disbishxb/Strata)
- [反馈问题](https://github.com/disbishxb/Strata/issues)
- 基于[上游 Strata](https://github.com/CluvexStudio/Strata) · AGPL-3.0


---

<a id="русский"></a>

# Strata 1.0.0 — Сборка сообщества

Strata — бесплатный файловый менеджер для Android с открытым исходным кодом, созданный для опытных пользователей: две панели, архивы, инструменты для APK и DEX, редактор кода, сетевые хранилища и зашифрованный сейф. Без рекламы, учётных записей и отслеживания.

Этот форк основан на исходной версии Strata 1.0.0 и добавляет перечисленные ниже возможности.

## Главное

- **Управление приложениями** — просматривайте установленные приложения с фильтрами и сортировкой, затем принудительно останавливайте, отключайте/включайте, скрывайте/показывайте или приостанавливайте/возобновляйте их. Работает через Root, Shizuku, Dhizuku или привилегированный системный бэкенд; выбранный бэкенд запоминается для каждого приложения.
- **Выбор способа установки APK** — системный установщик, Root, Shizuku, Dhizuku или сторонний установщик. Можно включить несколько способов, задать приоритет и автоматически переключаться при недоступности. Поддерживаются split-APK; в сведениях об APK показаны минимальная и целевая версии Android, подпись может использовать v3.
- **Ограниченные каталоги** — открывайте `Android/data` и `Android/obb`, включая собственные каталоги Strata. Если прямой доступ недоступен, файлы проходят через кэш для открытия, поиска, общего доступа, экспорта и установки.
- **Расширенный поиск** — имя по принципу «содержит», «точное совпадение», «обычный текст», шаблон или регулярное выражение; фильтры по содержимому, типу, размеру, дате и скрытым файлам. Ограниченные каталоги тоже доступны для поиска.
- **Экспорт списка файлов** — папки, файлы и архивы в одном списке; абсолютные или относительные пути, рекурсивный обход или только один уровень, выбор кодировки/BOM, содержимое архивов и объединение полных наборов томов.
- **Более безопасные файловые операции** — при конфликте имён можно обменять имена, удалить цель или переименовать её в `.bak`; нажмите на `.bak`, чтобы восстановить файл; перед сохранением текстовых файлов можно сохранять резервную копию с меткой времени.
- **Контрольные суммы и свойства** — проверка CRC32, MD5, SHA-1 и SHA-256 по вставленному значению. В свойствах можно искать владельца/группу, применять изменения рекурсивно и задавать время изменения.
- **Тома архивов** — распознавание наборов `.zip.001` и `.7z.001`, создание томов по размеру или количеству частей; обычные файлы `.001` больше не считаются архивами; разделённые ZIP доступны только для чтения.
- **Общий доступ** — обмен по HTTP или FTP для локальных путей, Root и Shizuku, включая ограниченные каталоги при наличии доступа. В режиме браузера показываются QR-код и 6-значный код сопряжения, можно принимать загрузки, поддерживаются HTTP Range и ETag.
- **Запуск команд** — команды Termux с выбором рабочего каталога, избранным (имя, команда, автозапуск), отменой и передачей интерактивных команд в Termux.
- **Предпросмотр Markdown** — размер текста, переход по заголовкам из оглавления, безопасная обработка внешних ссылок, удалённых изображений и слишком больших файлов.
- **Своя подсветка (STGX)** — импорт, экспорт и удаление грамматик TextMate; встроенные и внешние грамматики; значки и цвета для расширений.
- **Ящик и стартовые папки** — редко используемые разделы бокового меню можно убрать в ящик и упорядочить; для левой и правой панелей задаются отдельные стартовые папки.
- **Обновление из приложения** — проверка GitHub Releases, сравнение версий, выбор APK под ABI, загрузка с прогрессом и запуск установщика.
- **Запоминание паролей** — пароль можно запомнить отдельно для каждого архива, не используя один пароль для всех.
- **Японский интерфейс** — полный японский перевод; поддерживаются английский, упрощённый китайский, русский, персидский и японский.

## Изменения поведения

- Скрытые файлы теперь показываются по умолчанию.
- Установка через Root по умолчанию выключена; её нужно включить в настройках.
- Включённые способы установки пробуются по приоритету; если ни один не доступен, используется системный установщик.

## Также улучшено

- Более надёжное определение кодировки текста (UTF-8, windows-1252, GB и другие) и понятные названия кодировок.
- Значки для APK-наборов и файлов синтаксиса STGX.
- На странице поддержки появились QR-коды кошельков форка с возможностью сохранить их в галерею.

## Требования

- Android 7.0 (API 24) или новее.
- arm64-v8a, armeabi-v7a или x86_64.
- Для управления приложениями и установки через Dhizuku требуются Android 8.0+ и настроенный Dhizuku.

## Установка

1. Скачайте APK для ABI вашего устройства на странице Releases.
2. Если установлена исходная версия Strata, сначала удалите её: у этого форка другая подпись. Перед удалением сделайте резервную копию данных.
3. Установите и откройте приложение.

### Сборка legacy29

Некоторые устройства на Android 10 не могут читать общие каталоги с обычной release-сборкой, поэтому для них предусмотрена отдельная сборка `legacy29` (targetSdk 29). Сначала установите обычную release-сборку; используйте `legacy29`, только если она не может читать общие каталоги. Файлы с суффиксом `-legacy29.apk` — резервные сборки.

## Ссылки

- [Все релизы](https://github.com/disbishxb/Strata/releases)
- [Исходный код](https://github.com/disbishxb/Strata)
- [Сообщить о проблеме](https://github.com/disbishxb/Strata/issues)
- На основе [Strata](https://github.com/CluvexStudio/Strata) · AGPL-3.0


---

<a id="فارسی"></a>

# Strata 1.0.0 — فورک جامعه

Strata یک مدیر فایل رایگان و متن‌باز برای اندروید است که برای کاربران حرفه‌ای ساخته شده: دو پنجرهٔ کنار هم، آرشیوها، ابزارهای APK و DEX، ویرایشگر کد، فضای ذخیره‌سازی شبکه و گاوصندوق رمزگذاری‌شده. بدون تبلیغات، حساب کاربری یا ردیابی.

این فورک بر پایهٔ نسخهٔ اصلی Strata 1.0.0 ساخته شده است و موارد زیر را اضافه می‌کند.

## نکات اصلی

- **کنترل برنامه‌ها** — برنامه‌های نصب‌شده را با فیلتر و مرتب‌سازی ببینید، سپس آن‌ها را به‌اجبار متوقف، غیرفعال/فعال، پنهان/نمایان یا معلق/از تعلیق خارج کنید. این کار با Root، Shizuku، Dhizuku یا بک‌اند ممتاز سیستم انجام می‌شود و بک‌اند برای هر برنامه ذخیره می‌شود.
- **انتخاب روش نصب APK** — نصب با نصب‌کنندهٔ سیستم، Root، Shizuku، Dhizuku یا نصب‌کنندهٔ شخص ثالث. چند روش را فعال کنید، اولویت بدهید و در صورت نیاز به‌طور خودکار جایگزین شوید. APKهای تفکیک‌شده پشتیبانی می‌شوند؛ جزئیات APK حداقل و هدف نسخهٔ اندروید را نشان می‌دهد و امضا می‌تواند از v3 استفاده کند.
- **پوشه‌های محدود** — `Android/data` و `Android/obb` از جمله پوشه‌های خود Strata باز می‌شوند. اگر دسترسی مستقیم نباشد، فایل‌ها برای باز کردن، جستجو، اشتراک‌گذاری، خروجی و نصب از حافظهٔ موقت عبور می‌کنند.
- **جستجوی پیشرفته** — تطبیق نام با «شامل»، «تطابق کامل»، «متن ساده»، الگوی عام یا عبارت منظم، همراه با فیلتر محتوا، نوع، اندازه، تاریخ و فایل‌های پنهان. پوشه‌های محدود هم قابل جستجو هستند.
- **خروجی فهرست فایل‌ها** — پوشه‌ها، فایل‌ها و آرشیوها را در یک فهرست خروجی بگیرید؛ مسیر مطلق یا نسبی، بازگشتی یا فقط یک سطح، انتخاب کدگذاری/BOM، محتوای آرشیو و ادغام مجموعهٔ کامل جلدها.
- **عملیات امن‌تر روی فایل** — در تعارض نام می‌توانید نام‌ها را جابه‌جا کنید، مقصد را حذف کنید یا مقصد را به `.bak` تغییر نام دهید؛ با ضربه روی `.bak` فایل بازیابی می‌شود؛ پیش از ذخیرهٔ فایل متنی می‌توان نسخهٔ پشتیبان زمان‌دار نگه داشت.
- **چک‌سام و ویژگی‌ها** — بررسی CRC32، MD5، SHA-1 و SHA-256 با مقدار جای‌گذاری‌شده. در ویژگی‌ها می‌توان مالک/گروه را با جستجو انتخاب کرد، تغییرات را بازگشتی اعمال کرد و زمان تغییر را تنظیم کرد.
- **جلدهای آرشیو** — تشخیص مجموعه‌های `.zip.001` و `.7z.001`، ساخت آرشیو تقسیم‌شده بر اساس اندازه یا تعداد بخش‌ها؛ فایل‌های عادی `.001` دیگر آرشیو شمرده نمی‌شوند و ZIP تقسیم‌شده فقط خواندنی است.
- **اشتراک‌گذاری** — اشتراک مسیرهای محلی، Root و Shizuku با HTTP یا FTP، از جمله پوشه‌های محدود در صورت وجود دسترسی. حالت مرورگر کد QR و کد جفت‌سازی ۶ رقمی نشان می‌دهد، می‌تواند آپلود بگیرد و از HTTP Range و ETag پشتیبانی می‌کند.
- **اجرای فرمان** — اجرای فرمان‌های Termux با انتخاب دایرکتوری کاری، ذخیرهٔ موارد دلخواه (نام، فرمان، اجرای خودکار)، لغو اجرا و سپردن فرمان‌های تعاملی به Termux.
- **پیش‌نمایش Markdown** — تنظیم اندازهٔ متن، پرش میان عنوان‌ها از فهرست، و مدیریت ایمن پیوندهای خارجی، تصاویر راه دور و فایل‌های بسیار بزرگ.
- **نحو سفارشی (STGX)** — ورود، خروج و حذف گرامرهای TextMate؛ مدیریت گرامرهای داخلی و خارجی؛ نماد و رنگ برای هر پسوند.
- **جعبهٔ کشو و پوشهٔ شروع** — بخش‌های کم‌استفادهٔ کشو را در جعبهٔ ذخیره بگذارید و مرتب کنید؛ برای پنجرهٔ چپ و راست پوشهٔ شروع جداگانه تعیین کنید.
- **به‌روزرسانی درون‌برنامه** — بررسی GitHub Releases، مقایسهٔ نسخه، انتخاب APK مناسب ABI، دانلود با پیشرفت و اجرای نصب‌کننده.
- **حافظهٔ رمز** — می‌توان رمز هر آرشیو را جداگانه به خاطر سپرد تا یک رمز برای همهٔ آرشیوها استفاده نشود.
- **رابط ژاپنی** — ترجمهٔ کامل ژاپنی؛ انگلیسی، چینی ساده‌شده، روسی، فارسی و ژاپنی پشتیبانی می‌شوند.

## تغییرات رفتار

- فایل‌های پنهان به‌طور پیش‌فرض نمایش داده می‌شوند.
- نصب با Root به‌طور پیش‌فرض خاموش است و باید در تنظیمات روشن شود.
- روش‌های فعال نصب به ترتیب اولویت امتحان می‌شوند؛ اگر هیچ‌کدام در دسترس نباشد، نصب‌کنندهٔ سیستم استفاده می‌شود.

## بهبودهای دیگر

- تشخیص بهتر کدگذاری متن (UTF-8، windows-1252، GB و دیگران) با نام‌های خواناتر.
- نماد برای بسته‌های APK و فایل‌های نحو STGX.
- صفحهٔ پشتیبانی حالا کد QR کیف پول‌های فورک را نشان می‌دهد و می‌توان آن را در گالری ذخیره کرد.

## نیازمندی‌ها

- Android 7.0 (API 24) یا بالاتر.
- arm64-v8a، armeabi-v7a یا x86_64.
- کنترل برنامه‌ها و نصب با Dhizuku به Android 8.0+ و راه‌اندازی Dhizuku نیاز دارد.

## نصب

۱. APK متناسب با ABI دستگاه خود را از Releases دانلود کنید.
۲. اگر نسخهٔ اصلی Strata نصب است، ابتدا آن را حذف نصب کنید: امضای این فورک متفاوت است. پیش از حذف نصب از داده‌ها پشتیبان بگیرید.
۳. نصب کنید و برنامه را باز کنید.

### نسخهٔ legacy29

برخی دستگاه‌های Android 10 با نسخهٔ معمولی release نمی‌توانند پوشه‌های عمومی را بخوانند؛ به همین دلیل یک ساخت جداگانهٔ `legacy29` (targetSdk 29) ارائه شده است. ابتدا نسخهٔ معمولی release را نصب کنید؛ فقط اگر نتوانست پوشه‌های عمومی را بخواند، `legacy29` را امتحان کنید. فایل‌هایی که به `-legacy29.apk` ختم می‌شوند، ساخت‌های جایگزین هستند.

## پیوندها

- [همهٔ نسخه‌ها](https://github.com/disbishxb/Strata/releases)
- [کد منبع](https://github.com/disbishxb/Strata)
- [گزارش مشکل](https://github.com/disbishxb/Strata/issues)
- بر پایهٔ [Strata اصلی](https://github.com/CluvexStudio/Strata) · AGPL-3.0


---

<a id="日本語"></a>

# Strata 1.0.0 — コミュニティフォーク

Strata は無料・オープンソースの Android ファイルマネージャーです。並列 2 ペイン、アーカイブ、APK / DEX ツール、コードエディター、ネットワークストレージ、暗号化保管庫を備え、広告・アカウント・トラッキングはありません。

このコミュニティフォークは上流の Strata 1.0.0 を基に、以下の機能を追加しています。

## 主な新機能

- **アプリ管理** — インストール済みアプリをフィルターと並べ替えで一覧表示し、強制停止・無効化/有効化・非表示/表示・一時停止/再開ができます。Root、Shizuku、Dhizuku、または特権システムバックエンドに対応し、バックエンドはアプリごとに記憶されます。
- **APK のインストール方法を選択** — システムインストーラー、Root、Shizuku、Dhizuku、サードパーティ製インストーラーを使用できます。複数の方法を有効にして優先順位を設定し、利用できない場合は自動で切り替えます。分割 APK にも対応し、APK の詳細には最小/ターゲット Android バージョンを表示、署名は v3 に対応します。
- **制限ディレクトリ** — `Android/data` と `Android/obb`（Strata 自身のフォルダーを含む）を開けます。直接アクセスできない場合は、キャッシュを経由して開く・検索・共有・書き出し・インストールができます。
- **高度な検索** — 名前を「含む」「完全一致」「プレーンテキスト」「ワイルドカード」「正規表現」で照合し、内容・種類・サイズ・日付・隠しファイルで絞り込めます。制限ディレクトリも検索できます。
- **ファイル一覧の書き出し** — フォルダー・ファイル・アーカイブを 1 つの一覧として書き出せます。絶対/相対パス、再帰または 1 階層、文字コード/BOM、アーカイブ内容、分割セットの結合に対応します。
- **より安全なファイル操作** — 名前衝突時は名前の交換、対象の削除、対象を `.bak` にリネームから選べます。`.bak` をタップすると復元でき、テキストファイル保存前にタイムスタンプ付きバックアップを残すこともできます。
- **チェックサムとプロパティ** — 貼り付けた値と CRC32、MD5、SHA-1、SHA-256 を照合できます。プロパティでは所有者/グループを検索して選択でき、再帰適用と更新日時の編集ができます。
- **アーカイブの分割ボリューム** — `.zip.001` や `.7z.001` のセットを認識し、サイズまたは個数で分割アーカイブを作成できます。通常の `.001` ファイルはアーカイブ扱いせず、分割 ZIP は読み取り専用になります。
- **共有** — ローカル、Root、Shizuku のパスを HTTP または FTP で共有でき、アクセス可能な場合は制限ディレクトリにも対応します。ブラウザーモードでは QR コードと 6 桁のペアリングコードを表示し、アップロードの受け取り、HTTP Range / ETag に対応します。
- **コマンドランナー** — Termux コマンドを作業ディレクトリ指定で実行し、お気に入り（名前・コマンド・自動実行）を保存、実行をキャンセル、対話コマンドを Termux に渡せます。
- **Markdown プレビュー** — 文字サイズの変更、見出し一覧からのジャンプ、外部リンク・リモート画像・大きすぎるファイルの安全な処理に対応します。
- **カスタム構文（STGX）** — TextMate 文法のインポート・エクスポート・削除、内蔵/外部文法の管理、拡張子ごとのアイコンと色に対応します。
- **ドロワー収納と開始フォルダー** — 使用頻度の低いドロワー項目を収納ボックスにしまって並べ替え、左右のペインに別々の開始フォルダーを設定できます。
- **アプリ内更新** — GitHub Releases の確認、バージョン比較、ABI に合う APK の選択、進捗付きダウンロード、インストーラーの起動に対応します。
- **パスワード記憶** — アーカイブごとにパスワードを個別に記憶でき、別のアーカイブで同じパスワードを使い回しません。
- **日本語 UI** — 完全な日本語翻訳を追加しました。英語、簡体字中国語、ロシア語、ペルシア語、日本語に対応します。

## 動作の変更

- 隠しファイルを既定で表示します。
- Root によるインストールは既定でオフになり、設定で有効化する必要があります。
- 有効なインストール方法を優先順位順に試し、どれも使えない場合はシステムインストーラーに切り替えます。

## その他の改善

- テキストの文字コード検出を改善（UTF-8、windows-1252、GB 系など）。文字コード名も読みやすくしました。
- APK バンドルと STGX 構文ファイルのアイコンを追加。
- サポートページにフォークのウォレット QR コードを追加し、ギャラリーへ保存できるようにしました。

## 動作要件

- Android 7.0（API 24）以上。
- arm64-v8a、armeabi-v7a、x86_64。
- Dhizuku によるアプリ管理とインストールには Android 8.0 以上と Dhizuku の設定が必要です。

## インストール

1. Releases から端末の ABI に合う APK をダウンロードします。
2. 上流の Strata がインストールされている場合は先にアンインストールしてください。このフォークは署名が異なります。アンインストール前にデータをバックアップしてください。
3. インストールして起動します。

### legacy29 ビルド

一部の Android 10 端末では、通常の release ビルドでパブリックディレクトリを読み取れないため、別途 `legacy29`（targetSdk 29）ビルドを用意しています。まず通常の release 版をインストールし、パブリックディレクトリを読み取れない場合にのみ `legacy29` を試してください。ファイル名が `-legacy29.apk` で終わるものが予備ビルドです。

## リンク

- [すべてのリリース](https://github.com/disbishxb/Strata/releases)
- [ソースコード](https://github.com/disbishxb/Strata)
- [問題を報告](https://github.com/disbishxb/Strata/issues)
- [上流の Strata](https://github.com/CluvexStudio/Strata) を基にしています · AGPL-3.0
