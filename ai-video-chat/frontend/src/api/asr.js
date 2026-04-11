// 语音识别服务 - 使用浏览器原生 Web Speech API
export class SpeechRecognition {
  constructor() {
    this.recognition = null
    this.isRecording = false
    this.onResultText = null
    this.onError = null
    this.onFinalResult = null
    this.finalTranscript = ''
    this.shouldSendResult = false
    this.currentLang = 'zh-CN'
    this.init()
  }

  init() {
    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
      throw new Error('您的浏览器不支持语音识别功能，请使用 Chrome 或 Safari 浏览器打开（微信内置浏览器不支持）')
    }

    const SpeechRecognitionClass = window.SpeechRecognition || window.webkitSpeechRecognition
    this.recognition = new SpeechRecognitionClass()

    this.recognition.lang = this.currentLang
    this.recognition.continuous = true
    this.recognition.interimResults = true

    this.recognition.onstart = () => {
      console.log('语音识别已启动')
      this.finalTranscript = ''
    }

    this.recognition.onresult = (event) => {
      console.log('语音识别结果事件:', event)
      let interimTranscript = ''
      let finalInThisRound = ''

      for (let i = event.resultIndex; i < event.results.length; i++) {
        const result = event.results[i]
        const transcript = result[0].transcript
        console.log(`结果 ${i}: isFinal=${result.isFinal}, transcript="${transcript}"`)

        if (result.isFinal) {
          this.finalTranscript += transcript + ' '
          finalInThisRound += transcript + ' '
        } else {
          interimTranscript += transcript
        }
      }

      console.log('累积的最终文本:', this.finalTranscript)
      console.log('本次最终文本:', finalInThisRound)
      console.log('临时文本:', interimTranscript)

      if (this.onResultText) {
        this.onResultText(this.finalTranscript, interimTranscript)
      }
    }

    this.recognition.onerror = (event) => {
      console.error('语音识别错误:', event.error)
      this.isRecording = false
      if (this.onError) {
        this.onError(event.error)
      }
    }

    this.recognition.onend = () => {
      console.log('语音识别已结束, finalTranscript:', this.finalTranscript)
      this.isRecording = false

      // 只有在应该发送结果且有内容时才发送
      if (this.shouldSendResult && this.onFinalResult && this.finalTranscript.trim()) {
        console.log('发送最终结果:', this.finalTranscript.trim())
        this.onFinalResult(this.finalTranscript.trim())
        this.shouldSendResult = false
      }
    }
  }

  start() {
    if (this.recognition) {
      console.log('启动语音识别...')
      this.isRecording = true
      this.shouldSendResult = true
      this.finalTranscript = ''
      this.recognition.start()
    }
  }

  stopAndKeepOff() {
    if (this.recognition && this.isRecording) {
      console.log('手动停止语音识别...')
      this.shouldSendResult = true
      this.recognition.stop()
    }
  }

  stop() {
    if (this.recognition) {
      this.isRecording = false
      this.shouldSendResult = false
      this.recognition.stop()
      this.finalTranscript = ''
    }
  }

  setLanguage(lang) {
    this.currentLang = lang
    if (this.recognition) {
      this.recognition.lang = lang
    }
  }
}
