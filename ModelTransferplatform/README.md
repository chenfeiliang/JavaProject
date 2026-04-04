# Model Transfer Platform

一个基于 Spring Boot 的模型调用转发平台，同时兼容 OpenAI 和 Anthropic 两种 API 格式。

## 环境要求

- JDK 11+
- Maven 3.6+

## 配置

### 1. 客户端 API Key 配置 (`src/main/resources/client-keys.json`)

配置允许访问此平台的客户端 API Key：

```json
{
  "apiKeys": [
  ]
}
```

### 2. 模型映射配置 (`src/main/resources/model-mapping.json`)

配置用户模型到目标模型的映射关系：

```json
{
  "mappings": [
    {
      "userModel": "glm-4-7",
      "targets": [
        {
          "targetModel": "glm-4-7",
          "targetUrl": "https://ark.cn-beijing.volces.com/api/v3/chat/completions",
          "apiKey": "your-api-key-here"
        }
      ]
    }
  ]
}
```

### 3. 默认回退配置 (`src/main/resources/fallback-model.json`)

当请求的模型未在映射配置中找到时使用的默认配置：

```json
{
  "targetModel": "gpt-3.5-turbo",
  "targetUrl": "https://api.openai.com/v1/chat/completions",
  "apiKey": "your-api-key-here"
}
```

## 接口文档

### OpenAI 兼容接口

#### 1. 聊天补全（非流式）

**POST** `/api/v1/chat/completions`

**请求头：**
```
Authorization: Bearer sk-your-api-key-here
Content-Type: application/json
```

**请求体：**
```json
{
  "model": "gpt-3.5-turbo",
  "messages": [
    {
      "role": "user",
      "content": "Hello, how are you?"
    }
  ],
  "temperature": 0.7,
  "max_tokens": 100,
  "top_p": 1.0
}
```

**响应：**
```json
{
  "id": "chatcmpl-xxx",
  "object": "chat.completion",
  "created": 1234567890,
  "model": "gpt-3.5-turbo",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "I'm doing well, thank you!"
      },
      "finish_reason": "stop"
    }
  ],
  "usage": {
    "prompt_tokens": 10,
    "completion_tokens": 20,
    "total_tokens": 30
  }
}
```

#### 2. 聊天补全（流式）

**POST** `/api/v1/chat/completions/stream`

**请求头：**
```
Authorization: Bearer sk-your-api-key-here
Content-Type: application/json
```

**请求体：** 与非流式接口相同

**响应：** 返回完整的流式响应字符串

---

### Anthropic 兼容接口

#### 1. Messages API（非流式）

**POST** `/api/v1/messages`

**请求头：**
```
Authorization: Bearer sk-your-api-key-here
Content-Type: application/json
x-api-key: client-key-123
anthropic-version: 2023-06-01
```

**请求体：**
```json
{
  "model": "claude-3-opus-20240229",
  "max_tokens": 1024,
  "messages": [
    {
      "role": "user",
      "content": "Hello, how are you?"
    }
  ],
  "temperature": 0.7,
  "top_p": 1.0,
  "top_k": 5
}
```

**响应：**
```json
{
  "id": "msg_xxx",
  "type": "message",
  "model": "claude-3-opus-20240229",
  "stop_reason": "end_turn",
  "stop_sequence": null,
  "usage": {
    "input_tokens": 10,
    "output_tokens": 20
  },
  "content": [
    {
      "type": "text",
      "text": "I'm doing well, thank you!"
    }
  ]
}
```

#### 2. Messages API（流式）

**POST** `/api/v1/messages/stream`

**请求头：** 与非流式接口相同

**请求体：** 与非流式接口相同

**响应：** 返回完整的流式响应字符串

---

## 鉴权

所有接口需要在请求头中携带有效的 API Key：

```
Authorization: Bearer your-client-api-key
```

如果未提供或 API Key 无效，将返回 401 或 403 错误。

### 管理 API Key

使用 `ApiKeyGenerator` 工具来管理客户端 API Key：

**启动方式：**
```bash
mvn exec:java -Dexec.mainClass="com.example.transfer.ApiKeyGenerator" -Dexec.classpathScope=test
```

或者在 IDE 中直接运行 `ApiKeyGenerator.main()` 方法。

**功能菜单：**
1. 生成新的 API Key - 生成格式为 `sk-xxxxxxxxxxxxx` 的 Base64 编码 Key
2. 列出所有 API Key
3. 删除 API Key
4. 验证 API Key
0. 退出

**示例 Key 格式：**
```
sk-OTc2LTExMjM0NTY3LTE3NzM3NjY4MDQzMzc=
```

## 运行

```bash
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`
