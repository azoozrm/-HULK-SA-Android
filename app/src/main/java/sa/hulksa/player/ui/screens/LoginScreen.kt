package sa.hulksa.player.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sa.hulksa.player.R
import sa.hulksa.player.PairingUiState
import sa.hulksa.player.data.GrowthDestination
import sa.hulksa.player.data.LoginFailure
import sa.hulksa.player.data.OperationsGrowthLinkConfig
import sa.hulksa.player.ui.components.BrandLogo
import sa.hulksa.player.ui.components.EntryActionButton
import sa.hulksa.player.ui.components.PairingQuickLoginIcon
import sa.hulksa.player.ui.components.EntryNotice
import sa.hulksa.player.ui.components.entryNoticeMetrics
import sa.hulksa.player.ui.components.LoadingRing
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6SurfaceColors

private const val NEO_WEBSITE = "https://neo4ksa.com/"

internal class LoginCardFocusRequesterHolder(
    initialRequester: FocusRequester,
) {
    private var currentRequester = initialRequester

    fun update(requester: FocusRequester) {
        currentRequester = requester
    }

    fun current(): FocusRequester = currentRequester
}

internal class LoginKeyboardFocusTransitionController {
    private var textInputFocused = false

    fun onTextInputFocused() {
        textInputFocused = true
    }

    fun onNonTextFocused(hideKeyboard: () -> Unit) {
        if (!textInputFocused) return
        textInputFocused = false
        hideKeyboard()
    }
}

/**
 * Test-only synthetic error input seam used by local verification harnesses to exercise a
 * genuinely wrapped two-line error inside the complete production Login form. Production callers
 * never provide this CompositionLocal, so normal Login error classification/copy is unchanged.
 */
internal val LocalLoginSyntheticErrorForTest: androidx.compose.runtime.ProvidableCompositionLocal<String?> =
    androidx.compose.runtime.staticCompositionLocalOf { null }

private data class LoginLayoutPolicy(
    val horizontalSafeInset: Dp,
    val verticalSafeInset: Dp,
    val pageHorizontalPadding: Dp,
    val cardMaxWidth: Dp,
    val cardHorizontalPadding: Dp,
    val cardVerticalPadding: Dp,
    val cardRadius: Dp,
    val fieldHeight: Dp,
    val optionHeight: Dp,
    val titleSizeSp: Int,
    val descriptionSizeSp: Int,
    val fieldTextSizeSp: Int,
    val optionTextSizeSp: Int,
    val compact: Boolean,
)

private fun resolveLoginLayoutPolicy(
    isTv: Boolean,
    width: Dp,
    height: Dp,
): LoginLayoutPolicy {
    val compactHeight = height < if (isTv) 620.dp else 560.dp
    val horizontalSafeInset =
        if (isTv) {
            (width * .045f).coerceIn(32.dp, 64.dp)
        } else {
            0.dp
        }
    val verticalSafeInset =
        if (isTv) {
            (height * .04f).coerceIn(24.dp, 40.dp)
        } else {
            0.dp
        }
    val pageHorizontalPadding =
        if (isTv) {
            horizontalSafeInset
        } else {
            (width * .055f).coerceIn(16.dp, 28.dp)
        }
    val cardMaxWidth = when {
        // R02 TV: slightly wider and shorter panel while keeping safe horizontal margins.
        isTv -> (width * .47f).coerceIn(460.dp, 560.dp)
        width >= 600.dp -> 560.dp
        else -> 480.dp
    }

    return LoginLayoutPolicy(
        horizontalSafeInset = horizontalSafeInset,
        verticalSafeInset = verticalSafeInset,
        pageHorizontalPadding = pageHorizontalPadding,
        cardMaxWidth = cardMaxWidth,
        cardHorizontalPadding = when {
            isTv && compactHeight -> 28.dp
            isTv -> (cardMaxWidth * .065f).coerceIn(30.dp, 38.dp)
            width >= 600.dp -> 26.dp
            else -> 22.dp
        },
        cardVerticalPadding = when {
            isTv && compactHeight -> 14.dp
            isTv && height >= 720.dp -> 22.dp
            isTv -> 20.dp
            compactHeight -> 20.dp
            else -> 24.dp
        },
        cardRadius = when {
            isTv && compactHeight -> 22.dp
            isTv -> 26.dp
            width >= 600.dp -> 24.dp
            else -> 22.dp
        },
        fieldHeight = when {
            isTv && compactHeight -> 44.dp
            isTv -> 50.dp
            width >= 600.dp -> 52.dp
            else -> 50.dp
        },
        optionHeight = when {
            isTv && compactHeight -> 28.dp
            isTv -> 30.dp
            else -> 40.dp
        },
        titleSizeSp = when {
            // ~10% below the previous TV Login heading (25->23 compact, 31->28 regular).
            isTv && compactHeight -> 23
            isTv -> 28
            width >= 600.dp -> 28
            else -> 25
        },
        descriptionSizeSp = when {
            isTv -> if (compactHeight) 13 else 14
            else -> 14
        },
        fieldTextSizeSp = if (isTv && !compactHeight) 16 else 15,
        optionTextSizeSp = if (isTv && !compactHeight) 14 else 14,
        compact = compactHeight,
    )
}

@Composable
fun LoginScreen(
    isTv: Boolean,
    pairingOffered: Boolean,
    pairing: PairingUiState,

    isStarting: Boolean,
    isLoading: Boolean,
    failure: LoginFailure?,
    connectivity: LoginConnectivityEvidence,
    loginValidationAttempt: Long = 0,
    onLogin: (String, String, String, Boolean) -> Unit,
    onStartPairing: (Boolean) -> Unit,
    onRetryPairing: () -> Unit,
    onRegeneratePairing: () -> Unit,
    onCancelPairing: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val view = LocalView.current
    val activity = remember(view.context) { view.context.findActivity() }
    val tvInitialFocusRequester = remember { FocusRequester() }
    val submitRequester = remember { FocusRequester() }
    val subscribeRequester = remember { FocusRequester() }
    val lastCardFocusRequester = remember(submitRequester) {
        LoginCardFocusRequesterHolder(submitRequester)
    }
    val keyboardFocusTransitionController = remember { LoginKeyboardFocusTransitionController() }
    var initialTvFocusRequested by remember { mutableStateOf(false) }
    var viewerEngaged by remember { mutableStateOf(false) }
    var showSubscriptionQr by rememberSaveable { mutableStateOf(false) }
    val loginRenewalLink = remember {
        OperationsGrowthLinkConfig(
            enabled = true,
            title = "اشتراك جديد",
            url = NEO_WEBSITE,
            displayText = "neo4ksa.com",
        )
    }
    val persistedAccessCode = remember(view.context) {
        sa.hulksa.player.data.AccountSessionStore(view.context).lastAccessCode().orEmpty()
    }
    val accessCodeState = rememberSaveable(persistedAccessCode) { mutableStateOf(persistedAccessCode) }
    val usernameState = rememberSaveable { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var rememberAccount by rememberSaveable { mutableStateOf(true) }
    var websiteOpenFailed by remember { mutableStateOf(false) }

    DisposableEffect(isTv, activity) {
        if (isTv && activity != null) {
            val window = activity.window
            val previousSoftInputMode = window.attributes.softInputMode
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
            onDispose { window.setSoftInputMode(previousSoftInputMode) }
        } else {
            onDispose { }
        }
    }

    val hideKeyboard: () -> Unit = {
        if (keyboardController != null) {
            keyboardController.hide()
        } else {
            (view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.hideSoftInputFromWindow(view.windowToken, 0)
        }
        Unit
    }
    val dismissKeyboard: () -> Unit = {
        hideKeyboard()
        focusManager.clearFocus(force = true)
        Unit
    }
    val onTextInputFocus: () -> Unit = {
        if (isTv) keyboardFocusTransitionController.onTextInputFocused()
    }
    val onNonTextFocus: () -> Unit = {
        if (isTv) {
            keyboardFocusTransitionController.onNonTextFocused(hideKeyboard)
        } else {
            hideKeyboard()
        }
    }
    val submit = {
        if (!isLoading && !isStarting) {
            if (isTv) {
                onNonTextFocus()
            } else {
                dismissKeyboard()
            }
            websiteOpenFailed = false
            onLogin(
                accessCodeState.value,
                usernameState.value.trim(),
                passwordState.value,
                rememberAccount,
            )
        }
    }
    val openWebsite = {
        runCatching { uriHandler.openUri(NEO_WEBSITE) }
            .onSuccess { websiteOpenFailed = false }
            .onFailure { websiteOpenFailed = true }
        Unit
    }

    LaunchedEffect(isTv, isLoading, isStarting) {
        if (isLoading || isStarting) {
            websiteOpenFailed = false
            hideKeyboard()
            if (!isTv) {
                focusManager.clearFocus(force = true)
            }
        }
    }
    LaunchedEffect(isTv, isStarting, isLoading, initialTvFocusRequested) {
        if (isTv && !initialTvFocusRequested && !isStarting && !isLoading) {
            withFrameNanos { }
            hideKeyboard()
            runCatching { tvInitialFocusRequester.requestFocus() }
            initialTvFocusRequested = true
            withFrameNanos { }
            hideKeyboard()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent {
                    viewerEngaged = true
                    false
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { viewerEngaged = true },
                        onTap = { dismissKeyboard() },
                    )
                },
        ) {
            val policy = resolveLoginLayoutPolicy(
                isTv = isTv,
                width = maxWidth,
                height = maxHeight,
            )
            val subscriptionUsesQr = isTv || maxWidth >= 600.dp
            val useTvWall = isTv || maxWidth >= maxHeight
            val safeWidth =
                (maxWidth - if (isTv) policy.horizontalSafeInset * 2 else policy.pageHorizontalPadding * 2)
                    .coerceAtLeast(0.dp)
            val resolvedCardMaxWidth = policy.cardMaxWidth.coerceAtMost(safeWidth)

            LoginPosterWallBackground(
                useTvWall = useTvWall,
                isTv = isTv,
                modifier = Modifier.fillMaxSize(),
            )

            if (isStarting) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BrandLogo(Modifier.size((policy.cardMaxWidth * .15f).coerceIn(64.dp, 88.dp)))
                    Spacer(Modifier.height(10.dp))
                    LoadingRing(label = "جاري التجهيز...")
                }
                return@BoxWithConstraints
            }

            val errorPresentation = LocalLoginSyntheticErrorForTest.current?.let { synthetic ->
                LoginErrorPresentation(displayText = synthetic)
            } ?: loginErrorPresentation(failure, connectivity)
            val notice = loginNoticePresentation(errorPresentation, websiteOpenFailed)

            val panel: @Composable (Modifier) -> Unit = { modifier ->
                LoginPanel(
                    accessCodeState = accessCodeState,
                    usernameState = usernameState,
                    passwordState = passwordState,
                    showPassword = showPassword,
                    onShowPasswordChange = { showPassword = !showPassword },
                    rememberAccount = rememberAccount,
                    onRememberChange = { rememberAccount = !rememberAccount },
                    isLoading = isLoading,
                    isTv = isTv,
                    showKeyboardOnFocus = !isTv || viewerEngaged,
                    subscriptionUsesQr = subscriptionUsesQr,
                    pairingOffered = pairingOffered,
                    pairingVisible = pairing.visible,

                    failure = failure,
                    loginValidationAttempt = loginValidationAttempt,
                    notice = notice,
                    onSubmit = submit,
                    onOpenSubscription = {
                        if (subscriptionUsesQr) {
                            showSubscriptionQr = true
                        } else {
                            openWebsite()
                        }
                    },
                    onStartPairing = onStartPairing,
                    onTextInputFocus = onTextInputFocus,
                    onNonTextFocus = onNonTextFocus,
                    onCardFocusChanged = lastCardFocusRequester::update,
                    initialFocusRequester = if (isTv) tvInitialFocusRequester else null,
                    submitRequester = submitRequester,
                    subscribeRequester = subscribeRequester,
                    policy = policy,
                    modifier = modifier,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isTv) {
                            Modifier.padding(
                                horizontal = policy.horizontalSafeInset,
                                vertical = policy.verticalSafeInset,
                            )
                        } else {
                            Modifier
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(
                                    horizontal = policy.pageHorizontalPadding,
                                    vertical = if (policy.compact) 8.dp else 12.dp,
                                )
                                .imePadding()
                        },
                    ),
                // Owner R01-FIX1 override: the complete login panel is centered horizontally and
                // vertically within the usable TV viewport (and stays centered on every family);
                // the cinematic artwork, logo, gold identity and panel geometry are preserved.
                contentAlignment = Alignment.Center,
            ) {
                val pageScrollState = rememberScrollState()
                // Keep the form still when a field/caret is already visible. TV pivot alignment
                // otherwise gives their different bounds competing scroll targets at larger fonts.
                val visibilitySpec = remember { object : BringIntoViewSpec {} }
                CompositionLocalProvider(LocalBringIntoViewSpec provides visibilitySpec) {
                Column(
                    modifier = Modifier
                        .verticalScroll(pageScrollState)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    panel(
                        Modifier
                            .widthIn(max = resolvedCardMaxWidth)
                            .fillMaxWidth(),
                    )
                }
                }
            }

            if (showSubscriptionQr) {
                GrowthQrDialog(
                    destination = GrowthDestination.RENEWAL,
                    link = loginRenewalLink,
                    onDismiss = { showSubscriptionQr = false },
                )
            }

            if (pairingOffered && pairing.visible) {
                PairingLoginDialog(
                    state = pairing,
                    onDismiss = onCancelPairing,
                    onRetry = onRetryPairing,
                    onRegenerate = onRegeneratePairing,
                )
            }
        }
    }
}

@Composable
private fun LoginPosterWallBackground(
    useTvWall: Boolean,
    isTv: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    Box(modifier = modifier.fillMaxSize().background(v6.canvas)) {
        Image(
            painter = painterResource(
                if (useTvWall) {
                    R.drawable.login_poster_wall_tv
                } else {
                    R.drawable.login_poster_wall_phone
                },
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clearAndSetSemantics { },
        )
        // R02 TV cinematic backdrop: balanced darkening on both physical sides with a moderately
        // lit center behind the centered panel; phone/tablet keep the accepted asymmetric scrim.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    if (isTv) {
                        Brush.horizontalGradient(
                            listOf(
                                v6.canvas.copy(alpha = .62f),
                                v6.canvas.copy(alpha = .20f),
                                v6.canvas.copy(alpha = .20f),
                                v6.canvas.copy(alpha = .62f),
                            ),
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Transparent,
                                v6.canvas.copy(alpha = .72f),
                                v6.canvas.copy(alpha = .96f),
                            ),
                        )
                    },
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            v6.canvas.copy(alpha = if (isTv) .24f else .18f),
                            Color.Transparent,
                            v6.canvas.copy(alpha = if (isTv) .50f else .58f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun LoginPanel(
    accessCodeState: MutableState<String>,
    usernameState: MutableState<String>,
    passwordState: MutableState<String>,
    showPassword: Boolean,
    onShowPasswordChange: () -> Unit,
    rememberAccount: Boolean,
    onRememberChange: () -> Unit,
    isLoading: Boolean,
    isTv: Boolean,
    showKeyboardOnFocus: Boolean,
    subscriptionUsesQr: Boolean,
    pairingOffered: Boolean,
    pairingVisible: Boolean,

    failure: LoginFailure?,
    loginValidationAttempt: Long,
    notice: LoginErrorPresentation,
    onSubmit: () -> Unit,
    onOpenSubscription: () -> Unit,
    onStartPairing: (Boolean) -> Unit,
    onTextInputFocus: () -> Unit,
    onNonTextFocus: () -> Unit,
    onCardFocusChanged: (FocusRequester) -> Unit,
    initialFocusRequester: FocusRequester?,
    submitRequester: FocusRequester,
    subscribeRequester: FocusRequester,
    policy: LoginLayoutPolicy,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val accessRequester = initialFocusRequester ?: remember { FocusRequester() }
    val usernameRequester = remember { FocusRequester() }
    val passwordRequester = remember { FocusRequester() }
    val rememberRequester = remember { FocusRequester() }
    val showPasswordRequester = remember { FocusRequester() }
    val pairingRequester = remember { FocusRequester() }
    val panelShape = RoundedCornerShape(policy.cardRadius)
    val actionFloorDp = movieActionHeightDp(isTv = isTv, compactHeight = !isTv && policy.compact)
    val actionCaptionGap = rememberActionCaptionSpace()
    var pairingWasVisible by remember { mutableStateOf(false) }
    var pairingTriggerPlaced by remember { mutableStateOf(false) }
    var pendingPairingReturnFocus by remember { mutableStateOf(false) }

    LaunchedEffect(isLoading, failure, loginValidationAttempt) {
        if (!isLoading && failure != null) {
            when (notice.target) {
                LoginErrorTarget.ACCESS_CODE -> runCatching { accessRequester.requestFocus() }
                LoginErrorTarget.USERNAME -> runCatching { usernameRequester.requestFocus() }
                LoginErrorTarget.PASSWORD -> runCatching { passwordRequester.requestFocus() }
                LoginErrorTarget.NONE -> Unit
            }
        }
    }
    LaunchedEffect(pairingVisible) {
        if (pairingVisible) {
            pairingWasVisible = true
        } else if (pairingWasVisible) {
            pairingWasVisible = false
            // Restore only the actual pairing trigger while it is still offered. Discovery loss
            // keeps the existing eligible signup/login focus fallback untouched.
            if (pairingOffered) pendingPairingReturnFocus = true
        }
    }
    LaunchedEffect(pairingOffered) {
        if (!pairingOffered) pendingPairingReturnFocus = false
    }
    // Placement-driven return focus: the pending request resolves only after the real target has
    // been placed and no newer owner (loading or an error target) owns focus.
    LaunchedEffect(
        pendingPairingReturnFocus,
        pairingOffered,
        pairingTriggerPlaced,
        isLoading,
        failure,
    ) {
        if (
            pendingPairingReturnFocus &&
            pairingOffered &&
            pairingTriggerPlaced &&
            !isLoading &&
            failure == null
        ) {
            pendingPairingReturnFocus = false
            runCatching { pairingRequester.requestFocus() }
        }
    }

    Column(
        modifier = modifier
            .testTag("login-panel")
            .clip(panelShape)
            .then(
                if (isTv) {
                    // Restrained charcoal transparency + very subtle warm gold border.
                    Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF1C1B18).copy(alpha = .92f),
                                    Color(0xFF111110).copy(alpha = .94f),
                                ),
                            ),
                        )
                        .border(1.dp, v6.action.copy(alpha = .24f), panelShape)
                } else {
                    Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    v6.raised,
                                    v6.end,
                                ),
                            ),
                        )
                        .border(1.dp, v6.rule, panelShape)
                },
            )
            .padding(
                horizontal = policy.cardHorizontalPadding,
                vertical = policy.cardVerticalPadding,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandLogo(
            Modifier
                .align(Alignment.CenterHorizontally)
                .testTag("login-logo")
                .size(
                    if (isTv) {
                        (metrics.unitDp * 6.0f).coerceIn(62f, 84f).dp
                    } else {
                        (metrics.unitDp * 5.3f).coerceIn(54f, 84f).dp
                    },
                )
                .clearAndSetSemantics { },
        )
        Spacer(Modifier.height(if (isTv) 2.dp else if (policy.compact) 4.dp else 8.dp))
        Text(
            text = "تسجيل الدخول",
            color = colors.text,
            fontSize = policy.titleSizeSp.sp,
            lineHeight = (policy.titleSizeSp + if (policy.compact) 5 else 7).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(if (isTv && policy.compact) 1.dp else 2.dp))
        Text(
            text = "ادخل بيانات اشتراكك للمتابعة",
            color = colors.textMuted,
            fontSize = policy.descriptionSizeSp.sp,
            lineHeight = (policy.descriptionSizeSp + if (policy.compact) 4 else 6).sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(if (isTv && policy.compact) 10.dp else if (policy.compact) 12.dp else 20.dp))

        LoginCredentialTextField(
            state = accessCodeState,
            label = "كود الدخول",
            icon = Icons.Rounded.Key,
            iconBase = colors.text,
            textSizeSp = policy.fieldTextSizeSp,
            bringIntoViewOnFocus = true,
            onFocused = {
                onTextInputFocus()
                onCardFocusChanged(accessRequester)
            },
            modifier = Modifier
                .focusRequester(accessRequester)
                .focusProperties {
                    up = FocusRequester.Cancel
                    down = usernameRequester
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                }
                .fillMaxWidth()
                .heightIn(min = policy.fieldHeight),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next,
                showKeyboardOnFocus = showKeyboardOnFocus,
            ),
            onImeAction = { runCatching { usernameRequester.requestFocus() } },
        )
        Spacer(Modifier.height(if (isTv && policy.compact) 6.dp else if (policy.compact) 2.dp else 10.dp))

        LoginCredentialTextField(
            state = usernameState,
            label = "اسم المستخدم",
            icon = Icons.Rounded.Person,
            iconBase = colors.text,
            textSizeSp = policy.fieldTextSizeSp,
            bringIntoViewOnFocus = true,
            onFocused = {
                onTextInputFocus()
                onCardFocusChanged(usernameRequester)
            },
            modifier = Modifier
                .focusRequester(usernameRequester)
                .focusProperties {
                    up = accessRequester
                    down = passwordRequester
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                }
                .fillMaxWidth()
                .heightIn(min = policy.fieldHeight),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next,
                showKeyboardOnFocus = showKeyboardOnFocus,
            ),
            onImeAction = { runCatching { passwordRequester.requestFocus() } },
        )
        Spacer(Modifier.height(if (isTv && policy.compact) 6.dp else if (policy.compact) 2.dp else 10.dp))

        LoginCredentialTextField(
            state = passwordState,
            label = "كلمة المرور",
            icon = Icons.Rounded.Lock,
            iconBase = colors.text,
            textSizeSp = policy.fieldTextSizeSp,
            bringIntoViewOnFocus = true,
            onFocused = {
                onTextInputFocus()
                onCardFocusChanged(passwordRequester)
            },
            modifier = Modifier
                .focusRequester(passwordRequester)
                .focusProperties {
                    up = usernameRequester
                    down = rememberRequester
                    left = showPasswordRequester
                    right = FocusRequester.Cancel
                }
                .fillMaxWidth()
                .heightIn(min = policy.fieldHeight),
            outputTransformation =
                if (showPassword) {
                    null
                } else {
                    LoginPasswordOutputTransformation
                },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                showKeyboardOnFocus = showKeyboardOnFocus,
            ),
            onImeAction = { onSubmit() },
            saveable = false,
            trailingAction = {
                LoginPasswordVisibilityAction(
                    visible = showPassword,
                    onToggle = onShowPasswordChange,
                    requester = showPasswordRequester,
                    passwordRequester = passwordRequester,
                    downRequester = rememberRequester,
                    isTv = isTv,
                    size = if (isTv) (if (policy.compact) 36.dp else 40.dp) else 48.dp,
                )
            },
        )

        Spacer(
            Modifier.height(
                if (isTv) {
                    if (policy.compact) 8.dp else 12.dp
                } else {
                    if (policy.compact) 8.dp else 12.dp
                },
            ),
        )

        LoginOptionGroups(
            isTv = isTv,
            rememberAccount = rememberAccount,
            onRememberChange = onRememberChange,
            onNonTextFocus = onNonTextFocus,
            onCardFocusChanged = onCardFocusChanged,
            passwordRequester = passwordRequester,
            submitRequester = submitRequester,
            rememberRequester = rememberRequester,
            policy = policy,
        )

        LoginNoticeSlot(notice = notice, isTv = isTv, compact = policy.compact)
        EntryActionButton(
            text = "تسجيل الدخول",
            onClick = onSubmit,
            enabled = !isLoading,
            loading = isLoading,
            primary = true,
            glyph = Icons.AutoMirrored.Rounded.Login,
            minHeightDp = actionFloorDp,
            captionGlyphGap = actionCaptionGap,
            onFocused = {
                onNonTextFocus()
                onCardFocusChanged(submitRequester)
            },
            modifier = Modifier
                .focusRequester(submitRequester)
                .focusProperties {
                    up = rememberRequester
                    down = subscribeRequester
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                }
                .fillMaxWidth(),
        )
        Spacer(Modifier.height(if (isTv && policy.compact) 6.dp else if (policy.compact) 4.dp else 9.dp))
        if (pairingOffered && isTv) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EntryActionButton(
                    text = "اشتراك جديد",
                    onClick = onOpenSubscription,
                    outlined = true,
                    glyph = if (subscriptionUsesQr) Icons.Rounded.QrCode2 else Icons.Rounded.ShoppingCart,
                    minHeightDp = actionFloorDp,
                    captionGlyphGap = actionCaptionGap,
                    onFocused = {
                        onNonTextFocus()
                        onCardFocusChanged(subscribeRequester)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(subscribeRequester)
                        .focusProperties {
                            up = submitRequester
                            down = FocusRequester.Cancel
                            left = pairingRequester
                            right = FocusRequester.Cancel
                        }
                        .fillMaxWidth(),
                )
                EntryActionButton(
                    text = "الدخول السريع",
                    onClick = {
                        onNonTextFocus()
                        onStartPairing(rememberAccount)
                    },
                    outlined = true,
                    accentOutlined = true,
                    glyph = PairingQuickLoginIcon,
                    minHeightDp = actionFloorDp,
                    onFocused = {
                        onNonTextFocus()
                        onCardFocusChanged(pairingRequester)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(pairingRequester)
                        .onPlaced { pairingTriggerPlaced = true }
                        .focusProperties {
                            up = submitRequester
                            down = FocusRequester.Cancel
                            left = FocusRequester.Cancel
                            right = subscribeRequester
                        }
                        .fillMaxWidth(),
                )
            }
        } else {
            EntryActionButton(
                text = "اشتراك جديد",
                onClick = onOpenSubscription,
                outlined = true,
                glyph = if (subscriptionUsesQr) Icons.Rounded.QrCode2 else Icons.Rounded.ShoppingCart,
                minHeightDp = actionFloorDp,
                captionGlyphGap = actionCaptionGap,
                onFocused = {
                    onNonTextFocus()
                    onCardFocusChanged(subscribeRequester)
                },
                modifier = Modifier
                    .focusRequester(subscribeRequester)
                    .focusProperties {
                        up = submitRequester
                        down = if (pairingOffered) pairingRequester else FocusRequester.Cancel
                        left = FocusRequester.Cancel
                        right = FocusRequester.Cancel
                    }
                    .fillMaxWidth(),
            )
            if (pairingOffered) {
                Spacer(Modifier.height(if (policy.compact) 4.dp else 9.dp))
                EntryActionButton(
                    text = "الدخول السريع",
                    onClick = {
                        onNonTextFocus()
                        onStartPairing(rememberAccount)
                    },
                    outlined = true,
                    accentOutlined = true,
                    glyph = PairingQuickLoginIcon,
                    minHeightDp = actionFloorDp,
                    onFocused = {
                        onNonTextFocus()
                        onCardFocusChanged(pairingRequester)
                    },
                    modifier = Modifier
                        .focusRequester(pairingRequester)
                        .onPlaced { pairingTriggerPlaced = true }
                        .focusProperties {
                            up = subscribeRequester
                            down = FocusRequester.Cancel
                            left = FocusRequester.Cancel
                            right = FocusRequester.Cancel
                        }
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun LoginCredentialTextField(
    state: MutableState<String>,
    label: String,
    icon: ImageVector,
    iconBase: Color,
    textSizeSp: Int,
    bringIntoViewOnFocus: Boolean = true,
    onFocused: () -> Unit = {},
    modifier: Modifier = Modifier,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onImeAction: (() -> Unit)? = null,
    saveable: Boolean = true,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    // Access code and username stay saveable across recreation; the password is
    // intentionally non-saveable, matching its pre-migration remember lifetime.
    val textFieldState = if (saveable) {
        rememberTextFieldState(state.value)
    } else {
        remember { TextFieldState(state.value) }
    }
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .collect { latest -> if (state.value != latest) state.value = latest }
    }
    LoginTextField(
        state = textFieldState,
        label = label,
        icon = icon,
        iconBase = iconBase,
        textSizeSp = textSizeSp,
        bringIntoViewOnFocus = bringIntoViewOnFocus,
        onFocused = onFocused,
        modifier = modifier,
        outputTransformation = outputTransformation,
        keyboardOptions = keyboardOptions,
        onImeAction = onImeAction,
        trailingAction = trailingAction,
    )
}

@Composable
private fun LoginTextField(
    state: TextFieldState,
    label: String,
    icon: ImageVector,
    iconBase: Color,
    textSizeSp: Int,
    bringIntoViewOnFocus: Boolean = true,
    onFocused: () -> Unit = {},
    modifier: Modifier = Modifier,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onImeAction: (() -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val isTelevision = LocalAdaptiveUi.current.isTelevision
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape((metrics.unitDp * 1.0f).coerceIn(12f, 18f).dp)
    val background by animateColorAsState(
        targetValue = if (focused) v6.toast else v6.sheet,
        label = "loginFieldBackground",
    )
    val iconTint by animateColorAsState(
        targetValue = if (focused) v6.remote else iconBase,
        label = "loginFieldIcon",
    )

    LaunchedEffect(focused, bringIntoViewOnFocus) {
        if (focused && bringIntoViewOnFocus) bringIntoViewRequester.bringIntoView()
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BasicTextField(
            state = state,
            modifier = modifier
                .then(
                    if (bringIntoViewOnFocus) {
                        Modifier.bringIntoViewRequester(bringIntoViewRequester)
                    } else {
                        Modifier
                    },
                )
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocused()
                }
                .clip(shape)
                .background(background)
                .then(
                    if (focused) {
                        Modifier.v6FocusEdge(shape, true, metrics.unitDp, isTelevision)
                    } else {
                        Modifier.border(1.dp, v6.rule, shape)
                    },
                )
                .padding(horizontal = if (isTelevision) 14.dp else 17.dp)
                .semantics { contentDescription = label },
            textStyle = TextStyle(
                color = colors.text,
                fontSize = textSizeSp.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End,
                textDirection = TextDirection.ContentOrLtr,
            ),
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onImeAction?.let { action -> KeyboardActionHandler { action() } },
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = Brush.verticalGradient(listOf(v6.action, v6.action)),
            outputTransformation = outputTransformation,
            decorator = TextFieldDecorator { innerField ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // First child in RTL: the adornment sits physically RIGHT of the wording.
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(if (isTelevision) 20.dp else 22.dp),
                    )
                    Spacer(Modifier.width(if (isTelevision) 10.dp else 12.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        if (state.text.isEmpty()) {
                            Text(
                                text = label,
                                color = v6.secondary,
                                fontSize = (textSizeSp - 1).sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                innerField()
                            }
                        }
                    }
                    trailingAction?.let { action ->
                        Spacer(Modifier.width(6.dp))
                        action()
                    }
                }
            },
        )
    }
}

// Masks the password through the state-based text pipeline with an equal-length
// replacement, so selection and cursor placement behave like the previous
// PasswordVisualTransformation.
private val LoginPasswordOutputTransformation = OutputTransformation {
    for (index in 0 until length) {
        replace(index, index + 1, "\u2022")
    }
}

@Composable
private fun rememberActionCaptionSpace(): Dp {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val actionFontFamily = LocalTextStyle.current.fontFamily
    return remember(density, textMeasurer, actionFontFamily) {
        with(density) {
            textMeasurer.measure(
                text = AnnotatedString(" "),
                style = TextStyle(
                    fontFamily = actionFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            ).size.width.toDp()
        }
    }
}

@Composable
private fun LoginPasswordVisibilityAction(
    visible: Boolean,
    onToggle: () -> Unit,
    requester: FocusRequester,
    passwordRequester: FocusRequester,
    downRequester: FocusRequester,
    isTv: Boolean,
    size: Dp = 48.dp,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val isTelevision = LocalAdaptiveUi.current.isTelevision
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    val label = if (visible) "اخفاء كلمة المرور" else "اظهار كلمة المرور"
    Box(
        modifier = Modifier
            .size(size)
            .testTag("login-password-eye")
            .focusRequester(requester)
            .focusProperties {
                up = passwordRequester
                down = downRequester
                right = passwordRequester
                left = FocusRequester.Cancel
            }
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .then(
                if (focused) {
                    Modifier.v6FocusEdge(shape, true, metrics.unitDp, isTelevision)
                } else {
                    Modifier
                },
            )
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics {
                contentDescription = label
                stateDescription = if (visible) "كلمة المرور ظاهرة" else "كلمة المرور مخفية"
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (visible) R.drawable.v6_ic_hide else R.drawable.v6_ic_view),
            contentDescription = null,
            tint = if (focused) v6.remote else v6.secondary,
            modifier = Modifier.size(if (isTv) 18.dp else 20.dp),
        )
    }
}

@Composable
private fun LoginOptionGroups(
    isTv: Boolean,
    rememberAccount: Boolean,
    onRememberChange: () -> Unit,
    onNonTextFocus: () -> Unit,
    onCardFocusChanged: (FocusRequester) -> Unit,
    passwordRequester: FocusRequester,
    submitRequester: FocusRequester,
    rememberRequester: FocusRequester,
    policy: LoginLayoutPolicy,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        // RTL Start is the physical right; TV keeps «تذكر الحساب» on the physical right edge.
        horizontalArrangement = if (isTv) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LoginOption(
            text = "تذكر الحساب",
            checked = rememberAccount,
            onClick = onRememberChange,
            onFocused = {
                onNonTextFocus()
                onCardFocusChanged(rememberRequester)
            },
            minHeight = policy.optionHeight,
            textSizeSp = policy.optionTextSizeSp,
            animateFocus = !isTv,
            modifier = Modifier
                .focusRequester(rememberRequester)
                .focusProperties {
                    up = passwordRequester
                    down = submitRequester
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                },
        )
    }
}

@Composable
private fun LoginOption(
    text: String,
    checked: Boolean,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    minHeight: Dp,
    textSizeSp: Int,
    animateFocus: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val isTelevision = LocalAdaptiveUi.current.isTelevision
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    val targetBackground = if (focused) v6.focusFill else Color.Transparent
    val background = if (animateFocus) {
        val animated by animateColorAsState(
            targetValue = targetBackground,
            label = "loginOptionBackground",
        )
        animated
    } else {
        targetBackground
    }

    Row(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(shape)
            .background(background)
            .v6FocusEdge(shape, focused, metrics.unitDp, isTelevision)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics(mergeDescendants = true) { contentDescription = text }
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = { onClick() },
            )
            .padding(horizontal = 9.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val checkShape = RoundedCornerShape(6.dp)
        Box(
            modifier = Modifier
                .size(21.dp)
                .clip(checkShape)
                .background(if (checked) v6.action else v6.raised)
                .border(
                    1.dp,
                    if (checked) {
                        v6.action
                    } else {
                        v6.rule
                    },
                    checkShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = v6.onAction,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            color = if (focused) v6.text else v6.secondary,
            fontSize = textSizeSp.sp,
            lineHeight = (textSizeSp + 5).sp,
            fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 2,
        )
    }
}


private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

/**
 * Login-only status geometry: reserves stable space for common one/two-line Arabic messages,
 * allows additional wrapping without truncation/ellipsis and applies restrained semantic tones.
 * Empty space has no error/live-region semantics.
 */
@Composable
private fun LoginNoticeSlot(notice: LoginErrorPresentation, isTv: Boolean, compact: Boolean) {
    val metrics = entryNoticeMetrics(compact)
    val density = LocalDensity.current
    val fontFamilyResolver = LocalFontFamilyResolver.current
    val layoutDirection = LocalLayoutDirection.current
    val measurer = remember(density, fontFamilyResolver, layoutDirection) {
        TextMeasurer(fontFamilyResolver, density, layoutDirection)
    }
    val style = LocalTextStyle.current.copy(
        fontSize = metrics.fontSize,
        lineHeight = metrics.lineHeight,
        fontWeight = FontWeight.Medium,
    )
    // Reserve the real measured height of two wrapped lines at this density/font scale.
    val twoLineTextHeight = measurer.measure(
        text = LOGIN_EXPIRY_MESSAGE + "\n" + LOGIN_EXPIRY_MESSAGE,
        style = style,
        maxLines = 2,
        softWrap = true,
    ).size.height
    val noticeHeightPx = with(density) {
        maxOf(twoLineTextHeight, metrics.iconSize.roundToPx()) + metrics.verticalPadding.roundToPx() * 2
    }
    val noticeHeight = with(density) { noticeHeightPx.toDp() }
    val v6 = LocalHulkV6Colors.current
    val tone = notice.tone
    val toneText = when (tone) {
        LoginNoticeTone.INVALID_CREDENTIALS -> Color(0xFFF0B4AF)
        LoginNoticeTone.EXPIRED -> Color(0xFFFFC489)
        LoginNoticeTone.CONNECTIVITY -> Color(0xFFF2D48A)
        LoginNoticeTone.DEFAULT -> null
    }
    val toneAccent = when (tone) {
        LoginNoticeTone.INVALID_CREDENTIALS -> Color(0xFFE58A84)
        LoginNoticeTone.EXPIRED -> Color(0xFFFFB266)
        LoginNoticeTone.CONNECTIVITY -> v6.action
        LoginNoticeTone.DEFAULT -> null
    }
    Spacer(Modifier.height(if (isTv) 4.dp else 10.dp))
    Box(Modifier.fillMaxWidth().heightIn(min = noticeHeight)) {
        notice.displayText?.let { text ->
            EntryNotice(
                message = text,
                networkFailure = notice.confirmedOffline,
                compact = compact,
                singleLine = false,
                messageColor = toneText,
                borderColor = toneAccent?.copy(alpha = .42f),
                iconTint = toneAccent,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    Spacer(Modifier.height(if (isTv) 4.dp else if (compact) 0.dp else 8.dp))
}
