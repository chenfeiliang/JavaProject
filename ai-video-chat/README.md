# AI英语对话练习 - 语音对话H5

基于Vue 3 + Vite + Vant 4开发的AI英语对话练习应用，支持实时视频交互、语音识别与合成、AI对话功能。

## 项目结构

```
ai-video-chat/
├── frontend/               # 前端项目
│   ├── src/
│   │   ├── api/            # API接口层
│   │   │   ├── config.js   # API配置（环境变量）
│   │   │   ├── asr.js      # 语音识别服务
│   │   │   ├── tts.js      # 语音合成服务
│   │   │   └── chat.js     # 对话服务
│   │   ├── components/     # 组件层
│   │   │   └── AIAvatar.vue # AI头像组件
│   │   ├── App.vue         # 主页面
│   │   └── main.js         # 入口文件
│   ├── public/             # 静态资源
│   ├── index.html          # HTML模板
│   ├── package.json        # 前端项目配置
│   └── vite.config.js      # Vite配置
└── backend/                # 后端项目（待开发）
```

## 技术栈

| 技术类别 | 技术选型 | 说明 |
|---------|---------|------|
| 核心框架 | Vue 3 + Vite | 轻量化、响应式，快速构建 |
| UI组件库 | Vant 4 | 移动端专用组件库 |
| 请求工具 | Axios | API调用工具 |
| 语音识别 | Web Speech API | 浏览器原生，免费使用 |
| 语音合成 | Speech Synthesis API | 浏览器原生，免费使用 |
| AI对话 | 火山引擎 | 智能对话，需API密钥 |
| 视频处理 | WebRTC | 浏览器原生视频流API |

## 快速开始

### 1. 安装依赖

```bash
npm run install:frontend
```

### 2. 配置环境变量（可选）

在 `frontend/` 目录创建 `.env` 文件配置火山引擎API信息：

```env
# 火山引擎
VUE_APP_VOLCANO_BASE_URL=https://ark.cn-beijing.volces.com/api/coding/v3
VUE_APP_VOLCANO_API_KEY=your_api_key
```

**注意**：如果不配置火山引擎API密钥，应用将以模拟模式运行（返回预设回复）。

### 3. 启动开发服务器

```bash
npm run dev:frontend
```

访问 http://localhost:3000

### 4. HTTPS配置（重要）

浏览器要求HTTPS环境才能调用摄像头和麦克风。开发时可以使用：

**选项1：使用localhost**
```bash
# 默认支持，无需额外配置
```

**选项2：使用本地HTTPS**
```bash
# 安装mkcert工具
# 使用mkcert生成本地证书
npm install -g mkcert
mkcert -install
mkcert localhost
```

**选项3：部署到支持HTTPS的服务器**
- 阿里云OSS
- 腾讯云COS
- 自己的HTTPS服务器

### 5. 生产打包

```bash
npm run build:frontend
```

打包后的文件在 `frontend/dist/` 目录，可部署到任何静态服务器。

## 功能说明

### 视频功能

- **开启/关闭摄像头**：调用手机前置摄像头，实时显示用户画面
- **AI头像展示**：显示静态AI头像，说话时有动画效果
- **分屏显示**：用户视频+AI头像左右分屏，适配手机端

### 语音功能

- **开启/关闭麦克风**：调用浏览器语音识别API
- **实时识别**：语音识别过程中实时显示识别文字
- **自动发送**：识别完成后自动发送给AI处理
- **AI语音播放**：将AI回复文字合成为语音播放

### 对话功能

- **消息展示**：显示用户和AI的对话历史
- **AI思考状态**：显示AI正在思考的动画效果
- **清空对话**：支持清空历史对话记录
- **手动发送**：支持输入框手动发送消息

## API接口

### 语音识别（ASR）

**使用浏览器原生Web Speech API**：
- 无需API密钥
- 直接在浏览器运行
- 支持英语识别
- 免费使用

### 语音合成（TTS）

**使用浏览器原生Speech Synthesis API**：
- 无需API密钥
- 支持多种语音
- 免费使用

### 对话服务

**火山引擎 API**：
- 需要配置火山引擎API密钥
- 支持英语对话
- 可自定义对话风格

**模拟模式**：
- 无需API密钥
- 返回预设回复
- 适合开发测试

## 注意事项

### HTTPS要求

调用摄像头和麦克风必须满足以下条件之一：
1. 使用 `localhost` 访问
2. 使用 `127.0.0.1` 访问
3. 使用 HTTPS 访问（生产环境必须）

### 权限要求

首次使用需要用户授权：
- 摄像头权限
- 麦克风权限

请在应用中明确提示用户开启权限。

### 浏览器兼容

**推荐浏览器**：
- Chrome（Android/iOS）
- Safari（iOS）
- Edge
- 微信内置浏览器（需特殊处理）

**注意**：部分浏览器可能不支持Web Speech API，需要提供降级方案。

## 开发建议

### 调试技巧

1. **使用浏览器开发者工具**
   - 查看控制台日志
   - 检查API调用情况
   - 调试网络请求

2. **测试不同场景**
   - HTTPS环境 vs HTTP环境
   - 不同浏览器兼容性
   - 不同手机屏幕尺寸

3. **模拟数据**
   - 在没有API密钥时使用模拟数据
   - 方便前端开发调试

### 性能优化

1. **降低视频分辨率**
   - 手机端建议720P以下
   - 可减少卡顿

2. **异步加载**
   - 避免页面阻塞
   - 使用Promise.all并行请求

3. **资源压缩**
   - 使用Vite构建压缩
   - 减少资源大小

## 常见问题

### 问题：无法调用摄像头

**原因**：不是HTTPS环境
**解决**：
- 使用localhost访问
- 或配置HTTPS证书
- 或部署到HTTPS服务器

### 问题：语音识别不工作

**原因**：浏览器不支持Web Speech API
**解决**：
- 检查浏览器版本
- 使用Chrome或Safari浏览器

### 问题：AI响应慢

**原因**：网络延迟或API限流
**解决**：
- 添加加载提示
- 优化请求频率

## 后续扩展

1. **发音评分功能**
   - 集成语音识别API的评分接口
   - 实时显示发音评分

2. **多对话场景**
   - 日常英语
   - 商务英语
   - 面试英语

3. **用户记录**
   - 保存对话历史
   - 生词收藏
   - 发音记录

4. **多AI角色**
   - 外教
   - 同学
   - 面试官

## 部署建议

### 静态服务器部署

**阿里云OSS**：
```bash
# 上传frontend/dist目录到OSS
# 配置HTTPS域名
```

**腾讯云COS**：
```bash
# 上传frontend/dist目录到COS
# 配置HTTPS域名
```

**Nginx部署**：
```nginx
server {
    listen 443 ssl;
    server_name your-domain.com;

    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;

    location / {
        root /path/to/frontend/dist;
        index index.html;
        try_files $uri = /index.html;
    }
}
```

## License

MIT