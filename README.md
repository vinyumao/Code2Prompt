# Code2Prompt

一个 Android Studio / IntelliJ Platform 插件：将选中的代码连同文件、行号和所在符号位置，一键复制为适合发送给 AI Coding Agent 的上下文。

## 功能

- 选中代码后，在浮动代码工具栏点击复制图标。
- 编辑器右键菜单提供 **Copy Selection with Context**。
- 默认快捷键：`⌥⌘C`（macOS）。
- 自动识别 Kotlin / Java 的文件路径、选中行号和类/函数位置。

![浮动工具栏入口](screenshots/Shot_2026-08-28_17.26.52.png)

![右键菜单入口](screenshots/Shot_2026-08-28_17.28.07.png)

## 在 Codex 中复制结果（其他 Agent 工具中也可以使用）

![复制后的代码上下文](screenshots/Shot_2026-08-28_17.34.21.png)

## 安装

从 0.1.14 起，最低支持 Android Studio Iguana 2023.2.1 和 IntelliJ IDEA 2023.2（Build 232）。插件使用 IDE 自带的 Java 运行时，无需修改项目 JDK。

推荐直接通过 [JetBrains Marketplace 安装 Code2Prompt](https://plugins.jetbrains.com/plugin/33914-code2prompt-copy-code-context?noRedirect=true)。

如果 Marketplace 尚未提供 0.1.14 或更高版本，可使用 GitHub 安装包。

1. 前往 [GitHub Release 页面](https://github.com/vinyumao/Code2Prompt/releases/latest)，下载最新的 `*-signed.zip` 安装包。
2. 在 Android Studio 或 IntelliJ IDEA 打开 **Settings → Plugins → ⚙ → Install Plugin from Disk…**。
3. 选择下载的 ZIP 文件，并重启 IDE。

Android Studio Iguana 2023.2.1 默认隐藏浮动工具栏。要显示它，请在 **Settings → Advanced Settings** 中取消勾选 **Hide floating toolbar for code editing**。插件会自动注册复制按钮。保持隐藏时仍可使用右键菜单或快捷键。

## 本地开发

当前工程直接使用本机 Android Studio 作为 IntelliJ Platform 依赖。若 Android Studio 不在默认 macOS 安装位置，请修改 `gradle.properties` 中的 `platformPath` 与 `org.gradle.java.home`。

Gradle 使用 Java 17 工具链编译插件。`buildPlugin` 会检查 ZIP 中的字节码版本，检查失败时会阻止签名。

```bash
./gradlew test buildPlugin
```
