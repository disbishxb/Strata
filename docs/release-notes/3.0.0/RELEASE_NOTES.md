> [English](#English) · [简体中文](#简体中文) · [Русский](#Русский) · [فارسی](#فارسی) · [日本語](#日本語)

---

<a id="English"></a>

# Strata 3.0.0

Strata is a free, open-source Android file manager for power users: multi-pane browsing, archives, APK and DEX tools, a code editor, network storage and an encrypted vault. No ads, no accounts, no tracking.

## New features

- File transfer: the Wi-Fi sharing page now keeps transfers alive when you leave the quick transfer screen. An ongoing notification, a new task-sidebar entry and a floating window (requesting the display-over-other-apps permission when needed) let you keep sending or receiving while doing something else. The receive folder has a Restore default action, device names can be customised, and the selection menu keeps the built-in and system pickers for files, photos, videos, audio, installed apps, text/clipboard and packaged folders.
- Device name: a custom device name is used by file transfer so other devices see the name you choose instead of the hardware model.
- Contributor section redesign: Settings → About keeps the rounded shell and contributor count, while the inside becomes a honeycomb avatar wall with a soft glow, recenter and fullscreen buttons and a focus pill for the centered contributor. The contributor details dialog keeps its content and matches the new card style.
- The text editor item in the main overflow menu is now text-only, without an icon.
- All READMEs were refreshed: a compact one-line language switcher at the top, the file transfer feature in the list, and links to release notes and architecture docs.
- Tapping a contributor avatar while the honeycomb wall is zoomed in or in fullscreen no longer exits fullscreen or resets the zoom; the details dialog opens over the current view.

## Notes

- File transfer sends content in plaintext between Strata devices on the same trusted local network, without going through the internet.
- The file transfer experience was inspired by LocalSend (Apache-2.0).
- The contributor section's visuals were inspired by BiliPai.

## Acknowledgements

Thanks to [LocalSend](https://localsend.org/) (Apache-2.0) for inspiring file transfer, and to [BiliPai](https://github.com/jay3-yy/BiliPai) for inspiring the contributor section redesign.

## Requirements

- Android 7.0 (API 24) or newer.
- arm64-v8a, armeabi-v7a or x86_64; the FFmpeg tools support arm64-v8a and x86_64 only.

---

<a id="简体中文"></a>

# Strata 3.0.0

Strata 是一款免费开源的 Android 文件管理器，面向高级用户：多窗格浏览、压缩包、APK 与 DEX 工具、代码编辑器、网络存储和加密保险箱。无广告、无账号、无追踪。

## 新功能

- 文件快传：离开快传页面后，进行中的传输不再被关闭。持续通知、新的任务侧边栏入口与悬浮小窗（缺少悬浮窗权限时会申请）让你可以一边传输一边做别的事。接收目录新增“恢复默认”操作，设备名可自定义；选择菜单继续提供内置与系统选择器，支持文件、图片、视频、音频、已安装应用、文本/剪贴板与打包文件夹。
- 设备名：自定义设备名用于文件快传，其他设备看到的是你设置的名称而非硬件型号。
- 贡献者版块改版：设置 → 关于 中的贡献者版块保留圆角矩形外壳与数量显示，内部改为带柔和光晕、回到中心与全屏按钮、中央贡献者信息条的蜂窝头像墙；贡献者详情弹窗保留原有内容，整体风格与新版卡片一致。
- 主界面右上角三点菜单里的文本编辑器入口只保留文字，不再显示图标。
- 多语言 README 全面优化：语言选择改为顶部紧凑的一行，补充文件快传功能说明、发行说明与架构文档入口。
- 贡献者蜂窝墙在放大或全屏状态下点击头像时不再退出全屏或重置缩放，详情弹窗直接在当前视图上打开。

## 说明

- 文件快传在同一可信本地网络的 Strata 设备之间以明文传输，不经过互联网。
- 文件快传体验受 LocalSend（Apache-2.0）启发。
- 贡献者版块视觉受 BiliPai 启发。

## 致谢

感谢 [LocalSend](https://localsend.org/)（Apache-2.0）为文件快传带来灵感，感谢 [BiliPai](https://github.com/jay3-yy/BiliPai) 为贡献者版块改版带来灵感。

## 系统要求

- Android 7.0（API 24）或更高版本。
- arm64-v8a、armeabi-v7a 或 x86_64；FFmpeg 工具仅支持 arm64-v8a 与 x86_64。

---

<a id="Русский"></a>

# Strata 3.0.0

Strata — бесплатный файловый менеджер для Android с открытым исходным кодом для продвинутых пользователей: несколько панелей, архивы, инструменты APK и DEX, редактор кода, сетевые хранилища и зашифрованный сейф. Без рекламы, аккаунтов и отслеживания.

## Новые возможности

- Передача файлов: передача теперь продолжается после выхода с экрана быстрой передачи. Постоянное уведомление, новая запись в боковой панели задач и плавающее окно (с запросом разрешения на показ поверх других приложений) позволяют продолжать отправку или приём, занимаясь другими делами. В папке приёма появилось действие «По умолчанию», имя устройства можно изменить, а меню выбора по-прежнему предлагает встроенный и системный выбор файлов, фото, видео, аудио, установленных приложений, текста/буфера обмена и упакованных папок.
- Имя устройства: пользовательское имя используется в передаче файлов, поэтому другие устройства видят выбранное имя вместо модели.
- Раздел участников переработан: в разделе «Настройки → О программе» сохранены скруглённая оболочка и число участников, а внутри — сотовая стена аватаров с мягким свечением, кнопками возврата к центру и полноэкранного режима и строкой фокуса для центрального участника. Переработан диалог сведений об участнике.
- Пункт текстового редактора в главном меню «Дополнительно» теперь только текстовый, без значка.
- Все README обновлены: компактный переключатель языков в одной строке и описание передачи файлов.
- Нажатие на аватар участника в увеличенной или полноэкранной стенной сетке больше не закрывает полноэкранный режим и не сбрасывает масштаб.

## Примечания

- Передача файлов идёт в открытом виде между устройствами Strata в одной доверенной локальной сети без выхода в интернет.
- Передача файлов вдохновлена LocalSend (Apache-2.0).
- Визуальный стиль раздела участников вдохновлён BiliPai.

## Благодарности

Спасибо [LocalSend](https://localsend.org/) (Apache-2.0) за вдохновение для передачи файлов и [BiliPai](https://github.com/jay3-yy/BiliPai) за вдохновение для раздела участников.

## Требования

- Android 7.0 (API 24) или новее.
- arm64-v8a, armeabi-v7a или x86_64; инструменты FFmpeg поддерживают только arm64-v8a и x86_64.

---

<a id="فارسی"></a>

# Strata 3.0.0

Strata یک مدیر فایل رایگان و متن‌باز برای اندروید است: چند پنل، آرشیوها، ابزارهای APK و DEX، ویرایشگر کد، فضای ذخیره‌سازی شبکه‌ای و گاوصندوق رمزنگاری‌شده. بدون تبلیغات، حساب یا ردیابی.

## امکانات جدید

- انتقال فایل: با خروج از صفحهٔ انتقال سریع، انتقال در حال انجام بسته نمی‌شود. اعلان دائمی، ورودی تازه در نوار کناری وظایف و پنجرهٔ شناور (با درخواست مجوز نمایش روی برنامه‌های دیگر در صورت نیاز) امکان ادامهٔ ارسال یا دریافت را در حین کارهای دیگر می‌دهند. پوشهٔ دریافت گزینهٔ «بازگشت به پیش‌فرض» دارد، نام دستگاه قابل تغییر است و منوی انتخاب همچنان انتخابگر داخلی و سیستمی برای فایل، عکس، ویدیو، صدا، برنامه‌ها، متن/کلیپ‌بورد و پوشه‌های بسته‌بندی‌شده دارد.
- نام دستگاه: نام دلخواه دستگاه در انتقال فایل استفاده می‌شود تا دستگاه‌های دیگر نام انتخاب‌شده را ببینند.
- بخش مشارکت‌کنندگان بازطراحی شد: بخش «تنظیمات → درباره» پوستهٔ گرد و شمار مشارکت‌کنندگان را حفظ می‌کند و درون آن دیوار شش‌گوش آواتارها با درخشش نرم، دکمه‌های بازگشت به مرکز و تمام‌صفحه و نوار تمرکز برای مشارکت‌کنندهٔ مرکزی قرار دارد. پنجرهٔ جزئیات نیز بازطراحی شده است.
- گزینهٔ ویرایشگر متن در منوی بیشتر فقط متنی است و نماد ندارد.
- همهٔ READMEها به‌روزرسانی شدند: انتخابگر فشردهٔ زبان در یک خط و توضیح انتقال فایل.
- ضربه زدن روی تصویر مشارکت‌کننده در حالت بزرگ‌نمایی‌شده یا تمام‌صفحه دیگر از حالت تمام‌صفحه خارج نمی‌شود و بزرگ‌نمایی را بازنشانی نمی‌کند.

## نکته‌ها

- انتقال فایل بین دستگاه‌های Strata در شبکهٔ محلی مورد اعتماد و بدون اینترنت، به‌صورت متن روشن است.
- تجربهٔ انتقال فایل از LocalSend (Apache-2.0) الهام گرفته شده است.
- ظاهر بخش مشارکت‌کنندگان از BiliPai الهام گرفته شده است.

## تشکر

سپاس از [LocalSend](https://localsend.org/) (Apache-2.0) برای الهام انتقال فایل و [BiliPai](https://github.com/jay3-yy/BiliPai) برای الهام بخش مشارکت‌کنندگان.

## نیازمندی‌ها

- Android 7.0 (API 24) یا جدیدتر.
- arm64-v8a، armeabi-v7a یا x86_64؛ ابزارهای FFmpeg فقط از arm64-v8a و x86_64 پشتیبانی می‌کنند.

---

<a id="日本語"></a>

# Strata 3.0.0

Strata は、パワーユーザー向けの無料オープンソース Android ファイルマネージャーです。複数ペイン、アーカイブ、APK と DEX ツール、コードエディタ、ネットワークストレージ、暗号化保管庫を備えます。広告なし、アカウントなし、トラッキングなし。

## 新機能

- ファイル転送: クイック転送画面を離れても進行中の転送を続けます。継続通知、新しいタスクサイドバーの項目、フローティングウィンドウ（必要に応じて他のアプリの上に表示する権限を要求）により、別の作業をしながら送受信を続けられます。受信フォルダーに「初期設定に戻す」を追加し、端末名を変更可能にしました。選択メニューでは内蔵・システムの選択画面でファイル、写真、動画、音声、インストール済みアプリ、テキスト/クリップボード、まとめたフォルダーを選べます。
- 端末名: カスタム端末名をファイル転送で使用し、他の端末にはハードウェアのモデル名ではなく選んだ名前が表示されます。
- 貢献者セクションを改訂: 設定 → このアプリについて の丸い枠と人数を維持し、内部は柔らかな光、中央へ戻る・全画面のボタン、中央の貢献者情報バーを備えた蜂の巣状のアバターウォールになりました。貢献者の詳細ダイアログも新しいカード調に揃えました。
- メインのその他メニューにあるテキストエディタ項目は、アイコンなしのテキストのみになりました。
- すべての README を更新し、最上部のコンパクトな言語切り替えとファイル転送の説明を追加しました。
- 拡大または全画面表示の状態で貢献者のアバターをタップしても、全画面表示が終了したり拡大率がリセットされたりしなくなりました。

## 注意

- ファイル転送は同じ信頼できるローカルネットワーク上の Strata 端末間で、インターネットを経由せず平文で行われます。
- ファイル転送は LocalSend（Apache-2.0）に着想を得ています。
- 貢献者セクションの外観は BiliPai に着想を得ています。

## 謝辞

ファイル転送の着想を与えてくれた [LocalSend](https://localsend.org/)（Apache-2.0）、貢献者セクションの改訂の着想を与えてくれた [BiliPai](https://github.com/jay3-yy/BiliPai) に感謝します。

## 動作要件

- Android 7.0（API 24）以降。
- arm64-v8a、armeabi-v7a、x86_64。FFmpeg ツールは arm64-v8a と x86_64 のみ対応します。

---
