# 豆包语音_大模型流式语音识别API

# 一、文档概述

本文档详细介绍大模型流式语音识别服务（ASR）的接入方法，基于WebSocket协议实现实时语音识别，包含鉴权配置、协议规范、请求流程、错误处理及Demo说明，适用于各类需要实时语音转文字的开发场景。

# 二、接口信息

## 2.1 接口地址（WebSocket）

- 双向流式模式：`wss://openspeech.bytedance.com/api/v3/sauc/bigmodel`

- 流式输入模式：`wss://openspeech.bytedance.com/api/v3/sauc/bigmodel_nostream`

- 双向流式优化版（推荐）：`wss://openspeech.bytedance.com/api/v3/sauc/bigmodel_async`

## 2.2 模式说明

1. **双向流式**：每输入一包音频数据，服务器立即返回一包识别结果，响应速度快，适用于实时交互场景。

2. **流式输入**：当音频时长超过15秒，或发送完最后一包音频后，服务器统一返回完整识别结果，准确率更高。

3. **双向流式优化版**：仅在识别结果发生变化时返回数据，有效降低网络传输量，首字时延、尾字时延及RTF（实时因子）更优。

## 2.3 发包建议（优化传输效率）

- 单包音频时长：100~200ms

- 发包间隔：100~200ms

- 双向流式最优配置：200ms/包

# 三、鉴权配置（WebSocket建连Header）

WebSocket建立连接时，需在HTTP Header中携带以下鉴权字段，否则会导致建连失败。

|Key|说明|示例|
|---|---|---|
|X-Api-App-Key|火山引擎控制台获取的AppID|123456789|
|X-Api-Access-Key|控制台获取的Access Token|your-access-key|
|X-Api-Resource-Id|语音识别资源ID|volc.bigasr.sauc.duration|
|X-Api-Connect-Id|连接唯一标识（UUID格式）|67ee89ba-7050-4c04-a3d7-ac61a63499b3|
## 3.1 ResourceId可选值

### 3.1.1 豆包流式语音识别模型1.0

- 小时版：`volc.bigasr.sauc.duration`

- 并发版：`volc.bigasr.sauc.concurrent`

### 3.1.2 豆包流式语音识别模型2.0

- 小时版：`volc.seedasr.sauc.duration`

- 并发版：`volc.seedasr.sauc.concurrent`

## 3.2 服务器返回Header

建连成功后，服务器会返回以下Header字段，用于后续问题排查：

- X-Api-Connect-Id：与客户端发送的一致，用于关联连接

- X-Tt-Logid：日志唯一标识，必记，用于排查接口异常

# 四、WebSocket二进制协议规范

所有整数均采用**大端（Big-Endian）**字节序，确保客户端与服务器数据解析一致。

## 4.1 协议帧固定结构

每帧数据严格遵循以下顺序，不可调整：

1. Header（4字节）：帧头部信息

2. Payload Size（4字节）：Payload数据长度

3. Payload（可变长度）：实际传输的数据（JSON/音频二进制）

## 4.2 Header格式（4字节详细说明）

|字节位置（Byte）|位范围（Bit）|字段名称|说明|
|---|---|---|---|
|0|7~4|Protocol version|协议版本，目前仅支持0b0001（v1）|
|0|3~0|Header size|头部长度，固定为0b0001（对应4字节）|
|1|7~4|Message type|消息类型，取值见4.3|
|1|3~0|Flags|消息标记，取值见4.3|
|2|7~4|Serialization|序列化方式，取值见4.3|
|2|3~0|Compression|压缩方式，取值见4.3|
|3|7~0|Reserved|保留字段，固定填0x00|
## 4.3 核心字段取值规范

- **Message type（消息类型）**

    - 0b0001：Full client request（客户端完整请求，包含配置信息）

    - 0b0010：Audio only request（客户端仅发送音频数据）

    - 0b1001：Full server response（服务器完整响应，包含识别结果）

    - 0b1111：Error response（服务器错误响应）

- **Flags（消息标记）**

    - 0b0000：无sequence（序列）

    - 0b0001：带正sequence（普通音频包）

    - 0b0010：最后一包音频，无sequence

    - 0b0011：最后一包音频，带负sequence

- **Serialization（序列化方式）**

    - 0b0000：无序列化（音频数据无需序列化）

    - 0b0001：JSON序列化（请求配置、响应结果使用）

- **Compression（压缩方式）**

    - 0b0000：无压缩

    - 0b0001：Gzip压缩（推荐，减少数据传输量）

# 五、请求流程（完整接入步骤）

客户端接入需严格遵循以下流程，否则会导致识别失败或数据异常：

1. 建立WebSocket连接：携带鉴权Header，连接指定的接口地址。

2. 发送Full client request：携带用户配置、音频参数、请求参数等核心信息。

3. 连续发送Audio only request：按发包建议，逐包发送音频二进制数据。

4. 发送最后一包音频：标记为最后一包（Flags=0b0011），告知服务器音频传输完毕。

5. 接收Full server response：服务器返回完整的语音识别结果。

# 六、请求消息详细说明

## 6.1 Full client request（客户端完整请求）

### 6.1.1 消息结构

```Plain Text
[Header]
[Payload Size（4字节）]
[Payload（JSON格式 + 可选Gzip压缩）]
```

### 6.1.2 Payload必选字段（JSON）

```Plain Text
{
  "user": {
    "uid": "android_demo"  // 用户唯一标识，自定义，如设备ID、用户ID
  },
  "audio": {
    "format": "wav",       // 音频格式，固定为wav
    "codec": "raw",        // 音频编码，固定为raw（原始PCM）
    "rate": 16000,         // 采样率，固定为16000Hz（必填）
    "bits": 16,            // 位深，固定为16bit（必填）
    "channel": 1           // 声道数，固定为1（单声道，必填）
  },
  "request": {
    "model_name": "bigmodel"  // 模型名称，固定为bigmodel（必填）
  }
}
```

### 6.1.3 Payload常用可选参数

- enable_itn：布尔值，是否开启数字标点规范化，默认true。

- enable_punc：布尔值，是否自动添加标点，默认true。

- enable_ddc：布尔值，是否开启语义顺滑优化，默认false。

- show_utterances：布尔值，是否返回分句识别信息，默认false。

- enable_nonstream：布尔值，是否开启二遍识别（仅双向流式优化版支持），默认false。

- end_window_size：整数，静音判停时长（ms），默认800ms。

- language：字符串，语言类型，仅流式输入模式（bigmodel_nostream）支持设置。

## 6.2 Audio only request（客户端音频请求）

### 6.2.1 消息结构

```Plain Text
[Header]
[Payload Size（4字节）]
[Sequence（4字节，可选）]
[Payload（音频二进制数据）]
```

### 6.2.2 包类型说明

- 普通音频包：Flags=0b0001，携带正sequence（从1开始递增，不可重复）。

- 最后一包音频：Flags=0b0011，携带负sequence（与最后一个普通包的sequence绝对值一致，如普通包sequence=10，最后一包为-10）。

# 七、响应消息详细说明

## 7.1 Full server response（服务器完整响应）

### 7.1.1 消息结构

```Plain Text
[Header]
[Sequence（4字节）]
[Payload Size（4字节）]
[Payload（JSON格式，无压缩）]
```

### 7.1.2 响应结果示例（JSON）

```Plain Text
{
  "audio_info": { "duration": 3696 },  // 音频总时长（ms）
  "result": {
    "text": "这是字节跳动，今日头条母公司。",  // 完整识别文本
    "utterances": [  // 分句识别信息（show_utterances=true时返回）
      {
        "definite": true,  // 是否为确定识别结果
        "start_time": 0,   // 分句开始时间（ms）
        "end_time": 1705,  // 分句结束时间（ms）
        "text": "这是字节跳动，"  // 分句文本
      }
    ]
  }
}
```

## 7.2 Error response（服务器错误响应）

### 7.2.1 消息结构

```Plain Text
[Header]
[Error code（4字节）]
[Error size（4字节）]
[Error message（UTF-8编码字符串）]
```

### 7.2.2 常见错误码说明

|错误码|错误含义|排查建议|
|---|---|---|
|20000000|请求成功|正常响应，无需排查|
|45000001|请求参数无效|检查Full client request的Payload字段是否完整、格式是否正确|
|45000002|空音频|检查音频采集是否正常，是否发送了空的音频包|
|45000081|等包超时|检查网络连接，确保音频包发送间隔符合建议（100~200ms）|
|45000151|音频格式不正确|确认音频格式为wav、编码为raw、采样率16000Hz、位深16bit、单声道|
|55000031|服务器繁忙|稍后重试，或检查资源ID是否正确、并发是否超限|
# 八、Demo下载

提供多语言Demo，可直接下载调试，快速接入服务：

- Python Demo：sauc_python.zip

- Go Demo：sauc_go.zip

- Java Demo：sauc.zip

# 九、使用说明

1. 全选本文Markdown内容，粘贴到记事本或Markdown编辑器中。

2. 保存文件，命名为「豆包语音_大模型流式语音识别API.md」，即可正常编辑、查看、打印。

3. 接入开发时，严格遵循本文档的协议规范、请求流程，避免因参数错误、格式异常导致识别失败。
> （注：文档部分内容可能由 AI 生成）