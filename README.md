# 运动打卡 · MoveCheck

运动打卡是一款离线 Android 应用。运动后点一下「今日打卡」，当天的格子就会变绿。没打卡的日子保持灰色，白框标出今天。

**[下载 APK（约 25 KB）](https://github.com/xiaxingtianxia2-glitch/MoveCheck/releases/latest/download/MoveCheck-v1.0.apk)** · [版本说明与源码](https://github.com/xiaxingtianxia2-glitch/MoveCheck/releases/latest) · Android 8.0 及以上

## 实机截图

### 竖屏 · 分段查看

<img src="screenshots/portrait.jpg" width="300" alt="竖屏：全年分为三段，每段四个月，右上角为今日打卡按钮">

### 横屏 · 全年总览

![横屏：从一月到十二月连续展示全年的运动记录](screenshots/landscape.jpg)

## 使用说明

- 每天只能为当天打卡一次，不补签。日期跟随手机本地时间，跨年自动切换。
- 点击年份旁的箭头回看往年记录，右下角显示所选年份的累计打卡天数。
- 无需账号，不申请联网权限。记录只保存在本机，卸载或清除应用数据会删除记录。

## 从源码构建

构建脚本面向 Ubuntu 24.04 ARM64，需要 Bash、Python 3、APT 和 dpkg。启用 universe 软件源并更新 APT 索引后，在项目根目录执行：

```sh
bash build.sh
```

首次构建会下载并校验 Ubuntu 工具包，解压到项目同级的 `.movecheck-sdk`。脚本编译应用、运行日历与记录测试，随后生成并验证 `build/movecheck.apk`。

签名密钥保存在构建者自己的 `~/.local/share/movecheck/`，不随源码分发。自行构建的版本签名不同，不能直接覆盖安装发布版。
