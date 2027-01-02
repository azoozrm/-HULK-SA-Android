package sa.hulksa.player.ui.screens

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.data.LoginFailure
import sa.hulksa.player.data.LoginFailureCategory
import sa.hulksa.player.data.LoginFailureStage

/**
 * B02-R02 owner-approved correction policies and production-source contracts:
 * TV details/episodes, Live proportions, Search/Favorites, Profile picker and Login.
 * Pure behavior tests prove the measured/adaptive math; source assertions pin the scoped
 * production wiring and protected-card boundaries without replacing runtime Compose evidence.
 */
class B02R02HorizonCorrectionTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")

    private fun section(source: String, start: String, end: String): String {
        val startIndex = source.indexOf(start)
        require(startIndex >= 0) { "missing section start: $start" }
        val endIndex = source.indexOf(end, startIndex + start.length)
        require(endIndex >= 0) { "missing section end: $end" }
        return source.substring(startIndex, endIndex)
    }

    @Test
    fun tvDetailsFractionsFollowAstraPrototype() {
        assertEquals(0.54f, V6_DETAILS_ARTWORK_FRACTION, 0.0001f)
        assertEquals(0.49f, V6_DETAILS_READING_FRACTION, 0.0001f)
    }

    @Test
    fun astraDetailsTyposAndLabelsFollowPrototypeRules() {
        assertTrue(detailsTvLongTitle("مسلسل عربي بعنوان طويل جدا يمتد عبر أكثر من سطر"))
        assertFalse(detailsTvLongTitle("خط فاصل"))
        assertEquals("الموسم الاول", detailsTvSeasonTitle(1))
        assertEquals("الموسم الثاني", detailsTvSeasonTitle(2))
        assertEquals("الموسم العاشر", detailsTvSeasonTitle(10))
        assertEquals("الموسم 11", detailsTvSeasonTitle(11))
        assertEquals("موسم واحد", detailsTvSeasonCountLabel(1))
        assertEquals("موسمان", detailsTvSeasonCountLabel(2))
        assertEquals("3 مواسم", detailsTvSeasonCountLabel(3))
        assertEquals("٤٢ د", detailsTvEpisodeDurationLabel("42"))
        assertEquals("٤٧ د", detailsTvEpisodeDurationLabel("47:20"))
        assertEquals("٢ س ٨ د", detailsTvEpisodeDurationLabel("128"))
        assertEquals("00:10:10", detailsTvResumeTimeLabel(610_000L))
        assertEquals("00:21:33", detailsTvResumeTimeLabel(1_293_000L))
        assertEquals("8.7 / 10", detailsTvFactRatingLabel("8.7"))
        assertEquals("8.7 / 10", detailsTvFactRatingLabel("8.7 / 10"))
        assertEquals("ابدا المشاهدة", detailsTvPrimaryActionLabel(false))
        assertEquals("اكمل المشاهدة", detailsTvPrimaryActionLabel(true))
    }

    @Test
    fun episodeSubtitleCleaningRemovesRepeatedSeriesIdentityOnlyAtDisplay() {
        assertEquals(
            "مواجهة أخيرة",
            detailsTvUsefulEpisodeTitle(
                rawTitle = "MobLand (2025) (GB) - مواجهة أخيرة",
                episodeNumber = 5,
                seriesName = "MobLand (2025) (GB)",
            ),
        )
        assertEquals(
            "الحلقة التي لا تنتهي عند حدود المدينة القديمة",
            detailsTvUsefulEpisodeTitle(
                rawTitle = "MobLand (2025) (GB) - الحلقة التي لا تنتهي عند حدود المدينة القديمة",
                episodeNumber = 3,
                seriesName = "MobLand",
            ),
        )
        assertEquals(
            "بداية جديدة",
            detailsTvUsefulEpisodeTitle("بداية جديدة", 1, "MobLand"),
        )
        assertNull(detailsTvUsefulEpisodeTitle("الحلقة 3", 3, "MobLand"))
        assertNull(detailsTvUsefulEpisodeTitle("Episode 3", 3, "MobLand"))
        assertNull(detailsTvUsefulEpisodeTitle("MobLand (2025) (GB)", 1, "MobLand"))
        assertNull(detailsTvUsefulEpisodeTitle(null, 1, "MobLand"))
    }

    @Test
    fun tvLiveOwnerAstraGeometryTargetsCategory17UAndChannelsPreview1To165() {
        val unit = 10.667f
        val content = 960f - 2f * (unit * 3.25f)
        val geometry = liveTvAstraGeometryDp(contentWidthDp = content, unitDp = unit)
        assertEquals(unit * 17f, geometry.categoryWidthDp, 0.01f)
        assertEquals(unit * 2.35f, geometry.gapDp, 0.01f)
        assertEquals(
            content - geometry.categoryWidthDp - geometry.gapDp,
            geometry.collectionWidthDp,
            0.05f,
        )
        assertEquals(
            geometry.previewWidthDp / geometry.channelsWidthDp,
            1.65f,
            0.001f,
        )
        assertEquals(geometry.previewHeightDp, geometry.previewWidthDp * 9f / 16f, 0.05f)
        assertEquals(geometry.previewCornerRadiusDp, unit * 1.6f, 0.01f)
        assertEquals(geometry.rowMinHeightDp, unit * 4.2f, 0.01f)
        assertEquals("01", liveTvChannelPositionLabel(0))
        assertEquals("12", liveTvChannelPositionLabel(11))
    }

    @Test
    fun favoritesCompactTvPolicyResolvesFourBalancedColumnsAndAstraMargins() {
        val compactWidth = 960f - 2f * tvSectionOuterMarginDp(960, 540)
        val compactSpacing = 13.16f
        assertEquals(
            4,
            movieCatalogColumnCount(
                availableWidthDp = compactWidth,
                spacingDp = compactSpacing,
                minCellWidthDp = favoritesTvMinCellWidthDp(960),
            ),
        )
        assertEquals(35.75f, tvSectionOuterMarginDp(960, 540), 0.05f)
        assertEquals(46.222f, tvSectionOuterMarginDp(1280, 720), 0.05f)
    }

    @Test
    fun loginNoticeTonesStaySemanticWithoutChangingMessagesOrClassification() {
        val invalid = loginErrorPresentation(
            LoginFailure(LoginFailureCategory.INVALID_CREDENTIALS, LoginFailureStage.PROVIDER),
            LoginConnectivityEvidence.ONLINE,
        )
        assertEquals("بيانات الدخول غير صحيحة", invalid.displayText)
        assertEquals(LoginNoticeTone.INVALID_CREDENTIALS, invalid.tone)
        assertEquals(LoginErrorTarget.USERNAME, invalid.target)

        val expired = loginErrorPresentation(
            LoginFailure(LoginFailureCategory.EXPIRED_SUBSCRIPTION, LoginFailureStage.PROVIDER),
            LoginConnectivityEvidence.ONLINE,
        )
        assertEquals("انتهت صلاحية اشتراكك", expired.displayText)
        assertEquals(LoginNoticeTone.EXPIRED, expired.tone)

        val timeout = loginErrorPresentation(
            LoginFailure(LoginFailureCategory.CONNECTION_TIMEOUT, LoginFailureStage.PROVIDER),
            LoginConnectivityEvidence.ONLINE,
        )
        assertEquals("انتهت مهلة الاتصال بالخدمة", timeout.displayText)
        assertEquals(LoginNoticeTone.CONNECTIVITY, timeout.tone)

        val offline = loginErrorPresentation(
            LoginFailure(LoginFailureCategory.TRANSPORT, LoginFailureStage.PROVIDER),
            LoginConnectivityEvidence.OFFLINE,
        )
        assertEquals("لا يوجد اتصال بالانترنت", offline.displayText)
        assertEquals(LoginNoticeTone.CONNECTIVITY, offline.tone)
        assertTrue(offline.confirmedOffline)

        val none = loginErrorPresentation(null, LoginConnectivityEvidence.UNKNOWN)
        assertNull(none.displayText)
        assertEquals(LoginNoticeTone.DEFAULT, none.tone)
    }

    @Test
    fun tvDetailsSourceWiringKeepsApprovedAstraCorrections() {
        val details = source("app/src/main/java/sa/hulksa/player/ui/screens/DetailsProTvPolishScreens.kt")
        assertTrue(details.contains("DetailsTvBackButton("))
        assertTrue(details.contains("contentDescription = \"رجوع\""))
        assertTrue(details.contains("DetailsTvPrimaryButton("))
        assertTrue(details.contains("detailsTvPrimaryActionLabel(progress != null && historyEntry != null)"))
        assertTrue(details.contains("DetailsTvCircleAction("))
        assertTrue(details.contains("DetailsTvTabsRow("))
        assertTrue(details.contains("DetailsTvFactsGrid("))
        assertTrue(details.contains("DetailsTvRelatedMovies("))
        assertTrue(details.contains("DetailsTvEpisodeUnit("))
        assertTrue(details.contains("EpisodeFocusLinks("))
        assertTrue(details.contains("detailsTvSeasonTitle(season)"))
        assertTrue(details.contains("detailsTvUsefulEpisodeTitle(title, episode.episodeNumber, seriesName)"))
        assertTrue(details.contains("onMoveDownCard = moveDownCard"))
        assertTrue(details.contains("onMoveDownAction = moveDownAction"))
        assertFalse(details.contains("EpisodeTvBoxedCard("))
        assertFalse(details.contains("chunked(episodeColumns)"))
        assertFalse(details.contains("V6_DETAILS_ARTWORK_FRACTION: Float = 0.42"))
        assertFalse(details.contains("DetailsTvEyebrow("))
        for (factLabel in listOf(
            "اسم الفلم", "التصنيف", "المدة", "الجودة", "التقييم", "سنة العرض",
            "الاخراج", "البطولة", "اسم المسلسل", "المواسم", "الحلقات", "تاريخ العرض",
        )) {
            assertTrue("tv facts restore $factLabel", details.contains("\"$factLabel\""))
        }
        val header = section(details, "item(key = \"series_tv_polished_header\")", "if (visibleEpisodes.isEmpty())")
        assertFalse(header.contains("Text(\"الحلقات\""))
        assertFalse(header.contains("series_tv_polished_episode_count"))
        assertTrue(header.contains("DetailsTvSeasonPill("))
        val pro = source("app/src/main/java/sa/hulksa/player/ui/screens/DetailsProScreens.kt")
        assertTrue(pro.contains("EpisodeBoxedCard("))
        val approved = source("app/src/main/java/sa/hulksa/player/ui/screens/SeriesApprovedUi.kt")
        assertTrue(approved.contains("internal fun EpisodeBoxedCard("))
    }

    @Test
    fun tvLiveSearchFavoritesAndProfileSourceWiringKeepScopedCorrections() {
        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val live = section(shell, "private fun LiveCatalogScreen(", "private fun LivePreviewStage(")
        assertTrue(live.contains("liveTvAstraGeometryDp("))
        assertTrue(live.contains("LiveTvChannelRow("))
        assertTrue(live.contains("LiveTvPreviewPane("))
        assertTrue(live.contains("if (isTv) {"))
        assertTrue(live.contains("ChannelList("))
        assertTrue(shell.contains("LiveTvAstraGeometry("))
        assertTrue(shell.contains("LIVE_TV_ASTRA_CATEGORY_WIDTH_U = 17f"))
        assertTrue(shell.contains("LIVE_TV_ASTRA_PREVIEW_WEIGHT = 1.65f"))
        val stage = section(shell, "private fun LiveStage(", "internal enum class FavoritesTypeFilter(")
        assertTrue(stage.contains("fontSize = 18.sp"))
        assertTrue(stage.contains("height(40.dp)"))
        assertTrue(stage.contains("horizontalArrangement = Arrangement.spacedBy(actionGapDp.dp, Alignment.CenterHorizontally)"))
        assertTrue(stage.contains("playWidthDp"))
        assertTrue(stage.contains("favoriteWidthDp"))
        assertFalse(shell.contains("text = FAVORITES_SUBTITLE"))
        assertTrue(shell.contains("tvSectionOuterMarginDp(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)"))
        assertTrue(shell.contains("counts = filterCounts"))
        assertTrue(shell.contains("private fun FavoritesTypeFilterBar("))
        assertTrue(shell.contains("\"افلام\""))
        assertTrue(shell.contains("\"قنوات\""))
        val grid = source("app/src/main/java/sa/hulksa/player/ui/screens/TvCatalogGrid.kt")
        assertTrue(grid.contains("favoritesTvMinCellWidthDp(adaptiveUi.screenWidthDp)"))
        assertTrue(grid.contains("tvSectionOuterMarginDp(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)"))
        assertTrue(shell.contains("v6-cat-provider-separator"))

        val search = source("app/src/main/java/sa/hulksa/player/ui/ProfileSmartSearchLayer.kt")
        assertTrue(search.contains("AstraTvSmartSearchContent("))
        assertTrue(search.contains("AstraTvCountedTextTabs("))
        assertTrue(search.contains("AstraTvClearHistoryButton("))
        assertTrue(search.contains("\"عمليات البحث الاخيرة\""))
        assertTrue(search.contains("\"مسح السجل\""))
        assertTrue(search.contains("contentDescription = \"ازالة\""))
        assertTrue(search.contains("denseV6 = true"))
        assertTrue(search.contains("columnCount = movieCatalogColumnCount("))
        assertTrue(search.contains("minCellWidthDp = unit * 10.6f"))
        assertTrue(search.contains("SmartSearchInput("))

        val profile = source("app/src/main/java/sa/hulksa/player/ui/screens/ProfilePickerScreen.kt")
        assertTrue(profile.contains("text = \"من يشاهد الان؟\""))
        assertFalse(profile.contains("من يشاهد الان ؟"))
        assertFalse(profile.contains("اختر ملفك الشخصي للمتابعة"))
        assertTrue(profile.contains(".verticalScroll(rememberScrollState())"))
        assertTrue(profile.contains(".heightIn(min = viewportHeight)"))
        assertTrue(profile.contains("RoundedCornerShape(percent = 36)"))
        assertTrue(profile.contains("\"ادارة الملفات\""))
        assertTrue(profile.contains("\"خيارات الدخول\""))
        assertTrue(profile.contains("logoWidthDp = unit * 8f"))
        assertTrue(profile.contains("logoHeightDp = unit * 8f"))
        assertTrue(profile.contains("v6_ic_edit"))
        assertTrue(profile.contains("v6_ic_settingsalt"))
        assertTrue(profile.contains("ProfilePickerBackButton("))
        assertTrue(profile.contains("protectedProfileIds"))
        assertTrue(profile.contains("protected = profile.id in protectedProfileIds"))
        assertFalse(profile.contains("\"الحالي\""))
    }

    @Test
    fun tvLoginSourceFollowsOwnerCenteredBalanceAndPreservesBackground() {
        val login = source("app/src/main/java/sa/hulksa/player/ui/screens/LoginScreen.kt")
        assertTrue(login.contains("isTv -> (width * .47f).coerceIn(460.dp, 560.dp)"))
        assertTrue(login.contains("isTv && compactHeight -> 14.dp"))
        assertTrue(login.contains("isTv && compactHeight -> 44.dp"))
        assertTrue(login.contains("isTv && compactHeight -> 23"))
        assertTrue(login.contains("isTv -> 28"))
        assertTrue(login.contains("contentAlignment = Alignment.Center"))
        assertTrue(login.contains("text = \"تسجيل الدخول\""))
        assertTrue(login.contains("text = \"ادخل بيانات اشتراكك للمتابعة\""))
        assertTrue(login.contains("textAlign = TextAlign.Center"))
        assertTrue(login.contains("contentDescription = text"))
        assertTrue(login.contains("v6.action.copy(alpha = .24f)"))
        assertTrue(login.contains("Color(0xFF1C1B18).copy(alpha = .92f)"))
        assertTrue(login.contains("v6.canvas.copy(alpha = .62f)"))
        assertTrue(login.contains("pairingOffered && isTv)"))
        assertTrue(login.contains("horizontalArrangement = Arrangement.spacedBy(10.dp)"))
        assertTrue(login.contains("size = if (isTv) (if (policy.compact) 36.dp else 40.dp) else 48.dp"))
        assertTrue(login.contains("if (isTv) Arrangement.Start else Arrangement.End"))
        assertTrue(login.contains("singleLine = false"))
        assertTrue(login.contains("twoLineTextHeight"))
        assertTrue(login.contains("LoginNoticeTone.INVALID_CREDENTIALS -> Color(0xFFF0B4AF)"))
        assertTrue(login.contains("LoginNoticeTone.EXPIRED -> Color(0xFFFFC489)"))
        assertTrue(login.contains("LoginNoticeTone.CONNECTIVITY -> Color(0xFFF2D48A)"))
        assertTrue(login.contains("(metrics.unitDp * 6.0f).coerceIn(62f, 84f).dp"))
        assertTrue(login.contains("LoadingRing(label = \"جاري التجهيز...\")"))
        assertTrue(login.contains("showKeyboardOnFocus = !isTv || viewerEngaged"))
        assertTrue(login.contains("pendingPairingReturnFocus"))
        assertTrue(source("app/src/main/java/sa/hulksa/player/ui/components/EntryUiAtoms.kt").contains("messageColor: Color? = null"))
        assertTrue(source("app/src/main/java/sa/hulksa/player/ui/screens/LoginErrorPresentation.kt").contains("LoginNoticeTone"))
    }
}
