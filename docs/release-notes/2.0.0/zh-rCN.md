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
