# Strata 1.0.0 社区分支 — 对照上游的完整变更总结

基线：上游 [CluvexStudio/Strata](https://github.com/CluvexStudio/Strata) 标签 `v1.0.0`（提交 `07d9974`）。
对比对象：最终工作副本。整棵 `app/src/main` 已与构建副本逐文件比对：573 个文件哈希一致，构建副本仅多一个主副本已删除的旧 `MarkdownTableFallback.kt`。
说明：本文只看最终代码差异，不采用会话过程记录，也不依赖 `docs/routing` 的旧描述。

## 0. 规模

- 137 个既有文件内容不同，79 个新增代码/仓库路径，0 个删除路径（不含 `docs/`、签名与本地配置文件）。
- 新增 35 个 Kotlin 文件、25 个 XML 资源文件；新增 `values-ja` 全套 14 个字符串文件。
- 新增 348 个 `values/` 字符串键；仅删除 2 个旧校验和字符串。
- 新增 `app/src/main/jniLibs` 预编译库和 `native/third_party/pdfium/linux-x64`。
- 新增 4 个语言 README、`CONTRIBUTING.md` 和多语言海报资源；英文 README 重写。

## 1. 应用列表与管控

- 新增应用管控面板：强制停止、停用/启用、隐藏/取消隐藏、挂起/取消挂起。
- 管控后端支持 AUTO、Root、Shizuku、Dhizuku，以及在作为系统应用安装时使用的 PRIVILEGED。
- 每个包会记住上次使用的后端；AUTO 会按当前可用能力选择。
- 应用列表新增筛选：全部、用户、系统、可启动、已暂停、Debug 签名、受限、已停用、已隐藏。
- 新增排序：名称、包名、安装时间、更新时间、大小，均支持升降序。
- 新增应用列表权限提示流程，以及大小/签名缓存、已暂停标记。
- Manifest 新增 `CHANGE_COMPONENT_ENABLED_STATE`、`FORCE_STOP_PACKAGES`、`SUSPEND_APPS`、`GET_INSTALLED_APPS` 权限。

## 2. APK 安装与 APK 工具

- 新增安装后端选择：系统安装器、Root、Shizuku、Dhizuku、第三方安装器。
- 可在设置中同时启用多个后端，并拖动调整优先级；按优先级选择第一个可用后端，全部不可用时回退系统安装器。
- 第三方安装器可指定包名，由目标应用接管安装。
- 拆分 APK 安装支持这些后端；APK 对话框显示将使用的后端和失败原因。
- APK 信息页新增最低/目标 Android 版本（API）显示。
- 签名新增 v3 签名开关；签名/克隆结果可写回原目录（含受限目录的物化处理）。
- 新增 Dhizuku / Ackpine 依赖与权限流程；Dhizuku 需要 Android 8.0+。

## 3. 受限目录与文件操作

- 新增 `RestrictedDirs`：可识别 `Android/data`、`Android/obb` 任意层级路径。
- 文件管理器可列出本应用在受限目录下的私有目录；其他应用目录在 Root/Shizuku 下可访问。
- `FileAccess.materialize`：受限目录文件在打开、分享、搜索、导出、安装前按需复制到缓存。
- 分享改用 `MediaFiles.shareCopy`，分享缓存复用原文件名，接收方看到的是原文件名。
- 重命名遇到同名目标时提供三选项：交换文件名、删除目标、把目标重命名为 `.bak`。
- 点按 `.bak` 文件可恢复；恢复时把当前文件保留为新的 `.bak`。
- 新增“保存前备份”设置：编辑非 `.txt` 文本文件时保留上一版 `.bak`，可选时间戳后缀。
- 新增密码记忆选项（`Remember password`），按归档分别保存，避免跨归档复用密码。
- 新增校验和验证：CRC32、MD5、SHA-1、SHA-256，支持粘贴已有值比对并高亮匹配。
- 属性面板新增可搜索的用户/组选择、递归应用到子文件/子目录、修改时间设置；特殊位与八进制编辑在 1.0.0 已有。
- 新增左右窗格独立的起始目录设置（主页、上次位置、自定义，支持“当前目录”快捷填入）。
- 默认显示隐藏文件；Root 安装默认关闭（上游默认为开启）。

## 4. 搜索与文件表导出

- 高级搜索名称模式：包含、完全匹配、纯文本，以及通配符（Glob）、正则；界面把“完全匹配/纯文本”收进“其他”菜单。
- 保留内容搜索、类型、大小、日期、隐藏文件、子目录深度等过滤。
- 搜索后端改为注入 `listDir/readFile`，受限目录通过缓存物化参与内容搜索。
- 新增文件表导出：绝对/相对路径、递归/仅一级、斜杠风格、编码与 BOM、导出归档内容物、串联完整分卷。
- 支持把同一选择中的文件夹、普通文件与归档并列导出到同一张清单；文件头说明分卷串联原因。
- 新增导出入口（工具栏/选择菜单）和 `ExportListDialog`。

## 5. 压缩包与分卷

- 新增 `ArchiveVolumes`：只有基名是受支持归档（如 `.zip.001`、`.7z.001`）才按分卷处理；普通 `名称.001` 不再误判为归档。
- 分卷命名统一为 `归档名.扩展.001` 形式。
- 创建压缩包新增分卷选项：不分卷、按大小、按份数、自定义大小；分卷 ZIP 不可编辑。
- 打开分卷时可合并后打开；导出完整分卷时可串联。
- 归档读取、分卷识别、导出分组均改用统一判定。

## 6. 共享与局域网

- 新增 `ShareFs`：统一本地、Root、Shizuku 文件访问，HTTP 与 FTP 共用；支持受限目录。
- 浏览器共享新增二维码 + 6 位配对码，扫码打开后自动登录；可开关“允许接收文件”。
- HTTP 服务支持 Range（206）、ETag/If-None-Match、上传/下载、目录浏览。
- 共享启动前检查目录可读性；受限目录在有 Root/Shizuku 权限时可用。
- 支持页新增分支维护者钱包的二维码、保存到相册，以及原作者/分支维护者分组。

## 7. 编辑器、语法与 Markdown

- 新增 STGX 自定义语法：导入/导出/删除 `.stgx`，管理内置与外部语法，按扩展名显示图标与颜色。
- TextMate 资源新增 `stgx` / `mtsx` 扩展名映射；编辑器语言选择会合并 STGX 语法。
- 语法管理页独立为 `GrammarScreen`，支持搜索、排序、查看失败原因、安装/替换/卸载。
- 编辑器新增字符集名称列表与更可靠的检测（UTF-8、windows-1252、GB 系列等），保存时可选择字符集。
- 编辑器退出时自动收起输入法；支持 STGX 语言与颜色选择。
- Markdown 预览新增字号调节（-/+/%）、章节大纲跳转、外部链接处理、远程图片占位、超大文件保护、用编辑器打开。
- 命令运行器：Termux 命令输入、工作目录（Termux home/左窗格/右窗格/自定义）、收藏夹（名称/命令/自动执行）、运行/取消、输出截断落盘、交互命令转 Termux。
- 新增侧栏“收纳盒”：把语言、运行命令、应用、取色器、签名密钥、插件、语法等入口收进收纳盒，可排序、放回侧栏。

## 8. 设置、更新与界面

- 设置新增页面/入口：收纳盒、起始目录、更新、安装后端与优先级、第三方安装器、Dhizuku 访问、保存前备份。
- 新增应用内更新页：检查 GitHub Releases、比较版本、按 ABI 选包、下载进度、调起安装、失败打开发布页。
- 新增日语完整翻译（`values-ja` 14 个文件），语言配置加入 `ja`；界面共五种语言。
- 文件图标新增 APK Bundle 图标、STGX 图标/颜色、应用图标；新增 Python 语法图标及未知/警告插图。
- 新增 `legacy29` 构建变体（targetSdk 29）、`largeHeap`、`requestLegacyExternalStorage`，并加入预编译 `jniLibs` 与 Linux PDFium。
- 新增 4 个语言 README（中/俄/波斯/日）、`CONTRIBUTING.md` 和 4 张多语言海报；英文 README 重写。

## 9. 最终代码中未启用或遗留的内容

- `plugin_strp_*`、`plugin_trust_*` 等数十个字符串已加入资源，但代码中没有引用；插件页仍是 “coming soon”。这些不计入发行功能。
- `files_kind_plugin`、`model_opener_strp` 未使用。
- `settings_install_shizuku_pending` / `settings_install_dhizuku_pending`（“Not implemented yet”）未使用；实际安装后端已实现，属于旧文案残留。
- `app/src/main/java/dev/cluvex/strata/feature/export/ExportListDialog.kt.bak` 是遗留备份文件，不应提交发布。
- 构建副本仍保留已不再引用的旧 `MarkdownTableFallback.kt`；同步时请删除，避免把废弃文件带回发布源。
- `gradle.properties` 含 Termux 专用 JDK/aapt2 路径；发布仓库前应移除或改为本地配置。
- `keystore.properties`、`strata.jks` 属本地签名材料，不应发布。
- 各语言 README 与海报属于文档改动，不是运行时功能。

## 10. 与旧 `docs/routing` 描述的差异

- 旧文档称 `docs/routing/99` 已完整覆盖，但没有列出：备份、校验和验证、属性增强、起始目录、应用筛选/排序、APK SDK 信息、日语、`legacy29`、预编译库等。
- 旧文档把部分 `settings_install_*_pending` 当作未实现，但实际后端已接线；同时把 STRP 插件文案当成功能，实际未启用。
- 本总结以最终代码和上游 diff 为准。
