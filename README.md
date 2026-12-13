<div align="center">

# Virtual Hosts 3.0

**免 root 让 Hosts 规则真正生效的 Android 工具**

本地 VPN 接管域名查询，Hosts 里写的域名直接按你指定的 IP 解析，不用改系统文件、不用 root。

![release](https://img.shields.io/github/v/release/kazuki-hehe/VirtualHosts?style=flat-square&color=2DD4BF)
![license](https://img.shields.io/github/license/kazuki-hehe/VirtualHosts?style=flat-square&color=2DD4BF)
![platform](https://img.shields.io/badge/Android-5.0%2B-2DD4BF?style=flat-square&logo=android&logoColor=white)
![size](https://img.shields.io/badge/APK-278%20KB-2DD4BF?style=flat-square)

<img src="docs/screenshot.png" width="720" alt="主界面与设置页">

</div>

---

## 这个版本改了什么

基于 [x-falcon/Virtual-Hosts](https://github.com/x-falcon/Virtual-Hosts) 重制，砍掉商业化壳子，界面完全重写。

| 类别 | 内容 |
| --- | --- |
| 🗑 移除 | 打赏/捐赠入口（支付宝、微信、PayPal、比特币、Google Play 内购）、`DonationActivity`、`com.android.vending.BILLING` 权限 |
| 🗑 移除 | Firebase Analytics、百度统计等第三方统计 SDK |
| 🗑 移除 | 自定义 DNS 设置，不再改写 `IPV4_DNS` / `IS_CUS_DNS`，系统 DNS 不受影响 |
| 🎨 重写 | 全部界面代码化构建，不依赖 androidx 与任何第三方 UI 库 |
| 🎨 重写 | 深色卡片风：`#0A0E14` / `#141A23` / 薄荷绿 `#2DD4BF`，自绘圆形电源拨盘 |
| 🎨 重写 | 应用图标（VH 单字标，含自适应图标） |
| ✨ 新增 | 常驻前台通知，降低被系统回收导致断流的概率 |
| ✅ 保留 | 本地 VPN 按 Hosts 解析、`127.0.0.1 .abc.com` 泛解析、本地文件与远程 URL 双来源、开机自启、快捷设置磁贴、桌面小组件 |

## 下载安装

到 [Releases](https://github.com/kazuki-hehe/VirtualHosts/releases/latest) 下载最新的 `VirtualHosts-x.y.z.apk`，直接安装。

> ⚠️ 本版签名与官方原版不同，**覆盖安装会失败**。请先卸载手机上的原版，再装这个包。
> 卸载会清掉已授权的 Hosts 文件，装好后重新选一次即可。

最低支持 Android 5.0（API 21），targetSdk 34。

## 使用

1. 打开应用，点击中间的电源圆盘启动服务，首次会弹出 VPN 授权，允许即可。
2. 进设置页选 Hosts 来源：
   - **本地文件**：从手机里挑一个 hosts 文件（走系统文件选择器，权限持久保留，重启不用重选）。
   - **远程地址**：填一个 http(s) 地址，点「下载并应用」，规则会缓存到本地。
3. 回主界面看状态：卡片会显示规则条数、来源，以及当前是否在运行。
4. 可选：设置里打开「开机自动启动」，或在快捷设置面板添加磁贴、桌面添加小组件，一键启停。

Hosts 写法与系统 hosts 文件一致，支持 `0.0.0.0 example.com`、`127.0.0.1 a.com b.com`，也支持 `127.0.0.1 .abc.com` 这种整段泛解析。

## 截图

<div align="center">
<table>
<tr>
<td align="center"><img src="docs/icon-512.png" width="160" alt="应用图标"><br><sub>应用图标</sub></td>
<td align="center"><img src="docs/screenshot.png" width="620" alt="界面"><br><sub>主界面与设置页</sub></td>
</tr>
</table>
</div>

## 自己构建

不需要 Gradle，也不需要 Android Studio。只要有 **Android SDK（含 build-tools 与 android-34 platform）** 和 **JDK 17**，脚本直接调 `aapt2`、`javac`、`d8`、`zipalign`、`apksigner`。

```powershell
# 1. SDK 与 JDK 用参数指定
pwsh -File .\build.ps1 -Sdk "D:\Android\sdk" -Jdk "C:\Program Files\Java\jdk-17"

# 2. 或者先设环境变量，再直接跑
$env:ANDROID_HOME = "D:\Android\sdk"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
pwsh -File .\build.ps1

# 3. 发新版时改版本号
pwsh -File .\build.ps1 -VersionName 3.0.1 -VersionCode 45
```

- 首次构建会在 `keys/release.p12` 生成自签密钥（口令默认 `vhosts123`，可用 `-KeystorePass` 修改）。**这个文件别提交、别丢**，换密钥等于换签名，老用户必须卸载重装。
- 产物输出到 `dist/VirtualHosts-<version>.apk`，脚本会自动做 v1 + v2 + v3 签名校验。
- 重新生成图标（仅 Windows，用 System.Drawing 绘制）：`pwsh -File .\tools\make-icon.ps1`。

## 项目结构

```
app/src/main/
├── AndroidManifest.xml
├── java/com/github/xfalcon/vhosts/
│   ├── MainActivity.java          主界面（代码构建）
│   ├── SettingsActivity.java      设置页
│   ├── PowerView.java             自绘电源拨盘
│   ├── WatermarkView.java         背景水印
│   ├── UiKit.java                 颜色 / 字号 / 圆角 / 卡片工具
│   ├── Consts.java                偏好键与默认值
│   ├── LocalBus.java              进程内事件总线
│   ├── BootReceiver / QuickStartTileService / QuickStartWidget / NetworkReceiver
│   ├── util/                      Hosts 解析、HTTP、文件、日志
│   ├── vservice/                  VPN 服务与 DNS 劫持逻辑
│   └── org/xbill/DNS/             DNS 解析库
└── res/                           配色、文案、图标、组件布局
tools/make-icon.ps1                图标生成
docs/                              截图与界面预览
build.ps1                          一键构建
```

## 常见问题

**要 root 吗？** 不用。靠系统的 VpnService 接管域名查询，Hosts 规则在本地生效。

**开了之后耗电/耗流量吗？** 只有域名查询会经过本机，所以耗电很低；其它流量不走 VPN，也不会额外消耗流量。

**为什么某些 App 的广告还是能加载？** 只对 Hosts 里写了的域名生效，规则要自己维护，或者用远程地址订阅一份现成的 hosts 列表。

**更新版本后要重新选文件吗？** 同签名覆盖升级不会丢，换了签名的包必须重装并重选。

**关掉应用后系统 DNS 会变吗？** 不会。停止服务即恢复，系统 DNS 设置全程没被改动。

## 隐私

应用不带任何统计、埋点、广告 SDK。除了你主动填写并点击「下载并应用」的远程地址之外，不主动联网。

## 致谢与许可

- 上游项目：[x-falcon/Virtual-Hosts](https://github.com/x-falcon/Virtual-Hosts)，原作者 x-falcon
- 本项目沿用上游协议：[GNU GPL v3](LICENSE)

GPLv3 允许修改与再分发，但分发时必须一并提供源码，且不得改为闭源专有协议。