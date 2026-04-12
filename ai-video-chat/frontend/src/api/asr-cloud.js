// 云端语音识别服务 - 火山引擎语音识别API
export class CloudSpeechRecognition {
  constructor() {
    this.mediaRecorder = null
    this.audioChunks = []
    this.stream = null
    this.isRecording = false
    this.onResultText = null
    this.onError = null
    this.onFinalResult = null
    this.currentLang = 'zh-CN'
  }

  init() {
    if (!navigator) {
      throw new Error('您的浏览器不支持麦克风权限')
    }
    const hasMediaDevices = !!(navigator.mediaDevices && navigator.mediaDevices.getUserMedia) ||
      !!(navigator.getUserMedia || navigator.webkitGetUserMedia || navigator.mozGetUserMedia)
    if (!hasMediaDevices || !window.MediaRecorder) {
      throw new Error('您的浏览器不支持录音功能')
    }
  }

  setLanguage(lang) {
    this.currentLang = lang
  }

  async start() {
    try {
      this.isRecording = true
      this.audioChunks = []

      // 兼容性处理获取mediaDevices
      let mediaDevices = navigator.mediaDevices
      if (!mediaDevices) {
        // 兼容旧浏览器
        mediaDevices = {
          getUserMedia: (constraints) => {
            return new Promise((resolve, reject) => {
              const getUserMedia = navigator.getUserMedia || navigator.webkitGetUserMedia || navigator.mozGetUserMedia
              if (!getUserMedia) {
                reject(new Error('getUserMedia is not supported'))
              } else {
                getUserMedia.call(navigator, constraints, resolve, reject)
              }
            })
          }
        }
      }

      this.stream = await mediaDevices.getUserMedia({ audio: true, video: false })
      this.mediaRecorder = new MediaRecorder(this.stream)

      this.mediaRecorder.ondataavailable = (event) => {
        if (event.data.size > 0) {
          this.audioChunks.push(event.data)
        }
      }

      this.mediaRecorder.onstop = async () => {
        try {
          await this.processAudio()
        } catch (error) {
          console.error('音频处理失败:', error)
          if (this.onError) {
            this.onError(error)
          }
        }
      }

      this.mediaRecorder.start()
      console.log('云端语音识别已启动')
    } catch (error) {
      console.error('启动麦克风失败:', error)
      this.isRecording = false
      if (this.onError) {
        this.onError(error)
      }
      throw error
    }
  }

  stopAndKeepOff() {
    if (this.mediaRecorder && this.isRecording) {
      this.mediaRecorder.stop()
      this.stream.getTracks().forEach(track => track.stop())
      this.isRecording = false
    }
  }

  stop() {
    if (this.mediaRecorder && this.isRecording) {
      this.mediaRecorder.stop()
      this.stream.getTracks().forEach(track => track.stop())
      this.isRecording = false
      this.audioChunks = []
    }
  }

  async processAudio() {
    const audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' })
    console.log('录音完成，大小:', audioBlob.size)

    try {
      // 使用FileReader读取为base64
      const base64 = await this.blobToBase64(audioBlob)

      // 调用火山引擎语音识别API
      const result = await this.recognize(base64)
      console.log('识别结果:', result)

      if (this.onFinalResult && result.trim()) {
        this.onFinalResult(result.trim())
      }
    } catch (error) {
      console.error('识别失败:', error)
      if (this.onError) {
        this.onError(error)
      }
    }
  }

  blobToBase64(blob) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onloadend = () => {
        const base64String = reader.result.split(',')[1]
        resolve(base64String)
      }
      reader.onerror = reject
      reader.readAsDataURL(blob)
    })
  }

  async recognize(audioBase64) {
    const { AI_CONFIG } = await import('./config')
    const apiKey = AI_CONFIG.asr.apiKey

    // 语言映射
    const langMap = {
      'zh-CN': 'zh-CN',
      'en-US': 'en-US'
    }

    const requestData = {
      model: "speech_recognition",
      audio: audioBase64,
      language: langMap[this.currentLang] || this.currentLang
    }

    const axios = (await import('axios')).default
    const response = await axios.post(
      `/api/volcano/asr`,
      requestData,
      {
        headers: {
          'Authorization': `Bearer ${apiKey}`,
          'Content-Type': 'application/json'
        }
      }
    )

    return response.data.text || ''
  }
}
