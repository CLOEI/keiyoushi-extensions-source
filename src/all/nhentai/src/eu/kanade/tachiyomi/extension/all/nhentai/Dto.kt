package eu.kanade.tachiyomi.extension.all.nhentai

import keiyoushi.source.model.MangasPage
import keiyoushi.source.model.SChapter
import keiyoushi.source.model.SManga
import keiyoushi.source.model.UpdateStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.ZoneOffset

private const val THUMBNAIL_BASE = "https://t.nhentai.net"
private const val IMAGE_BASE = "https://i.nhentai.net"

@Serializable
class GalleryListResponse(
    private val result: List<GalleryListItem>,
    @SerialName("num_pages") private val numPages: Int,
) {
    fun toMangasPage(page: Int) = MangasPage(result.map(GalleryListItem::toSManga), page < numPages)
}

@Serializable
class GalleryListItem(
    private val id: Int,
    @SerialName("english_title") private val englishTitle: String? = null,
    @SerialName("japanese_title") private val japaneseTitle: String? = null,
    private val thumbnail: String,
) {
    fun toSManga() = SManga(
        url = "/g/$id/",
        title = englishTitle.nullIfBlank() ?: japaneseTitle.nullIfBlank() ?: "#$id",
        thumbnailUrl = "$THUMBNAIL_BASE/$thumbnail",
    )
}

@Serializable
class GalleryDto(
    private val id: Int,
    private val title: GalleryTitle,
    private val cover: ImageDto,
    private val scanlator: String? = null,
    @SerialName("upload_date") private val uploadDate: Long,
    private val tags: List<TagDto>,
    @SerialName("num_pages") private val numPages: Int,
    @SerialName("num_favorites") private val numFavorites: Int,
    private val pages: List<GalleryPageDto>,
) {
    fun toSManga() = SManga(
        url = "/g/$id/",
        title = title.best() ?: "#$id",
        thumbnailUrl = "$THUMBNAIL_BASE/${cover.path}",
        author = names("artist").ifBlank { names("group") }.ifBlank { null },
        artist = names("artist").ifBlank { null },
        status = SManga.Status.COMPLETED,
        description = description(),
        genre = GENRE_TYPES.flatMap { type -> tags.filter { it.type == type }.map(TagDto::name) }
            .distinct()
            .joinToString()
            .ifBlank { null },
        updateStrategy = UpdateStrategy.ONLY_FETCH_ONCE,
    )

    fun toChapters() = listOf(
        SChapter(
            url = "/g/$id/",
            name = "Chapter",
            scanlator = scanlator?.takeIf(String::isNotBlank),
            dateUpload = uploadDate * 1000,
        ),
    )

    fun pageUrls() = pages.map { "$IMAGE_BASE/${it.path}" }

    private fun names(type: String) = tags.filter { it.type == type }.joinToString { it.name }

    private fun description() = buildList {
        add("**Pages**: $numPages")
        add("**Favorites**: $numFavorites")
        add("**Uploaded**: ${Instant.ofEpochSecond(uploadDate).atZone(ZoneOffset.UTC).toLocalDate()}")
        DESCRIPTION_TAGS.forEach { (type, label) ->
            tags.filter { it.type == type }
                .map(TagDto::name)
                .takeIf(List<String>::isNotEmpty)
                ?.let { add("**$label**: ${it.joinToString()}") }
        }
    }.joinToString("\n\n")

    private companion object {
        private val GENRE_TYPES = setOf("tag", "category", "language", "parody", "character", "artist", "group")
        private val DESCRIPTION_TAGS = listOf(
            "category" to "Category",
            "language" to "Language",
            "parody" to "Parodies",
            "character" to "Characters",
            "artist" to "Artists",
            "group" to "Groups",
        )
    }
}

@Serializable
class GalleryTitle(
    private val english: String? = null,
    private val japanese: String? = null,
    private val pretty: String? = null,
) {
    fun best() = pretty.nullIfBlank() ?: english.nullIfBlank() ?: japanese.nullIfBlank()
}

@Serializable
class ImageDto(val path: String)

@Serializable
class TagDto(val type: String, val name: String)

@Serializable
class GalleryPageDto(val path: String)

private fun String?.nullIfBlank() = this?.takeIf(String::isNotBlank)
