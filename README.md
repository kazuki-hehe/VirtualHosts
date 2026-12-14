# Virtual Hosts 3.2（内置规则 + 手填 IP）

Android 免 root 的 Hosts 生效工具：本地 VPN 接管 DNS 查询，把 Hosts 规则映射成解析结果。
本仓库基于开源项目 [x-falcon/Virtual-Hosts](https://github.com/x-falcon/Virtual-Hosts)（GPLv3）改造，重写了界面层，移除了打赏相关功能，并把「选 Hosts 文件」改成「内置规则模板 + 对话框手填 IP」。

![主界面与关于对话框](docs/screenshot.png)

## 3.2 的核心变化：填一个 IP 就生效

不再需要准备、选择或维护 `hosts.txt`。规则写死在应用里，只有三行，`[手填ip]` 是占位符：

```
[手填ip] us-or-rly101.zwift.com
[手填ip] secure.zwift.com
[手填ip] cdn.zwift.com
```

主界面「Zoffline 服务器 IP」卡片里直接填 IP（例如 `192.168.2.250`），点「保存」或键盘上的完成，所有 `[手填ip]` 立即被替换成该地址；若服务正在运行，会以新 IP 自动重启并重新写入规则。IP 会做格式校验，非法时直接提示、不写入。

- 主界面的规则卡片只保留一个服务器 IP 输入框，域名明细与规则条数都不在界面上展示
- 未填 IP 时点圆盘启动，会提示并把光标直接放到输入框
- 删除了本地文件选择（SAF）、远程 URL 下载、`HOSTS_NAME` / `HOSTS_URL` / `IS_NET` 等全部旧来源逻辑

## 与原版 / 3.0 的差异

**移除**
- 打赏 / 捐赠入口（支付宝、微信、PayPal、比特币、Google Play 内购）及 `DonationActivity`
- `com.android.vending.BILLING` 权限、Firebase Analytics、百度统计
- 自定义 DNS 设置（不再读写 `IPV4_DNS` / `IS_CUS_DNS`），系统 DNS 设置不受改动
- 选择本地 Hosts 文件、远程 Hosts 订阅（3.2 起由内置规则取代）

**重写**
- 全部界面用代码直接构建，不依赖任何第三方 UI 库与 androidx
- 深色卡片风：背景 `#0A0E14`、卡片 `#141A23`、主色薄荷绿 `#2DD4BF`
- 主界面单页：渐变状态卡 + 自绘圆形电源拨盘、规则数/服务器 IP 两栏数据、Zoffline 服务器 IP 输入卡片、运行选项
- 精简为单页：删除了设置页（`SettingsActivity`），首页右上角的按钮改为直接弹出「关于」对话框
- 品牌标识：标题右侧实心薄荷底框「浅墨殇影」，背景斜向平铺水印「闲鱼：浅墨殇影」
- 应用图标：VH 单字标（各密度 PNG + Android 8+ 自适应图标）

**保留**
- 本地 VPN 接管 DNS，按 Hosts 解析，含 `127.0.0.1 .abc.com` 泛解析
- 开机自启、快捷设置磁贴、桌面小组件
- 常驻前台通知，降低被系统回收的概率

## 截图

| 图标 | 界面 |
| --- | --- |
| ![icon](docs/icon-512.png) | ![preview](docs/screenshot.png) |

## 构建

不需要 Gradle / Android Studio，只要有 Android SDK 与 JDK 17，用脚本直接调 aapt2、javac、d8、zipalign、apksigner。

```powershell
# SDK 与 JDK 通过参数或环境变量指定
pwsh -File .\build.ps1 -Sdk "D:\Android\sdk" -Jdk "C:\Program Files\Java\jdk-17"

# 也可以先设置环境变量
$env:ANDROID_HOME = "D:\Android\sdk"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
pwsh -File .\build.ps1

# 改版本号
pwsh -File .\build.ps1 -VersionName 3.3.1 -VersionCode 50
```

首次构建会在 `keys/release.p12` 生成自签密钥（口令默认 `vhosts123`，可用 `-KeystorePass` 改），
产物输出到 `dist/VirtualHosts-<version>.apk`，并自动做 v1+v2+v3 签名校验。

重新生成图标（需要 Windows，脚本用 System.Drawing 绘制）：

```powershell
pwsh -File .\tools\make-icon.ps1
```

## 目录结构

```
app/src/main/
  AndroidManifest.xml
  java/com/github/xfalcon/vhosts/
    MainActivity.java        主界面（程序化构建 + 目标 IP 对话框）

    PowerView.java           自绘电源拨盘
    WatermarkView.java       背景水印
    UiKit.java               颜色/字号/圆角/卡片工具
    Consts.java              目标 IP 存储、模板生成、IP 校验
    LocalBus.java            进程内事件总线
    BootReceiver / QuickStartTileService / QuickStartWidget / NetworkReceiver
    util/                    Hosts 解析、HTTP、文件、日志
    vservice/                VPN 服务与 DNS 劫持逻辑
    org/xbill/DNS/           DNS 解析库
  res/                       配色、文案、图标、组件布局
tools/make-icon.ps1          图标生成
docs/                        截图与界面预览 HTML
build.ps1                    一键构建
```

## 安装提示

签名与原版不同，覆盖安装前请先卸载旧版本。

## 许可证

沿用上游协议，见 [LICENSE](LICENSE)（GNU GPL v3）。

上游项目：<https://github.com/x-falcon/Virtual-Hosts>，原作者 x-falcon。




