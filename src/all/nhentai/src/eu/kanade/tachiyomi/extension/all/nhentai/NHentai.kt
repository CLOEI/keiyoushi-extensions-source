package eu.kanade.tachiyomi.extension.all.nhentai

import eu.kanade.tachiyomi.source.model.FilterList
import keiyoushi.annotation.Source
import keiyoushi.network.Fetch
import keiyoushi.network.get
import keiyoushi.source.KeiSource
import keiyoushi.source.model.MangasPage
import keiyoushi.source.model.Page
import keiyoushi.source.model.SChapter
import keiyoushi.source.model.SManga
import keiyoushi.source.model.SMangaUpdate
import keiyoushi.utils.firstInstanceOrNull
import keiyoushi.utils.parseAs
import kotlinx.serialization.json.JsonElement
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl

@Source
abstract class NHentai : KeiSource() {

    override suspend fun getPopularMangaList(page: Int) = search(page, "*", "popular")

    override suspend fun getLatestMangaList(page: Int) = search(page, "*", "date")

    override suspend fun getSearchMangaList(page: Int, query: String, filters: FilterList): MangasPage {
        val sort = filters.firstInstanceOrNull<SortFilter>()?.key ?: "date"
        val language = filters.firstInstanceOrNull<LanguageFilter>()?.key
        val searchQuery = buildList {
            language?.let { add("language:$it") }
            query.trim().takeIf(String::isNotEmpty)?.let(::add)
        }.joinToString(" ").ifEmpty { "*" }

        return search(page, searchQuery, sort)
    }

    override suspend fun getMangaUpdate(
        manga: SManga,
        chapters: List<SChapter>,
        fetchDetails: Boolean,
        fetchChapters: Boolean,
    ): SMangaUpdate {
        val gallery = fetchGallery(manga.url)
        return SMangaUpdate(gallery.toSManga(), gallery.toChapters())
    }

    override suspend fun getMangaByUrl(url: HttpUrl): SManga? {
        if (url.host != baseUrl.toHttpUrl().host) return null
        val id = url.pathSegments.getOrNull(1)?.toIntOrNull() ?: return null
        return fetchGallery(id.toString()).toSManga()
    }

    override suspend fun getPageList(chapter: SChapter): List<Page> {
        val id = chapter.url.trimEnd('/').substringAfterLast('/')
        val gallery = fetchGallery(id)
        val chapterUrl = "$baseUrl/g/$id/"
        return gallery.pageUrls().mapIndexed { index, imageUrl -> Page(index, chapterUrl, imageUrl) }
    }

    override fun getFilterList(data: JsonElement?) = FilterList(SortFilter(), LanguageFilter())

    private suspend fun search(page: Int, query: String, sort: String): MangasPage {
        val url = "$baseUrl/api/v2/search".toHttpUrl().newBuilder()
            .addQueryParameter("query", query)
            .addQueryParameter("sort", sort)
            .addQueryParameter("page", page.toString())
            .build()
        return client.get(url, Fetch.XHR).parseAs<GalleryListResponse>().toMangasPage(page)
    }

    private suspend fun fetchGallery(idOrUrl: String): GalleryDto {
        val id = idOrUrl.trimEnd('/').substringAfterLast('/')
        return client.get("$baseUrl/api/v2/galleries/$id", Fetch.XHR).parseAs()
    }
}
