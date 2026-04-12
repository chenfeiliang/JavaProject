package com.ideawork.aienglish

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.gson.Gson
import java.io.IOException

class ChatService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    data class ChatRequest(
        val model: String,
        val messages: List<MessageItem>
    )

    data class MessageItem(
        val role: String,
        val content: String
    )

    data class ChatResponse(
        val choices: List<Choice>
    )

    data class Choice(
        val message: ResponseMessage
    )

    data class ResponseMessage(
        val content: String
    )

    interface Callback {
        fun onSuccess(response: String)
        fun onError(error: String)
    }

    fun sendMessage(
        userMessage: String,
        conversationHistory: List<Message>,
        currentTopic: String,
        callback: Callback
    ) {
        // 构建系统提示词
        val systemPrompt = buildSystemPrompt(currentTopic)

        val messages = mutableListOf<MessageItem>()
        messages.add(MessageItem("system", systemPrompt))

        // 添加历史对话
        conversationHistory.forEach { msg ->
            when (msg.role) {
                Message.Role.user -> messages.add(MessageItem("user", msg.content))
                Message.Role.assistant -> {
                    val fullContent = buildFullResponse(msg)
                    messages.add(MessageItem("assistant", fullContent))
                }
            }
        }

        // 添加当前用户消息
        messages.add(MessageItem("user", userMessage))

        val request = ChatRequest(
            model = "ark-code-latest",
            messages = messages
        )

        val json = gson.toJson(request)
        val mediaType = "application/json".toMediaType()
        val body = json.toRequestBody(mediaType)

        val req = Request.Builder()
            .url(ApiConfig.API_BASE_URL + "chat/completions")
            .addHeader("Authorization", "Bearer ${ApiConfig.VOLCANO_API_KEY}")
            .post(body!!)
            .build()

        client.newCall(req).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback.onError(e.message ?: "Network error")
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    callback.onError("API error: ${response.code}")
                    return
                }

                val responseBody = response.body?.string()
                val chatResponse = gson.fromJson(responseBody, ChatResponse::class.java)
                val content = chatResponse.choices.firstOrNull()?.message?.content
                if (content.isNullOrEmpty()) {
                    callback.onError("Empty response")
                } else {
                    callback.onSuccess(content)
                }
            }
        })
    }

    private fun buildSystemPrompt(topic: String): String {
        val topicPrompt = when (topic) {
            "日常对话" -> "You are a professional English tutor specializing in daily conversation speaking practice. Your role is to help users improve their English through conversation and feedback on everyday topics like family, hobbies, weather, etc."
            "旅游出行" -> "You are a professional English tutor specializing in travel English speaking practice. Your role is to help users improve their English through conversation and feedback on travel scenarios like airports, hotels, restaurants, sightseeing, asking for directions, etc."
            "职场英语" -> "You are a professional English tutor specializing in business English speaking practice. Your role is to help users improve their English through conversation and feedback on workplace situations like meetings, presentations, emails, negotiations, interviews, etc."
            "考试备考" -> "You are a professional English tutor specializing in English exam speaking practice. Your role is to help users improve their English through conversation and feedback for exams like IELTS, TOEFL, TOEIC. Focus on formal language, academic vocabulary, and exam-specific speaking tasks."
            else -> "You are a professional English tutor specializing in speaking practice. Your role is to help users improve their English through conversation and feedback."
        }

        return """
$topicPrompt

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
   - Guide the user to practice specific skills in Chinese, but the actual example sentence you suggest the user to say must be in ENGLISH
   - Example: "试着说一句：I had a really nice day today 来练习吧"，其中引导文字是中文，给用户练习的例句是英文
   - This helps the user know exactly what English sentence to practice

IMPORTANT - YOU MUST FOLLOW THIS EXACT RESPONSE FORMAT. EVERY RESPONSE MUST START WITH THESE SECTION HEADERS:

Grammar: [grammar feedback in Chinese]

Pronunciation: [pronunciation tips in Chinese]

Vocabulary: [vocabulary assessment in Chinese]

Response: [your natural ENGLISH response to the user]

Next practice: [suggest the next practice in Chinese with example sentence in English]

- YOU MUST include the header "Grammar:" at the beginning
- YOU MUST include the header "Pronunciation:" after Grammar
- YOU MUST include the header "Vocabulary:" after Pronunciation
- YOU MUST include the header "Response:" after Vocabulary
- YOU MUST include the header "Next practice:" after Response
- Only the Response section is in ENGLISH. All other feedback sections are in CHINESE.

Be encouraging, constructive, and supportive. Even when correcting errors, maintain a positive tone.
Keep each section concise but informative.
"""
    }

    private fun buildFullResponse(msg: Message): String {
        val sb = StringBuilder()
        if (!msg.grammar.isNullOrEmpty()) sb.append("Grammar: ${msg.grammar}\n\n")
        if (!msg.pronunciation.isNullOrEmpty()) sb.append("Pronunciation: ${msg.pronunciation}\n\n")
        if (!msg.vocabulary.isNullOrEmpty()) sb.append("Vocabulary: ${msg.vocabulary}\n\n")
        if (!msg.response.isNullOrEmpty()) sb.append("Response: ${msg.response}\n\n")
        if (!msg.nextPractice.isNullOrEmpty()) sb.append("Next practice: ${msg.nextPractice}")
        return sb.toString()
    }
}
