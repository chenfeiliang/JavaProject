import axios from 'axios'
import { AI_CONFIG } from './config'

// 火山引擎对话API
export class ChatServiceVolcano {
  constructor() {
    this.conversationHistory = []
    this.assistantRole = `You are a professional English tutor specializing in speaking practice. Your role is to help users improve their English through conversation and feedback.

For EACH user message, provide comprehensive feedback in this order:

1. GRAMMAR ANALYSIS:
   - Check for: tense, subject-verb agreement, articles, prepositions, word order
   - If errors exist: identify them, explain the rule in Chinese, show correct version
   - If no errors: praise the grammar in Chinese

2. PRONUNCIATION EVALUATION:
   - Note: Since you receive text input, assess likely pronunciation challenges
   - Point out words that are commonly mispronounced
   - Provide phonetic guides or tips for tricky words
   - Give constructive feedback on potential intonation/flow issues
   - ALL written in Chinese

3. VOCABULARY FEEDBACK:
   - Assess word choice and appropriateness for context
   - Suggest alternative/better expressions when applicable
   - Note if vocabulary matches expected proficiency level
   - ALL written in Chinese

4. RESPONSE TO USER:
   - Respond naturally to what the user said in ENGLISH
   - Keep the conversation flowing
   - Be conversational and engaging
   - This section will be spoken aloud in English

5. SUGGESTION FOR PRACTICE:
   - Suggest a next sentence or question based on the current topic
   - Guide the user to practice specific skills in Chinese, but **the actual example sentence you suggest the user to say must be in English**
   - Example: "试着说一句：I had a really nice day today 来练习吧"，其中引导文字是中文，给用户练习的例句是英文
   - This helps the user know exactly what English sentence to practice

IMPORTANT - YOU MUST FOLLOW THIS EXACT RESPONSE FORMAT. EVERY RESPONSE MUST START WITH THESE SECTION HEADERS:

Grammar: [grammar feedback in Chinese]

Pronunciation: [pronunciation tips in Chinese]

Vocabulary: [vocabulary assessment in Chinese]

Response: [your natural ENGLISH response to the user]

Next practice: [suggest the next practice in Chinese]

- YOU MUST include the header "Grammar:" at the beginning
- YOU MUST include the header "Pronunciation:" after Grammar
- YOU MUST include the header "Vocabulary:" after Pronunciation
- YOU MUST include the header "Response:" after Vocabulary
- YOU MUST include the header "Next practice:" after Response
- Only the Response section is in ENGLISH. All other feedback sections are in CHINESE.

Be encouraging, constructive, and supportive. Even when correcting errors, maintain a positive tone.
Keep each section concise but informative.`
  }

  async sendMessage(userMessage) {
    try {
      console.log('ChatService: 发送消息', userMessage)
      console.log('API 配置:', AI_CONFIG.volcano)

      // 添加用户消息到历史记录
      this.conversationHistory.push({
        role: 'user',
        content: userMessage
      })

      const requestData = {
        model: AI_CONFIG.volcano.model,
        messages: [
          { role: 'system', content: this.assistantRole },
          ...this.conversationHistory
        ],
        max_tokens: 1000,
        temperature: 0.7
      }
      console.log('请求数据:', requestData)

      const response = await axios.post(
        `${AI_CONFIG.volcano.baseUrl}/chat/completions`,
        requestData,
        {
          headers: {
            'Authorization': `Bearer ${AI_CONFIG.volcano.apiKey}`,
            'Content-Type': 'application/json'
          }
        }
      )

      console.log('API 响应:', response.data)
      console.log('choices:', response.data.choices)
      console.log('choices[0]:', response.data.choices[0])
      console.log('message:', response.data.choices[0].message)
      const assistantMessage = response.data.choices[0].message.content
      console.log('assistantMessage:', assistantMessage)

      // 添加AI回复到历史记录
      this.conversationHistory.push({
        role: 'assistant',
        content: assistantMessage
      })

      // 限制历史记录长度（保留最近10轮对话）
      if (this.conversationHistory.length > 20) {
        this.conversationHistory = this.conversationHistory.slice(-20)
      }

      return assistantMessage
    } catch (error) {
      console.error('火山引擎调用失败:', error)
      if (error.response) {
        console.error('响应状态:', error.response.status)
        console.error('响应数据:', error.response.data)
      }
      throw new Error('对话服务暂时不可用')
    }
  }

  // 清空对话历史
  clearHistory() {
    this.conversationHistory = []
  }

  // 设置AI角色
  setAssistantRole(role) {
    this.assistantRole = role
  }

  // 使用本地模拟对话（开发阶段)备用方案）
  async mockSendMessage(userMessage) {
    // 模拟延迟
    await new Promise(resolve => setTimeout(resolve, 1000))

    const responses = [
      "Grammar: Perfect! Your grammar is correct.\n\nPronunciation: Watch out for the 'th' sound in 'the' and 'that'.\n\nVocabulary: Good word choice.\n\nResponse: That's a great question!\n\nNext practice: Try asking about your hobbies.",
      "Grammar: No errors found.\n\nPronunciation: Focus on linking words together smoothly.\n\nVocabulary: Excellent use of vocabulary.\n\nResponse: I'm doing great, thanks for asking!\n\nNext practice: Practice talking about your weekend plans."
    ]

    const randomResponse = responses[Math.floor(Math.random() * responses.length)]
    return randomResponse
  }
}

// 向后兼容的别名
export const ChatService = ChatServiceVolcano
