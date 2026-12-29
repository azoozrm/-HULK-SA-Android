package sa.hulksa.player.ui.screens

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.MainDestination
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.Category
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.HistoryEntry
import sa.hulksa.player.ui.adaptive.v6DesignUnitDp
import sa.hulksa.player.ui.components.V6_CATEGORY_ROW_CONTENT_GAP_U
import sa.hulksa.player.ui.components.V6_CATEGORY_ROW_HORIZONTAL_PADDING_U
import sa.hulksa.player.ui.theme.V6DisplayTextType
import sa.hulksa.player.ui.theme.v6DisplayChannel
import sa.hulksa.player.ui.theme.v6DisplayChannelName
import sa.hulksa.player.ui.theme.v6DisplayText
import sa.hulksa.player.ui.theme.v6DisplayTitle
import java.io.File

class HorizonGoldR04kPolicyTest {
    @Test
    fun managementDialogsReserveMeasuredWiderHintStripAndStableReorderWidth() {
        // Exact arithmetic of the shared strip: keycaps, inside-group gaps, dividers/padding.
        // Fake measure returns text-length * 5dp for Medium and * 6dp for Bold so the formula is
        // deterministic without a Compose font engine.
        val measure: (String, FontWeight) -> Float = { text, weight ->
            text.length * if (weight == FontWeight.Bold) 6f else 5f
        }
        val normal = managementHintItems(isTv = true, moving = false, reorderEnabled = true)
        val reorder = managementHintItems(isTv = true, moving = true, reorderEnabled = true)
        assertEquals(
            listOf(
                RemoteHintItem("OK", "اخفاء او اظهار"),
                RemoteHintItem("OK", "ترتيب", qualifier = "مطولا"),
                RemoteHintItem("BACK", "خروج"),
            ),
            normal,
        )
        assertEquals(
            listOf(
                RemoteHintItem("OK", "حفظ"),
                RemoteHintItem("↑ ↓", "تحريك"),
                RemoteHintItem("BACK", "الغاء"),
            ),
            reorder,
        )
        // Single group: [OK] 5+5+width(OK=2*6=12)=22 + ":"=5 + label (3 chars *5=15)
        // plus two 4dp gaps between the three children; no separator.
        val one = remoteHintStripRequiredWidthDp(listOf(RemoteHintItem("OK", "حفظ")), measure)
        assertEquals(22f + 5f + 15f + 4f * 2f, one, 0.001f)
        // Two groups include one 1dp divider + 8dp padding on both sides = 17dp.
        val two = remoteHintStripRequiredWidthDp(
            listOf(RemoteHintItem("OK", "حفظ"), RemoteHintItem("BACK", "الغاء")),
            measure,
        )
        // BACK keycap 4*6+10=34, colon 5, label الغاء 5*5=25, two gaps 8 = 72.
        assertEquals(one + 17f + (34f + 5f + 25f + 4f * 2f), two, 0.001f)

        // The three shared TV managers are centered and share this one measured width.
        for ((width, height) in listOf(960 to 540, 1280 to 720, 1920 to 1080)) {
            val unit = v6DesignUnitDp(width.toFloat(), height.toFloat(), isTelevision = true, compactTouch = false)
            val available = width - 2f * managementDialogOuterMarginDp(unit)
            val panelPadding = managementDialogHorizontalPaddingDp(unit, isTelevision = true)
            val measuredHint = maxOf(
                remoteHintStripRequiredWidthDp(normal, measure),
                remoteHintStripRequiredWidthDp(reorder, measure),
            )
            val shared = managementDialogTvWidthDp(
                usableWidthDp = width.toFloat(),
                unitDp = unit,
                availableSafeWidthDp = available,
                measuredHintStripWidthDp = measuredHint,
                panelHorizontalPaddingDp = panelPadding,
            )
            val oldHome = homeSectionManagerTvPanelWidthDp(width.toFloat(), unit)
            val oldMidpoint = (oldHome + unit * 31f) * 0.5f
            assertEquals(available * 0.5f, shared, 0.05f)
            assertTrue("${width}x${height} manager must widen vs old midpoint", shared > oldMidpoint + 20f)
            assertTrue("${width}x${height} manager must not exceed safe width", shared <= available + 0.001f)
            // Stable when entering reorder mode: max(normal, reorder) determines the reserve.
            val normalOnly = managementDialogTvWidthDp(
                width.toFloat(), unit, available,
                remoteHintStripRequiredWidthDp(normal, measure), panelPadding,
            )
            val reorderOnly = managementDialogTvWidthDp(
                width.toFloat(), unit, available,
                remoteHintStripRequiredWidthDp(reorder, measure), panelPadding,
            )
            assertEquals(shared, normalOnly, 0.001f)
            assertEquals(shared, reorderOnly, 0.001f)
        }
        // Extreme hint width exhausts safe available width before stacked reflow.
        val unit = 11f
        val available = 900f
        val hugeHint = 1400f
        assertEquals(
            available,
            managementDialogTvWidthDp(960f, unit, available, hugeHint, 12f),
            0.001f,
        )
        assertTrue(managementDialogHorizontalPaddingDp(1f, true) == 12f)
        assertTrue(managementDialogHorizontalPaddingDp(40f, true) == 22f)

        val chrome = shellFile("app/src/main/java/sa/hulksa/player/ui/screens/ManagementDialogChrome.kt")
        assertFalse(chrome.contains("managementDialogSharedTvWidthDp"))
        assertTrue(chrome.contains("managementDialogTvWidthDp("))
        assertTrue(chrome.contains("managementHintItems("))
        assertTrue(chrome.contains("\"اخفاء او اظهار\""))
        assertFalse(chrome.contains("إخفاء أو إظهار"))
        val homeManager = shellFile("app/src/main/java/sa/hulksa/player/ui/screens/HomeSectionManagerDialog.kt")
        assertTrue(homeManager.contains("rememberRemoteHintStripRequiredWidthDp("))
        assertTrue(homeManager.contains("managementDialogTvWidthDp("))
        val shell = shellFile("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val manager = shell.substring(
            shell.indexOf("internal fun CategoryManagerDialog("),
            shell.indexOf("private fun LiveCategoryManagerRow("),
        )
        assertTrue(manager.contains("rememberRemoteHintStripRequiredWidthDp("))
        assertTrue(manager.contains("managementDialogTvWidthDp("))
        assertTrue(shell.contains("centeredTvPanel = isTv"))
    }

    @Test
    fun categoryPaneReclaimsRightPaddingAndInternalGapsWithoutChangingGridGeometry() {
        for ((width, height) in listOf(960 to 540, 1280 to 720, 1920 to 1080)) {
            val unit = v6DesignUnitDp(width.toFloat(), height.toFloat(), isTelevision = true, compactTouch = false)
            val oldOuter = unit * V6_CATALOG_TV_DESIGN_INSET_U
            val safe = tvPageSafeInsets(width, height).horizontalDp
            val oldPane = unit * V6_CATALOG_TV_PANE_BASE_WIDTH_U
            val newPane = v6CatalogTvCategoryPaneWidthDp(width, height, unit)
            val oldGap = unit * (0.85f + V6_CATALOG_LEGACY_COLUMN_START_GAP_U) + 1f
            val newGap = unit * (V6_CATALOG_PANE_GAP_U + V6_CATALOG_PANE_GAP_U) + 1f
            val oldFootprint = oldOuter + oldPane + 1f + unit * V6_CATALOG_LEGACY_COLUMN_START_GAP_U
            val newFootprint = safe + newPane + 1f + unit * V6_CATALOG_PANE_GAP_U
            assertEquals("$width footprint preserved", oldFootprint, newFootprint, 0.01f)
            assertTrue("$width pane expands", newPane > oldPane + 1f)
            assertTrue("$width right inset stays genuine safe", safe >= 8f && safe <= 18f)
            // Reclaimed internal gaps are reduced before/while expanding the pane.
            assertTrue(newGap < oldGap)
            // Results grid area / column reference stays identical at the 1280x720 reference.
            if (width == 1280 && height == 720) {
                val oldGridWidth = width - oldOuter * 2f - oldPane - 1f - unit * V6_CATALOG_LEGACY_COLUMN_START_GAP_U
                val newGridWidth = width - oldOuter - safe - newPane - 1f - unit * V6_CATALOG_PANE_GAP_U
                assertEquals(oldGridWidth, newGridWidth, 0.05f)
                assertEquals(
                    4,
                    v6CatalogGridColumns(
                        viewportWidthDp = width.toFloat(),
                        viewportHeightDp = height.toFloat(),
                        gridWidthDp = newGridWidth,
                        gridHeightDp = 600f,
                        fontScale = 1f,
                        isTelevision = true,
                        paneConstrained = false,
                        horizontalSpacingDp = unit * 1.1f,
                        homePreferredCardWidthDp = homeBoxedCardWidth(true, width, height).value,
                    ),
                )
                assertEquals(46.22f, oldOuter, 0.05f)
                assertEquals(8f, safe, 0.001f)
                assertEquals(241.777f, oldPane, 0.05f)
                assertTrue(newPane > 285f)
            }
        }
        // Measured built-in min width uses max(normal, selected) labels and per-row actual counts.
        assertEquals(105f, v6CatalogBuiltInLabelWidthDp(98f, 105f), 0.001f)
        assertEquals(98f, v6CatalogBuiltInLabelWidthDp(98f, 92f), 0.001f)
        val minWidth = v6CatalogCategoryPaneMinWidthDp(
            iconSizeDp = 18f,
            contentGapDp = 4f,
            rowHorizontalPaddingDp = 5f,
            listHorizontalPaddingDp = 3f,
            paneEndGapDp = 6f,
            labelWidthsDp = listOf(70f, 110f, 60f),
            countWidthsDp = listOf(7f, 22f, 0f),
        )
        // Widest built-in row: 18 + 4 + 110 + 4 + 22 + 5*2 = 168; +6 + 3*2 = 180.
        assertEquals(180f, minWidth, 0.001f)
        // Constants match V6CategoryRow's rendering expressions.
        val components = shellFile("app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt")
        assertTrue(components.contains("V6_CATEGORY_ROW_HORIZONTAL_PADDING_U = 0.45f"))
        assertTrue(components.contains("V6_CATEGORY_ROW_CONTENT_GAP_U = 0.36f"))
        assertTrue(components.contains("unit * V6_CATEGORY_ROW_HORIZONTAL_PADDING_U"))
        assertTrue(components.contains("unit * V6_CATEGORY_ROW_CONTENT_GAP_U"))
        val shell = shellFile("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        assertFalse(shell.contains("countColumnWidthDp"))
        assertFalse(shell.contains("countColumnWidth = "))
        assertTrue(shell.contains("internal const val V6_CATALOG_DIVIDER_ALPHA = 0.10f"))
        assertTrue(shell.contains("v6CatalogBuiltInLabelWidthDp("))
        assertTrue(shell.contains("v6CatalogCategoryPaneMinWidthDp("))
        assertTrue(shell.contains("fontWeight = FontWeight.SemiBold"))
        assertTrue(shell.contains("v6.rule.copy(alpha = V6_CATALOG_DIVIDER_ALPHA)"))
        assertTrue(shell.contains("(if (isTv) catalogSafeHorizontalDp else catalogHorizontalPadDp).dp"))
        val pane = shell.substring(
            shell.indexOf("private fun V6CategoryPane("),
            shell.indexOf("internal fun resolveLivePreview("),
        )
        assertTrue(pane.contains(".testTag(\"v6-category-count\")"))
        assertTrue(components.contains("maxLines = Int.MAX_VALUE"))
        assertTrue(components.contains("softWrap = true"))
        assertTrue(pane.contains("v6BidiIsolate(formatCatalogCount(count))"))
        assertFalse(pane.contains("AbsoluteAlignment.CenterLeft"))
        val provider = pane.substring(pane.indexOf("itemsIndexed(serverCategories"))
        assertFalse(provider.contains("iconRes"))
    }

    @Test
    fun typeAwareDisplayPrefixAddsMovieSeriesCasesWithoutChangingChannelOutput() {
        val movieCases = mapOf(
            "AR-IN-S: Tiger Zinda Hai (2017)" to "Tiger Zinda Hai (2017)",
            "KRD-S: Demon Slayer: Kimetsu no Yaiba" to "Demon Slayer: Kimetsu no Yaiba",
            "ar-in-s: Tiger Zinda Hai (2017)" to "Tiger Zinda Hai (2017)",
            "krd-s: Demon Slayer: Kimetsu no Yaiba" to "Demon Slayer: Kimetsu no Yaiba",
            "  \u200EAr-In-S\u200F : \u2066AR-IN-S\u2069: Tiger Zinda Hai (2017)" to
                "Tiger Zinda Hai (2017)",
            "AR: KRD-S: Demon Slayer: Kimetsu no Yaiba" to "Demon Slayer: Kimetsu no Yaiba",
            "IT: Chapter Two" to "IT: Chapter Two",
            "Mission: Impossible" to "Mission: Impossible",
            "Mission: Impossible — 7" to "Mission: Impossible — 7",
            "AR-IN-S: " to "AR-IN-S: ",
            "KRD-S:   " to "KRD-S:   ",
            "AR-IN-S: AR-IN-S: " to "AR-IN-S: AR-IN-S: ",
            "UNKNOWN-TAG: Tiger Zinda Hai (2017)" to "UNKNOWN-TAG: Tiger Zinda Hai (2017)",
            "AR-IN-SX: Tiger Zinda Hai (2017)" to "AR-IN-SX: Tiger Zinda Hai (2017)",
            "KRD-SX: Demon Slayer" to "KRD-SX: Demon Slayer",
            "AR-IN-S: نبض: الجزء الاول (2017)" to "نبض: الجزء الاول (2017)",
        )
        for ((raw, expected) in movieCases) {
            assertEquals(raw, expected, v6DisplayTitle(raw))
            // Idempotent and never rewrites canonical/raw input.
            assertEquals(raw, expected, v6DisplayTitle(expected))
        }
        assertEquals("Dune: Part Two 4K", v6DisplayTitle("Dune: Part Two 4K"))

        // Channel mode keeps the frozen build-78 grammar: new title-only tags never strip.
        val arInS = v6DisplayChannel("AR-IN-S: CHANNEL SHOULD NOT STRIP ON CHANNEL TYPE")
        assertEquals("AR-IN-S: CHANNEL SHOULD NOT STRIP ON CHANNEL TYPE", arInS.text)
        assertEquals("AR-IN-S: CHANNEL SHOULD NOT STRIP ON CHANNEL TYPE", arInS.primaryText)
        assertTrue(arInS.sourceTags.isEmpty())
        assertTrue(arInS.qualityTags.isEmpty())
        assertEquals("AR-IN-S: CHANNEL SHOULD NOT STRIP ON CHANNEL TYPE",
            v6DisplayChannelName("AR-IN-S: CHANNEL SHOULD NOT STRIP ON CHANNEL TYPE"))

        val krd = v6DisplayChannel("KRD-S: 55 HD")
        assertEquals("KRD-S: 55 HD", krd.text)
        assertEquals("KRD-S", krd.primaryText)
        assertEquals(listOf("HD"), krd.qualityTags)
        assertEquals(listOf("55"), krd.channelNumbers)
        assertTrue(krd.sourceTags.isEmpty())
        assertEquals("KRD-S: 55 HD", v6DisplayChannelName("KRD-S: 55 HD"))

        assertTrue(v6DisplayText("AR-IN-S: Tiger", V6DisplayTextType.TITLE).text == "Tiger")
        assertTrue(v6DisplayText("AR-IN-S: Tiger", V6DisplayTextType.CHANNEL).text == "AR-IN-S: Tiger")

        // Build-78 protected channel metadata regression fixtures.
        val bein = v6DisplayChannel("SA: beIN 4K 3840p (EVENT ONLY)")
        assertEquals("beIN 4K 3840p (EVENT ONLY)", bein.text)
        assertEquals("beIN", bein.primaryText)
        assertEquals(listOf("SA"), bein.sourceTags)
        assertEquals(listOf("4K", "3840p", "EVENT ONLY"), bein.qualityTags)
        assertTrue(bein.channelNumbers.isEmpty())

        val al = v6DisplayChannel("AR: 101 beIN 4K HD RAW 25FPS")
        assertEquals("101 beIN 4K HD RAW 25FPS", al.text)
        assertEquals("beIN", al.primaryText)
        assertEquals(listOf("AR"), al.sourceTags)
        assertEquals(listOf("4K", "HD", "RAW", "25FPS"), al.qualityTags)
        assertEquals(listOf("101"), al.channelNumbers)

        val event = v6DisplayChannel("SS: 202 EVENT ONLY")
        assertEquals("202 EVENT ONLY", event.text)
        assertEquals("202", event.primaryText)
        assertEquals(listOf("SS"), event.sourceTags)
        assertEquals(listOf("EVENT ONLY"), event.qualityTags)
        assertEquals(listOf("202"), event.channelNumbers)

        val elissa = v6DisplayChannel("AR: ELISSA ᴿᴬᵂ")
        assertEquals("ELISSA ᴿᴬᵂ", elissa.text)
        assertEquals("ELISSA ᴿᴬᵂ", elissa.primaryText)
        assertEquals(listOf("AR"), elissa.sourceTags)
        assertTrue(elissa.qualityTags.isEmpty())
        assertTrue(elissa.channelNumbers.isEmpty())

        val qualities = v6DisplayChannel("AR: 4K 3840p (EVENT ONLY)")
        assertEquals("4K 3840p (EVENT ONLY)", qualities.text)
        assertEquals("4K 3840p (EVENT ONLY)", qualities.primaryText)
        assertEquals(listOf("4K", "3840p", "EVENT ONLY"), qualities.qualityTags)
        assertTrue(qualities.channelNumbers.isEmpty())
    }

    @Test
    fun catalogCountsDeriveWithIndexAndMatchFullScanIncludingOptimisticFavorites() {
        val catalog = Catalog(
            categories = listOf(
                Category("a", "A", ContentType.MOVIE),
                Category("b", "B", ContentType.MOVIE),
            ),
            items = listOf(
                ContentItem(1, "one", "a", ContentType.MOVIE, null, null, null, "mp4"),
                ContentItem(2, "two", "a", ContentType.MOVIE, null, null, null, "mp4"),
                ContentItem(3, "three", "b", ContentType.MOVIE, null, null, null, "mp4"),
            ),
        )
        val history = listOf(
            HistoryEntry(
                key = "movie:1", title = "one", posterUrl = null, streamKind = "movie",
                streamId = 1, extension = "mp4", isLive = false, positionMs = 1_000L,
                durationMs = 10_000L, updatedAtEpochMs = 1L,
            ),
            HistoryEntry(
                key = "movie:2", title = "two", posterUrl = null, streamKind = "movie",
                streamId = 2, extension = "mp4", isLive = false, positionMs = 2_000L,
                durationMs = 10_000L, updatedAtEpochMs = 2L,
            ),
            HistoryEntry(
                key = "SERIES:9", title = "nine", posterUrl = null, streamKind = "series",
                streamId = 9, extension = "mp4", isLive = false, positionMs = 3_000L,
                durationMs = 10_000L, updatedAtEpochMs = 3L,
            ),
        )
        val favorites = CatalogFavoriteSnapshot(
            persisted = setOf("MOVIE:1", "MOVIE:3", "SERIES:9"),
            optimistic = mapOf("MOVIE:2" to true, "MOVIE:3" to false),
        )
        val input = CatalogScreenModelInput(
            catalog = catalog,
            history = history,
            favorites = favorites,
            type = ContentType.MOVIE,
            destination = MainDestination.MOVIES,
            categoryId = null,
            query = "",
        )
        val revisionIndex = CatalogRevisionIndex.build(catalog)
        val indexed = deriveCatalogScreenModel(input, revisionIndex)
        val plain = deriveCatalogScreenModel(input)
        assertEquals(plain.counts, indexed.counts)
        assertEquals(3, indexed.counts.all)
        assertEquals(2, indexed.counts.favorites) // MOVIE:1 + optimistic MOVIE:2; MOVIE:3 false
        assertEquals(2, indexed.counts.recent)
        assertEquals(mapOf("a" to 2, "b" to 1), indexed.counts.byCategory)
        // Blank query reuses the ordered base list without copying all rows.
        assertTrue(indexed.visible === revisionIndex.newestItems)
        assertEquals(listOf(1, 2, 3), indexed.visible.map(ContentItem::id))
        // Search remains an independent filtered projection with unchanged counts.
        val searchInput = CatalogScreenModelInput(
            catalog = catalog,
            history = history,
            favorites = favorites,
            type = ContentType.MOVIE,
            destination = MainDestination.MOVIES,
            categoryId = null,
            query = "two",
        )
        val searched = deriveCatalogScreenModel(searchInput, CatalogRevisionIndex.build(catalog))
        assertEquals(listOf(2), searched.visible.map(ContentItem::id))
        assertEquals(3, searched.counts.all)
    }

    private fun shellFile(relative: String): String =
        listOf(File(relative), File("../$relative"))
            .firstOrNull { it.isFile }
            ?.readText()
            ?: error("missing source $relative")
}
