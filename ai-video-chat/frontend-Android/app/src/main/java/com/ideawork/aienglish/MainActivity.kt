package com.ideawork.aienglish

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.MotionEvent
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.ideawork.aienglish.databinding.ActivityMainBinding
import com.google.android.material.chip.Chip
import java.util.*

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<Message>()
    private lateinit var chatService: ChatService
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var currentLanguage: String = Locale.CHINA.toString() // "zh-CN" or "en-US"
    private var currentTopic: String = "日常对话"
    private var isRecording = false
    private var useSystemRecognizer = false
    private val REQUEST_RECORD_PERMISSION = 100

    // Volcengine SAUC 流式语音识别
    private var volcSaucClient: VolcSaucClient? = null
    private var audioRecord: AudioRecord? = null
    private var audioThread: Thread? = null
    private val sampleRate = 16000
    private val bufferSize = 2048 // 128ms at 16000Hz 16bit mono

    // SAUC listener
    private val saucListener = object : VolcSaucClient.SaucListener {
        override fun onFinalResult(text: String) {
            runOnUiThread {
                if (!text.isNullOrEmpty()) {
                    onRecognitionComplete(text)
                }
                isRecording = false
            }
        }

        override fun onError(error: String) {
            runOnUiThread {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "实时识别错误: $error",
                    com.google.android.material.snackbar.Snackbar.LENGTH_LONG
                ).show()
                isRecording = false
            }
        }

        override fun onStartRecord() {
            runOnUiThread {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "开始录音识别",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        override fun onStopRecord() {
            // Recording stopped
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        // 初始化
        chatService = ChatService()
        chatAdapter = ChatAdapter { message ->
            repeatMessage(message)
        }

        binding.chatRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.chatRecyclerView.adapter = chatAdapter

        // 初始化话题选择
        setupTopicChips()

        // 初始化语言切换按钮
        setupLanguageButtons()

        // 初始化录音触摸
        setupRecordingInput()

        // 初始化手动输入按钮
        setupManualInput()

        // 初始化 TTS
        textToSpeech = TextToSpeech(this, this)

        // 检查权限并请求
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_RECORD_PERMISSION
            )
        } else {
            // 权限已授予，初始化语音识别
            initSpeechRecognizer()
        }
    }

    private fun setupTopicChips() {
        val topics = listOf("日常对话", "旅游出行", "职场英语", "考试备考")
        topics.forEach { topic ->
            val chip = Chip(this)
            chip.text = topic
            chip.isCheckable = true
            chip.isChecked = topic == currentTopic
            chip.setOnClickListener {
                currentTopic = topic
            }
            binding.topicChipGroup.addView(chip)
        }
    }

    private fun setupLanguageButtons() {
        binding.btnLangZh.setOnClickListener {
            binding.btnLangZh.isChecked = true
            binding.btnLangEn.isChecked = false
            currentLanguage = Locale.CHINA.toString()
        }
        binding.btnLangEn.setOnClickListener {
            binding.btnLangEn.isChecked = true
            binding.btnLangZh.isChecked = false
            currentLanguage = Locale.US.toString()
        }
    }

    private fun setupRecordingInput() {
        binding.inputCard.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startRecording()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopRecording()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupManualInput() {
        binding.btnManualInput.setOnClickListener {
            showManualInputDialog()
        }
    }

    private fun showManualInputDialog() {
        val builder = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
        builder.setTitle(getString(R.string.title_manual_input))

        // 创建输入框
        val input = android.widget.EditText(this)
        input.hint = getString(R.string.hint_manual_input)
        builder.setView(input)

        builder.setPositiveButton(getString(R.string.confirm)) { _, _ ->
            val text = input.text.toString().trim()
            if (text.isNotEmpty()) {
                onRecognitionComplete(text)
            }
        }
        builder.setNegativeButton(getString(R.string.cancel), null)
        builder.show()
    }

    private fun initSpeechRecognizer() {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(this)) {
                // Use system speech recognizer first
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
                speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {
                        isRecording = true
                    }
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        isRecording = false
                    }
                    override fun onError(error: Int) {
                        val errorMsg = when (error) {
                            SpeechRecognizer.ERROR_CLIENT -> "客户端错误"
                            SpeechRecognizer.ERROR_NETWORK -> "网络错误"
                            SpeechRecognizer.ERROR_NO_MATCH -> "未识别到语音"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "录音超时"
                            else -> "错误:$error"
                        }
                        com.google.android.material.snackbar.Snackbar.make(
                            binding.root,
                            "语音识别错误：$errorMsg，将自动切换到火山实时识别",
                            com.google.android.material.snackbar.Snackbar.LENGTH_LONG
                        ).show()
                        // Fallback to Volcengine SAUC
                        useSystemRecognizer = false
                        initVolcSaucClient()
                        isRecording = false
                    }
                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        if (!matches.isNullOrEmpty()) {
                            val text = matches[0]
                            onRecognitionComplete(text)
                        }
                        isRecording = false
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                useSystemRecognizer = true
            } else {
                // System not available, use Volcengine SAUC
                useSystemRecognizer = false
                initVolcSaucClient()
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "系统语音识别不可用，使用火山SAUC实时识别",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            android.util.Log.e("AIEnglish", "initSpeechRecognizer failed", e)
            useSystemRecognizer = false
            initVolcSaucClient()
            com.google.android.material.snackbar.Snackbar.make(
                binding.root,
                "语音识别初始化失败: ${e.message}，火山SAUC实时识别已就绪",
                com.google.android.material.snackbar.Snackbar.LENGTH_LONG
            ).show()
        }
    }

    private fun initVolcSaucClient() {
        if (volcSaucClient == null) {
            volcSaucClient = VolcSaucClient(
                appId = ApiConfig.VOLC_ASR_APP_ID,
                token = ApiConfig.VOLC_ASR_ACCESS_TOKEN,
                listener = saucListener
            )
        }
    }

    private fun startRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_RECORD_PERMISSION
            )
            return
        }

        isRecording = true

        when {
            useSystemRecognizer && speechRecognizer != null -> {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage)
                intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                speechRecognizer?.startListening(intent)
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    R.string.recording_start,
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
            else -> {
                // Use Volcengine SAUC real-time ASR with WebSocket
                initVolcSaucClient()
                volcSaucClient?.startRecord()
                startAudioRecording()
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "火山SAUC实时识别中...",
                    com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun startAudioRecording() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        val minBufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val readBufferSize = maxOf(2048, minBufferSize)

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            readBufferSize * 2
        )

        if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
            runOnUiThread {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    "录音初始化失败，请检查权限",
                    com.google.android.material.snackbar.Snackbar.LENGTH_LONG
                ).show()
            }
            return
        }

        audioRecord?.startRecording()
        isRecording = true

        // Start audio reading thread
        audioThread = Thread {
            val buffer = ByteArray(readBufferSize)
            while (isRecording && audioRecord != null) {
                val bytesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (bytesRead > 0) {
                    volcSaucClient?.addAudioData(buffer.copyOfRange(0, bytesRead))
                }
            }
            // Stop
            try {
                audioRecord?.stop()
                audioRecord?.release()
            } catch (e: Exception) {
                // Ignore
            }
            audioRecord = null
        }
        audioThread?.start()
    }

    private fun stopRecording() {
        isRecording = false
        when {
            useSystemRecognizer -> {
                speechRecognizer?.stopListening()
            }
            else -> {
                audioThread?.interrupt()
                audioRecord?.stop()
                audioRecord?.release()
                audioRecord = null
                volcSaucClient?.stopRecord()
            }
        }
    }

    private fun onRecognitionComplete(text: String) {
        addUserMessage(text)
        sendToAI(text)
    }

    private fun addUserMessage(text: String) {
        val message = Message(
            role = Message.Role.user,
            content = text
        )
        messages.add(message)
        chatAdapter.addMessage(message)
        scrollToBottom()
    }

    private fun sendToAI(text: String) {
        chatService.sendMessage(text, messages, currentTopic, object : ChatService.Callback {
            override fun onSuccess(response: String) {
                runOnUiThread {
                    val parsed = ResponseParser.parse(response)
                    val aiMessage = Message(
                        role = Message.Role.assistant,
                        content = response,
                        grammar = parsed.grammar,
                        pronunciation = parsed.pronunciation,
                        vocabulary = parsed.vocabulary,
                        response = parsed.response,
                        nextPractice = parsed.nextPractice
                    )
                    messages.add(aiMessage)
                    chatAdapter.addMessage(aiMessage)
                    scrollToBottom()
                    // 语音播放 AI 回复
                    if (!parsed.response.isNullOrEmpty()) {
                        speak(parsed.response)
                    }
                }
            }

            override fun onError(error: String) {
                runOnUiThread {
                    com.google.android.material.snackbar.Snackbar.make(
                        binding.root,
                        "AI 回复失败：$error",
                        com.google.android.material.snackbar.Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        })
    }

    private fun scrollToBottom() {
        chatAdapter.notifyDataSetChanged()
        binding.chatRecyclerView.smoothScrollToPosition(chatAdapter.itemCount - 1)
    }

    private fun repeatMessage(message: Message) {
        val textToSpeak = when (message.role) {
            Message.Role.user -> message.content
            Message.Role.assistant -> message.response ?: message.content
        }
        speak(textToSpeak)
    }

    private fun speak(text: String) {
        val locale = if (currentLanguage == Locale.CHINA.toString()) Locale.CHINA else Locale.US
        textToSpeech?.language = locale
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale.US)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_clear -> {
                clearChat()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun clearChat() {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("确认清空")
            .setMessage("确定要清空所有对话吗？")
            .setPositiveButton(R.string.confirm) { _, _ ->
                messages.clear()
                chatAdapter.clear()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_RECORD_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限已授予，初始化语音识别
                initSpeechRecognizer()
            } else {
                com.google.android.material.snackbar.Snackbar.make(
                    binding.root,
                    R.string.permission_denied,
                    com.google.android.material.snackbar.Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
        textToSpeech?.shutdown()
        volcSaucClient?.release()
        if (isRecording) {
            isRecording = false
            audioRecord?.stop()
            audioRecord?.release()
            audioThread?.interrupt()
        }
    }
}
