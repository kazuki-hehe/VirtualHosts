# Virtual Hosts 3.0（重制 UI 版）

Android 免 root 的 Hosts 生效工具：本地 VPN 接管 DNS 查询，把 Hosts 规则映射成解析结果。
本仓库基于开源项目 [x-falcon/Virtual-Hosts](https://github.com/x-falcon/Virtual-Hosts)（GPLv3）改造而来，重写了界面层，并移除了打赏相关功能。

![主界面与设置页](docs/screenshot.png)

## 与原版的差异

**移除**
- 打赏 / 捐赠入口（支付宝、微信、PayPal、比特币、Google Play 内购）及 `DonationActivity`
- `com.android.vending.BILLING` 权限、Firebase Analytics、百度统计
- 自定义 DNS 设置（不再读写 `IPV4_DNS` / `IS_CUS_DNS`），系统 DNS 设置不受改动

**重写**
- 全部界面用代码直接构建，不依赖任何第三方 UI 库与 androidx
- 深色卡片风：背景 `#0A0E14`、卡片 `#141A23`、主色薄荷绿 `#2DD4BF`
- 主界面单页：渐变状态卡 + 自绘圆形电源拨盘、规则数/来源两栏数据、Hosts 源卡片、运行选项
- 设置页：自定义顶栏、本地/远程分段控件、远程 URL 一键下载并应用、关于
- 品牌标识：标题右侧实心薄荷底框「浅墨殇影」，背景斜向平铺水印「闲鱼：浅墨殇影」
- 应用图标：VH 单字标（各密度 PNG + Android 8+ 自适应图标）

**保留**
- 本地 VPN 接管 DNS，按 Hosts 解析，含 `127.0.0.1 .abc.com` 泛解析
- 本地文件（SAF 持久授权）与远程 URL 两种来源
- 开机自启、快捷设置磁贴、桌面小组件
- 新增常驻前台通知，降低被系统回收的概率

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
pwsh -File .\build.ps1 -VersionName 3.0.1 -VersionCode 45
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
    MainActivity.java        主界面（程序化构建）
    SettingsActivity.java    设置页
    PowerView.java           自绘电源拨盘
    WatermarkView.java       背景水印
    UiKit.java               颜色/字号/圆角/卡片工具
    Consts.java              偏好键与默认值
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

签名与原版不同，覆盖安装前请先卸载旧版本（会清掉已授权的 Hosts 文件，需要重新选择）。

## 许可证

沿用上游协议，见 [LICENSE](LICENSE)（GNU GPL v3）。

上游项目：<https://github.com/x-falcon/Virtual-Hosts>，原作者 x-falcon。