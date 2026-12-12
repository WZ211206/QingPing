# 轻屏 QingPing

用 Android 自带的私人 DNS 减少广告和跟踪请求。免 Root，不占用 VPN，无需注册。

**[下载安卓安装包](https://github.com/WZ211206/QingPing/raw/refs/heads/main/dist/QingPing.apk)** · [下载免安装版 HTML](https://github.com/WZ211206/QingPing/raw/refs/heads/main/index.html) · [APK 校验值](dist/SHA256SUMS.txt)

![轻屏首页和按手机品牌查找设置入口的界面](preview.jpg)

## 只想试一下？手机里就能设置

适用于提供私人 DNS 功能的 **Android 9 及以上**手机。部分厂商、受管理设备和网络可能不支持。

1. 打开安卓设置，搜索「私人 DNS」「私密 DNS」或「专用 DNS」。**记下原选项和原主机名**，方便随时撤销。
2. 选择「私人 DNS 提供商主机名」。从下表中选一个你信任的服务商，只粘贴主机名，保存。无需加协议、端口或路径。
3. 用 Wi-Fi 和移动网络分别打开常用网页和 App。如果连接失败或内容异常，立刻切回原设置，通常是「自动」。

| 服务商及官方说明 | 填入的主机名 | 服务商标注的过滤范围 |
| --- | --- | --- |
| [AdGuard DNS 标准](https://adguard-dns.io/en/public-dns.html) | `dns.adguard-dns.com` | 广告、跟踪器 |
| [Mullvad Base](https://mullvad.net/en/help/dns-over-https-and-dns-over-tls) | `base.dns.mullvad.net` | 广告、跟踪器、恶意域名 |

**隐私与可用性**　系统会将相关域名查询交给所选第三方服务商。对方可能看到请求的域名和来源 IP。请先确认自己信任对方。可用性、响应速度及误拦情况取决于网络和服务商。公共 Wi-Fi 登录、部分运营商网络和受限网络可能无法连接。

## 轻屏能帮什么忙

- **免安装版**　用浏览器打开下载的 `index.html`。选服务、复制地址、查看各品牌常见路径和恢复方法。浏览器限制剪贴板时可长按复制。网页无法读取系统 DNS。
- **安装版**　提供同一套指南，还能打开系统网络设置。返回轻屏时，会读取当前默认网络的私人 DNS 状态，比较主机名，并查看安卓是否已验证联网。刚保存后可能需要等几秒，再点「核对状态 → 重新读取状态」。
- **撤销**　回到系统私人 DNS 设置，选回原来的选项并保存。即使断网也能操作。卸载轻屏不会重置系统设置。

## 为什么还有广告

DNS 过滤可以阻止已知广告域名的解析。与正文共用域名的视频贴片、信息流推广、内置广告、已缓存素材和直接连接 IP 的请求仍可能出现。独立解析、浏览器安全 DNS 或 VPN 也会影响结果。轻屏只核对系统网络状态，无法统计实际拦截量，无法证明某个 App 的请求路径。

## 权限与验证范围

安装版只声明 `android.permission.ACCESS_NETWORK_STATE`，没有联网、无障碍、VPN 或写系统设置权限。界面内嵌本地 HTML，关闭网络加载，不读取剪贴板，也不记录访问历史。设置修改始终由用户在系统里完成。

v1.0.0 已完成网页交互、模拟状态展示、APK 文件内容和签名检查。尚未经安卓真机验证，建议先在可随时恢复的网络试用。

- 应用包名为 `io.github.wz211206.qingping`，最低 API 28，目标 API 35。
- v1.0.0 签名证书 SHA-256 为 `ee9c8df89b2dc8e98faa2ec997bfc060433c6529de17cf5c67c7a203d7f7f0f5`。
- 下载后在 dist 目录运行 `sha256sum -c SHA256SUMS.txt`，也可使用 Android SDK 的 `apksigner verify --verbose --print-certs QingPing.apk` 检查签名。

## 本地构建

准备 Linux 或 WSL、JDK 17 或 21、Android SDK Platform 35、Build Tools 35.0.0 和 Python 3。设置 `ANDROID_HOME`。自行构建请使用自己的签名密钥，密钥与密码文件存放在仓库外。示例使用相同的密钥密码与密钥库密码。

```bash
# 只在首次构建时创建密钥。按提示输入密码。
keytool -genkeypair -keystore ../my-key.p12 -storetype PKCS12 -alias qingping -keyalg RSA -keysize 3072 -validity 10000
# 把密钥库密码单独写入 ../my-password.txt，仅允许本人读取。
KEYSTORE="$PWD/../my-key.p12" PASS_FILE="$PWD/../my-password.txt" bash build.sh
```

脚本使用 aapt2、javac、d8、zipalign 和 apksigner 生成 `dist/QingPing.apk`。如设置 `ECJ_JAR` 则改用 Eclipse 编译器。自签版本和仓库中的版本签名不同，无法直接覆盖安装。

## 在 Windows 上校验下载

在下载目录打开 PowerShell，运行 `Get-FileHash .\QingPing.apk -Algorithm SHA256`，将显示的摘要与 [SHA256SUMS.txt](dist/SHA256SUMS.txt) 中同名文件的值逐位对照。如果不一致，请先停止安装，重新从本仓库下载。
