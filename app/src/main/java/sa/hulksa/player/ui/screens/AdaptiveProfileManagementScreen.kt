package sa.hulksa.player.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import sa.hulksa.player.data.ProfileStore
import sa.hulksa.player.model.ProfileKind
import sa.hulksa.player.model.UserProfile
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.components.EntryActionButton
import sa.hulksa.player.ui.components.EntryBackAction
import sa.hulksa.player.ui.components.EntryNotice
import sa.hulksa.player.ui.components.HulkTextField
import sa.hulksa.player.ui.components.entryPanelMaxWidthDp
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.components.v6SheetSurface
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6SurfaceColors

/** Destructive profile deletion stays unavailable for the primary profile and the last profile. */
internal fun canDeleteProfile(profile: UserProfile, profileCount: Int): Boolean =
    !profile.isPrimary && profileCount > 1

@Composable
fun AdaptiveProfileManagementScreen(
    profiles: List<UserProfile>,
    activeProfileId: String,
    isTv: Boolean,
    startCreating: Boolean = false,
    protectedProfileIds: Set<String> = emptySet(),
    kidsSourceAvailable: Boolean,
    kidsSourceLoading: Boolean,
    kidsSourceMessage: String?,
    onRetryKidsSource: () -> Unit,
    onCreate: suspend (name: String, avatarKey: String, kind: ProfileKind) -> Boolean,
    onUpdate: suspend (profileId: String, name: String, avatarKey: String) -> Boolean,
    onDelete: suspend (profileId: String) -> Boolean,
    onSelect: (UserProfile) -> Unit,
    onManagePin: (UserProfile) -> Unit,
    onClose: () -> Unit,
) {
    val colors = v6SurfaceColors()
    var editingProfile by remember { mutableStateOf<UserProfile?>(null) }
    var creating by remember(startCreating) { mutableStateOf(startCreating) }
    var name by remember { mutableStateOf("") }
    var avatarKey by remember { mutableStateOf(PROFILE_AVATARS.first()) }
    var profileKind by remember { mutableStateOf(ProfileKind.STANDARD) }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingDeleteProfile by remember { mutableStateOf<UserProfile?>(null) }
    var restoreDeleteFocusProfileId by remember { mutableStateOf<String?>(null) }
    var operationInProgress by remember { mutableStateOf(false) }
    val operationScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val activeFocusRequester = remember(activeProfileId) { FocusRequester() }
    val profileIds = remember(profiles) { profiles.map(UserProfile::id) }
    val deleteRequesters = remember(profileIds) {
        profileIds.associateWith { FocusRequester() }
    }

    fun deleteFallbackProfileId(targetId: String): String? {
        val remaining = profiles.filterNot { it.id == targetId }
        if (remaining.isEmpty()) return null
        val removedIndex = profiles.indexOfFirst { it.id == targetId }.coerceAtLeast(0)
        return remaining.getOrNull(removedIndex.coerceAtMost(remaining.lastIndex))?.id
            ?: remaining.last().id
    }

    val dismissDeleteConfirmation: () -> Unit = {
        if (!operationInProgress) {
            restoreDeleteFocusProfileId = pendingDeleteProfile?.id
            pendingDeleteProfile = null
        }
    }

    fun normalizedAvatar(raw: String) = raw.takeIf { it in PROFILE_AVATARS } ?: PROFILE_AVATARS.first()

    fun openCreate() {
        editingProfile = null
        creating = true
        name = ""
        avatarKey = PROFILE_AVATARS.first()
        profileKind = ProfileKind.STANDARD
        error = null
    }

    fun openEdit(profile: UserProfile) {
        editingProfile = profile
        creating = false
        name = profile.displayName
        avatarKey = normalizedAvatar(profile.avatarKey)
        profileKind = profile.kind
        error = null
    }

    LaunchedEffect(isTv, activeProfileId, profiles, creating, editingProfile) {
        if (!isTv || creating || editingProfile != null) return@LaunchedEffect
        val index = profiles.indexOfFirst { it.id == activeProfileId }
        if (index < 0) return@LaunchedEffect
        delay(70L)
        listState.scrollToItem(index)
        delay(90L)
        runCatching { activeFocusRequester.requestFocus() }
    }

    val deleteModalOpen = !creating && editingProfile == null && pendingDeleteProfile != null
    LaunchedEffect(pendingDeleteProfile, restoreDeleteFocusProfileId, profiles) {
        val target = pendingDeleteProfile
        if (target != null && profiles.none { it.id == target.id }) {
            pendingDeleteProfile = null
            restoreDeleteFocusProfileId = target.id
            return@LaunchedEffect
        }
        if (pendingDeleteProfile == null && restoreDeleteFocusProfileId != null) {
            val restoreId = restoreDeleteFocusProfileId
            withFrameNanos { }
            val exact = deleteRequesters[restoreId]?.let { requester ->
                runCatching { requester.requestFocus() }.getOrDefault(false)
            } ?: false
            if (!exact) {
                val fallbackId = restoreId?.let(::deleteFallbackProfileId)
                val fallback = fallbackId?.let { deleteRequesters[it] }?.let { requester ->
                    runCatching { requester.requestFocus() }.getOrDefault(false)
                } ?: false
                if (!fallback) runCatching { activeFocusRequester.requestFocus() }
            }
            restoreDeleteFocusProfileId = null
        }
    }

    BackHandler(enabled = operationInProgress) { Unit }

    BackHandler(enabled = !operationInProgress && pendingDeleteProfile == null && (creating || editingProfile != null)) {
        creating = false
        editingProfile = null
        error = null
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        if (creating || editingProfile != null) {
            AdaptiveProfileEditor(
                creating = creating,
                editingKind = editingProfile?.kind,
                name = name,
                avatarKey = avatarKey,
                selectedKind = profileKind,
                isTv = isTv,
                kidsSourceAvailable = kidsSourceAvailable,
                kidsSourceLoading = kidsSourceLoading,
                kidsSourceMessage = kidsSourceMessage,
                error = error,
                onNameChange = { name = it.take(ProfileStore.MAX_DISPLAY_NAME_LENGTH) },
                onAvatarChange = { avatarKey = it },
                onKindChange = { profileKind = it },
                onRetryKidsSource = { if (!operationInProgress) onRetryKidsSource() },
                onSave = {
                    if (!operationInProgress) {
                        operationInProgress = true
                        operationScope.launch {
                            try {
                                val ok = if (creating) {
                                    if (profileKind == ProfileKind.KIDS && !kidsSourceAvailable) {
                                        false
                                    } else {
                                        onCreate(name, avatarKey, profileKind)
                                    }
                                } else {
                                    val profile = editingProfile
                                    profile != null && onUpdate(profile.id, name, avatarKey)
                                }
                                if (ok) {
                                    creating = false
                                    editingProfile = null
                                    error = null
                                } else {
                                    error = if (
                                        profileKind == ProfileKind.KIDS && !kidsSourceAvailable
                                    ) {
                                        "وضع الاطفال غير متاح حاليًا ، حاول مرة اخرى بعد قليل"
                                    } else {
                                        "تعذر الحفظ ، تاكد من الاسم وعدد الملفات الشخصية"
                                    }
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                error = "تعذر الحفظ ، حاول مرة اخرى"
                            } finally {
                                operationInProgress = false
                            }
                        }
                    }
                },
                onCancel = {
                    if (!operationInProgress) {
                        creating = false
                        editingProfile = null
                        error = null
                    }
                },
            )
            return@Box
        }

        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .then(if (deleteModalOpen) Modifier.clearAndSetSemantics { } else Modifier)
                .safeDrawingPadding(),
        ) {
            val phone = !isTv && maxWidth < 600.dp
            val horizontal = when {
                isTv -> 48.dp
                phone -> 14.dp
                else -> 26.dp
            }
            val vertical = when {
                isTv -> 30.dp
                phone -> 16.dp
                else -> 22.dp
            }
            val expandedContent = isTv || maxWidth >= 720.dp
            val maxContentWidth = entryPanelMaxWidthDp(expandedContent).dp

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontal, vertical = vertical),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (phone) {
                    Column(Modifier.widthIn(max = maxContentWidth).fillMaxWidth()) {
                        ManagementHeading(isTv = false)
                        Spacer(Modifier.height(13.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                        ) {
                            EntryBackAction(
                                onClick = { if (!operationInProgress) onClose() },
                                minHeightDp = movieActionHeightDp(isTv = false, compactHeight = false),
                            )
                            if (profiles.size < ProfileStore.MAX_PROFILES) {
                                ManagementAction("+ اضافة ملف", false) {
                                    if (!operationInProgress) openCreate()
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        Modifier.widthIn(max = maxContentWidth).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 12.dp),
                        ) {
                            EntryBackAction(
                                onClick = { if (!operationInProgress) onClose() },
                                minHeightDp = movieActionHeightDp(isTv = isTv, compactHeight = false),
                            )
                            ManagementHeading(isTv = isTv)
                        }
                        if (profiles.size < ProfileStore.MAX_PROFILES) {
                            ManagementAction("+ اضافة ملف", isTv) {
                                if (!operationInProgress) openCreate()
                            }
                        }
                    }
                }

                Spacer(Modifier.height(if (isTv) 20.dp else 15.dp))

                if (
                    profiles.any { it.kind == ProfileKind.KIDS } &&
                    (kidsSourceLoading || !kidsSourceAvailable)
                ) {
                    KidsStatusNotice(
                        isTv = isTv,
                        loading = kidsSourceLoading,
                        message = kidsSourceMessage,
                        onRetry = onRetryKidsSource,
                    )
                    Spacer(Modifier.height(if (isTv) 12.dp else 9.dp))
                }

                error?.takeIf { it.isNotBlank() }?.let { listError ->
                    EntryNotice(
                        message = listError,
                        compact = !isTv,
                        modifier = Modifier.widthIn(max = maxContentWidth),
                    )
                    Spacer(Modifier.height(if (isTv) 12.dp else 9.dp))
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isTv) 13.dp else 10.dp),
                ) {
                    items(profiles, key = UserProfile::id) { profile ->
                        ManagementProfileCard(
                            profile = profile,
                            active = profile.id == activeProfileId,
                            protected = profile.id in protectedProfileIds,
                            profileCount = profiles.size,
                            isTv = isTv,
                            focusRequester = if (profile.id == activeProfileId) activeFocusRequester else null,
                            deleteRequester = deleteRequesters[profile.id],
                            onSelect = { if (!operationInProgress) onSelect(profile) },
                            onEdit = { if (!operationInProgress) openEdit(profile) },
                            onPin = { if (!operationInProgress) onManagePin(profile) },
                            onDelete = {
                                if (!operationInProgress) {
                                    restoreDeleteFocusProfileId = null
                                    pendingDeleteProfile = profile
                                }
                            },
                        )
                    }
                }
                if (profiles.size >= ProfileStore.MAX_PROFILES) {
                    Spacer(Modifier.height(if (isTv) 12.dp else 9.dp))
                    EntryNotice(
                        message = "وصلت إلى الحد الأقصى لعدد الملفات الشخصية",
                        compact = !isTv,
                        modifier = Modifier.widthIn(max = maxContentWidth),
                    )
                }
            }
        }
        pendingDeleteProfile?.let { target ->
            if (!creating && editingProfile == null) {
                DeleteProfileConfirmation(
                    profile = target,
                    isTv = isTv,
                    operationInProgress = operationInProgress,
                    canConfirm = canDeleteProfile(target, profiles.size) && !operationInProgress,
                    onDismiss = dismissDeleteConfirmation,
                    onConfirm = {
                        if (!operationInProgress) {
                            if (!canDeleteProfile(target, profiles.size)) {
                                dismissDeleteConfirmation()
                            } else {
                                val fallbackId = deleteFallbackProfileId(target.id)
                                operationInProgress = true
                                operationScope.launch {
                                    var succeeded = false
                                    try {
                                        if (!onDelete(target.id)) {
                                            error = "تعذر حذف الملف الشخصي"
                                        } else {
                                            error = null
                                            succeeded = true
                                        }
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (_: Exception) {
                                        error = "تعذر حذف الملف الشخصي"
                                    } finally {
                                        operationInProgress = false
                                        pendingDeleteProfile = null
                                        restoreDeleteFocusProfileId = if (succeeded) fallbackId else target.id
                                    }
                                }
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DeleteProfileConfirmation(
    profile: UserProfile,
    isTv: Boolean,
    operationInProgress: Boolean,
    canConfirm: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val cancelRequester = remember(profile.id) { FocusRequester() }
    val confirmRequester = remember(profile.id) { FocusRequester() }
    val shape = RoundedCornerShape((metrics.unitDp * 1.85f).coerceIn(14f, 30f).dp)
    var dialogPlaced by remember(profile.id) { mutableStateOf(false) }
    LaunchedEffect(profile.id, dialogPlaced) {
        if (!dialogPlaced) return@LaunchedEffect
        repeat(3) {
            withFrameNanos { }
            val focused = runCatching { cancelRequester.requestFocus() }.getOrDefault(false)
            if (focused) return@LaunchedEffect
        }
    }
    BackHandler(enabled = !operationInProgress) { onDismiss() }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB8030303))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            .onPreviewKeyEvent { event ->
                event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Tab ||
                        event.key == Key.DirectionUp ||
                        event.key == Key.DirectionDown)
            }
            .testTag("v6-profile-delete-dialog-scrim"),
        contentAlignment = Alignment.Center,
    ) {
            Column(
                Modifier
                    .padding(18.dp)
                    .widthIn(max = if (isTv) 520.dp else 380.dp)
                    .fillMaxWidth()
                    .v6SheetSurface(shape)
                    .focusGroup()
                    .onGloballyPositioned { dialogPlaced = true }
                    .testTag("v6-profile-delete-dialog")
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(horizontal = if (isTv) 26.dp else 20.dp, vertical = if (isTv) 22.dp else 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "حذف الملف؟",
                    color = v6.text,
                    fontSize = if (isTv) 22.sp else 19.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = profile.displayName,
                    color = v6.secondary,
                    fontSize = if (isTv) 14.sp else 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "سيتم حذف هذا الملف الشخصي وبياناته المرتبطة به",
                    color = v6.hint,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EntryBackAction(
                        onClick = { if (!operationInProgress) onDismiss() },
                        minHeightDp = movieActionHeightDp(isTv = isTv, compactHeight = false),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(cancelRequester)
                            .focusProperties {
                                up = FocusRequester.Cancel
                                down = FocusRequester.Cancel
                                left = FocusRequester.Cancel
                                right = confirmRequester
                            },
                    )
                    EntryActionButton(
                        text = "حذف",
                        onClick = {
                            if (!operationInProgress && canConfirm) onConfirm()
                        },
                        danger = true,
                        enabled = canConfirm && !operationInProgress,
                        minHeightDp = movieActionHeightDp(isTv = isTv, compactHeight = false),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(confirmRequester)
                            .focusProperties {
                                up = FocusRequester.Cancel
                                down = FocusRequester.Cancel
                                left = cancelRequester
                                right = FocusRequester.Cancel
                            },
                    )
                }
            }
    }
}

@Composable
private fun ManagementHeading(isTv: Boolean) {
    val colors = v6SurfaceColors()
    Column {
        Text(
            "الملفات الشخصية",
            color = colors.text,
            fontSize = if (isTv) 31.sp else 25.sp,
            fontWeight = FontWeight.Black,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "انشئ ملفًا مناسبًا لكل فرد من العائلة",
            color = colors.textMuted,
            fontSize = if (isTv) 14.sp else 12.sp,
        )
    }
}

@Composable
private fun KidsStatusNotice(
    isTv: Boolean,
    loading: Boolean,
    message: String?,
    onRetry: () -> Unit,
) {
    EntryNotice(
        message = message?.takeIf { it.isNotBlank() }
            ?: if (loading) "جار تجهيز وضع الاطفال…" else "وضع الاطفال غير متاح حاليًا",
        compact = !isTv,
        liveRegionPolite = !loading,
        action = if (loading) {
            null
        } else {
            {
                EntryActionButton(
                    text = "اعادة المحاولة",
                    onClick = onRetry,
                    outlined = true,
                    minHeightDp = movieActionHeightDp(isTv = isTv, compactHeight = false),
                )
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdaptiveProfileEditor(
    creating: Boolean,
    editingKind: ProfileKind?,
    name: String,
    avatarKey: String,
    selectedKind: ProfileKind,
    isTv: Boolean,
    kidsSourceAvailable: Boolean,
    kidsSourceLoading: Boolean,
    kidsSourceMessage: String?,
    error: String?,
    onNameChange: (String) -> Unit,
    onAvatarChange: (String) -> Unit,
    onKindChange: (ProfileKind) -> Unit,
    onRetryKidsSource: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val nameFocus = remember(creating) { FocusRequester() }

    LaunchedEffect(isTv, creating) {
        if (!isTv) return@LaunchedEffect
        withFrameNanos { }
        withFrameNanos { }
        runCatching { nameFocus.requestFocus() }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = if (isTv) 48.dp else 14.dp, vertical = if (isTv) 28.dp else 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        val phoneLandscape = !isTv && maxWidth > maxHeight && maxHeight < 520.dp
        val expandedContent = isTv || maxWidth >= 720.dp
        val cardMax = entryPanelMaxWidthDp(expandedContent).dp

        val cardShape = RoundedCornerShape(if (isTv) 24.dp else 20.dp)
        val fieldsContent: @Composable ColumnScope.() -> Unit = {
            if (creating) {
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        space = 10.dp,
                        alignment = if (expandedContent) Alignment.Start else Alignment.CenterHorizontally,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ProfileKindChoice(
                        title = "عادي",
                        subtitle = "التجربة الكاملة",
                        selected = selectedKind == ProfileKind.STANDARD,
                        enabled = true,
                        isTv = isTv,
                        onClick = { onKindChange(ProfileKind.STANDARD) },
                    )
                    ProfileKindChoice(
                        title = "اطفال",
                        subtitle = when {
                            kidsSourceLoading -> "جار التجهيز…"
                            kidsSourceAvailable -> "واجهة مخصصة للاطفال"
                            else -> "غير متاح حاليًا"
                        },
                        selected = selectedKind == ProfileKind.KIDS,
                        enabled = kidsSourceAvailable,
                        isTv = isTv,
                        onClick = { onKindChange(ProfileKind.KIDS) },
                    )
                }
                if (!kidsSourceAvailable) {
                    Spacer(Modifier.height(8.dp))
                    EntryNotice(
                        message = kidsSourceMessage?.takeIf { it.isNotBlank() }
                            ?: if (kidsSourceLoading) {
                                "جار تجهيز وضع الاطفال…"
                            } else {
                                "وضع الاطفال غير متاح حاليًا"
                            },
                        compact = !isTv,
                        liveRegionPolite = !kidsSourceLoading,
                        action = if (kidsSourceLoading) {
                            null
                        } else {
                            {
                                EntryActionButton(
                                    text = "اعادة المحاولة",
                                    onClick = onRetryKidsSource,
                                    outlined = true,
                                    minHeightDp = movieActionHeightDp(isTv = isTv, compactHeight = false),
                                )
                            }
                        },
                    )
                }
            } else {
                val kind = editingKind ?: ProfileKind.STANDARD
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (kind == ProfileKind.KIDS) LocalHulkV6Colors.current.tint else LocalHulkV6Colors.current.raised)
                        .border(
                            1.dp,
                            LocalHulkV6Colors.current.rule,
                            RoundedCornerShape(50),
                        )
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        if (kind == ProfileKind.KIDS) "ملف اطفال" else "ملف عادي",
                        color = if (kind == ProfileKind.KIDS) colors.goldBright else colors.textMuted,
                        fontSize = if (isTv) 13.sp else 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(if (phoneLandscape) 10.dp else if (isTv) 19.dp else 15.dp))
            HulkTextField(
                value = name,
                onValueChange = onNameChange,
                label = "اسم الملف الشخصي",
                v6Style = true,
                modifier = Modifier.fillMaxWidth().focusRequester(nameFocus),
            )
            Spacer(Modifier.height(if (phoneLandscape) 10.dp else if (isTv) 18.dp else 15.dp))
            Text(
                "اختر صورة الملف",
                color = colors.text,
                fontSize = if (isTv) 16.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = if (expandedContent) TextAlign.Start else TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    space = if (isTv) 13.dp else 8.dp,
                    alignment = if (expandedContent) Alignment.Start else Alignment.CenterHorizontally,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                PROFILE_AVATARS.forEach { key ->
                    ManagementAvatarChoice(
                        key = key,
                        selected = avatarKey == key,
                        isTv = isTv,
                        compact = phoneLandscape,
                        onClick = { onAvatarChange(key) },
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                EntryNotice(
                    message = error,
                    compact = !isTv,
                )
            }

            Spacer(Modifier.height(if (phoneLandscape) 12.dp else if (isTv) 20.dp else 18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (expandedContent) {
                    Arrangement.spacedBy(10.dp, Alignment.Start)
                } else {
                    Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                },
            ) {
                ManagementAction("حفظ", isTv, onClick = onSave)
                ManagementAction("الغاء", isTv, secondary = true, onClick = onCancel)
            }
        }

        if (expandedContent) {
            Column(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .v6SheetSurface(cardShape)
                    .padding(horizontal = 34.dp, vertical = 25.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    EntryBackAction(
                        onClick = onCancel,
                        minHeightDp = movieActionHeightDp(isTv = isTv, compactHeight = false),
                    )
                    Text(
                        text = if (creating) "اضافة ملف شخصي" else "تعديل الملف الشخصي",
                        color = colors.text,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.line.copy(alpha = .30f)))
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(26.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        fieldsContent()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(colors.line.copy(alpha = .25f)),
                    )
                    Column(
                        modifier = Modifier
                            .width(250.dp)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        ProfileAvatarArtwork(
                            avatarKey = avatarKey,
                            displayName = name.ifBlank { "ملف جديد" },
                            size = 96.dp,
                            highlighted = true,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = name.ifBlank { "ملف جديد" },
                            color = colors.text,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "معاينة الملف",
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = cardMax)
                    .fillMaxWidth()
                    .v6SheetSurface(cardShape)
                    .padding(
                        horizontal = 20.dp,
                        vertical = if (phoneLandscape) 14.dp else 20.dp,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        EntryBackAction(
                            onClick = onCancel,
                            minHeightDp = movieActionHeightDp(isTv = false, compactHeight = phoneLandscape),
                        )
                        Text(
                            text = if (creating) "اضافة ملف شخصي" else "تعديل الملف الشخصي",
                            color = colors.text,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        if (creating) "اختر نوع الملف ثم الاسم والصورة" else "يمكنك تعديل الاسم والصورة",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Start,
                    )
                    Spacer(Modifier.height(if (phoneLandscape) 10.dp else 15.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        ProfileAvatarArtwork(
                            avatarKey = avatarKey,
                            displayName = name.ifBlank { "ملف جديد" },
                            size = 54.dp,
                            highlighted = true,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = name.ifBlank { "ملف جديد" },
                                color = colors.text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "معاينة الملف",
                                color = colors.textMuted,
                                fontSize = 11.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(if (phoneLandscape) 10.dp else 15.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        fieldsContent()
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileKindChoice(
    title: String,
    subtitle: String,
    selected: Boolean,
    enabled: Boolean,
    isTv: Boolean,
    onClick: () -> Unit,
) {
    val colors = v6SurfaceColors()
    var focused by remember(title) { mutableStateOf(false) }
    val shape = RoundedCornerShape(if (isTv) 16.dp else 13.dp)
    Column(
        modifier = Modifier
            .widthIn(min = if (isTv) 180.dp else 150.dp, max = 260.dp)
            .clip(shape)
            .background(if (selected) LocalHulkV6Colors.current.tint else LocalHulkV6Colors.current.raised)
            .then(
                if (focused) {
                    Modifier.v6FocusEdge(shape, true, LocalV6AdaptiveMetrics.current.unitDp, isTv)
                } else {
                    Modifier.border(1.dp, LocalHulkV6Colors.current.rule, shape)
                },
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(enabled = enabled, onClick = onClick)
            .focusable(enabled)
            .padding(horizontal = if (isTv) 17.dp else 13.dp, vertical = if (isTv) 13.dp else 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            title,
            color = if (!enabled) colors.textMuted.copy(alpha = .45f) else if (selected || focused) colors.goldBright else colors.text,
            fontWeight = FontWeight.Black,
            fontSize = if (isTv) 16.sp else 14.sp,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            subtitle,
            color = colors.textMuted.copy(alpha = if (enabled) 1f else .45f),
            fontSize = if (isTv) 11.sp else 9.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun ManagementProfileCard(
    profile: UserProfile,
    active: Boolean,
    protected: Boolean,
    profileCount: Int,
    isTv: Boolean,
    focusRequester: FocusRequester?,
    deleteRequester: FocusRequester?,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val shape = RoundedCornerShape(if (isTv) 19.dp else 16.dp)
    val canDelete = canDeleteProfile(profile, profileCount)

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = !isTv && maxWidth < 700.dp
        val card = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (active) LocalHulkV6Colors.current.tint else LocalHulkV6Colors.current.sheet)
            .border(1.dp, LocalHulkV6Colors.current.rule, shape)
            .padding(horizontal = if (isTv) 19.dp else 14.dp, vertical = if (isTv) 14.dp else 13.dp)

        if (compact) {
            Column(card) {
                ManagementIdentity(profile, active, protected, false)
                Spacer(Modifier.height(12.dp))
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (!active) {
                            ManagementAction(
                                "اختيار",
                                false,
                                secondary = true,
                                modifier = Modifier.weight(1f),
                                onClick = onSelect,
                            )
                        }
                        ManagementAction(
                            if (protected) "PIN مفعل" else "حماية",
                            false,
                            secondary = true,
                            focusRequester = focusRequester,
                            modifier = Modifier.weight(1f),
                            onClick = onPin,
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ManagementAction(
                            "تعديل",
                            false,
                            secondary = true,
                            modifier = Modifier.weight(1f),
                            onClick = onEdit,
                        )
                        if (canDelete) {
                            ManagementAction(
                                "حذف",
                                false,
                                danger = true,
                                focusRequester = deleteRequester,
                                modifier = Modifier.weight(1f),
                                onClick = onDelete,
                            )
                        }
                    }
                }
            }
        } else {
            Row(card, verticalAlignment = Alignment.CenterVertically) {
                ManagementIdentity(profile, active, protected, isTv, Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!active) ManagementAction("اختيار", isTv, secondary = true, onClick = onSelect)
                    ManagementAction(
                        if (protected) "PIN مفعل" else "حماية",
                        isTv,
                        secondary = true,
                        focusRequester = focusRequester,
                        onClick = onPin,
                    )
                    ManagementAction("تعديل", isTv, secondary = true, onClick = onEdit)
                    if (canDelete) {
                        ManagementAction(
                            "حذف",
                            isTv,
                            danger = true,
                            focusRequester = deleteRequester,
                            onClick = onDelete,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagementIdentity(
    profile: UserProfile,
    active: Boolean,
    protected: Boolean,
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        ProfileAvatarArtwork(
            avatarKey = profile.avatarKey,
            displayName = profile.displayName,
            size = if (isTv) 64.dp else 56.dp,
            highlighted = active || profile.kind == ProfileKind.KIDS,
        )
        Spacer(Modifier.width(if (isTv) 17.dp else 12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    profile.displayName,
                    color = colors.text,
                    fontSize = if (isTv) 17.sp else 15.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (profile.kind == ProfileKind.KIDS) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.gold.copy(alpha = .14f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            "اطفال",
                            color = colors.goldBright,
                            fontSize = if (isTv) 10.sp else 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            val status = buildString {
                append(
                    when {
                        active -> "الملف المستخدم الان"
                        profile.isPrimary -> "الملف الاساسي"
                        profile.kind == ProfileKind.KIDS -> "ملف اطفال"
                        else -> "ملف شخصي مستقل"
                    },
                )
                if (protected) append(" · محمي برمز PIN")
            }
            Text(
                status,
                color = if (active || protected || profile.kind == ProfileKind.KIDS) colors.goldBright else colors.textMuted,
                fontSize = if (isTv) 12.sp else 11.sp,
                fontWeight = if (active || protected || profile.kind == ProfileKind.KIDS) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ManagementAvatarChoice(
    key: String,
    selected: Boolean,
    isTv: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val colors = v6SurfaceColors()
    var focused by remember(key) { mutableStateOf(false) }
    val size = when {
        compact -> 44.dp
        isTv -> 68.dp
        else -> 54.dp
    }
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (focused) {
                    Modifier.v6FocusEdge(CircleShape, true, LocalV6AdaptiveMetrics.current.unitDp, isTv)
                } else {
                    Modifier.border(
                        if (selected) 2.dp else 0.dp,
                        if (selected) colors.gold else Color.Transparent,
                        CircleShape,
                    )
                },
            )
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                val select = event.key == Key.Enter || event.key == Key.DirectionCenter
                if (!isTv || !select) false else when (event.type) {
                    KeyEventType.KeyDown -> true
                    KeyEventType.KeyUp -> { onClick(); true }
                    else -> false
                }
            }
            .clickable(onClick = onClick)
            .focusable(),
        contentAlignment = Alignment.Center,
    ) {
        ProfileAvatarArtwork(key, "", size, focused || selected)
    }
}

@Composable
private fun ManagementAction(
    text: String,
    isTv: Boolean,
    secondary: Boolean = false,
    danger: Boolean = false,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    EntryActionButton(
        text = text,
        onClick = onClick,
        primary = !secondary && !danger,
        outlined = secondary,
        danger = danger,
        minHeightDp = movieActionHeightDp(isTv = isTv, compactHeight = false),
        modifier = if (focusRequester != null) {
            modifier.focusRequester(focusRequester)
        } else {
            modifier
        },
    )
}
