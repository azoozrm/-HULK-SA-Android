package sa.hulksa.player.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import sa.hulksa.player.PairingUiState
import sa.hulksa.player.data.LoginFailure
import sa.hulksa.player.data.LoginFailureCategory
import sa.hulksa.player.data.LoginFailureStage
import sa.hulksa.player.ui.theme.HulkTheme

/**
 * Isolated emulator acceptance for the 16 login outcomes. It renders the real LoginScreen and
 * checks the visible copy, the focus owner and action geometry. It never performs authentication
 * and never writes account data.
 */
class LoginAcceptanceMatrixUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private data class Case(
        val id: String,
        val category: LoginFailureCategory,
        val stage: LoginFailureStage,
        val connectivity: LoginConnectivityEvidence,
        val message: String,
        val focusDescription: String?,
    )

    private val failure = mutableStateOf<LoginFailure?>(null)
    private val connectivity = mutableStateOf(LoginConnectivityEvidence.ONLINE)

    private val cases = listOf(
        Case("EMPTY_CODE", LoginFailureCategory.REQUIRED_ACCESS_CODE, LoginFailureStage.VALIDATION, LoginConnectivityEvidence.ONLINE, "ادخل كود الدخول", "كود الدخول"),
        Case("EMPTY_USERNAME", LoginFailureCategory.REQUIRED_USERNAME, LoginFailureStage.VALIDATION, LoginConnectivityEvidence.ONLINE, "ادخل اسم المستخدم", "اسم المستخدم"),
        Case("EMPTY_PASSWORD", LoginFailureCategory.REQUIRED_PASSWORD, LoginFailureStage.VALIDATION, LoginConnectivityEvidence.ONLINE, "ادخل كلمة المرور", "كلمة المرور"),
        Case("INVALID_CODE", LoginFailureCategory.INVALID_CODE, LoginFailureStage.RESOLVER, LoginConnectivityEvidence.ONLINE, "الكود غير صحيح", "كود الدخول"),
        Case("DISABLED_CODE", LoginFailureCategory.DISABLED_CODE, LoginFailureStage.RESOLVER, LoginConnectivityEvidence.ONLINE, "الكود غير مفعل", "كود الدخول"),
        Case("INVALID_CREDENTIALS", LoginFailureCategory.INVALID_CREDENTIALS, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "بيانات الدخول غير صحيحة", "اسم المستخدم"),
        Case("AMBIGUOUS_513", LoginFailureCategory.AMBIGUOUS_AUTHENTICATION, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "تعذر الدخول ، تحقق من بياناتك", null),
        Case("EXPIRED", LoginFailureCategory.EXPIRED_SUBSCRIPTION, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "انتهت صلاحية اشتراكك", null),
        Case("INACTIVE", LoginFailureCategory.INACTIVE_SUBSCRIPTION, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "الاشتراك غير فعال", null),
        Case("OFFLINE", LoginFailureCategory.TRANSPORT, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.OFFLINE, "لا يوجد اتصال بالانترنت", null),
        Case("CONNECTION_FAILURE", LoginFailureCategory.TRANSPORT, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "تعذر الاتصال بالخدمة", null),
        Case("TIMEOUT", LoginFailureCategory.CONNECTION_TIMEOUT, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "انتهت مهلة الاتصال بالخدمة", null),
        Case("SERVICE_UNAVAILABLE", LoginFailureCategory.SERVICE_UNAVAILABLE, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "الخدمة غير متاحة حاليا", null),
        Case("PROVIDER_REJECTION", LoginFailureCategory.SERVICE_REJECTED, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "الخدمة رفضت الاتصال", null),
        Case("MALFORMED", LoginFailureCategory.MALFORMED, LoginFailureStage.PROVIDER, LoginConnectivityEvidence.ONLINE, "تعذر تسجيل الدخول", null),
        Case("WEBSITE_LINK", LoginFailureCategory.LINK_UNAVAILABLE, LoginFailureStage.VALIDATION, LoginConnectivityEvidence.ONLINE, "تعذر فتح الرابط", null),
    )

    @Test
    fun sixteenCuratedOutcomesRenderExactCopyFocusAndStableActions() {
        assertEquals(16, cases.size)
        setScreen()
        composeRule.waitForIdle()
        val baseline = actionBounds()
        for (case in cases) {
            composeRule.runOnIdle {
                connectivity.value = case.connectivity
                failure.value = LoginFailure(case.category, case.stage)
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithText(case.message).assertIsDisplayed()
            case.focusDescription?.let {
                composeRule.onNodeWithContentDescription(it).assertIsFocused()
            }
            assertTrue(
                "${case.id} changed action geometry",
                sameBounds(baseline, actionBounds()),
            )
            Log.i(LOG_TAG, "case=${case.id} message=${case.message} focus=${case.focusDescription ?: "none"} stableActions=true")
        }
    }

    private fun setScreen() {
        composeRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(DpSize(960.dp, 540.dp)) then
                    DeviceConfigurationOverride.FontScale(1f),
            ) {
                Box(Modifier.fillMaxSize().testTag("login-matrix-viewport")) {
                    HulkTheme {
                        LoginScreen(
                            isTv = true,
                            pairingOffered = true,
                            pairing = PairingUiState(),
                            isStarting = false,
                            isLoading = false,
                            failure = failure.value,
                            connectivity = connectivity.value,
                            onLogin = { _, _, _, _ -> },
                            onStartPairing = {},
                            onRetryPairing = {},
                            onRegeneratePairing = {},
                            onCancelPairing = {},
                        )
                    }
                }
            }
        }
    }

    private fun action(caption: String) = composeRule.onNode(hasText(caption) and hasClickAction())

    private fun actionBounds(): Map<String, List<Float>> {
        val field = composeRule.onNodeWithContentDescription("كود الدخول").getUnclippedBoundsInRoot()
        return actionCaptions.associateWith { caption ->
            val bounds = action(caption).getUnclippedBoundsInRoot()
            listOf(
                (bounds.left - field.left).value,
                (bounds.top - field.top).value,
                (bounds.right - field.left).value,
                (bounds.bottom - field.top).value,
            )
        }
    }

    private fun sameBounds(a: Map<String, List<Float>>, b: Map<String, List<Float>>): Boolean =
        a.keys == b.keys && a.all { (key, values) ->
            values.zip(b.getValue(key)).all { (x, y) -> abs(x - y) < .5f }
        }

    private companion object {
        const val LOG_TAG = "R12LoginAcceptance"
        val actionCaptions = listOf("تسجيل الدخول", "اشتراك جديد", "الدخول السريع")
    }
}
