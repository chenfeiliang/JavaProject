package com.ideawork.aienglish

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.gson.Gson
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.*
import java.util.concurrent.TimeUnit

class VolcSpeechRecognizer(
    private val context: Context,
    private val callback: RecognitionCallback
) {
    interface RecognitionCallback {
        fun onResult(text: String)
        fun onError(error: String)
        fun onReady()
    }

    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private val handler = Handler(Looper.getMainLooper())
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    // Sample rate 16k for Volc ASR
    private val sampleRate = 16000
    private val bufferSize = 4096
    private var currentRequestId: String? = null
    private var pollingCount = 0
    private val maxPollingCount = 20 // 最多轮询20次，间隔500ms = 10秒超时

    fun initialize() {
        // Already ready, just needs API key in ApiConfig
        handler.post {
            callback.onReady()
        }
    }

    fun startRecognition() {
        val minBufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            android.media.AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            android.media.AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBufferSize, bufferSize)
        )

        isRecording = true
        audioRecord?.startRecording()

        // Start recording and collect audio data
        Thread {
            val audioData = mutableListOf<ByteArray>()
            val buffer = ShortArray(bufferSize)

            while (isRecording) {
                val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (read > 0) {
                    // Convert short to byte
                    val bytes = ByteArray(read * 2)
                    for (i in 0 until read) {
                        val value = buffer[i]
                        bytes[i * 2] = (value.toInt() and 0xFF).toByte()
                        bytes[i * 2 + 1] = ((value.toInt() shr 8) and 0xFF).toByte()
                    }
                    audioData.add(bytes)
                }
            }

            // Combine all audio data
            val totalSize = audioData.sumOf { it.size }
            val fullAudio = ByteArray(totalSize)
            var offset = 0
            for (chunk in audioData) {
                System.arraycopy(chunk, 0, fullAudio, offset, chunk.size)
                offset += chunk.size
            }

            // Save to temp file and submit
            val tempPcmFile = saveTempFile(fullAudio)
            submitJob(tempPcmFile)
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
        }.start()
    }

    private fun saveTempFile(audio: ByteArray): File {
        val tempDir = File(context.cacheDir, "asr_temp")
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }
        val file = File(tempDir, "${UUID.randomUUID()}.pcm")
        val fos = FileOutputStream(file)
        fos.write(audio)
        fos.close()
        return file
    }

    private fun submitJob(audioFile: File) {
        // 1. Upload audio file to your server to get public URL
        uploadAudio(audioFile) { audioUrl ->
            if (audioUrl == null) {
                handler.post {
                    callback.onError("上传音频失败")
                }
                return@uploadAudio
            }

            // 2. Submit recognition job to Volcengine
            val requestId = UUID.randomUUID().toString()
            currentRequestId = requestId
            pollingCount = 0

            val requestBody = SubmitRequest(
                user = User("android_device"),
                audio = Audio(audioUrl, "pcm", "en-US", sampleRate, 16, 1),
                request = RequestConfig("bigmodel", false, false)
            )

            val json = gson.toJson(requestBody)
            val mediaType = "application/json".toMediaType()
            val body = json.toRequestBody(mediaType)

            val request = Request.Builder()
                .url(ApiConfig.VOLC_ASR_SUBMIT_URL)
                .addHeader("X-Api-Key", ApiConfig.ASR_API_KEY)
                .addHeader("X-Api-Resource-Id", "volc.seedasr.auc")
                .addHeader("X-Api-Request-Id", requestId)
                .addHeader("X-Api-Sequence", "-1")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    handler.post {
                        callback.onError("提交识别任务失败: ${e.message}")
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    val statusCode = response.headers["X-Api-Status-Code"]?.toIntOrNull()
                    val message = response.headers["X-Api-Message"] ?: "unknown error"

                    if (statusCode == 20000000) {
                        // Submit success, start polling
                        pollResult(requestId)
                    } else {
                        handler.post {
                            callback.onError("提交失败: $statusCode $message")
                        }
                    }
                }
            })
        }
    }

    private fun uploadAudio(audioFile: File, callback: (String?) -> Unit) {
        // Upload to your backend server to get public URL
        val fileBytes = audioFile.readBytes()
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "audio",
                "audio.pcm",
                fileBytes.toRequestBody("audio/pcm".toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url(ApiConfig.UPLOAD_AUDIO_URL)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(null)
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    callback(null)
                    return
                }
                // Your backend returns the URL directly
                val url = response.body?.string()?.trim()
                callback(url)
            }
        })
    }

    private fun pollResult(requestId: String) {
        if (pollingCount >= maxPollingCount) {
            handler.post {
                callback.onError("识别超时，请重试")
            }
            return
        }
        pollingCount++

        val request = Request.Builder()
            .url(ApiConfig.VOLC_ASR_QUERY_URL)
            .addHeader("X-Api-Key", ApiConfig.ASR_API_KEY)
            .addHeader("X-Api-Resource-Id", "volc.seedasr.auc")
            .addHeader("X-Api-Request-Id", requestId)
            .post("{}".toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                handler.postDelayed({ pollResult(requestId) }, 500)
            }

            override fun onResponse(call: Call, response: Response) {
                val statusCode = response.headers["X-Api-Status-Code"]?.toIntOrNull()

                when (statusCode) {
                    20000000 -> {
                        // Success, parse result
                        val body = response.body?.string() ?: ""
                        val result = gson.fromJson(body, QueryResponse::class.java)
                        val text = result.result?.text ?: ""
                        if (text.isNotEmpty()) {
                            handler.post {
                                callback.onResult(text)
                            }
                        } else {
                            handler.post {
                                callback.onError("未识别到语音")
                            }
                        }
                    }
                    20000001, 20000002 -> {
                        // Still processing, continue polling
                        handler.postDelayed({ pollResult(requestId) }, 500)
                    }
                    20000003 -> {
                        handler.post {
                            callback.onError("静音音频，请重新录制")
                        }
                    }
                    45000001 -> {
                        handler.post {
                            callback.onError("请求参数错误，请检查API KEY")
                        }
                    }
                    else -> {
                        val message = response.headers["X-Api-Message"] ?: "unknown error"
                        handler.post {
                            callback.onError("识别错误: $statusCode $message")
                        }
                    }
                }
            }
        })
    }

    fun stopRecognition() {
        isRecording = false
    }

    // Request/Response data classes
    data class SubmitRequest(
        val user: User,
        val audio: Audio,
        val request: RequestConfig
    )

    data class User(
        val uid: String
    )

    data class Audio(
        val url: String,
        val format: String,
        val language: String,
        val rate: Int,
        val bits: Int,
        val channel: Int
    )

    data class RequestConfig(
        val model_name: String,
        val enable_punc: Boolean,
        val enable_ddc: Boolean
    )

    data class QueryResponse(
        val result: Result?
    )

    data class Result(
        val text: String
    )
}
