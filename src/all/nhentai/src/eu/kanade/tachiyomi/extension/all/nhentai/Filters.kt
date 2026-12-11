package eu.kanade.tachiyomi.extension.all.nhentai

import eu.kanade.tachiyomi.source.model.Filter

private val sortOptions = listOf(
    "Newest" to "date",
    "Popular" to "popular",
    "Popular today" to "popular-today",
    "Popular this week" to "popular-week",
    "Popular this month" to "popular-month",
)

private val languageOptions = listOf(
    "All" to null,
    "English" to "english",
    "Japanese" to "japanese",
    "Chinese" to "chinese",
    "Translated" to "translated",
)

class SortFilter : Filter.Select<String>("Sort by", sortOptions.map { it.first }.toTypedArray()) {
    val key: String get() = sortOptions[state].second
}

class LanguageFilter : Filter.Select<String>("Language", languageOptions.map { it.first }.toTypedArray()) {
    val key: String? get() = languageOptions[state].second
}
