package com.ideawork.aienglish

data class ParsedResponse(
    var grammar: String = "",
    var pronunciation: String = "",
    var vocabulary: String = "",
    var response: String = "",
    var nextPractice: String = ""
)

object ResponseParser {
    fun parse(response: String): ParsedResponse {
        val result = ParsedResponse()
        val lines = response.lines()
        var currentSection: String? = null
        val content = mutableListOf<String>()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue

            when {
                matchHeader(trimmed, "grammar") -> {
                    saveCurrentSection(currentSection, content, result)
                    currentSection = "grammar"
                    content.clear()
                    content.add(trimmed.removeHeader("grammar"))
                }
                matchHeader(trimmed, "pronunciation") -> {
                    saveCurrentSection(currentSection, content, result)
                    currentSection = "pronunciation"
                    content.clear()
                    content.add(trimmed.removeHeader("pronunciation"))
                }
                matchHeader(trimmed, "vocabulary") -> {
                    saveCurrentSection(currentSection, content, result)
                    currentSection = "vocabulary"
                    content.clear()
                    content.add(trimmed.removeHeader("vocabulary"))
                }
                matchHeader(trimmed, "response") -> {
                    saveCurrentSection(currentSection, content, result)
                    currentSection = "response"
                    content.clear()
                    content.add(trimmed.removeHeader("response"))
                }
                matchHeader(trimmed, "next practice") -> {
                    saveCurrentSection(currentSection, content, result)
                    currentSection = "nextPractice"
                    content.clear()
                    content.add(trimmed.removeHeader("next practice"))
                }
                currentSection != null && trimmed.isNotEmpty() -> {
                    content.add(trimmed)
                }
            }
        }

        saveCurrentSection(currentSection, content, result)

        // 如果没有匹配到任何section，把整个内容当response
        val hasAny = result.grammar.isNotEmpty() || result.pronunciation.isNotEmpty() ||
                result.vocabulary.isNotEmpty() || result.response.isNotEmpty() || result.nextPractice.isNotEmpty()

        if (!hasAny && response.trim().isNotEmpty()) {
            result.response = response.trim()
        }

        return result
    }

    private fun matchHeader(line: String, header: String): Boolean {
        val lower = line.lowercase()
        return lower.startsWith("$header:") ||
                lower.startsWith("$header：") ||
                (header == "next practice" && (lower.startsWith("next:") || lower.startsWith("practice:")))
    }

    private fun String.removeHeader(header: String): String {
        val lower = this.lowercase()
        return when {
            lower.startsWith("$header:") -> this.substring("$header:".length).trim()
            lower.startsWith("$header：") -> this.substring("$header：".length).trim()
            header == "next practice" && lower.startsWith("next:") -> this.substring("next:".length).trim()
            header == "next practice" && lower.startsWith("practice:") -> this.substring("practice:".length).trim()
            else -> this
        }
    }

    private fun saveCurrentSection(
        currentSection: String?,
        content: List<String>,
        result: ParsedResponse
    ) {
        if (currentSection == null || content.isEmpty()) return
        val fullText = content.joinToString("\n").trim()
        when (currentSection) {
            "grammar" -> result.grammar = fullText
            "pronunciation" -> result.pronunciation = fullText
            "vocabulary" -> result.vocabulary = fullText
            "response" -> result.response = fullText
            "nextPractice" -> result.nextPractice = fullText
        }
    }
}
