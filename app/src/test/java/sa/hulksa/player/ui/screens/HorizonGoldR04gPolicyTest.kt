package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.ui.adaptive.v6CompactTouchWindow
import sa.hulksa.player.ui.adaptive.v6DesignUnitDp
import sa.hulksa.player.ui.theme.v6DisplayTitle

class HorizonGoldR04gPolicyTest {
    @Test
    fun providerPrefixMatrixCoversRequiredAndPreviouslySupportedTags() {
        val positives = linkedMapOf(
            "AR-KH: آخر ضوء" to "آخر ضوء",
            "IN-PI: المدار" to "المدار",
            "AR-TR-S: خط فاصل" to "خط فاصل",
            "AR-DUB: مسلسل: الجزء الثاني" to "مسلسل: الجزء الثاني",
            "AR-EG: بيت بابا" to "بيت بابا",
            "SH: سيدو" to "سيدو",
            "4K-AR: الفيلم" to "الفيلم",
            "4K-EN: The Film" to "The Film",
            "4K-FR: Le Film" to "Le Film",
            "4K-TR: Film" to "Film",
            "4K-ES: Película" to "Película",
            "8K-AR: الفيلم" to "الفيلم",
            "8K-EN: The Film" to "The Film",
            "8K: الفيلم" to "الفيلم",
            "AR: الفيلم" to "الفيلم",
            "EN: The Film" to "The Film",
            "FR: Le Film" to "Le Film",
            "TR: Film" to "Film",
            "HD: الفيلم" to "الفيلم",
            "FHD: الفيلم" to "الفيلم",
            "UHD: الفيلم" to "الفيلم",
            "4K: الفيلم" to "الفيلم",
            "IN: The Story" to "The Story",
            "AR-DE: A Different World" to "A Different World",
            "AR-SUBS: The Farm" to "The Farm",
            "4K-FR-HDR: Le Film" to "Le Film",
            "WIT: Dogs 7" to "Dogs 7",
            "AR-PTV: Dogs 7" to "Dogs 7",
            "ar-kh: آخر ضوء" to "آخر ضوء",
            "Ar: الفيلم" to "الفيلم",
        )
        for ((raw, expected) in positives) {
            assertEquals(raw, expected, v6DisplayTitle(raw))
        }
    }

    @Test
    fun providerPrefixRepeatedWhitespaceMixedDirectionAndEmptyFallbacksAreSafe() {
        assertEquals("آخر ضوء", v6DisplayTitle("  AR-KH :   HD: 4K: آخر ضوء"))
        assertEquals("Mission: Impossible", v6DisplayTitle("AR-KH: Mission: Impossible"))
        assertEquals("The Last Light 4K", v6DisplayTitle("IN-PI:   The Last Light 4K"))
        assertEquals("الجزء الثاني: النهاية", v6DisplayTitle("AR-DUB: الجزء الثاني: النهاية"))
        assertEquals("HD: 4K: ", v6DisplayTitle("HD: 4K: "))
        assertEquals("AR-KH:   ", v6DisplayTitle("AR-KH:   "))
        assertEquals("", v6DisplayTitle(""))
    }

    @Test
    fun providerPrefixNegativesStayUnchanged() {
        val unchanged = listOf(
            "نبض: الجزء الأول",
            "مسلسل: الجزء الثاني",
            "Mission: Impossible",
            "IT: Chapter Two",
            "UP: The Story",
            "Flat: 4K",
            "Dune: Part Two",
            "SHOW: The Story",
            "INX: The Story",
            "ARAB: The Story",
            "4K-AR آخر ضوء",
        )
        for (raw in unchanged) {
            assertEquals(raw, raw, v6DisplayTitle(raw))
        }
    }

    @Test
    fun heroPaginationClearsRoundedCornerRegionAndKeepsPhoneFooterGap() {
        data class Device(val name: String, val width: Int, val height: Int, val isTv: Boolean)
        val devices = listOf(
            Device("tv-720", 1280, 720, true),
            Device("tv-1080", 1920, 1080, true),
            Device("phone-320", 320, 640, false),
            Device("phone-390", 390, 844, false),
            Device("phone-flat", 844, 390, false),
            Device("tablet", 800, 1280, false),
            Device("fold", 840, 720, false),
        )
        for (device in devices) {
            val unit = v6DesignUnitDp(
                widthDp = device.width.toFloat(),
                heightDp = device.height.toFloat(),
                isTelevision = device.isTv,
                compactTouch = !device.isTv && v6CompactTouchWindow(device.width.toFloat(), device.height.toFloat()),
            )
            val phonePortrait = !device.isTv && device.height > device.width && device.width < 600
            val corner = (unit * if (phonePortrait) 1.38f else 1.6f).coerceIn(14f, 34f)
            val metrics = heroPaginationMetrics(corner, phonePortrait, unit)
            val clearance = corner + maxOf(4f, unit * 0.35f)
            assertTrue("${device.name} start inset", metrics.startInsetDp >= clearance - 0.001f)
            assertTrue("${device.name} end inset", metrics.endInsetDp >= clearance - 0.001f)
            if (phonePortrait) {
                val totalHeight = metrics.pillHeightDp + metrics.backingVerticalPaddingDp * 2f
                assertTrue(
                    "${device.name} pagination overlaps action footer: bottom=${metrics.bottomInsetDp} total=$totalHeight",
                    metrics.bottomInsetDp + totalHeight <= 22.5f,
                )
            } else {
                assertTrue("${device.name} bottom inset", metrics.bottomInsetDp >= clearance - 0.001f)
            }
            assertTrue(metrics.pillWidthDp > metrics.dotSizeDp)
            assertTrue(metrics.pillHeightDp >= metrics.dotSizeDp)
            assertTrue(metrics.animationDurationMs in 150..300)
            // Maximum supported slide count (10) fits inside the safe horizontal content width.
            val maxSlidesWidth = metrics.pillWidthDp + metrics.dotSizeDp * 9f + metrics.gapDp * 9f +
                metrics.backingHorizontalPaddingDp * 2f
            val available = device.width - metrics.startInsetDp - metrics.endInsetDp
            assertTrue(
                "${device.name} max slides $maxSlidesWidth > available $available",
                maxSlidesWidth <= available,
            )
        }
    }

    @Test
    fun headerBadgeShowsActualCountsAndAdaptsInsideOuterButtonBox() {
        assertNull(v6HeaderBadgeMetrics(0, 15f, 1f, 48f))
        val expectedLabels = mapOf(
            1 to "1",
            2 to "2",
            9 to "9",
            10 to "10",
            99 to "99",
            100 to "100",
            999 to "999",
            1000 to "999+",
        )
        for ((count, label) in expectedLabels) {
            val badge = v6HeaderBadgeMetrics(count, 15f, 1f, 48f)
            assertNotNull("missing badge for $count", badge)
            assertEquals(label, badge!!.label)
            assertTrue("count=$count width", badge.widthDp >= badge.heightDp)
            assertTrue("count=$count inside container", badge.widthDp <= 48f && badge.heightDp <= 48f)
        }
        val one = v6HeaderBadgeMetrics(1, 15f, 1f, 48f)!!
        val two = v6HeaderBadgeMetrics(2, 15f, 1f, 48f)!!
        assertEquals(one.widthDp, two.widthDp, 0.001f)
        val twoDigits = v6HeaderBadgeMetrics(10, 15f, 1f, 48f)!!
        assertTrue(twoDigits.widthDp > one.widthDp)
        val threeDigits = v6HeaderBadgeMetrics(100, 15f, 1f, 48f)!!
        assertTrue(threeDigits.widthDp > twoDigits.widthDp)
        val compact = v6HeaderBadgeMetrics(1000, 15f, 1f, 48f)!!
        assertEquals("999+", compact.label)
        assertTrue(compact.widthDp <= 48f)
    }

    @Test
    fun headerBadgeGrowsWithFontScaleAndTvUnitWithoutLeavingTheOuterButton() {
        for (unit in listOf(14.2f, 15f, 21.3f)) {
            val container = maxOf(unit * 2.95f, 40f)
            for (scale in listOf(1f, 1.25f, 1.5f, 2f)) {
                for (count in listOf(1, 2, 9, 10, 99, 100, 1000)) {
                    val badge = v6HeaderBadgeMetrics(count, unit, scale, container)!!
                    assertTrue(
                        "unit=$unit scale=$scale count=$count badge=$badge container=$container",
                        badge.widthDp <= container + 0.001f && badge.heightDp <= container + 0.001f,
                    )
                    assertTrue(badge.fontSizeSp >= 7f)
                }
            }
        }
        val normal = v6HeaderBadgeMetrics(100, 15f, 1f, 48f)!!
        val large = v6HeaderBadgeMetrics(100, 15f, 2f, 48f)!!
        assertTrue(large.heightDp > normal.heightDp)
        assertTrue(large.widthDp >= normal.widthDp)
        val tv1080 = v6HeaderBadgeMetrics(100, 21.3f, 1f, 62.8f)!!
        val phone = v6HeaderBadgeMetrics(100, 15f, 1f, 48f)!!
        assertTrue(tv1080.heightDp >= phone.heightDp)
        assertTrue(tv1080.fontSizeSp > phone.fontSizeSp)
    }

    @Test
    fun homeFeedTopResetPolicyRequiresAnActualPositionAndSafeEmptyGuard() {
        assertFalse(homeFeedNeedsTopReset(0, 0))
        assertTrue(homeFeedNeedsTopReset(0, 1))
        assertTrue(homeFeedNeedsTopReset(1, 0))
        assertTrue(homeFeedNeedsTopReset(4, 120))
    }
}
