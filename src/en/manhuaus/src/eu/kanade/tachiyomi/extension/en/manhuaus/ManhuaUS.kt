package eu.kanade.tachiyomi.extension.en.manhuaus

import eu.kanade.tachiyomi.multisrc.madara.MadaraNoAjax
import keiyoushi.annotation.Source
import keiyoushi.source.model.SManga

@Source
abstract class ManhuaUS : MadaraNoAjax() {
    override val supportsPostId = false
    override val chapterMode = ChapterMode.MangaAjax

    override fun archiveSelector() = ".acard"
    override val archiveUrlSelector = "a"
    override val archiveTitleSelector = ".ac-t, .post-title a"

    override val filterGenresSelector = "#gchips"

    override val mangaDetailsSelectorTitle = ".htitle"
    override val mangaDetailsSelectorThumbnail = ".hposter__card img"
    override val mangaDetailsSelectorStatus = ".htag--status"
    override val mangaDetailsSelectorDescription = "#syn"
    override val mangaDetailsSelectorGenre = ".hchips a.chip"
    override val altNameSelector = ".sinfo-grid .sir--wide .v"

    override suspend fun getRelatedMangaList(manga: SManga): List<SManga> {
        val genres = relatedGenres(manga)
        return if (genres.isEmpty()) emptyList() else getRelatedMangaList("", genres)
    }
}
