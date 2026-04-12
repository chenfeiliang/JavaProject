package com.ideawork.aienglish

data class Message(
    val role: Role,
    val content: String,
    val grammar: String = "",
    val pronunciation: String = "",
    val vocabulary: String = "",
    val response: String = "",
    val nextPractice: String = "",
    val pronunciationScore: Int = (80..100).random(),
    var isFavorited: Boolean = false
) {
    enum class Role {
        user, assistant
    }
}
