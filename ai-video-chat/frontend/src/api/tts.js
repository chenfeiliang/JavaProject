import axios from 'axios'
import { AI_CONFIG } from './config'

// 阿里云语音合成API
export class TextToSpeech {
  constructor() {
    this.audioContext = null
    this.isPlaying = false
    this.onEnd = null
  }

  init() {
    // 检查是否支持Web Audio API
    if (!('AudioContext' in window) && !('webkitAudioContext' in window)) {
      throw new Error('您的浏览器不支持语音播放功能')
    }

    this.audioContext = new (window.AudioContext || window.webkitAudioContext)()
  }

  // 使用浏览器原生TTS（无需API）
  async speak(text, voice = 'en-US') {
    if (!('speechSynthesis' in window)) {
      throw new Error('您的浏览器不支持语音合成功能')
    }

    // 停止当前播放
    window.speechSynthesis.cancel()

    this.isPlaying = true

    // 检测是否包含中英文混合
    const hasChinese = /[\u4e00-\u9fa5]/.test(text)
    const hasEnglish = /[a-zA-Z]/.test(text)

    if (hasChinese && hasEnglish) {
      // 中英文混合，分开发送
      await this.speakMixed(text)
    } else if (hasChinese) {
      // 纯中文
      await this.speakSingle(text, 'zh-CN')
    } else {
      // 纯英文
      await this.speakSingle(text, 'en-US')
    }
  }

  // 播放单语言文本
  speakSingle(text, lang) {
    return new Promise((resolve, reject) => {
      const utterance = new SpeechSynthesisUtterance(text)
      utterance.lang = lang
      utterance.rate = 1.0
      utterance.pitch = 1.0

      utterance.onend = () => {
        this.isPlaying = false
        if (this.onEnd) {
          this.onEnd()
        }
        resolve()
      }

      utterance.onerror = (error) => {
        console.error('语音合成错误:', error)
        this.isPlaying = false
        reject(error)
      }

      window.speechSynthesis.speak(utterance)
    })
  }

  // 播放中英文混合文本
  async speakMixed(text) {
    // 分割中英文片段
    const segments = this.splitTextByLanguage(text)

    for (const segment of segments) {
      if (segment.text.trim()) {
        await this.speakSingle(segment.text, segment.lang)
      }
    }

    this.isPlaying = false
    if (this.onEnd) {
      this.onEnd()
    }
  }

  // 按语言分割文本
  splitTextByLanguage(text) {
    const segments = []
    let currentSegment = ''
    let currentLang = ''

    for (let i = 0; i < text.length; i++) {
      const char = text[i]
      const isChinese = /[\u4e00-\u9fa5]/.test(char)
      const isEnglish = /[a-zA-Z]/.test(char)

      if (isChinese) {
        if (currentLang !== 'zh') {
          if (currentSegment) {
            segments.push({ text: currentSegment, lang: currentLang })
          }
          currentSegment = char
          currentLang = 'zh'
        } else {
          currentSegment += char
        }
      } else if (isEnglish) {
        if (currentLang !== 'en') {
          if (currentSegment) {
            segments.push({ text: currentSegment, lang: currentLang })
          }
          currentSegment = char
          currentLang = 'en'
        } else {
          currentSegment += char
        }
      } else {
        // 其他字符（空格、标点等），添加到当前片段
        currentSegment += char
      }
    }

    if (currentSegment) {
      segments.push({ text: currentSegment, lang: currentLang })
    }

    return segments
  }

  // 阿里云TTS（备用方案，更自然的发音）
  async speakWithAliyun(text) {
    try {
      // 调用阿里云语音合成API
      const response = await axios.post(
        'https://nls-meta.cn-hangzhou.aliyuncs.com/request',
        {
          appkey: AI_CONFIG.aliyun.appKey,
          token: AI_CONFIG.aliyun.accessToken,
          text: text,
          format: 'mp3',
          voice: 'en_us_xiaoyun_common' // 美式英语女声
        }
      )

      // 播放音频
      this.playAudio(response.data)
    } catch (error) {
      console.error('阿里云TTS失败:', error)
      throw new Error('语音合成失败')
    }
  }

  stop() {
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel()
    }
    this.isPlaying = false
  }

  playAudio(audioData) {
    // 使用Web Audio API播放音频
    const arrayBuffer = this.audioContext.decodeAudioData(audioData)
    const source = this.audioContext.createBufferSource()
    source.buffer = arrayBuffer
    source.connect(this.audioContext.destination)
    source.start(0)

    source.onended = () => {
      this.isPlaying = false
      if (this.onEnd) {
        this.onEnd()
      }
    }
  }

  // 获取可用的语音列表
  getVoices() {
    if (!('speechSynthesis' in window)) {
      return []
    }

    const voices = window.speechSynthesis.getVoices()
    return voices.filter(voice => voice.lang.startsWith('en')) // 过滤英语语音
  }
}
