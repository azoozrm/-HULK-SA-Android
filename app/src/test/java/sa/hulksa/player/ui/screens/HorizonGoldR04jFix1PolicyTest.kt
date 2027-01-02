package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HorizonGoldR04jFix1PolicyTest {
    private fun shellSource(): String = File(
        "src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt",
    ).readText()

    private fun headerSection(): String {
        val shell = shellSource()
        val start = shell.indexOf("private fun V6CatalogHeader(")
        val end = shell.indexOf("private fun V6CategoryPane(", start)
        require(start >= 0 && end > start) { "V6CatalogHeader section missing" }
        return shell.substring(start, end)
    }

    @Test
    fun compactCategoryTriggerReservesMeasuredChromeInEveryHeaderLayoutMode() {
        // Phone 390x844 compact-touch unit is 15dp; chrome is accepted icon 18.75 + gap 8.25
        // + horizontal padding 12.75 * 2 = 52.5dp. Minimum clamp 16/12 keeps small units readable.
        val phoneChrome = v6CatalogCategoryTriggerChromeWidthDp(15f)
        assertEquals(52.5f, phoneChrome, 0.01f)
        val minChrome = v6CatalogCategoryTriggerChromeWidthDp(1f)
        assertEquals(16f + 0.55f + 12f * 2f, minChrome, 0.01f)
        val largeChrome = v6CatalogCategoryTriggerChromeWidthDp(30f)
        assertEquals(24f + 30f * 0.55f + 20f * 2f, largeChrome, 0.01f)
        assertTrue(largeChrome > phoneChrome)

        // The measured helper adds chrome only when the trigger is rendered.
        assertEquals(120f, v6CatalogHeadingMeasuredWidthDp(120f, hasCategoryTrigger = false, unitDp = 15f), 0.001f)
        assertEquals(172.5f, v6CatalogHeadingMeasuredWidthDp(120f, hasCategoryTrigger = true, unitDp = 15f), 0.01f)

        val header = headerSection()
        // Trigger behavior, glyph, accessibility, touch target and focus edge restored from HEAD.
        for (needle in listOf(
            "onOpenCategories != null",
            "R.drawable.v6_ic_list",
            "contentDescription = resultsLabel",
            "stateDescription = if (categoriesOpen) \"مفتوحة\" else \"مغلقة\"",
            "clickable(role = Role.Button, onClick = onOpenCategories)",
            "focusRequester(categoriesRequester)",
            "v6FocusEdge(pickShape, pickShowFocused, unit, adaptiveUi.isTelevision)",
            "val triggerMinHeightDp = (unit * 3.1f).coerceIn(48f, 60f)",
            "heightIn(min = triggerMinHeightDp.dp)",
            "testTag(\"v6-catalog-category-trigger\")",
            "v6CatalogHeadingMeasuredWidthDp(",
            "headingRawOneLineWidthDp,",
            "headingRawMinWordWidthDp,",
            "hasCategoryTrigger,",
            "V6CatalogTitleLayout.INLINE",
            "V6CatalogTitleLayout.STACKED_TOOLS_BELOW",
        )) {
            assertTrue("header missing $needle", header.contains(needle))
        }
        // r04j typography and measured layout preserved; obsolete 27sp/competing spacers not restored.
        assertTrue(header.contains("isTv -> 17.sp"))
        assertTrue(header.contains("else -> MOBILE_SECTION_TITLE_SIZE"))
        assertTrue(header.contains("isTv -> 13.sp"))
        assertTrue(header.contains("else -> MOBILE_SECTION_COUNT_SIZE"))
        assertTrue(header.contains("val countText = v6BidiIsolate(\"\${formatCatalogCount(resultCount)} \$countUnit\")"))
        assertTrue(header.contains("unit * 0.85f"))
        assertFalse(header.contains("27.sp"))
        assertFalse(header.contains("Spacer(Modifier.weight(1f))"))
        assertTrue(header.contains("CategoryHeading("))
        assertTrue(header.contains("fun CategoryHeading(modifier: Modifier = Modifier, expand: Boolean = false)"))
        // Shared call site drives both Movies and Series and opts out only for persistent panes.
        val shell = shellSource()
        assertTrue(shell.contains("onOpenCategories = if (!persistentCategoryPane)"))
        assertTrue(shell.contains("categoriesRequester = categoriesTriggerRequester"))
        assertTrue(shell.contains("BackHandler(enabled = compactCategoryDrawerOpen)"))
        assertTrue(shell.contains("compactCategoryDrawerOpen = false\n            runCatching { categoriesTriggerRequester.requestFocus() }"))
    }

    @Test
    fun catalogTitleLayoutMovesCountOrToolsInsteadOfClippingWithTrigger() {
        // Phone 390 @100%: title area 249.45dp. Heading ~97dp + 52.5 chrome = 149.5;
        // count ~42 + 12.75 gap fits inline.
        val unit = 15f
        val chrome = v6CatalogCategoryTriggerChromeWidthDp(unit)
        val phoneTitleArea = 360f - (48f * 2f + unit * 0.42f) - (unit * 0.55f)
        assertEquals(
            V6CatalogTitleLayout.INLINE,
            v6CatalogTitleLayout(
                availableWidthDp = 360f,
                toolsWidthDp = 48f * 2f + unit * 0.42f,
                toolsGapDp = unit * 0.55f,
                headingOneLineWidthDp = v6CatalogHeadingMeasuredWidthDp(97f, true, unit),
                countWidthDp = 42f,
                countGapDp = unit * 0.85f,
                headingMinWordWidthDp = v6CatalogHeadingMeasuredWidthDp(60f, true, unit),
            ),
        )
        // Phone 390 @150%: full Arabic title ~159dp + chrome 52.5 = 211.5 fits title area,
        // count moves to a second line instead of truncating or reducing fonts.
        assertEquals(
            V6CatalogTitleLayout.COUNT_SECOND_LINE,
            v6CatalogTitleLayout(
                availableWidthDp = 360f,
                toolsWidthDp = 48f * 2f + unit * 0.42f,
                toolsGapDp = unit * 0.55f,
                headingOneLineWidthDp = v6CatalogHeadingMeasuredWidthDp(159f, true, unit),
                countWidthDp = 75f,
                countGapDp = unit * 0.85f,
                headingMinWordWidthDp = v6CatalogHeadingMeasuredWidthDp(110f, true, unit),
            ),
        )
        // Narrow 320 @150%: title must wrap inside the trigger; tools still fit above it.
        val narrowTitleArea = 290f - (48f * 2f + unit * 0.42f) - (unit * 0.55f)
        val narrowWrapped = v6CatalogTitleLayout(
            availableWidthDp = 290f,
            toolsWidthDp = 48f * 2f + unit * 0.42f,
            toolsGapDp = unit * 0.55f,
            headingOneLineWidthDp = v6CatalogHeadingMeasuredWidthDp(179f, true, unit),
            countWidthDp = 75f,
            countGapDp = unit * 0.85f,
            headingMinWordWidthDp = v6CatalogHeadingMeasuredWidthDp(102f, true, unit),
        )
        assertEquals(V6CatalogTitleLayout.WRAP_TITLE_WITH_COUNT_BELOW, narrowWrapped)
        assertTrue(
            "wrapped heading must fit remaining title area: wrap=${v6CatalogHeadingMeasuredWidthDp(102f, true, unit)} area=$narrowTitleArea",
            v6CatalogHeadingMeasuredWidthDp(102f, true, unit) <= narrowTitleArea + 0.5f,
        )
        // Extreme narrow/enlarged: longest word + trigger chrome no longer fits beside tools ->
        // tools stack below so the full label remains readable without font reduction.
        assertEquals(
            V6CatalogTitleLayout.STACKED_TOOLS_BELOW,
            v6CatalogTitleLayout(
                availableWidthDp = 220f,
                toolsWidthDp = 48f * 2f + unit * 0.42f,
                toolsGapDp = unit * 0.55f,
                headingOneLineWidthDp = v6CatalogHeadingMeasuredWidthDp(170f, true, unit),
                countWidthDp = 75f,
                countGapDp = unit * 0.85f,
                headingMinWordWidthDp = v6CatalogHeadingMeasuredWidthDp(130f, true, unit),
            ),
        )
        assertTrue(chrome > 0f)
        assertTrue(v6CatalogHeadingMeasuredWidthDp(150f, true, unit) >= 150f + phoneTitleArea * 0.15f)
    }

    @Test
    fun bareAlefUiCopyHasNoHamzaOrDiacritics() {
        val header = headerSection()
        val forbiddenAlef = Regex("[أإآٱ]")
        val forbiddenDiacritics = Regex("[\\u064B-\\u065F\\u0670]")
        assertFalse("header UI copy contains hamza-bearing alef", forbiddenAlef.containsMatchIn(header))
        assertFalse("header UI copy contains vowel marks/tanween", forbiddenDiacritics.containsMatchIn(header))
        for (label in listOf(
            "الفئات",
            "كل الافلام",
            "كل المسلسلات",
            "المفضلة",
            "متابعة المشاهدة",
            "ادارة الفئات",
            "ادارة الرئيسية",
            "اختيار الفئة",
            "مفتوحة",
            "مغلقة",
            "اغلاق",
            "تمت ازالة",
        )) {
            assertFalse("label must use bare alef: $label", forbiddenAlef.containsMatchIn(label))
            assertFalse("label must have no diacritics: $label", forbiddenDiacritics.containsMatchIn(label))
        }
        val manager = File("src/main/java/sa/hulksa/player/ui/screens/HomeSectionManagerDialog.kt").readText()
        assertTrue(manager.contains("\"ادارة الرئيسية\""))
        assertFalse(manager.contains("\"إدارة الرئيسية\""))
        // Provider/category data is not normalized by this UI copy rule.
        val shell = shellSource()
        assertTrue(shell.contains("category.name"))
    }
}
