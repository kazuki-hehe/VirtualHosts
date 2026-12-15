<div align="center">

<img src="docs/icon-512.png" width="112" alt="Virtual Hosts" />

# Virtual Hosts

**让 Zwift 连上你自己的 Zoffline 服务器**

内置 Zoffline 域名规则 · 填一个 IP 就生效 · 免 root · 不改系统 DNS

[![release](https://img.shields.io/badge/RELEASE-V3.3.2-2F81F7?style=flat-square&labelColor=3F4348)](https://github.com/kazuki-hehe/VirtualHosts/releases)
[![android](https://img.shields.io/badge/ANDROID-5.0%2B%20%C2%B7%20%E5%85%A8%E6%9E%B6%E6%9E%84-2ECC71?style=flat-square&labelColor=3F4348)](#下载安装)
[![apk](https://img.shields.io/badge/APK-270%20KB-2F81F7?style=flat-square&labelColor=3F4348)](https://github.com/kazuki-hehe/VirtualHosts/releases/latest)
[![license](https://img.shields.io/badge/LICENSE-GPLv3-6B7F9E?style=flat-square&labelColor=3F4348)](LICENSE)

[下载 APK](https://github.com/kazuki-hehe/VirtualHosts/releases/latest) · [工作原理](#工作原理) · [使用步骤](#使用步骤) · [常见问题](#常见问题)

</div>

---

## 界面

![主界面与关于对话框](docs/screenshot.png)

## 工作原理

本应用不修改 `/system/etc/hosts`，也不需要 root。它起一个本地 `VpnService`，只接管设备上的 DNS 查询：查询命中内置规则里的域名时，直接返回你填的 IP；其余查询原样转发给上游 DNS（固定 `114.114.114.114`）。

所以效果等同改 hosts，但**不动系统任何设置**，关掉即恢复原状。

## 使用步骤

1. 安装后打开 App，首次启动会请求 VPN 授权，允许即可。
2. 在「Zoffline 服务器 IP」卡片里填入 Zoffline 服务器的局域网 IP（例如 `192.168.2.250`），点「保存」。
3. 点中间的大圆盘启动，看到「已开启 · 内置规则已生效」就成功了。
4. 打开 Zwift，客户端会把这些域名解析到你填的机器上。

内置的四条规则（`[手填ip]` 是占位符，保存时会被你的 IP 替换）：

```
[手填ip] us-or-rly101.zwift.com
[手填ip] secure.zwift.com
[手填ip] cdn.zwift.com
[手填ip] loveturtle.zwift.com
```

## 这一版改了什么

**功能**
- 不再需要准备、选择或订阅 `hosts.txt`；规则内置（`us-or-rly101` / `secure` / `cdn` / `loveturtle` 四条），只需填一个 IP
- 服务器 IP 直接在首页填写并校验（IPv4 / IPv6 都接受），非法值不写入
- 已连接状态下改 IP，会自动停服务 → 用新 IP 重启，规则立刻生效
- 未填 IP 点圆盘启动会提示，并把光标直接放进输入框

**移除**
- 打赏 / 捐赠入口（支付宝、微信、PayPal、比特币、Google Play 内购）及 `DonationActivity`
- `com.android.vending.BILLING` 权限、Firebase Analytics、百度统计
- 自定义 DNS 设置（不再读写 `IPV4_DNS` / `IS_CUS_DNS`）
- 选择本地 Hosts 文件（SAF）、远程 Hosts 订阅，以及 `HOSTS_NAME` / `HOSTS_URL` / `IS_NET` 等旧来源逻辑
- 独立的设置页 `SettingsActivity`——首页右上角按钮改为直接弹「关于」

**重写**
- 全部界面用代码直接构建，不依赖任何第三方 UI 库与 androidx
- 深色卡片风：背景 `#0A0E14`、卡片 `#141A23`、主色薄荷绿 `#2DD4BF`
- 主界面单页：渐变状态卡 + 自绘圆形电源拨盘、规则数 / 服务器 IP 两栏数据、服务器 IP 输入卡片、运行选项
- 品牌标识：标题右侧实心薄荷底框「浅墨殇影」，背景斜向平铺水印「闲鱼：浅墨殇影」
- 应用图标：VH 单字标（各密度 PNG + Android 8+ 自适应图标）

**保留**
- 本地 VPN 接管 DNS，按规则解析，含 `127.0.0.1 .abc.com` 这类泛解析
- 开机自启、快捷设置磁贴、桌面小组件
- 常驻前台通知，降低被系统回收的概率

## 下载安装

到 [Releases](https://github.com/kazuki-hehe/VirtualHosts/releases/latest) 下载最新 `VirtualHosts-*.apk`，直接安装（需要允许「安装未知来源应用」）。

> 签名与原版以及 3.0.0 不同，覆盖安装会被系统拒绝，**装之前先卸载旧版本**。

## 自己构建

不需要 Gradle，也不需要 Android Studio。只要有 **Android SDK（含 build-tools 与 android-34 platform）** 和 **JDK 17**，脚本直接调 `aapt2`、`javac`、`d8`、`zipalign`、`apksigner`。

```powershell
# 1. SDK 与 JDK 用参数指定
pwsh -File .\build.ps1 -Sdk "D:\Android\sdk" -Jdk "C:\Program Files\Java\jdk-17"

# 2. 或者先设环境变量，再直接跑
$env:ANDROID_HOME = "D:\Android\sdk"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
pwsh -File .\build.ps1

# 改版本号
pwsh -File .\build.ps1 -VersionName 3.3.3 -VersionCode 52
```

- 首次构建会在 `keys/release.p12` 生成自签密钥（口令默认 `vhosts123`，可用 `-KeystorePass` 修改）。**这个文件别提交、别丢**，换密钥等于换签名，老用户必须卸载重装。
- 产物输出到 `dist/VirtualHosts-<version>.apk`，脚本会自动做 v1 + v2 + v3 签名校验。
- 重新生成图标（仅 Windows，用 System.Drawing 绘制）：`pwsh -File .\tools\make-icon.ps1`。

## 项目结构

```
app/src/main/
  AndroidManifest.xml
  java/com/github/xfalcon/vhosts/
    MainActivity.java        主界面（程序化构建 + 内联 IP 输入 + 关于弹窗）
    PowerView.java           自绘电源拨盘
    WatermarkView.java       背景水印
    UiKit.java               颜色/字号/圆角/卡片工具
    Consts.java              服务器 IP 存储、模板生成、IP 校验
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

## 常见问题

**开了之后耗电、耗流量吗？** 只有 DNS 查询会经过本机，耗电很低；其它流量不进 VPN 通道，不会额外消耗流量。

**填完 IP 还是连不上 Zoffline？** 先确认手机和 Zoffline 主机在同一网段、能直接访问那个 IP；再确认圆盘是「已开启」状态。改过 IP 后记得等一两秒让服务重启完成。

**为什么界面里看不到具体域名了？** 3.3 起只在首页展示一个服务器 IP 输入框，四条内置规则固定在代码里（`Consts.java`），不需要也不建议手工维护。

**能加别的域名吗？** 可以，改 `Consts.DOMAINS` 后重新构建即可（当前 4 条），规则格式就是 `IP 域名`。

## 许可证

沿用上游协议，见 [LICENSE](LICENSE)（GNU GPL v3）。

上游项目：<https://github.com/x-falcon/Virtual-Hosts>，原作者 x-falcon。
