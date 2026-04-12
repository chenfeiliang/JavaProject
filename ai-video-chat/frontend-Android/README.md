# AI英语练习 Android App

## 功能特点
- 按住录音，松手识别
- 支持中文/英文识别语言切换
- 支持话题选择（日常对话/旅游出行/职场英语/考试备考）
- AI自动分析语法/发音/词汇，给出反馈
- AI英文回复自动语音播放
- 每条消息支持跟读/复制/收藏
- 原生Android Speech Recognizer 语音识别，不需要云端API（也可配置云端）
- 支持打包APK直接安装到手机

## 环境要求
- Android Studio Hedgehog | 2022.1.1+
- Gradle 8.2+
- MinSdk 24 (Android 7.0+)
- TargetSdk 34

## 打包APK步骤
1. 用Android Studio打开 `frontend-Android` 目录
2. 等待gradle sync完成
3. 点击 `Build -> Generate Signed Bundle / APK`
4. 按照指引创建keystore或者选择debug
5. 生成APK文件在 `app/build/outputs/apk/`

## 配置API
打开 `app/src/main/java/com/ideawork/aienglish/ApiConfig.kt` 修改：
```kotlin
object ApiConfig {
    // 火山引擎大模型API配置
    const val VOLCANO_API_KEY = "your-api-key-here"
    // API base URL - 填写你的前端服务地址 http://your-domain/api/volcano/
    const val API_BASE_URL = "http://paulchen.gnway.cc/api/volcano/"
}
```

## 功能对应网页版
所有功能和网页版一致：
- AI回复格式相同，解析方式相同
- 使用Android原生语音识别（比网页兼容性更好）
- TTS文字转语音原生支持
- 自带手动输入备选，语音识别不可用时可以手动打字
- 只在请求AI对话时联网

## 语音识别说明
- 默认使用 Android 系统自带语音识别，任何支持语音识别的输入法都可以使用
- 如果系统语音识别不可用，自动回退到 **火山引擎云端语音识别**（已配置API KEY）
- 如果火山语音识别也不可用，APP会提示你点击右侧"输入"按钮手动输入文字
- 手动输入完全可用，所有AI分析功能都正常工作

## 签名
- 调试版：debug keystore，可直接测试
- 发布版：需要你自己创建签名keystore
- 调试版：debug keystore，可直接测试
- 发布版：需要你自己创建签名keystore
- 调试版：debug keystore，可直接测试
- 发布版：需要你自己创建签名keystore
