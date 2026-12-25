package com.github.libretube.util

import com.github.libretube.api.obj.ContentItem
import com.github.libretube.api.obj.StreamItem

/**
 * Heuristic filter that keeps AI-generated / AI-slop and brainrot videos out of feeds,
 * search results and recommendations.
 *
 * YouTube/Piped do not expose a reliable "is AI generated" flag, so this uses a
 * conservative set of title, description, uploader and tag markers, plus a user
 * editable keyword/channel blocklist. False positives can be tuned in
 * Settings -> CalmTube -> Blocked words & channels.
 */
object CalmContentFilter {
    private val AI_GENERATION_MARKERS = listOf(
        Regex("""\bai[\s-]?(generated|slop|art|video|videos|shorts|voice|music|song|animation|story|stories|cat|dog|baby|asmr|facts|quiz|riddle|viral|funny|sad|scary|lullaby|poem|image|pictures|avatars|faces|filter)\b"""),
        Regex("""\b(generated|made|created|drawn|animated|voiced|written|produced)\s+(by|with|using)\s+ai\b"""),
        Regex("""\bai\b.{0,30}\b(generated|slop|midjourney|sora|chatgpt|diffusion|prompt|prompted|tool|model)\b"""),
        Regex("""\b(midjourney|stable\s*diffusion|dall[\s-]?e|sora|veo\s*[23]|kling|runway|heygen|eleven\s*labs|nano\s*banana|flux\s*\.?1|chatgpt|gpt[\s-]?[45]|claude|gemini|copilot|aigc)\b"""),
        Regex("""\btext[\s-]to[\s-](video|image|speech|music)\b"""),
        Regex("""\bimage[\s-]to[\s-]video\b"""),
        Regex("""#(ai|aigc|aiart|aivideo|aishorts|aislop|aiasmr|chatgpt|midjourney)\b"""),
    )

    private val BRAINROT_MARKERS = listOf(
        Regex("""\b(brainrot|skibidi|gyatt|fanum\s*tax|rizz\s*ohio|sigma\s*(male|grindset)|mewing\s*(theory|tip)|ohio\s*(state|gyatt))\b"""),
        Regex("""#(brainrot|skibidi|gyatt|sigma|rizz)\b"""),
    )

    private fun matches(text: String, patterns: List<Regex>): Boolean =
        patterns.any { it.containsMatchIn(text) }

    private val PHONK_TITLE = Regex("""\bphonk\b""", RegexOption.IGNORE_CASE)

    fun isFiltered(
        title: String?,
        description: String? = null,
        uploader: String? = null,
        tags: List<String> = emptyList()
    ): Boolean {
        // Hard block: never surface phonk-titled content (any casing: phonk/Phonk/PHONK).
        if (!title.isNullOrBlank() && PHONK_TITLE.containsMatchIn(title)) return true

        if (!CalmPreferences.hideAiVideos && !CalmPreferences.hideBrainrot &&
            CalmPreferences.customBlockedTerms.isEmpty()
        ) return false

        val text = listOfNotNull(title, description, uploader)
            .plus(tags)
            .joinToString(" ")
            .lowercase()

        if (CalmPreferences.customBlockedTerms.any { text.contains(it) }) return true
        if (CalmPreferences.hideAiVideos && matches(text, AI_GENERATION_MARKERS)) return true
        if (CalmPreferences.hideBrainrot && matches(text, BRAINROT_MARKERS)) return true

        return false
    }

    fun isFiltered(item: StreamItem): Boolean = isFiltered(
        title = item.title,
        description = item.shortDescription,
        uploader = item.uploaderName
    )

    fun isFiltered(item: ContentItem): Boolean = isFiltered(
        title = item.title ?: item.name,
        description = item.shortDescription ?: item.description,
        uploader = item.uploaderName
    )

    fun filter(items: List<StreamItem>): List<StreamItem> =
        if (!CalmPreferences.hideAiVideos && !CalmPreferences.hideBrainrot &&
            CalmPreferences.customBlockedTerms.isEmpty()
        ) items else items.filterNot(::isFiltered)

    fun filterContent(items: List<ContentItem>): List<ContentItem> =
        if (!CalmPreferences.hideAiVideos && !CalmPreferences.hideBrainrot &&
            CalmPreferences.customBlockedTerms.isEmpty()
        ) items else items.filterNot(::isFiltered)
}
