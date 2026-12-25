# 自律 OS · v1.5 交付包

一个人的自律打卡 App：起床洗漱拍照、出门定位/实拍、健身、心情日记，四项全达成才在日历上"点亮"当天表情。

> **2026-12-26 v1.7.8 小苗变聪明**：本地检索换成纯前端 BM25（中文二字切词，不再依赖手写问法/停用词规则，任何新说法按相关度命中日记和打卡）；新增通用工具 `list_days`（按日期范围看每天索引、可分页），`search_diary` 改用全文相关度，工具循环最多 6 轮；默认模型升级为免费 GLM-4.7-Flash，设置里可切换模型（智谱 Key 不绑定模型）；新增长期记忆（每隔几轮自动提炼关于你的事实，下次对话自动带上，可在聊天 ✎ 与设置里查看/清空）。已打包 `dist/zilv-os-v1.7.8.apk`（versionCode 45）。

> **2026-12-26 v1.7.7**：小苗支持“第一次写日记写了什么 / 最早的一篇 / 最后一篇 / 最近一次”这类最高级问法——发消息前本机直接定位最早或最近一篇有正文的日记（不受“第一次”等词是否出现在正文影响），并在概览里附最早/最近日期；`search_diary` 新增 `which=earliest/latest/dates`，可列出全部有日记的日期，支持“第二早”追问。已打包 `dist/zilv-os-v1.7.7.apk`（versionCode 44）。

> **2026-12-26 v1.7.6 小苗数据技能**：小苗现在能读全部历史打卡和日记。发消息前本机先解析问题里的日期与关键词（上周二 / 12月3日 / 上个月 / N天前 / 最近 / 2026-12-03 …），从 `S.days` 全部记录里检索相关原文再交给模型；同时接入 GLM function calling，模型可自行调用 `search_diary` / `read_day` / `diary_stats` 连续查（支持「再往前一天」等追问），不支持 tools 的模型自动回退普通对话。提示词明确用户已授权，不再出现「这是隐私读不了」。发送近况和命中片段，不传照片。设置页补充了读取范围说明。已打包 `dist/zilv-os-v1.7.6.apk`（versionCode 43）。

> **2026-11-29 v1.5.0 改版（暮色深空 · Dark Focus）**：全 App 换用「方案B · 暮色深空 Dark Focus」设计语言——夜间深夜蓝玻璃画布（#060911/#0C111C）+ 背景柔光斑（.blobs blur 46px）+ 荧光青柠 #B4D45A 强调与青柠→暖黄渐变（--grad），日间为浅色磨砂玻璃（#EDF1F8 画布 + rgba 白卡片）；问候语 30px/800、关键字渐变高亮，右上角改日/夜胶囊开关（滑块 + 当前模式标签）；金句卡加高（82→100px）并与问候语拉开间距，保留左右双栏与完整书摘详情弹窗；2×2 任务卡改左对齐版式（图标左上 36px、名称沉底、右上 22px 勾选圈、完成光晕），**打卡照片/表情以 36px 缩略图固定在卡片右下角**；今日作息卡改渐变侧条 + 23px 大号时间 + 「起床→就寝」进度条（渐变填充 + 发光圆点）；底栏玻璃质感 + 选中青柠光晕。**微信读书划线直达书内章节**：内置 Web 端 ID→hash 编码算法（已用真实数据验证 bookId 573976→b2632d7058c218b269e80c0），划线条目升级 v3 携带 bookId/chapterUid，拼官方 `/web/reader/{书hash}k{章节hash}` 深度链接，App 内直达该划线所在章节；无章节信息时回退书籍详情页，无 bookId 时回退站内搜索。划线池升级 `selfdrive.wrp.v3`。已打包 `dist/zilv-os-v1.5.0.apk`（versionCode 24）。新效果见 `预览/今日页-暮色深空-夜间.png`。

> **2026-11-28 v1.4.0 改版（温柔新拟态 · 晨光玻璃）**：全 App 换用「Soft Clay & Frosted Daylight」设计语言——暖米白画布 #F7F5F0、毛玻璃卡片（rgba 白 0.72–0.78 + blur 16px）、清透薄荷琉璃绿 #2E8B6E/#6EC4A7 强调、多层弥散阴影 + 顶部微高光；金句卡改左右双栏（右侧竖版书封 42×56），点击弹出完整书摘详情弹窗（封面大图 + 书名作者 + 「在微信读书中打开」按钮）；2×2 任务卡均分剩余高度（20px 圆角），完成态变薄荷琉璃绿，实拍照片直接替换任务图标（44px、14px 圆角、cover、完成角标）；今日作息条 52px 紧凑排布，临近就寝用柔和暖杏提示；底部导航改毛玻璃（54–56px + 安全区）；全局柔和阻尼动效 cubic-bezier(0.22,1,0.36,1) 并尊重 prefers-reduced-motion；数字启用 tabular-nums。**修复微信读书跳转**：AndroidManifest 增加 `<queries>` 包可见性声明、openUrlSmart 改为直接拉起（去掉不可靠的 resolveActivity 预检），金句可直达微信读书 App。已打包 `dist/zilv-os-v1.4.0.apk`（versionCode 23）。新效果见 `预览/今日页-晨光玻璃.png`。

> **2026-11-28 UI 改版（手绘纸质风）**：浅色主题全面改为手账纸质风格——天空蓝（#C9E1F4）渐变页底（米色 #FDFAE1）、纸白卡片（#FEFFFF，不规则纸边）、今日任务四色卡（米黄/蜜桃/豆绿/藕紫）、金句卡爱心涂鸦、草地绿（#BCD98A）底部标签栏（草丛长在栏顶）、楷体手写风标题并统一字体字号层级。深色主题保持不变。此改动仅涉及 `自律OS.html`（已同步 `安卓工程/assets/index.html`），**尚未打包新 APK**——要发布到手机请按「五、重新打包」操作并相应提升 `VER_CODE`/`VER_NAME`/`APP_VERSION` 与 `version.json`。新效果见 `预览/今日页-手绘风.png`。

## 一、这一版改了什么（v1.3 / versionCode 4）

1. **重做心情表情 + 月度日历 UI**：换成小清新水彩风的 5 档表情（丧 / 平静 / 开心 / 愤怒 / 烦恼），月度展示只显示「日期 + 自己的表情」，去掉了原来把日期和表情用绿色高亮框起来的样式，整体走方格纸小清新风格。
2. **日历点亮逻辑**：
   - 当天什么都没记 → 浅灰空色块；
   - 只记了心情、其他三项不全 → 表情 40% 透明度（半透明）；
   - 四项打卡全部完成 → 表情 100% 全亮。
3. **修复通知 / 闹钟不生效**：旧版用 Web Notification API，而 Android WebView 不支持，所以点「系统通知」会提示"这台设备不支持通知"。v1.3 改为走原生桥接（`NativeUI`），用系统 `NotificationManager` 发通知，并用 `AlarmManager` 调度后台起床 / 就寝提醒，**App 被杀也能响**。
4. **设置里新增版本更新**：显示当前版本号，点「检查更新」会拉取 GitHub 上的 `version.json`，有新版就下载并覆盖安装（需同签名）。详见下文「开启自动更新」。

## 二、安装

- 直接安装 `自律OS-v1.3.apk`。包名 `com.selfdrive.os`、签名与之前一致（SHA-256：`5cc30830…7ed2`），**覆盖安装不会清数据**，打卡与日记都在。
- 如果系统拦了"未知来源"，在设置里允许本次安装即可。

### 小米（MIUI）让闹钟/通知稳定响的额外设置

小米对后台管得比较严，装完后建议顺手开一下（一次性）：

1. **通知**：设置 → 通知与状态栏 → 通知管理 → 找到「自律 OS」→ 打开「允许通知」，并打开「悬浮通知」「锁屏通知」。
2. **自启动**：设置 → 应用设置 → 应用管理 → 自律 OS → 打开「自启动」（否则清后台后闹钟可能不响）。
3. **省电策略**：同上页面 → 省电策略 → 选「无限制」。
4. **精确闹钟**（Android 12+）：系统会自动授权；若发现闹钟不准点，在 App 通知设置里确认「闹钟和提醒」已开。

在 App 内：设置 → 提醒 → 打开「系统通知」开关，会自动跳到系统通知设置页引导你开启。

## 三、开启自动更新（GitHub 托管）

> ✅ **本仓库已配置好自动更新**：`自律OS.html` 顶部的 `UPDATE_JSON_URL` 已指向 `https://raw.githubusercontent.com/bsssst99-collab/zilv-os/master/version.json`，`version.json` 的 `apkUrl` 已指向 Releases 下载地址。下面的步骤仅供**将来发新版**时参考。

App 内「检查更新」会读取一个 JSON 来判断是否有新版。以后改完发新版，手机上点一下就能更新：

1. **建仓库**：在 GitHub 新建一个仓库（比如 `zilv-os`），把本交付包推上去。
2. **上传 APK**：在仓库的 **Releases** 里发一个 `v1.3.0`，把 `自律OS-v1.3.apk` 作为附件上传，得到下载地址。
3. **填 `version.json`**：把根目录的 `version.json` 里的 `apkUrl` 改成上一步的下载地址，`version` 改成最新版本号。`version.json` 也放在仓库根目录。
4. **告诉 App 去哪查**：打开 `自律OS.html`，找到顶部的：
   ```js
   const UPDATE_JSON_URL = "";
   ```
   改成 `version.json` 的原始地址，例如：
   ```js
   const UPDATE_JSON_URL = "https://raw.githubusercontent.com/你的用户名/zilv-os/main/version.json";
   ```
5. 重新打包（见下一节），把新 APK 装到手机。之后每次发新版：改 `自律OS.html` 里的 `APP_VERSION` + `build_apk.sh` 里的 `version-name`，打包后上传到 Releases，并把 `version.json` 的 `version`/`apkUrl` 更新一下，手机上点「检查更新」就会下载覆盖安装。

> 覆盖安装的前提：**包名相同 + 签名相同**。签名密钥是 `安卓工程/签名/selfdrive.jks`（alias `selfdrive`，口令 `selfdrive2026`），千万别丢、别换。

## 四、目录

```
自律OS.html                 网页版源码（单文件，自包含）
自律OS-v1.3.apk             安卓安装包（targetSdk 32 / minSdk 21）
version.json                更新信息（GitHub 托管后填地址）
素材/                       旧版表情（已弃用）
素材/新表情/                 v1.3 水彩风 5 张心情表情 PNG（丧/平静/开心/愤怒/烦恼）
安卓工程/                   Android 源码（Manifest + Java + 资源 + assets/index.html）
安卓工程/src/com/selfdrive/os/
  MainActivity.java         WebView 宿主
  NativeUI.java             网页↔原生桥（主题/通知/闹钟/更新）
  Notify.java               通知渠道与发送
  AlarmSched.java           AlarmManager 后台闹钟调度
  AlarmReceiver.java        闹钟到点接收器
  BootReceiver.java         开机 / 覆盖安装后重建闹钟
  FileProviderLite.java     拍照与安装 APK 的文件共享
安卓工程/签名/selfdrive.jks 签名密钥（升级必须用同一把，别丢）
build_apk.sh                一键重打包脚本
预览/                       界面截图
```

## 五、重新打包（改完代码后）

依赖：JDK 17、Android SDK（build-tools 33.0.2、platforms/android-33）。

```bash
export ANDROID_HOME=/opt/android-sdk     # 改成你的 SDK 路径
./build_apk.sh
```

脚本会：
1. 把 `自律OS.html` 同步到 `安卓工程/assets/index.html`；
2. 编译 Java → dex → 打包 → 签名；
3. 输出 `自律OS-v1.3.apk` 并校验签名。

版本号在 `build_apk.sh` 顶部的 `VER_CODE` / `VER_NAME`，以及 `自律OS.html` 顶部的 `APP_VERSION`（两处要一致）。

> 构建须用 JDK 17：`build-tools 33.0.2` 里的 D8 与 JDK 25 不兼容（会抛 NPE），脚本里已默认指向 JDK 17。

## 六、数据

- 全部存在 WebView 的 localStorage，键名 `selfdrive.v1`；结构 `{settings, days:{"YYYY-MM-DD":{wake,out,gym,mood}}, flags}`。
- 照片只留最近 24 天，压缩到最长边 620px。
- 设置页可导出/导入 JSON 备份。

## 七、素材许可

v1.3 心情表情为按参考风格重新绘制的水彩风素材；旧版表情取自 Microsoft Fluent Emoji（MIT License）。
