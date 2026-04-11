// AI API配置
// 注意：生产环境请使用环境变量，不要将密钥暴露在前端代码中

export const AI_CONFIG = {
  // 火山引擎大模型配置
  volcano: {
    // 使用 Vite 代理，避免 CORS 问题
    baseUrl: '/api/volcano',
    apiKey: import.meta.env.VITE_VOLCANO_API_KEY || '5250d239-db9f-4cfc-bc68-2f184ba7bedd',
    model: 'ark-code-latest'
  },
  // 火山引擎语音识别配置
  asr: {
    apiKey: import.meta.env.VITE_ASR_API_KEY || '1c5e8d80-e12b-4cf1-b85a-57e8f289f953'
  }
}

// 检查API配置是否完整
export const checkConfig = () => {
  const missing = []
  if (!AI_CONFIG.volcano.apiKey) missing.push('Volcano ApiKey')
  if (!AI_CONFIG.asr.apiKey) missing.push('ASR ApiKey')
  return missing
}
