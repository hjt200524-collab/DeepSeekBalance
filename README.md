# DeepSeek余额显示

一个 Android 小应用：打开即可查看 DeepSeek 开放平台账户余额，支持桌面小组件，并有鲸鱼娘立绘。

> **本项目使用 DeepSeek 辅助开发**（DeepSeek AI 参与编写代码、设计界面与排查问题）。
>
> 作者：**阿飘** ｜ B 站 UID：[1006912533](https://space.bilibili.com/1006912533)
>
> 当前版本：**1.0 beta**

---

## ⚠️ 免责声明

> **此软件绝对没有任何病毒。下载请在 GitHub 下载；第三方下载携带病毒概不负责，因为本软件是开源免费的。**

- 请只在 **GitHub 本仓库**（以及本仓库的 Releases 页面）下载安装包。
- 任何第三方网站、网盘、群聊转载的安装包都**与本项目作者无关**，作者不对其安全性负责。
- 本项目完全开源，欢迎任何人审查源码；如不放心，也可以自行编译，源码就在本仓库。
- 本项目**永久开源免费**，可随意修改；修改或二次发布时请保留原作者名称「阿飘」，且**不可用于盈利**。

---

## ✨ 功能

- 输入一次 DeepSeek API Key（仅保存在本机），打开应用即自动查询余额。
- 主界面：左上角显示余额（总额 / 充值余额 / 赠送余额 / 币种 / 更新时间），右上角设置，右下角鲸鱼娘立绘。
- 一键打开 DeepSeek 开放平台创建 API Key / 查看用量页面。
- 桌面小组件（Widget）：显示余额，约 30 分钟自动刷新一次，也可手动刷新。
- 设置菜单：注意事项、重置 API Key。
- 无联网服务端，不收集任何数据；Key 只发往 `api.deepseek.com`。

## 📥 下载与安装

1. 在本仓库 **Releases** 页面下载最新 APK（或 `release/DeepSeekBalance-v1.0-beta.apk`）。
2. 传到手机，点击安装；首次安装需允许「安装未知来源应用」。
3. 打开 App，填入 API Key（可在 [platform.deepseek.com/api_keys](https://platform.deepseek.com/api_keys) 创建），点「保存并查询」。

## 🧩 桌面小物件

本软件自带**桌面小物件（小组件）**，可添加到手机桌面直接显示余额：

1. 先在 App 里保存好 API Key。
2. 回到手机桌面，长按空白处 → 选择「小物件 / 小组件 / 小部件」（不同品牌手机叫法不同）。
3. 找到本应用的小物件「DeepSeek 余额」，长按拖动到桌面即可。
4. 小物件上显示余额，点右上角**刷新按钮**可手动刷新，约每 **30 分钟**自动更新一次；点击小物件可回到 App。

## 🎨 鲸鱼娘图标

应用图标与主界面立绘中的鲸鱼娘形象，由哔哩哔哩 UP 主 **月匠**（UID：[345797244](https://space.bilibili.com/345797244)）授权本开源项目使用，版权归原作者所有。未经原作者授权，请勿用于其他用途。

## 🔧 构建

- Android Gradle Plugin 8.2.2 + Gradle 8.7 + JDK 17。
- compileSdk / targetSdk 34，minSdk 26（Android 8.0），包名 `com.deepseek.balance`。
- 不依赖任何第三方库（无 androidx / okhttp），仅使用 Android 平台 API。

用 Android Studio 打开本目录，`Build > Build Bundle(s) / APK(s) > Build APK(s)` 即可。或命令行：

```bash
./gradlew assembleDebug
```

产物在 `app/build/outputs/apk/debug/app-debug.apk`。

## 📄 许可

本项目采用「永久开源免费 · 保留署名 · 禁止商业用途」许可，详见 [LICENSE](LICENSE)。

## 🙏 致谢

- [DeepSeek](https://www.deepseek.com/)：AI 辅助开发。
- 所有使用、反馈与支持本项目的朋友。
