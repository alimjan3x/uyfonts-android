# Uyghur Fonts / 维吾尔字体 / ئۇيغۇر خەتلىرى

<p align="center">
  <img src="docs/icon.png" width="128" alt="Uyghur Fonts icon">
</p>

一个离线的 Android 维吾尔字体浏览器，内置 [UyCode/uyfonts](https://github.com/UyCode/uyfonts) 仓库中的 **181 种维吾尔字体**（170 TTF + 11 OTF，UKIJ、ALKATIP 及其他），打开即可用每种字体实时预览维吾尔文字。

An offline Android font browser for Uyghur typefaces, bundling all 181 fonts (170 TTF + 11 OTF) from [UyCode/uyfonts](https://github.com/UyCode/uyfonts) — UKIJ, ALKATIP and others. UI available in Uyghur (RTL), Simplified Chinese and English.

## 下载

- **Release**：<https://github.com/alimjan3x/uyfonts-android/releases/latest>
- 文件名：`UyghurFonts-v1.0.0.apk`
- 包名 `com.alimjan3x.uyfonts` · version 1.0.0 · 最低 Android 7.0 (API 24) · 约 42 MB（字体全部内置，无需联网）

## 功能

- **字体列表实时预览**：每个条目直接用该字体渲染维吾尔文字，字体名、格式、大小、来源一目了然
- **搜索与筛选**：按字体名搜索；按来源筛选（全部 / UKIJ / ALKATIP / 其他）
- **详情页自定义预览**：输入任意文字、拖动字号（16–64sp）、切换深色预览背景
- **维吾尔字母表**：用所选字体展示 32 个维吾尔字母，快速比较字形
- **字体信息**：文件名、格式、大小、来源
- **导出与分享**：一键导出字体文件到 `Download/UyghurFonts/`（Android 10+），或通过系统分享面板发送给其他应用
- **深色模式 / RTL**：跟随系统深色模式，原生支持维吾尔语 RTL 布局

## 界面语言

| 系统语言 | 界面 |
| --- | --- |
| ئۇيغۇرچە (`ug`) | 维吾尔语（RTL） |
| 简体中文 (`zh-CN`) | 中文 |
| 其他 | English |

## 安装

1. 从 Releases 下载 `UyghurFonts-v1.0.0.apk`
2. 允许「安装未知来源应用」后安装
3. 本 APK 使用自签名证书，与未来官方/其他渠道签名不同，无法覆盖安装

> 应用本身不申请任何网络或存储权限。Android 10+ 导出字体使用 MediaStore，无需额外权限；Android 7–9 导出到应用专属目录。

## 从源码构建

环境要求：

- JDK 21
- Android SDK：`platforms;android-37.0`、`build-tools;37.0.0`
- Gradle 9.7.1（使用仓库内 wrapper）

```bash
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew :app:assembleRelease
```

生成未签名 APK：`app/build/outputs/apk/release/app-release-unsigned.apk`，使用 `apksigner` 签名即可。

### 替换或新增字体

把 `.ttf` / `.otf` 文件放进 `app/src/main/assets/fonts/`，重新构建即可。字体来源按文件名前缀自动归类：

- `UKIJ*` → UKIJ
- `ALKATIP*` → ALKATIP
- 其他 → 其他

## 项目结构

```
app/src/main/
├── assets/fonts/                 # 181 个内置字体 (ttf/otf)
├── assets/licenses/              # 上游 uyfonts MIT 许可
├── java/com/alimjan3x/uyfonts/
│   ├── MainActivity.java         # 列表、搜索、筛选
│   ├── FontDetailActivity.java   # 详情预览、字母表、导出/分享
│   ├── FontAdapter.java          # 列表适配器（字体实时渲染）
│   ├── FontRepository.java       # 扫描 assets、分类、大小格式化
│   ├── FontTypefaces.java        # Typeface LruCache
│   ├── FontItem.java             # 字体元数据
│   └── Ui.java                   # 边到边与系统栏适配
└── res/
    ├── layout/                   # activity_main / activity_detail / item_font
    ├── values/                   # 英文默认
    ├── values-ug/                # 维吾尔语 (RTL)
    └── values-zh-rCN/            # 简体中文
```

## 技术栈

- Java 21 + AndroidX（AppCompat、Material 3、RecyclerView）
- AGP 9.5.1 / Gradle 9.7.1 / compileSdk 37 / minSdk 24
- 无第三方网络库、无广告、无追踪，完全离线运行

## 字体来源与许可

- **字体**：[UyCode/uyfonts](https://github.com/UyCode/uyfonts)，MIT License，Copyright (c) 2020 Exmetjan。字体文件原样收录，版权归各字体原作者所有。
- **应用代码**：MIT License，见 [LICENSE](LICENSE)。

英文字体说明 / Credits：All fonts are bundled unmodified from UyCode/uyfonts under the MIT License. The app code is released under the MIT License.
