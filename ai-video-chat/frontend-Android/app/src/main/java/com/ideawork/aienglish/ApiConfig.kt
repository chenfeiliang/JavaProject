package com.ideawork.aienglish

object ApiConfig {
    // 火山引擎大模型 API 配置
    const val VOLCANO_API_KEY = "5250d239-db9f-4cfc-bc68-2f184ba7bedd"
    // 语音识别 API 配置（火山引擎）
    const val ASR_API_KEY = "1c5e8d80-e12b-4cf1-b85a-57e8f289f953"
    // API base URL - 大模型
    const val API_BASE_URL = "http://paulchen.gnway.cc/api/volcano/"
    // 火山语音识别 提交任务 URL
    const val VOLC_ASR_SUBMIT_URL = "https://openspeech.bytedance.com/api/v3/auc/bigmodel/submit"
    // 火山语音识别 查询结果 URL
    const val VOLC_ASR_QUERY_URL = "https://openspeech.bytedance.com/api/v3/auc/bigmodel/query"
    // 音频上传 URL - 上传音频得到可访问URL
    const val UPLOAD_AUDIO_URL = "http://paulchen.gnway.cc/api/upload/audio"
}
