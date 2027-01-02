package sa.hulksa.player.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sa.hulksa.player.data.ProfilePreferencesStore
import sa.hulksa.player.data.ProfileRoutingPreferences
import sa.hulksa.player.data.ProfileStore
import sa.hulksa.player.model.ProfileKind
import sa.hulksa.player.R
import sa.hulksa.player.model.UserProfile
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.tvPremiumWindowPolicy
import sa.hulksa.player.ui.components.BrandLogo
import sa.hulksa.player.ui.components.EntryActionButton
import sa.hulksa.player.ui.components.LoadingRing
import sa.hulksa.player.ui.components.EntryBackAction
import sa.hulksa.player.ui.components.EntryNotice
import sa.hulksa.player.ui.components.EntrySwitchVisual
import sa.hulksa.player.ui.components.ProfileAvatar
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.components.entryPanelMaxWidthDp
import sa.hulksa.player.ui.components.v6CanvasSurface
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.components.v6SheetSurface
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6SurfaceColors

internal data class ProfilePickerTvMetrics(
    val horizontalPaddingDp: Float,
    val verticalPaddingDp: Float,
    val rowPaddingDp: Float,
    val cardWidthDp: Float,
    val avatarSizeDp: Float,
    val cardGapDp: Float,
    val logoWidthDp: Float,
    val logoHeightDp: Float,
    val titleSizeSp: Float,
    val subtitleSizeSp: Float,
    val focusBorderDp: Float,
    val unitDp: Float = 11f,
    val nameSizeSp: Float = 13.09f,
    val statusSizeSp: Float = 9.46f,
    val itemPaddingDp: Float = 9.9f,
    val logoGapDp: Float = 13.2f,
    val peopleMarginDp: Float = 24.2f,
    val footerGapDp: Float = 8.25f,
    val footerHorizontalPaddingDp: Float = 15.4f,
    val footerVerticalPaddingDp: Float = 7.04f,
    val footerFontSizeSp: Float = 11f,
    val footerIconSizeDp: Float = 12.1f,
)

internal fun profilePickerTvMetrics(
    screenWidthDp: Int,
    screenHeightDp: Int,
): ProfilePickerTvMetrics {
    val width = screenWidthDp.coerceAtLeast(1)
    val height = screenHeightDp.coerceAtLeast(1)
    val policy = tvPremiumWindowPolicy(width, height)
    val unit = maxOf(11f, minOf(width / 90f, height / 47f, 46f))
    return ProfilePickerTvMetrics(
        horizontalPaddingDp = unit * 3.25f,
        verticalPaddingDp = unit * 3.0f,
        rowPaddingDp = 0f,
        cardWidthDp = unit * 10.6f,
        avatarSizeDp = unit * 8.5f,
        cardGapDp = unit * 1.7f,
        // Owner R02 refinement: slightly larger NEO mark on the profile picker.
        logoWidthDp = unit * 8f,
        logoHeightDp = unit * 8f,
        titleSizeSp = unit * 2.35f,
        subtitleSizeSp = unit * .86f,
        focusBorderDp = policy.focusBorderWidthDp,
        unitDp = unit,
        nameSizeSp = unit * 1.19f,
        statusSizeSp = unit * .86f,
        itemPaddingDp = unit * .9f,
        logoGapDp = unit * 1.2f,
        peopleMarginDp = unit * 2.2f,
        footerGapDp = unit * .75f,
        footerHorizontalPaddingDp = unit * 1.4f,
        footerVerticalPaddingDp = unit * .64f,
        footerFontSizeSp = unit * 1f,
        footerIconSizeDp = unit * 1.1f,
    )
}

internal const val PROFILE_PICKER_PHONE_MIN_CARD_FOOTPRINT_DP = 132f

/**
 * Bounded phone layout policy for the real profile collection: two complete card footprints plus
 * the bounded gap must fit the usable width, otherwise the collection uses one column. TV keeps
 * its own stable-ID row and never uses this policy.
 */
internal fun profilePickerPhoneColumnCount(
    usableWidthDp: Float,
    gapDp: Float,
    minCardFootprintDp: Float = PROFILE_PICKER_PHONE_MIN_CARD_FOOTPRINT_DP,
): Int = if (usableWidthDp >= minCardFootprintDp * 2f + gapDp) 2 else 1

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilePickerScreen(
    profiles: List<UserProfile>,
    activeProfileId: String,
    isTv: Boolean,
    isSwitching: Boolean,
    errorMessage: String?,
    onSelectProfile: (UserProfile) -> Unit,
    routingPreferences: ProfileRoutingPreferences,
    onRoutingChanged: (ProfileRoutingPreferences) -> Unit,
    onCreateProfile: () -> Unit = {},
    onManageProfiles: () -> Unit = {},
    protectedProfileIds: Set<String> = emptySet(),
    onBack: (() -> Unit)? = null,
) {
    val colors = v6SurfaceColors()
    val context = LocalContext.current
    val adaptiveUi = LocalAdaptiveUi.current
    val profilePreferencesStore = remember(context) { ProfilePreferencesStore(context) }
    var showEntryOptions by remember { mutableStateOf(false) }
    var returnFocusToEntryOptions by remember { mutableStateOf(false) }
    val entryOptionsRequester = remember { FocusRequester() }
    val profileIds = remember(profiles) { profiles.map(UserProfile::id) }
    val focusRequesters = remember(profileIds) { profiles.associate { it.id to FocusRequester() } }
    val tvMetrics = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        profilePickerTvMetrics(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    }
    val mobileLandscape = !isTv && adaptiveUi.screenWidthDp > adaptiveUi.screenHeightDp
    val compactMobile = !isTv && (mobileLandscape || adaptiveUi.screenHeightDp < 620)
    val actionFloorDp = if (isTv) 36 else movieActionHeightDp(isTv = isTv, compactHeight = compactMobile)
    val headerMarkSize = (adaptiveUi.screenWidthDp * .20f).coerceIn(68f, 88f).dp
    val tvLogoWidth = tvMetrics.logoWidthDp.dp
    val tvLogoHeight = tvMetrics.logoHeightDp.dp
    val expandedPanel = isTv || adaptiveUi.screenWidthDp >= 720
    val avatarShape = RoundedCornerShape(percent = 36)

    LaunchedEffect(isTv, activeProfileId, profileIds, showEntryOptions) {
        if (!isTv || profiles.isEmpty() || showEntryOptions) return@LaunchedEffect
        val returningToTrigger = returnFocusToEntryOptions
        if (returningToTrigger) returnFocusToEntryOptions = false
        val requester = if (returningToTrigger) {
            entryOptionsRequester
        } else {
            focusRequesters[activeProfileId] ?: focusRequesters[profiles.first().id]
        }
        withFrameNanos { }
        requester?.let { runCatching { it.requestFocus() } }
    }

    val closeEntryOptions: () -> Unit = {
        returnFocusToEntryOptions = true
        showEntryOptions = false
    }
    BackHandler(enabled = showEntryOptions, onBack = closeEntryOptions)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isTv) Color(0xFF0F0F0F) else colors.background),
    ) {
        if (showEntryOptions) {
            ProfileEntryOptionsPanel(
                profiles = profiles,
                isTv = isTv,
                expandedPanel = expandedPanel,
                directEntryEnabled = routingPreferences.directEntryEnabled,
                defaultProfileId = routingPreferences.defaultProfileId,
                panelHorizontalPaddingDp = if (isTv) tvMetrics.horizontalPaddingDp else 16f,
                panelVerticalPaddingDp = if (isTv) tvMetrics.verticalPaddingDp else if (compactMobile) 12f else 20f,
                actionFloorDp = actionFloorDp,
                onToggleDirectEntry = {
                    onRoutingChanged(
                        profilePreferencesStore.setRouting(
                            directEntryEnabled = !routingPreferences.directEntryEnabled,
                            defaultProfileId = routingPreferences.defaultProfileId,
                        ),
                    )
                },
                onSelectDefaultProfile = { profileId ->
                    onRoutingChanged(
                        profilePreferencesStore.setRouting(
                            directEntryEnabled = routingPreferences.directEntryEnabled,
                            defaultProfileId = profileId,
                        ),
                    )
                },
                onClose = closeEntryOptions,
            )
            return@Box
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val horizontalPadding = when {
                isTv -> tvMetrics.horizontalPaddingDp.dp
                mobileLandscape -> 12.dp
                else -> 8.dp
            }
            val verticalPadding = when {
                isTv -> tvMetrics.verticalPaddingDp.dp
                compactMobile -> 8.dp
                else -> 14.dp
            }
            val cardGap = when {
                isTv -> tvMetrics.cardGapDp.dp
                compactMobile -> 10.dp
                else -> 8.dp
            }

            if (isTv) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                ) {
                    val viewportHeight = maxHeight
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = viewportHeight),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        ProfilePickerHeading(
                            isTv = true,
                            compactMobile = false,
                            tvMetrics = tvMetrics,
                            headerMarkSize = headerMarkSize,
                            tvLogoWidth = tvLogoWidth,
                            tvLogoHeight = tvLogoHeight,
                        )

                        Spacer(Modifier.height(tvMetrics.peopleMarginDp.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                space = tvMetrics.cardGapDp.dp,
                                alignment = Alignment.CenterHorizontally,
                            ),
                            verticalArrangement = Arrangement.spacedBy(tvMetrics.unitDp.dp),
                        ) {
                            profiles.forEach { profile ->
                                ProfilePickerCard(
                                    profile = profile,
                                    isActive = profile.id == activeProfileId,
                                    isTv = true,
                                    enabled = !isSwitching,
                                    focusRequester = focusRequesters.getValue(profile.id),
                                    cardWidthDp = tvMetrics.cardWidthDp,
                                    avatarSizeDp = tvMetrics.avatarSizeDp,
                                    focusBorderDp = tvMetrics.focusBorderDp,
                                    protected = profile.id in protectedProfileIds,
                                    nameSizeSp = tvMetrics.nameSizeSp,
                                    statusSizeSp = tvMetrics.statusSizeSp,
                                    itemPaddingDp = tvMetrics.itemPaddingDp,
                                    faceLabelGapDp = tvMetrics.unitDp * 1.32f,
                                    statusGapDp = tvMetrics.unitDp * .62f,
                                    statusSlotHeightDp = tvMetrics.unitDp * 1.46f,
                                    avatarShape = avatarShape,
                                    onClick = { onSelectProfile(profile) },
                                )
                            }
                            if (profiles.size < ProfileStore.MAX_PROFILES) {
                                AddProfileCard(
                                    isTv = true,
                                    enabled = !isSwitching,
                                    cardWidthDp = tvMetrics.cardWidthDp,
                                    avatarSizeDp = tvMetrics.avatarSizeDp,
                                    focusBorderDp = tvMetrics.focusBorderDp,
                                    nameSizeSp = tvMetrics.nameSizeSp,
                                    itemPaddingDp = tvMetrics.itemPaddingDp,
                                    faceLabelGapDp = tvMetrics.unitDp * 1.32f,
                                    avatarShape = avatarShape,
                                    onClick = onCreateProfile,
                                )
                            }
                        }

                        Spacer(
                            Modifier.height(
                                (tvMetrics.peopleMarginDp + tvMetrics.unitDp * 1.7f).dp,
                            ),
                        )

                        ProfilePickerFooter(
                            isTv = true,
                            tvMetrics = tvMetrics,
                            enabled = !isSwitching,
                            entryOptionsRequester = entryOptionsRequester,
                            onManageProfiles = onManageProfiles,
                            onOpenEntryOptions = { showEntryOptions = true },
                        )

                        if (isSwitching || !errorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height((tvMetrics.unitDp * .75f).dp))
                            ProfilePickerStatus(
                                isSwitching = isSwitching,
                                errorMessage = errorMessage,
                                isTv = true,
                                compactMobile = false,
                                expandedPanel = expandedPanel,
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ProfilePickerHeading(
                        isTv = false,
                        compactMobile = compactMobile,
                        tvMetrics = tvMetrics,
                        headerMarkSize = headerMarkSize,
                    )

                    Spacer(Modifier.height(if (compactMobile) 10.dp else 18.dp))

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        val minCardFootprint = PROFILE_PICKER_PHONE_MIN_CARD_FOOTPRINT_DP.dp
                        val columnCount = profilePickerPhoneColumnCount(
                            usableWidthDp = maxWidth.value,
                            gapDp = cardGap.value,
                        )
                        val twoColumns = columnCount == 2
                        val gridMaxWidth = minOf(
                            maxWidth,
                            if (twoColumns) (minCardFootprint * 2 + cardGap) * 1.5f else 220.dp,
                        )
                        val gridCardWidth = if (twoColumns) {
                            (gridMaxWidth - cardGap) / 2
                        } else {
                            gridMaxWidth
                        }
                        val gridAvatarSize = (gridCardWidth.value * .57f).coerceIn(54f, 70f)
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columnCount),
                            modifier = Modifier
                                .widthIn(max = gridMaxWidth)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(cardGap),
                            verticalArrangement = Arrangement.spacedBy(cardGap),
                        ) {
                            gridItems(items = profiles, key = UserProfile::id) { profile ->
                                ProfilePickerCard(
                                    profile = profile,
                                    isActive = profile.id == activeProfileId,
                                    isTv = false,
                                    enabled = !isSwitching,
                                    focusRequester = focusRequesters.getValue(profile.id),
                                    cardWidthDp = gridCardWidth.value,
                                    avatarSizeDp = gridAvatarSize,
                                    focusBorderDp = 2f,
                                    protected = profile.id in protectedProfileIds,
                                    nameSizeSp = if (compactMobile) 13.5f else 15f,
                                    statusSizeSp = if (compactMobile) 9.5f else 10.5f,
                                    itemPaddingDp = 4f,
                                    faceLabelGapDp = 8f,
                                    statusGapDp = 4f,
                                    statusSlotHeightDp = 18f,
                                    avatarShape = avatarShape,
                                    onClick = { onSelectProfile(profile) },
                                )
                            }
                            if (profiles.size < ProfileStore.MAX_PROFILES) {
                                item(key = "add-profile") {
                                    AddProfileCard(
                                        isTv = false,
                                        enabled = !isSwitching,
                                        cardWidthDp = gridCardWidth.value,
                                        avatarSizeDp = gridAvatarSize,
                                        focusBorderDp = 2f,
                                        nameSizeSp = if (compactMobile) 13.5f else 15f,
                                        itemPaddingDp = 4f,
                                        faceLabelGapDp = 8f,
                                        avatarShape = avatarShape,
                                        onClick = onCreateProfile,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(if (compactMobile) 8.dp else 14.dp))

                    ProfilePickerFooter(
                        isTv = false,
                        tvMetrics = tvMetrics,
                        enabled = !isSwitching,
                        entryOptionsRequester = entryOptionsRequester,
                        onManageProfiles = onManageProfiles,
                        onOpenEntryOptions = { showEntryOptions = true },
                    )

                    if (isSwitching || !errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(if (compactMobile) 6.dp else 8.dp))
                        ProfilePickerStatus(
                            isSwitching = isSwitching,
                            errorMessage = errorMessage,
                            isTv = false,
                            compactMobile = compactMobile,
                            expandedPanel = expandedPanel,
                        )
                    }
                }
            }

            if (onBack != null) {
                ProfilePickerBackButton(
                    onBack = onBack,
                    isTv = isTv,
                    remDp = tvMetrics.unitDp,
                    modifier = Modifier
                        .align(AbsoluteAlignment.TopRight)
                        .padding(
                            top = if (isTv) (tvMetrics.unitDp * 2f).dp else 12.dp,
                            start = if (isTv) (tvMetrics.unitDp * 3.25f).dp else 12.dp,
                        ),
                )
            }
        }
    }
}

@Composable
private fun ProfilePickerBackButton(
    onBack: () -> Unit,
    isTv: Boolean,
    remDp: Float,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    val size = if (isTv) (remDp * 2.95f).dp else 38.dp
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(LocalHulkV6Colors.current.utility)
            .border(1.dp, LocalHulkV6Colors.current.rule, shape)
            .v6FocusEdge(shape, focused, unitDp = unit, isTelevision = isTv)
            .onFocusChanged { focused = it.isFocused }
            .semantics(mergeDescendants = true) { contentDescription = "رجوع" }
            .clickable(role = Role.Button, onClick = onBack),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            tint = Color(0xFFDFDACE),
            modifier = Modifier.size(if (isTv) (remDp * 1.47f).dp else 20.dp),
        )
    }
}

@Composable
private fun ProfilePickerHeading(
    isTv: Boolean,
    compactMobile: Boolean,
    tvMetrics: ProfilePickerTvMetrics,
    headerMarkSize: Dp,
    tvLogoWidth: Dp = headerMarkSize,
    tvLogoHeight: Dp = headerMarkSize,
) {
    val colors = v6SurfaceColors()
    BrandLogo(
        modifier = Modifier
            .size(
                width = if (isTv) tvLogoWidth else headerMarkSize,
                height = if (isTv) tvLogoHeight else headerMarkSize,
            )
            .clearAndSetSemantics { },
        contentScale = ContentScale.Fit,
    )
    Spacer(Modifier.height(if (isTv) tvMetrics.logoGapDp.dp else if (compactMobile) 6.dp else 10.dp))
    Text(
        text = "من يشاهد الان؟",
        color = colors.text,
        fontSize = if (isTv) tvMetrics.titleSizeSp.sp else if (compactMobile) 23.sp else 28.sp,
        lineHeight = if (isTv) (tvMetrics.titleSizeSp * 1.5f).sp else if (compactMobile) 28.sp else 36.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ProfilePickerFooterButton(
    text: String,
    iconRes: Int,
    onClick: () -> Unit,
    enabled: Boolean,
    isTv: Boolean,
    fontSizeSp: Float,
    iconSizeDp: Float,
    horizontalPaddingDp: Float,
    verticalPaddingDp: Float,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Row(
        modifier = modifier
            .clip(shape)
            .background(LocalHulkV6Colors.current.utility)
            .border(1.dp, LocalHulkV6Colors.current.rule, shape)
            .v6FocusEdge(shape, focused && enabled, unitDp = unit, isTelevision = isTv)
            .onFocusChanged { focused = it.isFocused }
            .semantics(mergeDescendants = true) { contentDescription = text }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = horizontalPaddingDp.dp, vertical = verticalPaddingDp.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isTv) (unit * .65f).dp else 6.dp),
    ) {
        Text(
            text = text,
            color = if (enabled) colors.text else colors.textMuted.copy(alpha = .38f),
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.7f).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (enabled) colors.text else colors.textMuted.copy(alpha = .38f),
            modifier = Modifier.size(iconSizeDp.dp),
        )
    }
}

@Composable
private fun ProfilePickerFooter(
    isTv: Boolean,
    tvMetrics: ProfilePickerTvMetrics,
    enabled: Boolean,
    entryOptionsRequester: FocusRequester,
    onManageProfiles: () -> Unit,
    onOpenEntryOptions: () -> Unit,
) {
    val fontSize = if (isTv) tvMetrics.footerFontSizeSp else 12f
    val iconSize = if (isTv) tvMetrics.footerIconSizeDp else 14f
    val hPad = if (isTv) tvMetrics.footerHorizontalPaddingDp else 12f
    val vPad = if (isTv) tvMetrics.footerVerticalPaddingDp else 8f
    Row(
        horizontalArrangement = Arrangement.spacedBy(if (isTv) tvMetrics.footerGapDp.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfilePickerFooterButton(
            text = "ادارة الملفات",
            iconRes = R.drawable.v6_ic_edit,
            onClick = onManageProfiles,
            enabled = enabled,
            isTv = isTv,
            fontSizeSp = fontSize,
            iconSizeDp = iconSize,
            horizontalPaddingDp = hPad,
            verticalPaddingDp = vPad,
        )
        ProfilePickerFooterButton(
            text = "خيارات الدخول",
            iconRes = R.drawable.v6_ic_settingsalt,
            onClick = onOpenEntryOptions,
            enabled = enabled,
            isTv = isTv,
            fontSizeSp = fontSize,
            iconSizeDp = iconSize,
            horizontalPaddingDp = hPad,
            verticalPaddingDp = vPad,
            modifier = Modifier.focusRequester(entryOptionsRequester),
        )
    }
}

@Composable
private fun ProfilePickerStatus(
    isSwitching: Boolean,
    errorMessage: String?,
    isTv: Boolean,
    compactMobile: Boolean,
    expandedPanel: Boolean,
) {
    when {
        isSwitching -> LoadingRing(
            label = "جار تبديل الملف الشخصي...",
        )
        !errorMessage.isNullOrBlank() -> EntryNotice(
            message = errorMessage,
            compact = compactMobile,
            modifier = Modifier.widthIn(max = entryPanelMaxWidthDp(expandedPanel).dp),
        )
    }
}

@Composable
private fun ProfileEntryOptionsPanel(
    profiles: List<UserProfile>,
    isTv: Boolean,
    expandedPanel: Boolean,
    directEntryEnabled: Boolean,
    defaultProfileId: String?,
    panelHorizontalPaddingDp: Float,
    panelVerticalPaddingDp: Float,
    actionFloorDp: Int,
    onToggleDirectEntry: () -> Unit,
    onSelectDefaultProfile: (String?) -> Unit,
    onClose: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val firstFocusRequester = remember { FocusRequester() }
    val panelShape = RoundedCornerShape(if (isTv) 24.dp else 20.dp)

    LaunchedEffect(isTv) {
        if (!isTv) return@LaunchedEffect
        withFrameNanos { }
        runCatching { firstFocusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(
                horizontal = panelHorizontalPaddingDp.dp,
                vertical = panelVerticalPaddingDp.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
        ) {
            val availableWidth = maxWidth
            Column(
                modifier = Modifier
                    .widthIn(
                        max = if (expandedPanel) {
                            minOf(availableWidth, 880.dp)
                        } else {
                            entryPanelMaxWidthDp(expandedPanel).dp
                        },
                    )
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .v6SheetSurface(panelShape)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (isTv) 24.dp else 18.dp,
                        vertical = if (isTv) 20.dp else 16.dp,
                    ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isTv) 14.dp else 10.dp),
                ) {
                    EntryBackAction(
                        onClick = onClose,
                        minHeightDp = actionFloorDp,
                    )
                    Text(
                        text = "خيارات الدخول",
                        color = colors.text,
                        fontSize = if (isTv) 26.sp else 22.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "حدد هل تريد اختيار المستخدم عند كل تشغيل او الدخول مباشرة",
                    color = colors.textMuted,
                    fontSize = if (isTv) 13.sp else 12.sp,
                    textAlign = if (expandedPanel) TextAlign.Start else TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(if (isTv) 18.dp else 14.dp))

                val body: @Composable ColumnScope.() -> Unit = {
                    EntryToggleRow(
                        text = "الدخول المباشر",
                        checked = directEntryEnabled,
                        isTv = isTv,
                        focusRequester = firstFocusRequester,
                        onToggle = onToggleDirectEntry,
                        modifier = if (expandedPanel) Modifier.fillMaxWidth() else Modifier,
                    )

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (directEntryEnabled) {
                            "عند تشغيل التطبيق سيتم تجاوز صفحة اختيار المستخدم"
                        } else {
                            "سيستمر ظهور صفحة اختيار المستخدم عند تشغيل التطبيق"
                        },
                        color = colors.textMuted,
                        fontSize = if (isTv) 12.sp else 11.sp,
                        textAlign = if (expandedPanel) TextAlign.Start else TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(if (isTv) 20.dp else 16.dp))
                    Text(
                        text = "المستخدم الافتراضي",
                        color = colors.text,
                        fontSize = if (isTv) 17.sp else 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = if (expandedPanel) TextAlign.Start else TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "اختر مستخدما محددا، او اختر اخر مستخدم للدخول باخر ملف استخدم",
                        color = colors.textMuted,
                        fontSize = if (isTv) 12.sp else 11.sp,
                        textAlign = if (expandedPanel) TextAlign.Start else TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(if (isTv) 12.dp else 10.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        EntryPreferenceRow(
                            text = "اخر مستخدم",
                            avatarKey = null,
                            selected = defaultProfileId == null,
                            onClick = { onSelectDefaultProfile(null) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        profiles.forEach { profile ->
                            EntryPreferenceRow(
                                text = profile.displayName,
                                avatarKey = profile.avatarKey,
                                selected = defaultProfileId == profile.id,
                                onClick = { onSelectDefaultProfile(profile.id) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                }

                if (expandedPanel) {
                    val contextColumnWidth = (availableWidth * .32f).coerceIn(240.dp, 340.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.width(contextColumnWidth),
                        ) {
                            Text(
                                text = "الدخول الى التطبيق",
                                color = colors.text,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "حدد طريقة اختيار الملف عند تشغيل التطبيق",
                                color = colors.textMuted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(colors.line),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            body()
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        body()
                    }
                }
                Spacer(Modifier.height(if (isTv) 16.dp else 12.dp))
                EntryActionButton(
                    text = "حفظ",
                    onClick = onClose,
                    primary = true,
                    minHeightDp = actionFloorDp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun EntryToggleRow(
    text: String,
    checked: Boolean,
    isTv: Boolean,
    focusRequester: FocusRequester,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .focusRequester(focusRequester)
            .clip(shape)
            .background(if (focused) LocalHulkV6Colors.current.focusFill else colors.surfaceRaised)
            .then(
                if (focused) {
                    Modifier.v6FocusEdge(shape, true, LocalV6AdaptiveMetrics.current.unitDp, isTv)
                } else {
                    Modifier.border(1.dp, LocalHulkV6Colors.current.rule, shape)
                },
            )
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                val remoteSelect = event.key == Key.Enter || event.key == Key.DirectionCenter
                if (!isTv || !remoteSelect) {
                    false
                } else {
                    when (event.type) {
                        KeyEventType.KeyDown -> true
                        KeyEventType.KeyUp -> {
                            onToggle()
                            true
                        }
                        else -> false
                    }
                }
            }
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = { onToggle() },
            )
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = if (checked) colors.text else colors.textMuted,
            fontSize = if (isTv) 14.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            modifier = Modifier.widthIn(max = 220.dp),
        )
        Spacer(Modifier.width(10.dp))
        EntrySwitchVisual(checked = checked)
    }
}

@Composable
private fun EntryPreferenceRow(
    text: String,
    avatarKey: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                when {
                    focused -> LocalHulkV6Colors.current.focusFill
                    selected -> colors.surfaceRaised
                    else -> colors.surface
                },
            )
            .then(
                if (focused) {
                    Modifier.v6FocusEdge(
                        shape,
                        true,
                        LocalV6AdaptiveMetrics.current.unitDp,
                        LocalAdaptiveUi.current.isTelevision,
                    )
                } else {
                    Modifier.border(1.dp, LocalHulkV6Colors.current.rule, shape)
                },
            )
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                val remoteSelect = event.key == Key.Enter || event.key == Key.DirectionCenter
                if (!remoteSelect) {
                    false
                } else {
                    when (event.type) {
                        KeyEventType.KeyDown -> true
                        KeyEventType.KeyUp -> {
                            if (!selected) onClick()
                            true
                        }
                        else -> false
                    }
                }
            }
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = if (selected) colors.text else colors.textMuted,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 2,
            modifier = Modifier.widthIn(max = 220.dp),
        )
        if (avatarKey != null) {
            Spacer(Modifier.width(10.dp))
            ProfileAvatar(
                avatarKey = avatarKey,
                modifier = Modifier.size(40.dp),
                highlighted = selected,
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier.size(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.gold,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun AddProfileCard(
    isTv: Boolean,
    enabled: Boolean,
    cardWidthDp: Float,
    avatarSizeDp: Float,
    focusBorderDp: Float,
    nameSizeSp: Float,
    itemPaddingDp: Float,
    faceLabelGapDp: Float,
    avatarShape: Shape,
    onClick: () -> Unit,
) {
    val colors = v6SurfaceColors()
    var focused by remember { mutableStateOf(false) }
    ProfilePickerItemFrame(
        semanticsLabel = "اضافة ملف",
        isTv = isTv,
        enabled = enabled,
        cardWidthDp = cardWidthDp,
        avatarSizeDp = avatarSizeDp,
        focused = focused,
        focusRequester = null,
        onFocusChanged = { focused = it },
        onClick = onClick,
        paddingDp = itemPaddingDp,
        avatarShape = avatarShape,
        reserveStatusSlot = false,
        statusSlotHeightDp = 0f,
        faceLabelGapDp = faceLabelGapDp,
        statusGapDp = 0f,
        avatar = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(avatarShape)
                    .background(LocalHulkV6Colors.current.utility)
                    .border(2.dp, LocalHulkV6Colors.current.rule, avatarShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.v6_ic_plus),
                    contentDescription = null,
                    tint = colors.text,
                    modifier = Modifier.size((avatarSizeDp * .35f).dp),
                )
            }
        },
        label = {
            Text(
                text = "اضافة ملف",
                color = colors.text,
                fontSize = nameSizeSp.sp,
                lineHeight = (nameSizeSp * 1.5f).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                softWrap = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        status = {},
    )
}

@Composable
private fun ProfilePickerCard(
    profile: UserProfile,
    isActive: Boolean,
    isTv: Boolean,
    enabled: Boolean,
    focusRequester: FocusRequester,
    cardWidthDp: Float,
    avatarSizeDp: Float,
    focusBorderDp: Float,
    protected: Boolean,
    nameSizeSp: Float,
    statusSizeSp: Float,
    itemPaddingDp: Float,
    faceLabelGapDp: Float,
    statusGapDp: Float,
    statusSlotHeightDp: Float,
    avatarShape: Shape,
    onClick: () -> Unit,
) {
    val colors = v6SurfaceColors()
    var focused by remember(profile.id) { mutableStateOf(false) }
    ProfilePickerItemFrame(
        semanticsLabel = profile.displayName,
        isTv = isTv,
        enabled = enabled,
        cardWidthDp = cardWidthDp,
        avatarSizeDp = avatarSizeDp,
        focused = focused,
        focusRequester = focusRequester,
        onFocusChanged = { focused = it },
        onClick = onClick,
        paddingDp = itemPaddingDp,
        avatarShape = avatarShape,
        reserveStatusSlot = true,
        statusSlotHeightDp = statusSlotHeightDp,
        faceLabelGapDp = faceLabelGapDp,
        statusGapDp = statusGapDp,
        avatar = {
            ProfileAvatar(
                avatarKey = profile.avatarKey,
                modifier = Modifier.fillMaxSize(),
                highlighted = false,
                shape = avatarShape,
            )
        },
        label = {
            Text(
                text = profile.displayName,
                color = colors.text,
                fontSize = nameSizeSp.sp,
                lineHeight = (nameSizeSp * 1.5f).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 3,
                softWrap = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        status = {
            val statusText = when {
                profile.kind == ProfileKind.KIDS -> "الاطفال"
                protected -> "محمي"
                profile.isPrimary -> "الرئيسي"
                else -> null
            }
            if (statusText != null) {
                val iconRes = when {
                    profile.kind == ProfileKind.KIDS -> R.drawable.v6_ic_kids
                    protected -> R.drawable.v6_ic_lock
                    else -> null
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (iconRes != null) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(
                                if (isTv) (statusSizeSp * 1.3f).dp else 11.dp,
                            ),
                        )
                        Spacer(Modifier.width(if (isTv) (statusSizeSp * .35f).dp else 3.dp))
                    }
                    Text(
                        text = statusText,
                        color = colors.textMuted,
                        fontSize = statusSizeSp.sp,
                        lineHeight = (statusSizeSp * 1.7f).sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        },
    )
}

/**
 * Shared Astra profile identity slot: rounded-square avatar (36% radius) with compact labels and a
 * reserved status line for real profiles. Focus draws the pale V6 edge inside the avatar bounds
 * without oversized inactive rings, scaling or item geometry drift.
 */
@Composable
private fun ProfilePickerItemFrame(
    semanticsLabel: String,
    isTv: Boolean,
    enabled: Boolean,
    cardWidthDp: Float,
    avatarSizeDp: Float,
    focused: Boolean,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
    onClick: () -> Unit,
    paddingDp: Float,
    avatarShape: Shape,
    reserveStatusSlot: Boolean,
    statusSlotHeightDp: Float,
    faceLabelGapDp: Float,
    statusGapDp: Float,
    avatar: @Composable () -> Unit,
    label: @Composable () -> Unit,
    status: @Composable () -> Unit,
) {
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Column(
        modifier = Modifier
            .width(cardWidthDp.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .onPreviewKeyEvent { event ->
                val remoteSelect = event.key == Key.Enter || event.key == Key.DirectionCenter
                when {
                    !isTv || !remoteSelect -> false
                    !enabled -> true
                    event.type == KeyEventType.KeyDown -> true
                    event.type == KeyEventType.KeyUp -> {
                        onClick()
                        true
                    }
                    else -> false
                }
            }
            .semantics(mergeDescendants = true) { contentDescription = semanticsLabel }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(paddingDp.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(avatarSizeDp.dp)
                .clip(avatarShape)
                .v6FocusEdge(
                    shape = avatarShape,
                    visible = focused,
                    unitDp = unit,
                    isTelevision = isTv,
                ),
            contentAlignment = Alignment.Center,
        ) {
            avatar()
        }
        Spacer(Modifier.height(faceLabelGapDp.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            label()
        }
        if (reserveStatusSlot) {
            Spacer(Modifier.height(statusGapDp.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = statusSlotHeightDp.dp),
                contentAlignment = Alignment.Center,
            ) {
                status()
            }
        }
    }
}
