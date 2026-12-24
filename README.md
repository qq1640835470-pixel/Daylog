# 练记 Daylog

Android 离线饮食、训练、体重和自由随记应用，搭配 Windows 局域网接收器。可选通过本机 Codex CLI 在同一会话生成日报。

## 使用

详见 [Windows 与手机使用指南](README.txt)。已提供 Daylog.apk 和 Daylog.exe。首次启动自动复制 HANDOFF.md 模板到 Journal。只需要本地文件时选择 03-LocalOnly.cmd。开启 01-Daily.cmd 后，个人摘要、历史补记和随记将发给当前登录的 Codex 账号，消耗额度。请只在可信私人网络上使用。

## 构建

- Android 在 Linux 准备 JRE 21、ECJ 3.38、Android SDK Platform 35 和 Build Tools 35.0.0。将 SDK 根目录设置为环境变量 SDK，其下应有 ecj.jar、android-35/android.jar、android-15/aapt 等文件。设置 STOREPASS 环境变量后运行 bash build.sh。请保管自己的签名密钥。
- Windows 在项目根目录使用 Go 1.24.4 执行 go test 和 go build -o Daylog.exe .。
- index.html 包含可更换的示例训练和饮食模板。Java 文件为安卓端源码，Go 文件为电脑端源码。

## 隐私

仓库仅含通用交接模板。请勿将私人摘要写入被跟踪的文件。接收器建议部署在单独的非 Git 工作目录。保管好配对码、.private 和 Journal 目录。
