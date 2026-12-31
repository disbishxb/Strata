> [English](#English) · [简体中文](#简体中文) · [Русский](#Русский) · [فارسی](#فارسی) · [日本語](#日本語)

---

<a id="English"></a>

# Strata 2.2.1

Strata is a free, open-source Android file manager for power users: multi-pane browsing, archives, APK and DEX tools, a code editor, network storage and an encrypted vault. No ads, no accounts, no tracking.

## New features

- Code plugins can use Strata's built-in file picker through the new `pick` host APIs, with single-file, multi-file, directory and save modes.
- Code plugins can register background tasks on Strata's task board (progress, cancellation, hiding to the task panel and task notifications) and check or request the notification permission through the host; plugin API version is now 4.

## Improvements

- Plugin menu entries close the drawer before opening plugin pages, and drawer swipe gestures remain available on plugin pages so the sidebar no longer covers the plugin UI.
- The build workflow is triggered only by pushes, and experimental Gradle project-option warnings are suppressed.

## Requirements

- Android 7.0 (API 24) or newer.
- arm64-v8a, armeabi-v7a or x86_64; the FFmpeg tools support arm64-v8a and x86_64 only.


---

<a id="简体中文"></a>

# Strata 2.2.1

Strata 是一款免费、开源的 Android 文件管理器，面向高级用户：多窗格浏览、压缩包、APK 与 DEX 工具、代码编辑器、网络存储与加密保险箱。无广告、无账号、无追踪。

## 新功能

- 代码插件可通过新的宿主 `pick` 系列接口使用 Strata 内置文件选取器，支持单选、多选、目录与保存模式。
- 代码插件可在 Strata 任务板注册后台任务（进度、取消、隐藏到任务面板与任务通知），并可通过宿主检查与请求通知权限；插件 API 版本升至 4。

## 改进

- 插件菜单项在打开插件页面前先关闭抽屉；插件管理页与插件界面仍可使用抽屉滑动手势，侧边栏不再遮挡插件界面。
- 构建工作流仅由 push 触发，并消除了实验性 Gradle 项目选项警告。

## 运行要求

- Android 7.0（API 24）或更高版本。
- arm64-v8a、armeabi-v7a 或 x86_64；FFmpeg 工具仅支持 arm64-v8a 与 x86_64。


---

<a id="Русский"></a>

# Strata 2.2.1

Strata — бесплатный файловый менеджер с открытым исходным кодом для Android: несколько панелей, архивы, инструменты APK и DEX, редактор кода, сетевое хранилище и шифрованное хранилище. Без рекламы, аккаунтов и слежки.

## Новое

- Кодовые плагины могут использовать встроенный выбор файлов Strata через новые API хоста `pick`: один файл, несколько файлов, каталог и сохранение.
- Кодовые плагины могут регистрировать фоновые задачи в списке задач Strata (прогресс, отмена, скрытие в панель задач и уведомления) и проверять или запрашивать разрешение на уведомления через хост; версия API плагинов — 4.

## Улучшения

- Пункты меню плагинов закрывают ящик перед открытием страниц плагинов, а свайп-жест ящика остаётся доступным на страницах плагинов, поэтому ящик больше не перекрывает интерфейс плагина.
- Рабочий процесс сборки запускается только по push, предупреждения об экспериментальных опциях Gradle устранены.

## Требования

- Android 7.0 (API 24) или новее.
- arm64-v8a, armeabi-v7a или x86_64; инструменты FFmpeg поддерживают только arm64-v8a и x86_64.


---

<a id="فارسی"></a>

# Strata 2.2.1

Strata یک مدیر فایل رایگان و متن‌باز برای اندروید است: مرور چندپنجره‌ای، آرشیوها، ابزارهای APK و DEX، ویرایشگر کد، ذخیره‌سازی شبکه و گاوصندوق رمزگذاری‌شده. بدون تبلیغات، حساب یا ردیابی.

## ویژگی‌های جدید

- افزونه‌های کدی می‌توانند از انتخابگر فایل داخلی Strata از طریق APIهای جدید میزبان `pick` (فایل تکی، چندفایلی، پوشه و ذخیره) استفاده کنند.
- افزونه‌های کدی می‌توانند وظایف پس‌زمینه را در فهرست وظایف Strata ثبت کنند (پیشرفت، لغو، پنهان‌کردن در پنل وظایف و اعلان‌ها) و مجوز اعلان را از طریق میزبان بررسی و درخواست کنند؛ نسخهٔ API افزونه‌ها اکنون 4 است.

## بهبودها

- گزینه‌های منوی افزونه‌ها پیش از باز کردن صفحه‌های افزونه کشوی کناری را می‌بندند و کشیدن کشو در صفحه‌های افزونه فعال می‌ماند، بنابراین کشو دیگر رابط افزونه را نمی‌پوشاند.
- جریان کاری ساخت فقط با push اجرا می‌شود و هشدارهای گزینه‌های آزمایشی Gradle برطرف شده است.

## نیازمندی‌ها

- Android 7.0 (API 24) یا جدیدتر.
- arm64-v8a، armeabi-v7a یا x86_64؛ ابزارهای FFmpeg فقط از arm64-v8a و x86_64 پشتیبانی می‌کنند.


---

<a id="日本語"></a>

# Strata 2.2.1

Strata は無料のオープンソース Android ファイルマネージャーです。マルチペイン、アーカイブ、APK・DEX ツール、コードエディター、ネットワークストレージ、暗号化 Vault を備えています。広告・アカウント・追跡はありません。

## 新機能

- コードプラグインは新しいホスト API `pick` 系で Strata の内蔵ファイル選択ツールを利用できます（単一ファイル、複数ファイル、ディレクトリ、保存）。
- コードプラグインは Strata のタスクボードにバックグラウンドタスクを登録し（進捗、キャンセル、タスクパネルへの非表示、タスク通知）、通知権限をホスト経由で確認・要求できます。プラグイン API バージョンは 4 になりました。

## 改善

- プラグインメニュー項目はプラグインページを開く前にドロワーを閉じ、プラグインページでもドロワーのスワイプ操作が使えるため、ドロワーがプラグイン UI を覆わなくなりました。
- ビルドワークフローは push でのみ起動し、Gradle の試験的なプロジェクトオプション警告を解消しました。

## 動作要件

- Android 7.0（API 24）以上。
- arm64-v8a、armeabi-v7a、x86_64。FFmpeg ツールは arm64-v8a と x86_64 のみ対応。


---
