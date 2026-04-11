<template>
  <div class="app">
    <!-- 导航栏 -->
    <div class="nav-bar">
      <div class="nav-left">
        <van-icon name="arrow-left" size="24" color="#333" @click="goBack" />
      </div>
      <div class="nav-right">
        <van-icon name="volume-o" size="24" color="#333" @click="toggleSound" />
        <van-icon name="ellipsis" size="24" color="#333" @click="showMoreMenu" />
      </div>
    </div>

    <!-- AI头像区 -->
    <div class="ai-avatar-section" @click="showAIPanel">
      <div class="ai-avatar-circle">
        <van-icon name="user-circle-o" size="64" color="#2ECC71" />
      </div>
      <div class="ai-name">AI英语老师</div>
    </div>

    <!-- 对话消息区域 -->
    <div class="chat-section">
      <div class="chat-messages" ref="chatScrollRef">
        <!-- 用户消息 -->
        <div
          v-for="(message, index) in messages"
          :key="index"
          :class="['message-item', message.role]"
        >
          <div class="message-bubble">
            <!-- 语音图标 -->
            <div class="message-voice-icon">
              <van-icon name="volume-o" size="16" color="#666" @click="playMessageVoice(message)" />
            </div>

            <!-- 消息内容 -->
            <div class="message-content">
              <!-- 用户消息 -->
              <p v-if="message.role === 'user'" class="message-text">{{ message.content }}</p>

              <!-- AI消息 -->
              <div v-if="message.role === 'assistant'" class="ai-message">
                <!-- 回复内容 -->
                <p v-if="message.feedback.response" class="ai-response">{{ message.feedback.response }}</p>

                <!-- 综合反馈 (语法+发音+词汇+下次练习) -->
                <div v-if="hasAnyFeedback(message.feedback)" class="ai-feedback-combined">
                  {{ getCombinedFeedbackText(message.feedback) }}
                </div>
              </div>
            </div>

            <!-- 发音评分（用户消息） -->
            <div v-if="message.role === 'user' && message.pronunciationScore" class="pronunciation-score">
              <div class="score-item">
                <span class="score-label">语法</span>
                <van-rate v-model="message.grammarScore" :count="3" color="#E74C3C" void-color="#E74C3C" readonly size="12" />
              </div>
              <div class="score-item">
                <span class="score-label">发音</span>
                <span class="score-value" :class="getScoreClass(message.pronunciationScore)">{{ message.pronunciationScore }}</span>
              </div>
              <div class="score-item">
                <span class="score-label">地道</span>
                <span class="score-value" :class="getScoreClass(message.naturalnessScore)">{{ message.naturalnessScore }}</span>
              </div>
            </div>

            <!-- 操作栏 -->
            <div class="message-actions">
              <van-button size="mini" plain type="primary" @click="startRepeatPractice(message)">
                <van-icon name="replay" size="12" />
                跟读
              </van-button>
              <van-button size="mini" plain @click="copyMessage(message)">
                <van-icon name="copy" size="12" />
                复制
              </van-button>
              <van-button size="mini" plain @click="favoriteMessage(message)">
                <van-icon :name="message.isFavorited ? 'star' : 'star-o'" size="12" />
                {{ message.isFavorited ? '已收藏' : '收藏' }}
              </van-button>
            </div>
          </div>
        </div>

        <!-- AI思考中 -->
        <div v-if="isAIThinking" class="message-item ai thinking">
          <div class="message-bubble">
            <div class="message-content">
              <div class="thinking-animation">
                <span class="thinking-dot"></span>
                <span class="thinking-dot"></span>
                <span class="thinking-dot"></span>
              </div>
              <p class="thinking-text">AI老师正在思考...</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 系统提示 -->
      <div v-if="showSystemMessage" class="system-message">
        AI已连接，开始对话吧！
      </div>

      <!-- 实时语音识别文字 -->
      <div v-if="interimText" class="interim-text">
        <van-icon name="volume-o" />
        <span>{{ interimText }}</span>
      </div>
    </div>

    <!-- 底部功能栏 -->
    <div class="function-bar">
      <div class="function-item" @click="showDialogSettings">
        <van-icon name="setting-o" size="20" />
        <span>对话设置</span>
      </div>

      <div class="function-item" @click="changeTopic">
        <van-icon name="exchange" size="20" />
        <span class="topic-text">换话题</span>
        <span v-if="currentTopic !== '日常对话'" class="topic-tag">| {{ currentTopic }}</span>
      </div>
      <div class="function-item" @click="selectScene">
        <van-icon name="video-o" size="20" />
        <span>选场景</span>
      </div>
    </div>

    <!-- 语言切换 -->
    <div class="language-switcher">
      <van-button
        size="small"
        :type="inputLanguage === 'zh-CN' ? 'primary' : 'default'"
        plain
        @click="setInputLanguage('zh-CN')"
      >
        中文
      </van-button>
      <van-button
        size="small"
        :type="inputLanguage === 'en-US' ? 'primary' : 'default'"
        plain
        @click="setInputLanguage('en-US')"
      >
        English
      </van-button>
    </div>

    <!-- 输入区 -->
    <div class="input-section">
      <div class="input-container">
        <!-- 麦克风按钮 -->
        <div
          class="mic-button"
          :class="{ recording: isRecording }"
          @touchstart.prevent="handlePressStart"
          @touchend.prevent="handlePressEnd"
          @touchcancel.prevent="handlePressEnd"
          @mousedown="handlePressStart"
          @mouseup="handlePressEnd"
          @mouseleave="handlePressEnd"
        >
          <van-icon :name="isRecording ? 'volume-o' : 'microphone'" size="24" />
        </div>

        <!-- 输入框 -->
        <div
          class="message-input-wrapper"
          :class="{ recording: isRecording }"
          @touchstart.prevent="handlePressStart"
          @touchend.prevent="handlePressEnd"
          @touchcancel.prevent="handlePressEnd"
          @mousedown="handlePressStart"
          @mouseup="handlePressEnd"
          @mouseleave="handlePressEnd"
        >
          <span class="mic-icon">
            <van-icon name="microphone" size="18" :color="isRecording ? '#E74C3C' : '#999'" />
          </span>
          <span class="input-text">{{ inputText || '按住此处语音输入' }}</span>
        </div>
      </div>
    </div>

    <!-- 摄像头切换（隐藏式功能） -->
    <van-action-sheet v-model:show="showActionSheet" :actions="sheetActions" @select="onSheetSelect" />
    <!-- 话题选择 -->
    <van-action-sheet v-model:show="showTopicSheet" :actions="topicActions" @select="onTopicSelect" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { showToast, showDialog, showConfirmDialog } from 'vant'
import { SpeechRecognition } from './api/asr'
import { TextToSpeech } from './api/tts'
import { ChatService } from './api/chat'
import { checkConfig } from './api/config'

// 引用
const chatScrollRef = ref(null)

// 状态
const isRecording = ref(false)
const messages = ref([])
const interimText = ref('')
const isAIThinking = ref(false)
const recognizedText = ref('')
const inputText = ref('')
const showSystemMessage = ref(true)
const isSoundOn = ref(true)
const showActionSheet = ref(false)
const showTopicSheet = ref(false)
const currentTopic = ref('日常对话')
const inputLanguage = ref('zh-CN') // 默认中文输入
const topicActions = [
  { name: '日常对话', value: '日常对话' },
  { name: '旅游出行', value: '旅游出行' },
  { name: '职场英语', value: '职场英语' },
  { name: '考试备考', value: '考试备考' }
]

// 服务实例
let speechRecognition = null
let textToSpeech = null
let chatService = null
let localStream = null
let isCameraOn = false

// 功能菜单
const sheetActions = [
  { name: '开启摄像头', value: 'camera' },
  { name: '清空对话', value: 'clear' },
  { name: '设置', value: 'settings' }
]

onMounted(async () => {
  // 检查API配置
  const missingConfig = checkConfig()
  if (missingConfig.length > 0) {
    showDialog({
      title: '配置提示',
      message: `以下API配置缺失：\n${missingConfig.join('\n')}\n\n请配置环境变量后使用`,
      confirmButtonText: '继续使用（模拟模式）'
    })
  }

  // 初始化服务 - 自动检测：优先原生Web Speech API，不支持则用云端ASR
  try {
    // 尝试原生语音识别
    speechRecognition = new SpeechRecognition()
    console.log('使用原生Web Speech API')
  } catch (error) {
    console.log('原生不支持，降级使用云端语音识别:', error.message)
    try {
      const { CloudSpeechRecognition } = await import('./api/asr-cloud')
      speechRecognition = new CloudSpeechRecognition()
      showToast('浏览器不支持原生语音识别，已切换云端识别')
    } catch (cloudError) {
      console.error('云端初始化也失败:', cloudError)
      showToast('语音识别初始化失败')
    }
  }

  textToSpeech = new TextToSpeech()
  chatService = new ChatService()

  // 设置回调
  if (speechRecognition) {
    speechRecognition.onResultText = handleRecognitionResult
    speechRecognition.onFinalResult = handleFinalRecognition
    speechRecognition.onError = handleRecognitionError
  }
  textToSpeech.onEnd = handleTTSEnd

  // 检查HTTPS
  checkHTTPS()

  // 3秒后隐藏系统消息
  setTimeout(() => {
    showSystemMessage.value = false
  }, 3000)
})

const checkHTTPS = () => {
  if (location.protocol !== 'https:' && location.hostname !== 'localhost' && location.hostname !== '127.0.0.1') {
    showDialog({
      title: '安全提示',
      message: '调用麦克风需要HTTPS环境，请在HTTPS或本地localhost下使用',
      confirmButtonText: '知道了'
    })
  }
}

// 导航功能
const goBack = () => {
  showToast('返回上一页面的')
}

const toggleSound = () => {
  isSoundOn.value = !isSoundOn.value
  showToast(isSoundOn.value ? '语音已开启' : '语音已关闭')
}

const showMoreMenu = () => {
  showActionSheet.value = true
}

const onSheetSelect = (action) => {
  showActionSheet.value = false
  if (action.value === 'camera') {
    toggleCamera()
  } else if (action.value === 'clear') {
    clearChat()
  } else if (action.value === 'settings') {
    showDialogSettings()
  }
}

// 摄像头控制
const toggleCamera = async () => {
  if (isCameraOn) {
    stopCamera()
  } else {
    await startCamera()
  }
}

const startCamera = async () => {
  try {
    localStream = await navigator.mediaDevices.getUserMedia({
      video: { facingMode: 'user' },
      audio: false
    })
    isCameraOn = true
    showToast('摄像头已开启')
  } catch (error) {
    console.error('开启摄像头失败:', error)
    showToast('无法开启摄像头，请检查权限')
  }
}

const stopCamera = () => {
  if (localStream) {
    localStream.getTracks().forEach(track => track.stop())
    localStream = null
  }
  isCameraOn = false
}

// 长按说话控制
const handlePressStart = (e) => {
  console.log('handlePressStart called', e)
  if (!speechRecognition) {
    showToast('语音识别服务未初始化')
    return
  }

  try {
    speechRecognition.setLanguage(inputLanguage.value)
    speechRecognition.start()
    isRecording.value = true
    recognizedText.value = ''
    interimText.value = ''
    showToast('开始说话...')
  } catch (error) {
    console.error('开启麦克风失败:', error)
    showToast('无法开启麦克风，请检查权限')
  }
}

const handlePressEnd = (e) => {
  console.log('handlePressEnd called', e)
  if (speechRecognition && isRecording.value) {
    speechRecognition.stopAndKeepOff()
    isRecording.value = false
  }
}

// 语音识别结果处理
const handleFinalRecognition = (text) => {
  recognizedText.value = text
  interimText.value = text

  if (text && text.trim()) {
    handleUserMessage(text)
  }
}

const handleRecognitionResult = (finalText, interim) => {
  if (finalText || interim) {
    const displayText = finalText.trim() + (interim ? interim : '')
    interimText.value = displayText
  }

  if (finalText && finalText.trim()) {
    recognizedText.value = finalText
  }
}

const handleRecognitionError = (error) => {
  console.error('语音识别错误:', error)
  if (error === 'not-allowed') {
    showToast('麦克风权限被拒绝，请检查浏览器权限和HTTPS设置')
  } else {
    showToast('语音识别出错，请使用 Chrome/Safari 浏览器打开')
  }
  isRecording.value = false
}

// 消息处理
const handleUserMessage = async (text) => {
  // 添加用户消息，模拟评分
  messages.value.push({
    role: 'user',
    content: text,
    pronunciationScore: Math.floor(Math.random() * 20) + 80, // 模拟80-100分
    naturalnessScore: Math.floor(Math.random() * 20) + 80,
    grammarScore: 2, // 模拟语法评分
    isFavorited: false,
    // 模拟语法纠错（仅示例）
    grammarCorrection: Math.random() > 0.7 ? {
      wrong: text,
      right: text.replace(/\ba\b/g, 'the'),
      explain: '这里应该使用定度词the，因为特指某个事物。'
    } : null
  })

  await scrollToBottom()

  // AI思考
  isAIThinking.value = true

  try {
    console.log('开始调用AI...')
    const aiResponse = await chatService.sendMessage(text)
    console.log('AI返回原始回复:', aiResponse)

    isAIThinking.value = false

    // 解析AI回复结构化数据
    const feedback = parseBilingualResponse(aiResponse)

    // 添加AI消息
    messages.value.push({
      role: 'assistant',
      content: aiResponse,
      feedback: feedback,
      isFavorited: false
    })

    await scrollToBottom()

    // AI语音播放 - 播放Response部分
    if (isSoundOn.value && feedback.response) {
      await playAIResponse(feedback.response)
    }
  } catch (error) {
    isAIThinking.value = false
    console.error('AI回复失败:', error)
    showToast('AI回复失败，请重试')
  }
}

// 解析AI回复结构化数据
const parseBilingualResponse = (response) => {
  console.log('解析AI回复:', response)

  const sections = {
    grammar: '',
    pronunciation: '',
    vocabulary: '',
    response: '',
    nextPractice: ''
  }

  const lines = response.split('\n')
  console.log('分割后行数:', lines.length)
  let currentSection = null
  let currentContent = []

  // 检测多种标题格式（支持大小写、中英文冒号）
  const getSection = (trimmed) => {
    const lower = trimmed.toLowerCase()
    if (lower.startsWith('grammar:') || lower.startsWith('grammar：') || lower.startsWith('语法:')) {
      return { section: 'grammar', prefixLength: lower.match(/^grammar[:：]|^语法/)[0].length }
    } else if (lower.startsWith('pronunciation:') || lower.startsWith('pronunciation：') || lower.startsWith('发音:')) {
      return { section: 'pronunciation', prefixLength: lower.match(/^pronunciation[:：]|^发音/)[0].length }
    } else if (lower.startsWith('vocabulary:') || lower.startsWith('vocabulary：') || lower.startsWith('词汇:')) {
      return { section: 'vocabulary', prefixLength: lower.match(/^vocabulary[:：]|^词汇/)[0].length }
    } else if (lower.startsWith('response:') || lower.startsWith('response：') || lower.startsWith('回复:')) {
      return { section: 'response', prefixLength: lower.match(/^response[:：]|^回复/)[0].length }
    } else if (lower.startsWith('next practice:') || lower.startsWith('next practice：') || lower.startsWith('next_practice:') || lower.startsWith('下次练习:')) {
      return { section: 'nextPractice', prefixLength: lower.match(/^next practice[:：]|^next_practice[:：]|^下次练习/)[0].length }
    }
    return null
  }

  for (const line of lines) {
    const trimmed = line.trim()
    console.log('处理行:', trimmed)

    const match = getSection(trimmed)
    if (match) {
      if (currentSection) {
        sections[currentSection] = currentContent.join('\n').trim()
      }
      currentSection = match.section
      // 截取标题后的内容
      const content = trimmed.slice(match.prefixLength).trim()
      currentContent = content ? [content] : []
    } else if (trimmed && currentSection) {
      currentContent.push(trimmed)
    }
  }

  // 保存最后一个节
  if (currentSection && currentContent.length > 0) {
    sections[currentSection] = currentContent.join('\n').trim()
  }

  // 如果没有匹配到任何section标题，就把整个内容当作response（兼容性处理）
  const hasAnySections = sections.grammar || sections.pronunciation || sections.vocabulary || sections.response || sections.nextPractice;
  console.log('hasAnySections:', hasAnySections);

  if (!hasAnySections && response.trim()) {
    console.log('没有匹配到任何section，回退到整段作为response');
    sections.response = response.trim();
  }

  // 如果 response 还是空，但 AI 返回了内容，这说明解析失败，至少保证有内容显示
  if (!sections.response && response.trim()) {
    console.log('response 为空，使用整段内容作为 response');
    sections.response = response.trim();
  }

  console.log('解析结果:', sections);
  console.log('feedback.response 内容:', sections.response);
  return sections;
}

// AI语音播放
const playAIResponse = async (text) => {
  if (!textToSpeech) return

  try {
    await textToSpeech.speak(text, 'en-US')
  } catch (error) {
    console.error('语音播放失败:', error)
  }
}

// TTS播放结束回调
const handleTTSEnd = () => {
  // 可以添加结束后的处理逻辑
}

// 消息操作
const playMessageVoice = (message) => {
  showToast('播放语音')
  if (isSoundOn.value && textToSpeech) {
    const text = message.role === 'user' ? message.content : (message.feedback?.response || message.content)
    textToSpeech.speak(text, 'en-US')
  }
}

// 检查是否有任何反馈
const hasAnyFeedback = (feedback) => {
  return feedback.grammar || feedback.pronunciation || feedback.vocabulary || feedback.nextPractice
}

// 获取综合反馈文本（中英文混合）
const getCombinedFeedbackText = (feedback) => {
  const parts = []

  if (feedback.grammar) {
    parts.push(feedback.grammar)
  }
  if (feedback.pronunciation) {
    parts.push(feedback.pronunciation)
  }
  if (feedback.vocabulary) {
    parts.push(feedback.vocabulary)
  }
  if (feedback.nextPractice) {
    parts.push(feedback.nextPractice)
  }

  return parts.join('\n')
}

const getScoreClass = (score) => {
  if (score >= 90) return 'score-good'
  if (score >= 70) return 'score-medium'
  return 'score-bad'
}

const startRepeatPractice = (message) => {
  playMessageVoice(message)
  showToast('正在播放...')
}

const copyMessage = (message) => {
  const text = message.role === 'user' ? message.content : (message.feedback?.response || message.content)
  navigator.clipboard.writeText(text).then(() => {
    showToast('已复制')
  }).catch(() => {
    showToast('复制失败')
  })
}

const favoriteMessage = (message) => {
  message.isFavorited = !message.isFavorited
  showToast(message.isFavorited ? '已收藏' : '已取消收藏')
}

// 底部功能栏
const showAIPanel = () => {
  showToast('AI设置')
}

const showDialogSettings = () => {
  showDialog({
    title: '对话设置',
    message: '• 语速：正常\n• 难度：中等\n• 人设：AI英语老师',
    confirmButtonText: '确定'
  })
}

const changeTopic = () => {
  showTopicSheet.value = true
}

const onTopicSelect = (action) => {
  showTopicSheet.value = false
  selectTopic(action.value)
}

const selectTopic = (topic) => {
  currentTopic.value = topic

  // 根据话题设置不同的AI人设
  const topicPrompts = {
    '日常对话': 'You are a professional English tutor specializing in daily conversation speaking practice. Your role is to help users improve their English through conversation and feedback on everyday topics like family, hobbies, weather, etc.',
    '旅游出行': 'You are a professional English tutor specializing in travel English speaking practice. Your role is to help users improve their English through conversation and feedback on travel scenarios like airports, hotels, restaurants, sightseeing, asking for directions, etc.',
    '职场英语': 'You are a professional English tutor specializing in business English speaking practice. Your role is to help users improve their English through conversation and feedback on workplace situations like meetings, presentations, emails, negotiations, interviews, etc.',
    '考试备考': 'You are a professional English tutor specializing in English exam speaking practice. Your role is to help users improve their English through conversation and feedback for exams like IELTS, TOEFL, TOEIC. Focus on formal language, academic vocabulary, and exam-specific speaking tasks.'
  }

  const baseRole = `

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

  const fullRole = topicPrompts[topic] + baseRole

  // 更新ChatService的AI人设
  if (chatService) {
    chatService.setAssistantRole(fullRole)
  }

  // 清空之前的对话历史
  clearChatHistory()

  showToast(`已切换到：${topic}`)
}

const clearChatHistory = () => {
  messages.value = []
  if (chatService) {
    chatService.clearHistory()
  }
}

const selectScene = () => {
  showToast('场景选择功能')
}

// 设置输入语言
const setInputLanguage = (lang) => {
  inputLanguage.value = lang
  showToast(lang === 'zh-CN' ? '已切换为中文输入' : 'Switched to English input')
}

// 手动发送消息
const sendMessage = () => {
  showConfirmDialog({
    title: '发送消息',
    message: '请输入您要练习的英语句子',
    showCancelButton: true,
    inputValidator: value => {
      if (!value || !value.trim()) return '请输入内容'
      return true
    }
  }).then(({ value }) => {
    if (value) {
      handleUserMessage(value)
    }
  }).catch(() => {
    // 取消
  })
}

// 清空对话
const clearChat = () => {
  showConfirmDialog({
    title: '确认清空',
    message: '确定要清空所有对话记录吗？'
  }).then(() => {
    messages.value = []
    if (chatService) {
      chatService.clearHistory()
    }
    showToast('对话已清空')
  }).catch(() => {
    // 取消
  })
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (chatScrollRef.value) {
    chatScrollRef.value.scrollTop = chatScrollRef.value.scrollHeight
  }
}

// 清理资源
onUnmounted(() => {
  stopCamera()
  if (speechRecognition) {
    speechRecognition.stop()
  }
})
</script>

<style scoped>
/* 颜色变量 */
:root {
  --primary-color: #2ECC71;
  --secondary-color: #E74C3C;
  --text-primary: #333333;
  --text-secondary: #999999;
  --bg-primary: #FFFFFF;
  --bg-secondary: #F5F5F5;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.app {
  min-height: 100vh;
  min-height: -webkit-fill-available;
  background: var(--bg-secondary);
  display: flex;
  flex-direction: column;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* 导航栏 */
.nav-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: var(--bg-primary);
  height: 56px;
}

.nav-left,
.nav-right {
  display: flex;
  gap: 16px;
}

/* AI头像区 */
.ai-avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  cursor: pointer;
}

.ai-avatar-circle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
}

.ai-name {
  color: white;
  font-size: 16px;
  font-weight: 500;
}

/* 对话区域 */
.chat-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 12px 16px;
  overflow: hidden;
  background: var(--bg-secondary);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  margin-bottom: 12px;
  -webkit-overflow-scrolling: touch;
  overscroll-behavior: contain;
}

/* 系统提示 */
.system-message {
  text-align: center;
  padding: 8px 16px;
  background: rgba(46, 204, 113, 0.1);
  color: var(--primary-color);
  border-radius: 20px;
  font-size: 12px;
  margin-bottom: 16px;
}

/* 消息项 */
.message-item {
  margin-bottom: 16px;
  display: flex;
}

.message-item.user {
  justify-content: flex-end;
}

.message-item.ai {
  justify-content: flex-start;
}

/* 消息气泡 */
.message-bubble {
  max-width: 80%;
  padding: 12px 16px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message-item.user .message-bubble {
  background: #E6FFE6;
  color: var(--text-primary);
  border-bottom-right-radius: 4px;
}

.message-item.ai .message-bubble {
  background: var(--bg-primary);
  color: var(--text-primary);
  border-bottom-left-radius: 4px;
}

.message-item.thinking .message-bubble {
  background: rgba(46, 204, 113, 0.1);
}

/* 语音图标 */
.message-voice-icon {
  position: absolute;
  top: 8px;
  right: 8px;
  cursor: pointer;
}

/* 消息内容 */
.message-content {
  position: relative;
}

.message-text {
  margin: 0;
  line-height: 1.6;
  font-size: 15px;
}

/* AI消息 */
.ai-message {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ai-response {
  margin: 0;
  line-height: 1.6;
  font-size: 15px;
  font-weight: 500;
  color: var(--primary-color);
}

.ai-feedback-combined {
  margin: 0;
  line-height: 1.6;
  font-size: 14px;
  color: var(--text-primary);
}

/* 发音评分 */
.pronunciation-score {
  display: flex;
  gap: 12px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.score-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.score-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.score-value {
  font-size: 14px;
  font-weight: 600;
}

.score-good {
  color: var(--primary-color);
}

.score-medium {
  color: #F39C12;
}

.score-bad {
  color: var(--secondary-color);
}

/* 消息操作栏 */
.message-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

/* 思考动画 */
.thinking-animation {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
}

.thinking-dot {
  width: 8px;
  height: 8px;
  background: var(--primary-color);
  border-radius: 50%;
  animation: thinking-pulse 1.4s ease-in-out infinite;
}

.thinking-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.thinking-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes thinking-pulse {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.thinking-text {
  margin: 0;
  font-size: 13px;
  color: var(--text-secondary);
}

/* 实时识别文字 */
.interim-text {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: rgba(46, 204, 113, 0.1);
  border-radius: 20px;
  margin-bottom: 12px;
  font-size: 14px;
  color: var(--primary-color);
}

/* 底部功能栏 */
.function-bar {
  display: flex;
  justify-content: space-around;
  padding: 12px 16px;
  background: var(--bg-primary);
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.function-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: background 0.2s;
}

.function-item:hover {
  background: var(--bg-secondary);
}

.function-item span {
  font-size: 12px;
  color: var(--text-primary);
}

.topic-text {
  font-size: 12px;
  color: var(--text-primary);
}

.topic-tag {
  font-size: 12px;
  color: var(--primary-color);
  margin-left: 4px;
}

/* 语言切换 */
.language-switcher {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 8px 16px;
  background: var(--bg-primary);
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

/* 输入区 */
.input-section {
  padding: 12px 16px;
  background: var(--bg-primary);
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.input-container {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  position: relative;
}

.mic-button {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: var(--primary-color);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: white;
  user-select: none;
  -webkit-user-select: none;
  -webkit-tap-highlight-color: transparent;
  touch-action: manipulation;
  position: relative;
  z-index: 10;
}

.mic-button:active {
  transform: scale(0.95);
  background: #27ae60;
}

.mic-button.recording {
  background: var(--secondary-color);
  animation: mic-pulse 1s ease-in-out infinite;
}

.mic-button.recording:active {
  background: #c0392b;
}

@keyframes mic-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.message-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  background: white;
  border-radius: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  user-select: none;
  -webkit-user-select: none;
  -webkit-tap-highlight-color: transparent;
  touch-action: manipulation;
  transition: all 0.3s ease;
  min-height: 50px;
}

.message-input-wrapper:active {
  background: #f8f8f8;
  transform: scale(0.98);
}

.message-input-wrapper.recording {
  background: rgba(231, 76, 60, 0.1);
  box-shadow: 0 2px 8px rgba(231, 76, 60, 0.2);
  animation: recording-pulse 1s ease-in-out infinite;
}

@keyframes recording-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.02);
  }
}

.mic-icon {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.input-text {
  flex: 1;
  text-align: center;
  color: var(--text-secondary);
  font-size: 15px;
}

.message-input-wrapper.recording .input-text {
  color: var(--secondary-color);
}

/* 响应式 */
@media (max-width: 480px) {
  .message-bubble {
    max-width: 90%;
  }

  .function-item span {
    font-size: 10px;
  }
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 4px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 2px;
}
</style>
