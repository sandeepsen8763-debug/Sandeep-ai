package com.example.data

import kotlinx.coroutines.delay

sealed interface AiResult<out T> {
    data class Success<T>(val data: T, val isPlaceholder: Boolean = true, val notice: String) : AiResult<T>
    data class Error(val message: String) : AiResult<Nothing>
}

data class AiMusicRecommendation(
    val title: String,
    val artist: String,
    val genre: String,
    val moodReason: String,
    val matchPercent: Int
)

data class AiJobMatch(
    val jobTitle: String,
    val company: String,
    val fitScore: Int,
    val rationale: String
)

/**
 * Abstraction for AI features. When Firebase is enabled, replace PlaceholderAiRepository
 * with a Firebase AI Logic (Gemini) implementation.
 */
interface AiRepository {
    suspend fun discoverMusic(moodPrompt: String, existingGenres: List<String>): AiResult<List<AiMusicRecommendation>>
    suspend fun matchJobs(skillsPrompt: String, availableJobs: List<JobEntity>): AiResult<List<AiJobMatch>>
    suspend fun generateCreatorBrief(topicPrompt: String, contentType: String): AiResult<String>
}

class PlaceholderAiRepository : AiRepository {
    private val notice = "Sample AI response — live Gemini AI requires Firebase AI Logic (declined during setup)."

    override suspend fun discoverMusic(
        moodPrompt: String,
        existingGenres: List<String>
    ): AiResult<List<AiMusicRecommendation>> {
        delay(550)
        val cleanMood = moodPrompt.trim().ifEmpty { "late-night focus" }
        val primaryGenre = existingGenres.firstOrNull() ?: "Synthwave"
        val items = listOf(
            AiMusicRecommendation(
                title = "Obsidian Pulse ($cleanMood)",
                artist = "Vespera Collective",
                genre = primaryGenre,
                moodReason = "Sample recommendation tuned for '$cleanMood' with deep ambient sub-bass.",
                matchPercent = 96
            ),
            AiMusicRecommendation(
                title = "Ultraviolet Horizon",
                artist = "Kairo & Mizu",
                genre = "Electronic",
                moodReason = "Sample pairing featuring wide stereo pads for global focus sessions.",
                matchPercent = 92
            ),
            AiMusicRecommendation(
                title = "Quantum Lullaby",
                artist = "Aria Nova",
                genre = "Lo-Fi Sci-Fi",
                moodReason = "Sample downtempo pick with warm analog shimmer and subtle rhythm.",
                matchPercent = 88
            )
        )
        return AiResult.Success(data = items, isPlaceholder = true, notice = notice)
    }

    override suspend fun matchJobs(
        skillsPrompt: String,
        availableJobs: List<JobEntity>
    ): AiResult<List<AiJobMatch>> {
        delay(550)
        val cleanSkills = skillsPrompt.trim().ifEmpty { "Design, AI, Content" }
        val tokens = cleanSkills.lowercase().split(",", " ").filter { it.length >= 2 }
        val matches = availableJobs.take(4).mapIndexed { index, job ->
            val keywordHit = tokens.any { token ->
                job.title.lowercase().contains(token) ||
                    job.category.lowercase().contains(token) ||
                    job.description.lowercase().contains(token)
            }
            val score = if (keywordHit) 95 - (index * 3) else 84 - (index * 4)
            AiJobMatch(
                jobTitle = job.title,
                company = job.company,
                fitScore = score.coerceIn(68, 98),
                rationale = "Sample skill alignment for '$cleanSkills' in ${job.category} (${job.region})."
            )
        }.sortedByDescending { it.fitScore }
        return AiResult.Success(data = matches, isPlaceholder = true, notice = notice)
    }

    override suspend fun generateCreatorBrief(
        topicPrompt: String,
        contentType: String
    ): AiResult<String> {
        delay(500)
        val topic = topicPrompt.trim().ifEmpty { "Next-gen AI music workflows" }
        val brief = buildString {
            appendLine("[SAMPLE $contentType CONCEPT]")
            appendLine("Hook: Open with a 3-second neon-lit visual reveal answering '$topic'.")
            appendLine("Structure: 1) Quick problem framing  2) Live 15s demo  3) Clear creator CTA.")
            appendLine("Tags: #FutureTech #GlobalCreators #YourBrand #AIStudio")
            appendLine()
            append("Connect Firebase AI Logic to unlock live Gemini-generated scripts and metadata.")
        }
        return AiResult.Success(data = brief, isPlaceholder = true, notice = notice)
    }
}
