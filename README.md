<div align="center">

<img src="app/src/main/res/mipmap-nodpi/ic_launcher.png" width="128" alt="sobitovpn logo"/>

# 🛡️ sobitovpn

**Modern Multi-Engine Android Client & Anti-Censorship Suite**

![Platform](https://img.shields.io/badge/Platform-Android%208%2B-blue.svg?style=flat-square)
![Language](https://img.shields.io/badge/Kotlin%20%7C%20Rust-purple.svg?style=flat-square)
![UI](https://img.shields.io/badge/UI-Material%20Design%203-informational.svg?style=flat-square)
![License](https://img.shields.io/badge/License-AGPL--3.0-green.svg?style=flat-square)

🇬🇧 English | 🇮🇷 فارسی | 🇷🇺 Русский | 🇨🇳 中文

</div>

---

## 🏗️ Architecture

```
┌────────────────────────────────────────────────────────────────────────┐
│                              sobitovpn.apk                             │
│        Native Android (Kotlin + Rust) · Material Design 3 · VpnService │
│               Telemetry · Routing · Quick Settings Tile                │
├───────────────────┬───────────────────┬────────────────┬───────────────┤
│   Aether Core     │  Foxy · Lantern   │  Psiphon · Tor │     SHARD     │
│  (MASQUE HTTP/3 / │                   │  (TunnelCore / │ (TLS Frag /   │
│  WireGuard Warp)  │  (H2 · Built-in)  │   Lyrebird PT) │  MTU Scanner) │
├───────────────────┴───────────────────┴────────────────┴───────────────┤
│                         Xray Multi-Hop Hub                             │
│   (VLESS · VMess · Trojan · Shadowsocks · Hysteria2 · Chained Tunnels) │
├────────────────────────────────────────────────────────────────────────┤
│                     Android TUN & Multi-Core                           │
│     (Zeptun · Hev · tun2socks · Per-App Split · Zero Leak)             │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 🇬🇧 English

### 📌 About The Project

**sobitovpn** is an open-source, next-generation Android anti-censorship orchestrator and multi-protocol VPN suite, built natively in Kotlin with a Rust networking core and a modern **Material Design 3** dark interface.

sobitovpn unifies state-of-the-art circumvention protocols — WireGuard Warp & Aether (MASQUE HTTP/3 QUIC & HTTP/2), Foxy (Firefox VPN HTTP/2), Lantern, TLS ClientHello packet shredding (SHARD), Psiphon Network with CDN fronting, Tor Onion mesh with pluggable transports, and standalone/chained Xray transports — into one intuitive, transparent mobile client.

The repository follows strict security decoupling: **no private credentials, server lists, or sponsor keys are stored in source code or Git history**. Build secrets are injected through GitHub Actions Secrets, so forks and public checkouts build cleanly.

### ✨ Core Features & Supported Protocols

#### 🌐 1. Supported Protocols & Multi-Engine Hub

- **WireGuard Warp & Aether Core**: High-speed WireGuard Warp (primary protocol) alongside advanced MASQUE transport supporting HTTP/3 (QUIC over UDP) and HTTP/2 (TCP), multi-SNI presets & auto-scanner, Warp-on-Warp chaining, WARP key acquisition through any active protocol, and live MTU scanning/tuning.
- **Foxy (Firefox VPN HTTP/2)**: Fastly MASQUE HTTP/2 tunnel with in-app sign-in, no separate VPN required.
- **Lantern**: Built-in Lantern engine with automated server health selection and resilient failover.
- **SHARD Engine**: Advanced TLS ClientHello fragmentation and packet shredding to defeat Deep Packet Inspection (DPI), with automatic latency-based node discovery and MTU configuration/scanner.
- **Psiphon Network**: Hardened `psiphon-tunnel-core` integration with multi-CDN fronting, custom SNI override, and clean edge-IP dials.
- **Tor**: Native Tor integration with Pluggable Transports (**Lyrebird** for obfs4 / Snowflake / WebTunnel, Meek), country egress routing, and onion circuits.
- **Xray Engine (V2Ray)**: Your own VLESS, VMess, Trojan, Shadowsocks, SOCKS and Hysteria2 configs and subscription links, auto-tested in order with automatic failover.
- **🔗 Multi-Hop Chained Tunnels**:
  - *Psiphon over WARP*
  - *Tor over WARP*
  - *WARP over V2Ray*

#### ⚡ 2. High-Performance Multi-Core TUN & Routing

- **Multi-Core TUN Routing**: System-wide capture through Android VpnService powered by **Zeptun**, **Hev** or **tun2socks (BadVPN/lwIP)** with zero DNS leaks.
- **Profile-Based Split Tunneling**: Per-app and per-domain split tunnel; every profile owns its own routing set, and switching profiles switches the whole set.
- **Kill Switch & Route Isolation**: Prevents IP leakage on unexpected connection loss (Always-on VPN + Block connections without VPN).
- **LAN Sharing**: Optional SOCKS/HTTP proxy sharing on the local network.

#### 🎨 3. Modern Material Design 3 Interface

- **Native Android client**: Fluid animations, low battery and memory use.
- **Multi-Language Support**: Fully localized in **English**, **Persian (فارسی)** with Vazirmatn font & full RTL layout, **Russian (Русский)** and **Chinese (中文)**.
- **Live Telemetry & Logs**: Real-time throughput, round-trip latency, session counters, and a searchable log console.

### 🛠️ Building from Source

Requirements: JDK 17, Android SDK, NDK, Rust toolchain, Go.

```
./gradlew :app:assembleRelease
```

Every push to `master` builds signed APKs (arm64-v8a, armeabi-v7a, x86_64, universal) on GitHub Actions.

### 📄 License

Licensed under the **GNU AGPL-3.0**. Bundled third-party components keep their upstream licenses.

---

## 🇮🇷 فارسی

### 📌 درباره پروژه

**سوبیتو وی‌پی‌ان (sobitovpn)** یک نرم‌افزار متن‌باز، نوین و بسیار قدرتمند برای عبور از سانسور اینترنت و مدیریت اتصالات در اندروید است که به‌صورت بومی با Kotlin و هسته شبکه Rust و طراحی مدرن **Material Design 3** ساخته شده است.

سوبیتو مجموعه‌ای از پیشرفته‌ترین پروتکل‌های ارتباطی نظیر WireGuard Warp و هسته Aether (با پشتیبانی از MASQUE HTTP/3 QUIC و HTTP/2)، متد Foxy (Firefox VPN HTTP/2)، متد Lantern، فناوری خردسازی بسته‌های TLS (پروتکل SHARD)، هسته سایفون، شبکه تور و ترانزیت‌های چندمرحله‌ای Xray را در قالب کلاینتی یکپارچه ارائه می‌دهد.

### ✨ قابلیت‌های کلیدی و معماری پروژه

#### 🌐 ۱. پشتیبانی از پروتکل‌ها و هسته‌های ارتباطی

- **پروتکل WireGuard Warp و هسته Aether**: اتصال پرسرعت و پایدار همراه با پشتیبانی پیشرفته از **MASQUE** بر بستر HTTP/3 (QUIC over UDP) و HTTP/2 (TCP)، پیش‌تنظیمات و اسکنر خودکار چند-SNI، Warp-on-Warp، دریافت کلید WARP از طریق پروتکل‌های فعال برنامه و تنظیم/اسکنر زنده MTU.
- **متد Foxy (Firefox VPN HTTP/2)**: تانل Fastly MASQUE HTTP/2 همراه با ورود مستقیم درون‌برنامه‌ای بدون نیاز به VPN جداگانه.
- **متد Lantern**: موتور داخلی Lantern با انتخاب خودکار سرورهای سالم و پایداری بالا.
- **پروتکل قدرتمند SHARD**: فرگمنت پیشرفته بسته‌های TLS ClientHello و تکه‌تکه‌کردن ترافیک برای دورزدن فیلترینگ عمیق (DPI) همراه با اسکنر خودکار نزدیک‌ترین نودها و تنظیم/اسکنر MTU.
- **شبکه سایفون (Psiphon Core)**: هسته سایفون با پشتیبانی از CDN Fronting و امکان وارد کردن SNI و IP تمیز.
- **شبکه تور (Tor)**: ادغام کامل Tor با ترنسپورت‌های Lyrebird (پل‌های obfs4، Snowflake، WebTunnel) و Meek، قابلیت انتخاب کشور خروجی و ارتباط شبکه‌ای پیازی.
- **هسته Xray (V2Ray)**: پشتیبانی کامل از کانفیگ‌ها و لینک اشتراک VLESS، VMess، Trojan، Shadowsocks، SOCKS و Hysteria2 با تست خودکار و انتخاب اولین کانفیگ سالم.
- **🔗 اتصالات زنجیره‌ای چندمرحله‌ای (Chained)**:
  - *سایفون روی وارپ*
  - *تور روی وارپ*
  - *وارپ روی V2Ray*

#### ⚡ ۲. موتور پرسرعت چند‌هسته‌ای TUN و تفکیک ترافیک

- **تونل کل سیستم**: بدون نشت DNS بر پایه VpnService اندروید و انتخاب بین هسته‌های **Zeptun**، **Hev** و **tun2socks**.
- **اسپلیت تانل برنامه‌ها و سایت‌ها**: تفکیک ترافیک بر اساس برنامه‌ها یا دامنه‌ها، جداگانه برای هر پروفایل.
- **کیل سوییچ و اشتراک LAN**: جلوگیری از نشت IP در صورت قطع ناگهانی تانل و امکان اشتراک‌گذاری پروکسی در شبکه محلی.

#### 🎨 ۳. رابط کاربری مدرن Material Design 3

- **کلاینت بومی و سبک**: انیمیشن‌های روان، مصرف کم باتری و رم.
- **پشتیبانی از ۴ زبان**: ترجمه کامل به **انگلیسی**، **فارسی** (با فونت وزیرمتن و RTL کامل)، **روسی** و **چینی**.
- **لاگ زنده و تله‌متری**: نمایش زنده سرعت ارسال/دریافت، پینگ، آمار مصرف و لاگ قابل جستجو.

### 🛠️ نحوه بیلد

```
./gradlew :app:assembleRelease
```

هر push روی شاخه `master` به‌صورت خودکار APKهای امضاشده (arm64-v8a، armeabi-v7a، x86_64 و universal) را در GitHub Actions می‌سازد.

### 📄 لایسنس

تحت مجوز **GNU AGPL-3.0** منتشر شده است.

---

## 🇷🇺 Русский

### 📌 О проекте

**sobitovpn** — современный инструмент с открытым исходным кодом для обхода интернет-цензуры и универсальный VPN-клиент для Android, написанный на Kotlin с сетевым ядром на Rust и интерфейсом **Material Design 3**.

Клиент объединяет передовые протоколы маскировки: WireGuard Warp и Aether Core (MASQUE HTTP/3 QUIC и HTTP/2), Foxy (Firefox VPN HTTP/2), Lantern, фрагментацию пакетов TLS ClientHello (SHARD), сеть Psiphon с CDN Fronting, сеть Tor с подключаемыми транспортами и цепочки Xray.

### ✨ Ключевые возможности

- **WireGuard Warp и ядро Aether**: MASQUE (HTTP/3 QUIC и HTTP/2), автосканер multi-SNI, Warp-on-Warp, сканер MTU.
- **Foxy (Firefox VPN HTTP/2)**: туннель Fastly MASQUE HTTP/2 со входом прямо в приложении.
- **Lantern**: встроенный движок с автоматическим выбором серверов.
- **SHARD**: фрагментация TLS ClientHello для обхода DPI, автопоиск узлов и сканер MTU.
- **Psiphon**: `psiphon-tunnel-core` с CDN Fronting и чистыми IP.
- **Tor**: транспорты Lyrebird (obfs4, Snowflake, WebTunnel) и Meek, выбор страны выхода.
- **Ядро Xray (V2Ray)**: ваши конфиги и подписки VLESS, VMess, Trojan, Shadowsocks, SOCKS, Hysteria2 с автотестом.
- **🔗 Цепочки**: Psiphon поверх WARP, Tor поверх WARP, WARP поверх V2Ray.
- **TUN**: VpnService с движками Zeptun, Hev или tun2socks без утечек DNS; раздельное туннелирование по приложениям и доменам для каждого профиля; Kill Switch и раздача в LAN.
- **Языки**: английский, персидский (RTL), русский, китайский.

### 📄 Лицензия

**GNU AGPL-3.0**.

---

## 🇨🇳 中文

### 📌 项目简介

**sobitovpn** 是一款现代、开源且强大的 Android 多协议抗封锁工具与全能 VPN 客户端，基于原生 Kotlin 与 Rust 网络内核，采用 **Material Design 3** 风格。

集成 **WireGuard Warp 与 Aether 核心（MASQUE HTTP/3 QUIC 与 HTTP/2）**、**Foxy (Firefox VPN HTTP/2)**、**Lantern**、TLS 报文分片（SHARD 协议）、多 CDN 域前置的 Psiphon、Tor 洋葱网络以及基于 Xray 的多跳链式代理。

### ✨ 核心特性

- **WireGuard Warp 与 Aether 核心**：MASQUE（HTTP/3 QUIC 与 HTTP/2）、多 SNI 自动扫描、Warp-on-Warp、实时 MTU 扫描。
- **Foxy**：基于 Fastly MASQUE HTTP/2 的隧道，应用内直接登录。
- **Lantern**：内置引擎，节点健康检测与自动优选。
- **SHARD**：TLS ClientHello 分片，规避 DPI，自动节点发现与 MTU 扫描。
- **Psiphon**：`psiphon-tunnel-core`，CDN 前置与纯净 IP。
- **Tor**：Lyrebird（obfs4、Snowflake、WebTunnel）与 Meek，出口国家定向。
- **Xray (V2Ray)**：支持您自己的 VLESS、VMess、Trojan、Shadowsocks、SOCKS、Hysteria2 配置与订阅，自动测试。
- **🔗 链式代理**：Psiphon over WARP、Tor over WARP、WARP over V2Ray。
- **TUN 与分流**：基于 VpnService，可选 Zeptun、Hev、tun2socks 内核，零 DNS 泄漏；按应用/域名分流（每个配置独立）；Kill Switch 与局域网共享。
- **语言**：英语、波斯语（RTL）、俄语、中文。

### 📄 许可证

**GNU AGPL-3.0**。

---

<div align="center"><i>Developed for freedom of access, extreme resilience, and modern circumvention.</i></div>
