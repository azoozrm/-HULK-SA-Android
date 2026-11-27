package sa.hulksa.player.ui.screens

import java.io.IOException
import java.net.SocketTimeoutException
import org.junit.Assert.assertEquals
import org.junit.Test
import sa.hulksa.player.data.LoginFailure
import sa.hulksa.player.data.LoginFailureCategory
import sa.hulksa.player.data.LoginFailureStage
import sa.hulksa.player.data.PortalException
import sa.hulksa.player.data.XtreamException
import sa.hulksa.player.data.loginFailureFor
import sa.hulksa.player.data.loginValidationFailure

class LoginAcceptanceMatrixTest {
    private data class Case(
        val id: String,
        val failure: LoginFailure?,
        val connectivity: LoginConnectivityEvidence,
        val expected: String,
        val target: LoginErrorTarget,
    )

    @Test
    fun allSixteenLoginOutcomesHaveTheExactRequiredCopyAndFocusTarget() {
        val offline = loginFailureFor(
            XtreamException.Network(IOException("synthetic")),
            LoginFailureStage.PROVIDER,
        )
        val cases = listOf(
            Case("EMPTY_CODE", loginValidationFailure("", "user", "pass"), LoginConnectivityEvidence.ONLINE, "ادخل كود الدخول", LoginErrorTarget.ACCESS_CODE),
            Case("EMPTY_USERNAME", loginValidationFailure("CODE", "", "pass"), LoginConnectivityEvidence.ONLINE, "ادخل اسم المستخدم", LoginErrorTarget.USERNAME),
            Case("EMPTY_PASSWORD", loginValidationFailure("CODE", "user", ""), LoginConnectivityEvidence.ONLINE, "ادخل كلمة المرور", LoginErrorTarget.PASSWORD),
            Case("INVALID_CODE", PortalException.InvalidAccessCode.loginFailure, LoginConnectivityEvidence.ONLINE, "الكود غير صحيح", LoginErrorTarget.ACCESS_CODE),
            Case("DISABLED_CODE", PortalException.ResellerInactive.loginFailure, LoginConnectivityEvidence.ONLINE, "الكود غير مفعل", LoginErrorTarget.ACCESS_CODE),
            Case("INVALID_CREDENTIALS", XtreamException.InvalidCredentials.loginFailure, LoginConnectivityEvidence.ONLINE, "بيانات الدخول غير صحيحة", LoginErrorTarget.USERNAME),
            Case("AMBIGUOUS_513", XtreamException.AmbiguousAuthentication.loginFailure, LoginConnectivityEvidence.ONLINE, "تعذر الدخول ، تحقق من بياناتك", LoginErrorTarget.NONE),
            Case("EXPIRED", XtreamException.SubscriptionExpired.loginFailure, LoginConnectivityEvidence.ONLINE, "انتهت صلاحية اشتراكك", LoginErrorTarget.NONE),
            Case("INACTIVE", XtreamException.SubscriptionInactive.loginFailure, LoginConnectivityEvidence.ONLINE, "الاشتراك غير فعال", LoginErrorTarget.NONE),
            Case("OFFLINE", offline, LoginConnectivityEvidence.OFFLINE, "لا يوجد اتصال بالانترنت", LoginErrorTarget.NONE),
            Case("CONNECTION_FAILURE", offline, LoginConnectivityEvidence.ONLINE, "تعذر الاتصال بالخدمة", LoginErrorTarget.NONE),
            Case("TIMEOUT", loginFailureFor(XtreamException.Network(SocketTimeoutException("synthetic")), LoginFailureStage.PROVIDER), LoginConnectivityEvidence.ONLINE, "انتهت مهلة الاتصال بالخدمة", LoginErrorTarget.NONE),
            Case("SERVICE_UNAVAILABLE", XtreamException.Http(503).loginFailure, LoginConnectivityEvidence.ONLINE, "الخدمة غير متاحة حاليا", LoginErrorTarget.NONE),
            Case("PROVIDER_REJECTION", XtreamException.ServiceBlocked(403, "blocked-page").loginFailure, LoginConnectivityEvidence.ONLINE, "الخدمة رفضت الاتصال", LoginErrorTarget.NONE),
            Case("MALFORMED", XtreamException.InvalidResponse.loginFailure, LoginConnectivityEvidence.ONLINE, "تعذر تسجيل الدخول", LoginErrorTarget.NONE),
            Case("WEBSITE_LINK", LoginFailure(LoginFailureCategory.LINK_UNAVAILABLE, LoginFailureStage.VALIDATION), LoginConnectivityEvidence.ONLINE, "تعذر فتح الرابط", LoginErrorTarget.NONE),
        )

        assertEquals(16, cases.size)
        for (case in cases) {
            val presentation = loginErrorPresentation(case.failure, case.connectivity)
            assertEquals(case.id, case.expected, presentation.displayText)
            assertEquals(case.id, case.target, presentation.target)
        }
    }
}
