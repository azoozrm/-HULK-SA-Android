package sa.hulksa.player.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sa.hulksa.player.HulkScreen
import sa.hulksa.player.HulkViewModel
import sa.hulksa.player.MainDestination
import sa.hulksa.player.ProfileRoutingRepair
import sa.hulksa.player.ProfileStartupPresentation
import sa.hulksa.player.ProfileStartupReadiness
import sa.hulksa.player.withProfileSnapshot
import sa.hulksa.player.withRoutingPreferences
import sa.hulksa.player.data.AccountScopeStore
import sa.hulksa.player.data.AuthenticatedSessionRegistry
import sa.hulksa.player.data.HulkRepository
import sa.hulksa.player.data.LegacyParentalCodeMigrationResult
import sa.hulksa.player.data.OperationsServiceStatus
import sa.hulksa.player.data.OperationsAnnouncement
import sa.hulksa.player.data.OperationsUpdateDecision
import sa.hulksa.player.data.ParentalCodeCredentialStore
import sa.hulksa.player.data.ProfilePinCredentialStore
import sa.hulksa.player.data.ProfileContentSearchHistoryStore
import sa.hulksa.player.data.ProfilePreferencesStore
import sa.hulksa.player.data.ProfileRoutingPreferences
import sa.hulksa.player.data.ProfileStore
import sa.hulksa.player.data.VerifiedKidsCatalogSnapshot
import sa.hulksa.player.model.ProfileKind
import sa.hulksa.player.model.UserProfile
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.adaptive.rememberAdaptiveUiState
import sa.hulksa.player.ui.adaptive.rememberV6AdaptiveMetrics
import sa.hulksa.player.ui.components.EntryActionButton
import sa.hulksa.player.ui.components.EntryNotice
import sa.hulksa.player.ui.components.LoadingRing
import sa.hulksa.player.ui.components.V6LoadingScreen
import sa.hulksa.player.ui.screens.AdaptiveProfileManagementScreen
import sa.hulksa.player.ui.screens.MaintenanceScreen
import sa.hulksa.player.ui.screens.HomeActionNotice
import sa.hulksa.player.ui.screens.NavigationMemoryStore
import sa.hulksa.player.ui.screens.NewEpisodeAlertOverlay
import sa.hulksa.player.ui.screens.OperationsAnnouncementOverlay
import sa.hulksa.player.ui.screens.OperationsStatusBanner
import sa.hulksa.player.ui.screens.OptionalUpdateOverlay
import sa.hulksa.player.ui.screens.ParentalCodeBootstrapScreen
import sa.hulksa.player.ui.screens.ParentalCodeUnlockScreen
import sa.hulksa.player.ui.screens.ProfilePickerScreen
import sa.hulksa.player.ui.screens.ScopedHomeActionNotice
import sa.hulksa.player.ui.screens.scopedNoticeDisplayText
import sa.hulksa.player.ui.screens.ProfilePinProtectionScreen
import sa.hulksa.player.ui.screens.ProfilePinUnlockScreen
import sa.hulksa.player.ui.screens.RequiredUpdateScreen
import sa.hulksa.player.ui.screens.movieActionHeightDp
import sa.hulksa.player.ui.screens.removeHomeSectionCustomizationProfileState
import sa.hulksa.player.ui.screens.removeLiveCategoryVisibilityProfileState
import sa.hulksa.player.ui.screens.removeMovieCategoryVisibilityProfileState
import sa.hulksa.player.ui.screens.removeSeriesCategoryVisibilityProfileState
import sa.hulksa.player.ui.screens.removeLiveTvProProfileState
import sa.hulksa.player.ui.theme.LocalHulkColors

internal val LocalProfileSwitchRequester = staticCompositionLocalOf<() -> Unit> { {} }

private const val MISSING_PARENTAL_CODE_MESSAGE =
    "يلزم رمز الوالدين للانتقال من ملف الاطفال ، لا يوجد رمز والدين صالح"
private const val PARENTAL_CODE_SETUP_REQUIRED_MESSAGE =
    "يجب انشاء رمز الوالدين قبل استخدام ملفات الاطفال"
private const val PARENTAL_CODE_MIGRATION_FAILED_MESSAGE =
    "تعذر تهيئة رمز الوالدين بامان ، اعد المحاولة بعد تسجيل الدخول"

private sealed interface ParentalCodeBootstrapAction {
    data class SwitchProfile(val targetProfileId: String) : ParentalCodeBootstrapAction
    data class CreateKids(val name: String, val avatarKey: String) : ParentalCodeBootstrapAction
    data class OpenManagement(val startCreating: Boolean) : ParentalCodeBootstrapAction
}

private sealed interface ParentalCodeAuthorizationAction {
    data class SwitchProfile(val targetProfileId: String) : ParentalCodeAuthorizationAction
    data class OpenManagement(val startCreating: Boolean) : ParentalCodeAuthorizationAction
}

@Composable
internal fun NotificationProfileReadinessEffect(
    ready: Boolean,
    onReadinessChanged: (Boolean) -> Unit,
) {
    LaunchedEffect(ready) {
        onReadinessChanged(ready)
    }
}

@Composable
fun ProfileAwareHulkApp(
    viewModel: HulkViewModel,
    isTelevisionDevice: Boolean,
) {
    val (profileAdaptiveUi, _) = rememberAdaptiveUiState(isTelevisionDevice)
    val profileV6Metrics = rememberV6AdaptiveMetrics(
        isTelevisionDevice = profileAdaptiveUi.isTelevision,
    )
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val accountScopeStore = remember(context) { AccountScopeStore(context) }
    val profileStore = remember(context) { ProfileStore(context) }
    val profilePreferencesStore = remember(context) { ProfilePreferencesStore(context) }
    val profilePinCredentialStore = remember(context) { ProfilePinCredentialStore(context) }
    val parentalCodeCredentialStore = remember(context) { ParentalCodeCredentialStore(context) }
    val hulkRepository = remember(context) { HulkRepository(context) }
    val profileStartupReadiness = remember(profileStore, profilePreferencesStore, accountScopeStore) {
        ProfileStartupReadiness(
            loadSnapshot = profileStore::load,
            loadRouting = profilePreferencesStore::routingForAccount,
            isSessionOwnerCurrent = AuthenticatedSessionRegistry::isCurrent,
            activeAccountId = accountScopeStore::activeAccountId,
        )
    }
    val profileRoutingRepair = remember(profilePreferencesStore, accountScopeStore) {
        ProfileRoutingRepair(
            loadRouting = profilePreferencesStore::routingForAccount,
            isSessionOwnerCurrent = AuthenticatedSessionRegistry::isCurrent,
            activeAccountId = accountScopeStore::activeAccountId,
        )
    }
    val authenticated = state.account != null && state.screen != HulkScreen.LOGIN
    val activeAccountId = if (authenticated) accountScopeStore.activeAccountId() else null
    val authenticatedSessionOwner = if (authenticated) {
        AuthenticatedSessionRegistry.currentOwner()
            ?.takeIf { owner -> owner.accountId == activeAccountId }
    } else {
        null
    }
    val navigationMemoryByProfile = remember { mutableMapOf<String, NavigationMemoryStore>() }
    val destinationMemoryByProfile = remember { mutableMapOf<String, MainDestination>() }
    val catalogNavigationMemoryByProfile = remember {
        mutableMapOf<String, ProfileCatalogNavigationMemory>()
    }

    var resolvedForSession by rememberSaveable(activeAccountId) { mutableStateOf(false) }
    var switching by rememberSaveable(activeAccountId) { mutableStateOf(false) }
    var switchError by rememberSaveable(activeAccountId) { mutableStateOf<String?>(null) }
    // Authorization-derived UI state must not survive process recreation.
    var managingProfiles by remember(activeAccountId) { mutableStateOf(false) }
    var createProfileRequested by remember(activeAccountId) { mutableStateOf(false) }
    var pickerRequestedFromApp by rememberSaveable(activeAccountId) { mutableStateOf(false) }
    var pinUnlockTargetId by remember(activeAccountId) { mutableStateOf<String?>(null) }
    var pinUnlockCredentialProfileId by remember(activeAccountId) { mutableStateOf<String?>(null) }
    var pinSecurityProfileId by remember(activeAccountId) { mutableStateOf<String?>(null) }
    // One coherent startup presentation: published scope + ready snapshot/routing + recoverable
    // failure. A session-owner rotation inside the same scope revalidates in place instead of
    // clearing it, so a successful refresh never disposes the mounted Settings/HulkApp subtree,
    // its navigation memory, focus or scoped notices.
    var profileStartup by remember(activeAccountId) {
        mutableStateOf(ProfileStartupPresentation.Cleared)
    }
    val profileSnapshot = profileStartup.snapshot
    val routingPreferences = profileStartup.routing
    val profileLoadFailed = profileStartup.failed
    var profileLoadRequest by rememberSaveable(activeAccountId) { mutableIntStateOf(0) }
    var profileMutationInProgress by remember(activeAccountId) { mutableStateOf(false) }
    val profileMutationScope = rememberCoroutineScope()
    var pinRevision by rememberSaveable(activeAccountId) { mutableIntStateOf(0) }
    var parentalCodeRevision by rememberSaveable(activeAccountId) { mutableIntStateOf(0) }
    var kidsSourceRequest by rememberSaveable(activeAccountId) { mutableIntStateOf(0) }
    var kidsSnapshot by remember(
        activeAccountId,
        authenticatedSessionOwner?.providerId,
        authenticatedSessionOwner?.sessionId,
    ) {
        mutableStateOf<VerifiedKidsCatalogSnapshot?>(null)
    }
    var kidsSourceLoading by remember(
        activeAccountId,
        authenticatedSessionOwner?.providerId,
        authenticatedSessionOwner?.sessionId,
    ) { mutableStateOf(false) }
    var kidsSourceError by remember(
        activeAccountId,
        authenticatedSessionOwner?.providerId,
        authenticatedSessionOwner?.sessionId,
    ) { mutableStateOf<String?>(null) }
    var parentalCodeBootstrapAction by remember(activeAccountId) {
        mutableStateOf<ParentalCodeBootstrapAction?>(null)
    }
    var parentalCodeAuthorizationAction by remember(activeAccountId) {
        mutableStateOf<ParentalCodeAuthorizationAction?>(null)
    }
    var parentalCodeMigrationResolvedAccountId by remember(activeAccountId) {
        mutableStateOf<String?>(null)
    }

    val profiles = profileSnapshot?.profiles.orEmpty()
    val activeProfileId = profileSnapshot?.activeProfileId.orEmpty()
    // Home message coordination is scoped to the active profile; a profile change clears both
    // published ownership and any explicit card-opened detail.
    val homeMessagePresentation = remember(activeProfileId) { HomeMessagePresentationState() }
    var homeAnnouncementDetail by remember(activeProfileId) {
        mutableStateOf<OperationsAnnouncement?>(null)
    }
    var homeUpdateDetailVersionCode by remember(activeProfileId) { mutableStateOf<Int?>(null) }
    // Scoped dark/gold notice for update/notification action results; it replaces the default
    // Android Toasts on these Home-visible surfaces without creating another state owner. The
    // canonical ScopedHomeActionNotice renderer and a per-event identity keep consecutive
    // identical real outcomes distinct and never let an obsolete timeout clear a newer notice.
    var appActionNotice by remember(activeProfileId) { mutableStateOf<AppNoticeEvent?>(null) }
    var appNoticeSequence by remember(activeProfileId) { mutableLongStateOf(0L) }
    LaunchedEffect(appActionNotice) {
        val event = appActionNotice ?: return@LaunchedEffect
        delay(6_000L)
        if (appActionNotice == event) appActionNotice = null
    }
    // A transient notice never outlives its owning screen/destination.
    LaunchedEffect(state.screen, state.destination) { appActionNotice = null }
    val postAppNotice: (String, ImageVector) -> Unit = { message, icon ->
        appNoticeSequence += 1L
        appActionNotice = AppNoticeEvent(
            appNoticeSequence,
            HomeActionNotice(scopedNoticeDisplayText(message), icon),
        )
    }
    val activeProfile = remember(profiles, activeProfileId) {
        profiles.firstOrNull { it.id == activeProfileId }
            ?: profiles.firstOrNull()
    }
    val protectedProfileIds = remember(profiles, pinRevision) {
        profiles
            .filter { profilePinCredentialStore.hasPin(it.id) }
            .mapTo(linkedSetOf(), UserProfile::id)
    }
    val legacyPrimaryAdultProfile = remember(profiles) {
        profiles.firstOrNull { profile ->
            profile.isPrimary && profile.kind == ProfileKind.STANDARD
        }
    }
    val hasKidsProfiles = remember(profiles) { profiles.any { it.kind == ProfileKind.KIDS } }
    val profileStateReady = !authenticated || profileSnapshot != null
    val routingStateReady = !authenticated || routingPreferences != null
    val parentalCodeAvailable = remember(activeAccountId, parentalCodeRevision) {
        activeAccountId != null && parentalCodeCredentialStore.hasCode()
    }
    val parentalCodeStateReady = !authenticated || (
        profileStateReady &&
        activeAccountId != null &&
            parentalCodeMigrationResolvedAccountId == activeAccountId
    )

    // One ordered, cancellation-aware operation owns the whole profile-startup presentation. A
    // same-account/provider session rotation (manual or resume reauthentication) revalidates in
    // place; only cold startup, unresolved owners or a genuine account/provider transition clear
    // the mounted presentation and use the startup loading/failure surface. The R01 race
    // correction (equal-content reload cannot suppress routing readiness) lives in the operation.
    LaunchedEffect(
        authenticated,
        activeAccountId,
        authenticatedSessionOwner,
        profileStartupReadiness,
        profileLoadRequest,
    ) {
        profileStartupReadiness.run(
            authenticated = authenticated,
            accountId = activeAccountId,
            sessionOwner = authenticatedSessionOwner,
            presentation = { profileStartup },
            onPublish = { presentation -> profileStartup = presentation },
        )
    }

    LaunchedEffect(
        authenticated,
        activeAccountId,
        profileStateReady,
        hasKidsProfiles,
        legacyPrimaryAdultProfile?.id,
    ) {
        if (!authenticated || activeAccountId == null || !profileStateReady) {
            parentalCodeMigrationResolvedAccountId = null
            return@LaunchedEffect
        }

        parentalCodeMigrationResolvedAccountId = null
        val migration = parentalCodeCredentialStore.ensureLegacyMigration(
            accountId = activeAccountId,
            hadKidsProfiles = hasKidsProfiles,
            legacyPrimaryProfileId = legacyPrimaryAdultProfile?.id,
            profilePinCredentialStore = profilePinCredentialStore,
        )
        if (accountScopeStore.activeAccountId() == activeAccountId) {
            parentalCodeRevision++
            parentalCodeMigrationResolvedAccountId = activeAccountId
            if (migration == LegacyParentalCodeMigrationResult.FAILED && hasKidsProfiles) {
                switchError = PARENTAL_CODE_MIGRATION_FAILED_MESSAGE
            }
        }
    }
    val activeNavigationMemory = remember(activeProfileId) {
        navigationMemoryByProfile.getOrPut(activeProfileId) { NavigationMemoryStore() }
    }
    val activeCatalogNavigationMemory = remember(activeProfileId) {
        catalogNavigationMemoryByProfile.getOrPut(activeProfileId) {
            ProfileCatalogNavigationMemory()
        }
    }
    // Inactive profiles keep their saved positions/filters but not multi-megabyte derived
    // catalog/search models. Returning to a profile recomputes those from the live catalogs.
    LaunchedEffect(activeProfileId) {
        navigationMemoryByProfile.forEach { (profileId, store) ->
            if (profileId != activeProfileId) store.releaseDerivedModels()
        }
    }
    val directEntryCandidate = if (
        authenticated &&
        profileStateReady &&
        routingStateReady &&
        parentalCodeStateReady &&
        !resolvedForSession &&
        !switching &&
        parentalCodeBootstrapAction == null &&
        parentalCodeAuthorizationAction == null &&
        pinUnlockCredentialProfileId == null &&
        pinSecurityProfileId == null &&
        !pickerRequestedFromApp &&
        !managingProfiles &&
        routingPreferences?.directEntryEnabled == true
    ) {
        routingPreferences?.defaultProfileId
            ?.let { defaultId -> profiles.firstOrNull { it.id == defaultId } }
            ?: profiles.firstOrNull { it.id == activeProfileId }
    } else {
        null
    }
    val directEntryTarget = directEntryCandidate?.let { candidate ->
        if (
            shouldRetainKidsProfileForDirectEntry(
                currentProfileId = activeProfileId,
                currentProfileKind = activeProfile?.kind,
                targetProfileId = candidate.id,
                targetProfileKind = candidate.kind,
            )
        ) {
            activeProfile ?: candidate
        } else {
            candidate
        }
    }
    val singleProfileNeedsResolution =
        profiles.size == 1 && authenticated && profileStateReady &&
            !resolvedForSession && directEntryTarget == null
    val showPicker = pickerRequestedFromApp || switching || (
        directEntryTarget == null && (
            singleProfileNeedsResolution || shouldShowProfilePicker(
                profileCount = profiles.size,
                authenticated = authenticated,
                resolvedForSession = resolvedForSession,
            )
        )
    )
    val needsKidsSource = authenticated && profileStateReady && (
        activeProfile?.kind == ProfileKind.KIDS ||
            managingProfiles ||
            createProfileRequested ||
            parentalCodeBootstrapAction is ParentalCodeBootstrapAction.CreateKids ||
            profiles.any { it.kind == ProfileKind.KIDS }
        )
    val kidsSourcePending =
        needsKidsSource && kidsSnapshot == null && kidsSourceError == null

    LaunchedEffect(
        authenticated,
        activeAccountId,
        authenticatedSessionOwner,
        needsKidsSource,
        kidsSourceRequest,
    ) {
        val accountKey = activeAccountId
        val sessionOwner = authenticatedSessionOwner
        if (!authenticated || accountKey == null || sessionOwner == null) {
            kidsSnapshot = null
            kidsSourceLoading = false
            kidsSourceError = if (authenticated) {
                "تعذر تثبيت مالك جلسة الاطفال ، اعد تسجيل الدخول ثم حاول مرة اخرى"
            } else {
                null
            }
            return@LaunchedEffect
        }
        if (!needsKidsSource) return@LaunchedEffect

        kidsSourceLoading = true
        kidsSourceError = null
        try {
            val verified = hulkRepository.verifiedKidsCatalog(sessionOwner.session)
            if (
                !AuthenticatedSessionRegistry.isCurrent(sessionOwner) ||
                accountScopeStore.activeAccountId() != accountKey
            ) return@LaunchedEffect
            kidsSnapshot = verified
            kidsSourceError = when {
                verified.isAvailable -> null
                verified.blockedTypes.isNotEmpty() ->
                    "لم يعتمد التطبيق مصدر الاطفال لان فلترة السيرفر لم تُثبت بامان"
                else -> "لا توجد فئات اطفال صريحة متاحة لهذا الحساب"
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            if (
                AuthenticatedSessionRegistry.isCurrent(sessionOwner) &&
                accountScopeStore.activeAccountId() == accountKey
            ) {
                kidsSnapshot = null
                kidsSourceError = "تعذر التحقق من مصدر الاطفال ، لم يتم عرض اي محتوى عام كبديل"
            }
        } finally {
            if (
                AuthenticatedSessionRegistry.isCurrent(sessionOwner) &&
                accountScopeStore.activeAccountId() == accountKey
            ) {
                kidsSourceLoading = false
            }
        }
    }

    fun requestKidsSourceReload() {
        kidsSourceRequest++
    }

    fun openProfilePickerFromApp() {
        if (!switching) {
            viewModel.setNotificationUiReady(false)
            switchError = null
            managingProfiles = false
            createProfileRequested = false
            pickerRequestedFromApp = true
        }
    }

    fun switchProfileUnlocked(profile: UserProfile) {
        if (switching || !profileStateReady) return
        viewModel.setNotificationUiReady(false)

        val currentProfileId = activeProfileId
        if (profile.id == currentProfileId) {
            if (profile.kind == ProfileKind.KIDS) viewModel.selectDestination(MainDestination.HOME)
            activeAccountId?.let { accountId ->
                viewModel.refreshProfileLibrary(accountId, profile)
            }
            viewModel.onProfileChanged()
            switchError = null
            resolvedForSession = true
            managingProfiles = false
            createProfileRequested = false
            pickerRequestedFromApp = false
            return
        }
        val expectedAccountId = activeAccountId ?: run {
            switchError = "تعذر تثبيت مالك الملف الشخصي ، اعد تسجيل الدخول"
            return
        }

        if (isTelevisionDevice) viewModel.beginTvPlatformProfileSwitch()
        switching = true
        managingProfiles = false
        createProfileRequested = false
        switchError = null

        destinationMemoryByProfile[currentProfileId] = state.destination
        catalogNavigationMemoryByProfile
            .getOrPut(currentProfileId) { ProfileCatalogNavigationMemory() }
            .save(
                destination = state.destination,
                categoryId = state.selectedCategoryId,
                query = state.searchQuery,
            )

        val targetDestination = if (profile.kind == ProfileKind.KIDS) {
            MainDestination.HOME
        } else {
            destinationMemoryByProfile[profile.id] ?: MainDestination.HOME
        }
        val targetCatalogMemory = catalogNavigationMemoryByProfile
            .getOrPut(profile.id) { ProfileCatalogNavigationMemory() }

        profileMutationScope.launch {
            val updatedSnapshot = try {
                profileStore.setActiveProfileForAccount(
                    expectedAccountId = expectedAccountId,
                    profileId = profile.id,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
            if (accountScopeStore.activeAccountId() != expectedAccountId) return@launch
            if (updatedSnapshot == null) {
                switching = false
                switchError = "تعذر اختيار الملف الشخصي ، حاول مرة اخرى"
                return@launch
            }

            profileStartup = profileStartup.withProfileSnapshot(updatedSnapshot)
            viewModel.selectDestination(targetDestination)
            if (profile.kind != ProfileKind.KIDS && targetDestination.isProfileCatalogDestination()) {
                viewModel.updateSearch(targetCatalogMemory.query(targetDestination))
                viewModel.selectCategory(targetCatalogMemory.category(targetDestination))
            } else if (profile.kind == ProfileKind.KIDS) {
                viewModel.updateSearch("")
                viewModel.selectCategory(null)
            }
            viewModel.refreshProfileLibrary(expectedAccountId, profile)
            viewModel.onProfileChanged()
            switching = false
            resolvedForSession = true
            pickerRequestedFromApp = false
        }
    }

    // A deleted profile is the only profile mutation that can invalidate the persisted routing
    // default; repair it off-main from the live presentation while the captured session owner,
    // account scope and presentation are all still current. Startup publication stays the single
    // owner of the initial routing load.
    fun repairRoutingAfterProfileDeletion(expectedAccountId: String) {
        val sessionOwner = AuthenticatedSessionRegistry.currentOwner()
            ?.takeIf { owner -> owner.accountId == expectedAccountId } ?: return
        profileMutationScope.launch {
            profileRoutingRepair.repair(
                expectedAccountId = expectedAccountId,
                sessionOwner = sessionOwner,
                presentation = { profileStartup },
                publish = { repaired ->
                    profileStartup = profileStartup.withRoutingPreferences(repaired)
                },
            )
        }
    }

    fun beginProfilePinAuthorization(
        credentialProfile: UserProfile,
        targetProfileId: String? = null,
    ) {
        viewModel.setNotificationUiReady(false)
        switchError = null
        managingProfiles = false
        createProfileRequested = false
        pinUnlockTargetId = targetProfileId
        pinUnlockCredentialProfileId = credentialProfile.id
    }

    fun beginParentalCodeBootstrap(action: ParentalCodeBootstrapAction): Boolean {
        if (activeAccountId == null || !parentalCodeStateReady) {
            switchError = PARENTAL_CODE_MIGRATION_FAILED_MESSAGE
            return false
        }
        viewModel.setNotificationUiReady(false)
        parentalCodeBootstrapAction = action
        parentalCodeAuthorizationAction = null
        switchError = null
        managingProfiles = false
        createProfileRequested = false
        pinSecurityProfileId = null
        return true
    }

    fun beginParentalCodeAuthorization(action: ParentalCodeAuthorizationAction): Boolean {
        if (activeAccountId == null || !parentalCodeStateReady || !parentalCodeAvailable) {
            switchError = MISSING_PARENTAL_CODE_MESSAGE
            return false
        }
        viewModel.setNotificationUiReady(false)
        parentalCodeAuthorizationAction = action
        switchError = null
        managingProfiles = false
        createProfileRequested = false
        pinSecurityProfileId = null
        return true
    }

    fun continueProfileSwitchAuthorization(
        profile: UserProfile,
        parentalAuthorizationGranted: Boolean = false,
    ) {
        val currentProfileId = activeProfileId
        val currentProfile = profiles.firstOrNull { it.id == currentProfileId }
        val authorization = profileSwitchAuthorization(
            currentProfileId = currentProfileId,
            currentProfileKind = currentProfile?.kind,
            targetProfileId = profile.id,
            targetProfileKind = profile.kind,
            targetProtected = profile.id in protectedProfileIds,
            resolvedForSession = resolvedForSession,
            parentalCodeAvailable = parentalCodeAvailable,
            parentalAuthorizationGranted = parentalAuthorizationGranted,
        )

        when (authorization) {
            ProfileSwitchAuthorization.ALLOW -> switchProfileUnlocked(profile)
            ProfileSwitchAuthorization.REQUIRE_TARGET_PIN -> beginProfilePinAuthorization(
                credentialProfile = profile,
                targetProfileId = profile.id,
            )
            ProfileSwitchAuthorization.REQUIRE_PARENTAL_CODE -> {
                beginParentalCodeAuthorization(
                    ParentalCodeAuthorizationAction.SwitchProfile(profile.id),
                )
            }
            ProfileSwitchAuthorization.DENY_NO_PARENT_CREDENTIAL -> {
                switchError = MISSING_PARENTAL_CODE_MESSAGE
            }
        }
    }

    fun requestProfileSwitch(profile: UserProfile) {
        val currentProfileId = activeProfileId
        val currentProfile = profiles.firstOrNull { it.id == currentProfileId }
        val parentalStateRequired = profileSelectionRequiresResolvedParentalState(
            currentProfileId = currentProfileId,
            currentProfileKind = currentProfile?.kind,
            targetProfileId = profile.id,
            targetProfileKind = profile.kind,
            parentalCodeAvailable = parentalCodeAvailable,
        )
        if (
            switching ||
            (!parentalCodeStateReady && parentalStateRequired) ||
            pinUnlockCredentialProfileId != null ||
            parentalCodeBootstrapAction != null ||
            parentalCodeAuthorizationAction != null
        ) return

        when (
            parentalCodeBootstrapDecision(
                currentProfileKind = currentProfile?.kind,
                targetProfileKind = profile.kind,
                parentalCodeAvailable = parentalCodeAvailable,
                resolvedForSession = resolvedForSession,
            )
        ) {
            ParentalCodeBootstrapDecision.REQUIRE_PARENTAL_CODE_SETUP -> {
                if (!beginParentalCodeBootstrap(ParentalCodeBootstrapAction.SwitchProfile(profile.id))) {
                    switchError = MISSING_PARENTAL_CODE_MESSAGE
                }
                return
            }
            ParentalCodeBootstrapDecision.DENY_FAIL_CLOSED -> {
                switchError = MISSING_PARENTAL_CODE_MESSAGE
                return
            }
            ParentalCodeBootstrapDecision.ALLOW -> Unit
        }

        continueProfileSwitchAuthorization(profile)
    }

    fun requestProfileManagement(startCreating: Boolean) {
        if (
            switching ||
            !parentalCodeStateReady ||
            pinUnlockCredentialProfileId != null ||
            parentalCodeBootstrapAction != null ||
            parentalCodeAuthorizationAction != null
        ) return
        pinSecurityProfileId = null

        if (activeProfile?.kind == ProfileKind.KIDS && !parentalCodeAvailable) {
            when (
                parentalCodeBootstrapDecision(
                    currentProfileKind = activeProfile.kind,
                    targetProfileKind = ProfileKind.STANDARD,
                    parentalCodeAvailable = false,
                    resolvedForSession = resolvedForSession,
                )
            ) {
                ParentalCodeBootstrapDecision.REQUIRE_PARENTAL_CODE_SETUP -> {
                    beginParentalCodeBootstrap(
                        ParentalCodeBootstrapAction.OpenManagement(startCreating),
                    )
                }
                ParentalCodeBootstrapDecision.DENY_FAIL_CLOSED -> {
                    switchError = MISSING_PARENTAL_CODE_MESSAGE
                    createProfileRequested = false
                }
                ParentalCodeBootstrapDecision.ALLOW -> Unit
            }
            return
        }

        if (requiresParentAuthorizationForProfileManagement(activeProfile?.kind)) {
            beginParentalCodeAuthorization(
                ParentalCodeAuthorizationAction.OpenManagement(startCreating),
            )
            return
        }

        switchError = null
        viewModel.setNotificationUiReady(false)
        createProfileRequested = startCreating
        managingProfiles = true
    }

    fun completeParentalCodeBootstrap() {
        val action = parentalCodeBootstrapAction ?: return
        parentalCodeBootstrapAction = null
        switchError = null
        when (action) {
            is ParentalCodeBootstrapAction.SwitchProfile -> {
                val target = profiles.firstOrNull { it.id == action.targetProfileId }
                if (target == null) {
                    switchError = "تعذر العثور على الملف الشخصي المطلوب"
                } else {
                    // Creating and confirming the code authorizes this pending action once.
                    continueProfileSwitchAuthorization(
                        profile = target,
                        parentalAuthorizationGranted = true,
                    )
                }
            }
            is ParentalCodeBootstrapAction.CreateKids -> {
                val expectedAccountId = activeAccountId
                if (kidsSnapshot?.isAvailable != true || expectedAccountId == null) {
                    switchError = "تعذر انشاء ملف الاطفال ، تحقق من مصدر الاطفال ثم حاول مرة اخرى"
                    return
                }
                profileMutationInProgress = true
                profileMutationScope.launch {
                    try {
                        val created = try {
                            profileStore.createProfileForAccount(
                                expectedAccountId = expectedAccountId,
                                displayName = action.name,
                                avatarKey = action.avatarKey,
                                kind = ProfileKind.KIDS,
                            )
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            null
                        }
                        if (accountScopeStore.activeAccountId() != expectedAccountId) return@launch
                        if (created != null) {
                            profileStartup = profileStartup.withProfileSnapshot(created.snapshot)
                            createProfileRequested = false
                        } else {
                            switchError =
                                "تعذر انشاء ملف الاطفال ، تحقق من مصدر الاطفال ثم حاول مرة اخرى"
                        }
                        managingProfiles = true
                    } finally {
                        profileMutationInProgress = false
                    }
                }
            }
            is ParentalCodeBootstrapAction.OpenManagement -> {
                createProfileRequested = action.startCreating
                managingProfiles = true
            }
        }
    }

    fun cancelParentalCodeBootstrap() {
        val action = parentalCodeBootstrapAction ?: return
        parentalCodeBootstrapAction = null
        when {
            activeProfile?.kind == ProfileKind.KIDS && !resolvedForSession -> {
                pickerRequestedFromApp = true
                switchError = PARENTAL_CODE_SETUP_REQUIRED_MESSAGE
            }
            action is ParentalCodeBootstrapAction.CreateKids ||
                action is ParentalCodeBootstrapAction.OpenManagement -> {
                managingProfiles = true
                createProfileRequested = false
                switchError = null
            }
            else -> {
                // Cancelling Adult -> Kids bootstrap must not immediately re-trigger direct entry.
                resolvedForSession = true
                switchError = null
            }
        }
    }

    fun completeParentalCodeAuthorization() {
        val action = parentalCodeAuthorizationAction ?: return
        parentalCodeAuthorizationAction = null
        switchError = null
        when (action) {
            is ParentalCodeAuthorizationAction.SwitchProfile -> {
                val target = profiles.firstOrNull { it.id == action.targetProfileId }
                if (target == null) {
                    switchError = "تعذر العثور على الملف الشخصي المطلوب"
                } else {
                    continueProfileSwitchAuthorization(
                        profile = target,
                        parentalAuthorizationGranted = true,
                    )
                }
            }
            is ParentalCodeAuthorizationAction.OpenManagement -> {
                createProfileRequested = action.startCreating
                managingProfiles = true
            }
        }
    }

    fun cancelParentalCodeAuthorization() {
        parentalCodeAuthorizationAction = null
        createProfileRequested = false
        switchError = null
    }

    LaunchedEffect(
        authenticated,
        activeProfileId,
        state.screen,
        state.destination,
        state.selectedCategoryId,
        state.searchQuery,
        switching,
    ) {
        if (authenticated && state.screen == HulkScreen.MAIN && !switching) {
            destinationMemoryByProfile[activeProfileId] = state.destination
            catalogNavigationMemoryByProfile
                .getOrPut(activeProfileId) { ProfileCatalogNavigationMemory() }
                .save(
                    destination = state.destination,
                    categoryId = state.selectedCategoryId,
                    query = state.searchQuery,
                )
        }
    }

    LaunchedEffect(
        authenticated,
        profileStateReady,
        routingStateReady,
        resolvedForSession,
        routingPreferences?.directEntryEnabled,
        routingPreferences?.defaultProfileId,
        activeProfileId,
        profiles,
        pickerRequestedFromApp,
        managingProfiles,
        parentalCodeStateReady,
        parentalCodeBootstrapAction,
        parentalCodeAuthorizationAction,
        pinUnlockCredentialProfileId,
    ) {
        val target = directEntryTarget ?: return@LaunchedEffect
        requestProfileSwitch(target)
    }

    LaunchedEffect(
        state.screen,
        state.isLoading,
        state.account,
    ) {
        if (
            state.account == null &&
            state.screen == HulkScreen.LOGIN &&
            !state.isLoading
        ) {
            resolvedForSession = false
            managingProfiles = false
            createProfileRequested = false
            switching = false
            switchError = null
            pickerRequestedFromApp = false
            pinUnlockTargetId = null
            pinUnlockCredentialProfileId = null
            pinSecurityProfileId = null
            parentalCodeBootstrapAction = null
            parentalCodeAuthorizationAction = null
            parentalCodeMigrationResolvedAccountId = null
            kidsSnapshot = null
            kidsSourceLoading = false
            kidsSourceError = null
            navigationMemoryByProfile.clear()
            destinationMemoryByProfile.clear()
            catalogNavigationMemoryByProfile.clear()
        }
    }

    BackHandler(enabled = profileMutationInProgress) { Unit }

    BackHandler(
        enabled = managingProfiles &&
            pinSecurityProfileId == null &&
            !profileMutationInProgress,
    ) {
        managingProfiles = false
        createProfileRequested = false
    }

    BackHandler(
        enabled = pickerRequestedFromApp &&
            showPicker &&
            !managingProfiles &&
            !switching &&
            parentalCodeBootstrapAction == null &&
            parentalCodeAuthorizationAction == null &&
            pinUnlockCredentialProfileId == null,
    ) {
        pickerRequestedFromApp = false
        switchError = null
    }

    val unlockCredentialProfile = pinUnlockCredentialProfileId
        ?.let { profileId -> profiles.firstOrNull { it.id == profileId } }
    val unlockTargetProfile = pinUnlockTargetId
        ?.let { targetId -> profiles.firstOrNull { it.id == targetId } }
    val securityProfile = pinSecurityProfileId
        ?.let { profileId -> profiles.firstOrNull { it.id == profileId } }

    val profileNotificationReady = authenticated &&
        state.isProfileLibraryReady &&
        parentalCodeStateReady &&
        resolvedForSession &&
        !showPicker &&
        !managingProfiles &&
        !profileMutationInProgress &&
        parentalCodeBootstrapAction == null &&
        parentalCodeAuthorizationAction == null &&
        unlockCredentialProfile == null &&
        securityProfile == null &&
        (activeProfile?.kind != ProfileKind.KIDS || kidsSnapshot?.isAvailable == true)
    NotificationProfileReadinessEffect(ready = profileNotificationReady) { ready ->
        viewModel.setNotificationUiReady(ready = ready)
        if (isTelevisionDevice) viewModel.setTvPlatformProfileReady(ready = ready)
    }

    val appContentFocusRequester = remember { FocusRequester() }
    val notificationFocusScope = rememberCoroutineScope()
    val operationsBlocked =
        state.operations.updateDecision == OperationsUpdateDecision.REQUIRED ||
            state.operations.service.status == OperationsServiceStatus.MAINTENANCE
    val operationsAnnouncement = state.operations.announcementPopup
    val optionalUpdateVersionCode = state.operations.update.latestVersionCode
    val homeOwnsAnnouncement = homeMessagePresentation.ownedAnnouncementId != null &&
        homeMessagePresentation.ownedAnnouncementId == operationsAnnouncement?.id
    val homeOwnsOptionalUpdate =
        state.operations.updateDecision == OperationsUpdateDecision.OPTIONAL &&
            homeMessagePresentation.ownedOptionalUpdateVersionCode == optionalUpdateVersionCode
    val homeOwnsPersistentAnnouncement = homeMessagePresentation.ownedPersistentAnnouncementId != null &&
        homeMessagePresentation.ownedPersistentAnnouncementId == state.operations.persistentAnnouncement?.id
    // Automatic presentation latches only while Home does not own the same message. An overlay
    // already presented is never retracted when Home later claims the identical message, so focus
    // and visibility stay deterministic; the Home card is the presentation once it owns it.
    var autoAnnouncementId by remember(activeProfileId) { mutableStateOf<String?>(null) }
    LaunchedEffect(operationsAnnouncement?.id, homeOwnsAnnouncement) {
        autoAnnouncementId = nextAutoAnnouncementId(
            currentAutoId = autoAnnouncementId,
            eligibleAnnouncementId = operationsAnnouncement?.id,
            homeOwnsAnnouncement = homeOwnsAnnouncement,
        )
    }
    var autoUpdateVersionCode by remember(activeProfileId) { mutableStateOf<Int?>(null) }
    LaunchedEffect(state.operations.updateDecision, optionalUpdateVersionCode, homeOwnsOptionalUpdate) {
        autoUpdateVersionCode = nextAutoUpdateVersionCode(
            currentAutoVersionCode = autoUpdateVersionCode,
            updateDecision = state.operations.updateDecision,
            optionalVersionCode = optionalUpdateVersionCode,
            homeOwnsOptionalUpdate = homeOwnsOptionalUpdate,
        )
    }
    val autoAnnouncement = operationsAnnouncement?.takeIf { it.id == autoAnnouncementId }
    val autoOptionalUpdate =
        state.operations.updateDecision == OperationsUpdateDecision.OPTIONAL &&
            autoUpdateVersionCode == optionalUpdateVersionCode
    val explicitAnnouncementDetail = homeAnnouncementDetail
    val explicitOptionalUpdateDetail =
        state.operations.updateDecision == OperationsUpdateDecision.OPTIONAL &&
            homeUpdateDetailVersionCode == optionalUpdateVersionCode

    CompositionLocalProvider(
        LocalAdaptiveUi provides profileAdaptiveUi,
        LocalV6AdaptiveMetrics provides profileV6Metrics,
    ) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .focusRequester(appContentFocusRequester)
                .focusRestorer()
                .focusGroup(),
        ) {
            when {
            state.operations.updateDecision == OperationsUpdateDecision.REQUIRED -> RequiredUpdateScreen(
                operations = state.operations,
                isTv = isTelevisionDevice,
                onUpdate = viewModel::startOperationsUpdate,
                onOpenUnknownSourcesSettings = {
                    viewModel.openOperationsInstallSettings { message ->
                        postAppNotice(message, Icons.Rounded.Settings)
                    }
                },
            )

            state.operations.service.status == OperationsServiceStatus.MAINTENANCE -> MaintenanceScreen(
                service = state.operations.service,
                isTv = isTelevisionDevice,
                onRetry = viewModel::retryOperations,
            )

            authenticated && (profileSnapshot == null || !routingStateReady) -> {
                if (profileLoadFailed) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .widthIn(max = 520.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            EntryNotice("تعذر تحميل الملفات الشخصية بامان")
                            EntryActionButton(
                                text = "اعادة المحاولة",
                                onClick = { profileLoadRequest++ },
                                outlined = true,
                                minHeightDp = movieActionHeightDp(isTv = isTelevisionDevice, compactHeight = false),
                            )
                        }
                    }
                } else {
                    V6LoadingScreen(
                        label = if (profileSnapshot == null) {
                            "جار تحميل الملفات الشخصية…"
                        } else {
                            "جار تهيئة اعدادات الملف الشخصي…"
                        },
                    )
                }
            }

            profileMutationInProgress -> V6LoadingScreen(label = "جار حفظ الملف الشخصي…")

            parentalCodeBootstrapAction != null && activeAccountId != null -> ParentalCodeBootstrapScreen(
            credentialScopeKey = activeAccountId,
            isTv = isTelevisionDevice,
            onSetCode = { code ->
                val stored = parentalCodeCredentialStore.setCode(code)
                if (stored) parentalCodeRevision++
                stored
            },
            onCompleted = ::completeParentalCodeBootstrap,
            onCancel = ::cancelParentalCodeBootstrap,
        )

            parentalCodeAuthorizationAction != null && activeAccountId != null -> ParentalCodeUnlockScreen(
            credentialScopeKey = activeAccountId,
            isTv = isTelevisionDevice,
            onVerify = parentalCodeCredentialStore::verifyCode,
            onUnlocked = ::completeParentalCodeAuthorization,
            onCancel = ::cancelParentalCodeAuthorization,
        )

            unlockCredentialProfile != null -> ProfilePinUnlockScreen(
            profile = unlockCredentialProfile,
            isTv = isTelevisionDevice,
            onVerify = { pin ->
                profilePinCredentialStore.verifyPin(unlockCredentialProfile.id, pin)
            },
            onUnlocked = {
                val targetProfile = unlockTargetProfile
                pinUnlockTargetId = null
                pinUnlockCredentialProfileId = null

                if (targetProfile != null) {
                    createProfileRequested = false
                    switchProfileUnlocked(targetProfile)
                } else {
                    createProfileRequested = false
                }
            },
            onCancel = {
                pinUnlockTargetId = null
                pinUnlockCredentialProfileId = null
                createProfileRequested = false
                switchError = null
            },
        )

            managingProfiles && securityProfile != null -> ProfilePinProtectionScreen(
            profile = securityProfile,
            isTv = isTelevisionDevice,
            isProtected = securityProfile.id in protectedProfileIds,
            onVerify = { pin -> profilePinCredentialStore.verifyPin(securityProfile.id, pin) },
            onSetPin = { pin ->
                val stored = profilePinCredentialStore.setPin(securityProfile.id, pin)
                if (stored) pinRevision++
                stored
            },
            onClearPin = {
                val cleared = profilePinCredentialStore.clearPin(securityProfile.id)
                if (cleared) pinRevision++
                cleared
            },
            onClose = {
                pinSecurityProfileId = null
            },
        )

            managingProfiles -> AdaptiveProfileManagementScreen(
            profiles = profiles,
            activeProfileId = activeProfileId,
            isTv = isTelevisionDevice,
            startCreating = createProfileRequested,
            protectedProfileIds = protectedProfileIds,
            kidsSourceAvailable = kidsSnapshot?.isAvailable == true,
            kidsSourceLoading = kidsSourceLoading || kidsSourcePending,
            kidsSourceMessage = kidsSourceError,
            onRetryKidsSource = ::requestKidsSourceReload,
            onCreate = { name, avatarKey, kind ->
                val expectedAccountId = activeAccountId
                val kidsAllowed = kind != ProfileKind.KIDS || kidsSnapshot?.isAvailable == true
                if (!kidsAllowed) {
                    false
                } else if (expectedAccountId == null) {
                    false
                } else if (kind == ProfileKind.KIDS && !parentalCodeAvailable) {
                    when (
                        parentalCodeBootstrapDecision(
                            currentProfileKind = activeProfile?.kind,
                            targetProfileKind = ProfileKind.KIDS,
                            parentalCodeAvailable = false,
                            resolvedForSession = resolvedForSession,
                        )
                    ) {
                        ParentalCodeBootstrapDecision.REQUIRE_PARENTAL_CODE_SETUP -> {
                            beginParentalCodeBootstrap(
                                ParentalCodeBootstrapAction.CreateKids(
                                    name = name,
                                    avatarKey = avatarKey,
                                ),
                            )
                            false
                        }
                        ParentalCodeBootstrapDecision.DENY_FAIL_CLOSED -> {
                            switchError = MISSING_PARENTAL_CODE_MESSAGE
                            false
                        }
                        ParentalCodeBootstrapDecision.ALLOW -> false
                    }
                } else {
                    val created = profileStore.createProfileForAccount(
                        expectedAccountId = expectedAccountId,
                        displayName = name,
                        avatarKey = avatarKey,
                        kind = kind,
                    )
                    val success = created != null &&
                        accountScopeStore.activeAccountId() == expectedAccountId
                    if (success && created != null) {
                        profileStartup = profileStartup.withProfileSnapshot(created.snapshot)
                        createProfileRequested = false
                    }
                    success
                }
            },
            onUpdate = { profileId, name, avatarKey ->
                val expectedAccountId = activeAccountId
                val updated = expectedAccountId?.let {
                    profileStore.updateProfileForAccount(
                        expectedAccountId = it,
                        profileId = profileId,
                        displayName = name,
                        avatarKey = avatarKey,
                    )
                }
                val success = expectedAccountId != null && updated != null &&
                    accountScopeStore.activeAccountId() == expectedAccountId
                if (success && updated != null) {
                    profileStartup = profileStartup.withProfileSnapshot(updated.snapshot)
                }
                success
            },
            onDelete = { profileId ->
                val expectedAccountId = activeAccountId
                if (expectedAccountId == null) {
                    false
                } else {
                    val deletion = profileStore.deleteProfileForAccount(
                        expectedAccountId = expectedAccountId,
                        profileId = profileId,
                    )
                    val deleted = deletion != null &&
                        accountScopeStore.activeAccountId() == expectedAccountId
                    if (deleted && deletion != null) {
                        profileStartup = profileStartup.withProfileSnapshot(deletion.snapshot)
                        repairRoutingAfterProfileDeletion(expectedAccountId)
                        withContext(Dispatchers.IO) {
                            ProfileContentSearchHistoryStore(context)
                                .removeProfileHistory(expectedAccountId, profileId)
                            context.removeLiveTvProProfileState(expectedAccountId, profileId)
                            context.removeLiveCategoryVisibilityProfileState(expectedAccountId, profileId)
                            context.removeHomeSectionCustomizationProfileState(expectedAccountId, profileId)
                            context.removeMovieCategoryVisibilityProfileState(expectedAccountId, profileId)
                            context.removeSeriesCategoryVisibilityProfileState(expectedAccountId, profileId)
                            profilePreferencesStore.removeProfilePreferences(
                                expectedAccountId,
                                profileId,
                            )
                        }
                        profilePinCredentialStore.clearCredential(expectedAccountId, profileId)
                        viewModel.removeNotificationProfileData(expectedAccountId, profileId)
                        viewModel.removeDownloadProfileData(expectedAccountId, profileId)
                        if (accountScopeStore.activeAccountId() == expectedAccountId) {
                            navigationMemoryByProfile.remove(profileId)
                            destinationMemoryByProfile.remove(profileId)
                            catalogNavigationMemoryByProfile.remove(profileId)
                            if (pinSecurityProfileId == profileId) pinSecurityProfileId = null
                            pinRevision++
                        }
                    }
                    deleted
                }
            },
            onSelect = ::requestProfileSwitch,
            onManagePin = { profile ->
                createProfileRequested = false
                pinSecurityProfileId = profile.id
            },
            onClose = {
                managingProfiles = false
                createProfileRequested = false
                pinSecurityProfileId = null
                if (profiles.size <= 1) resolvedForSession = true
            },
        )

            showPicker -> ProfilePickerScreen(
            profiles = profiles,
            activeProfileId = activeProfileId,
            isTv = isTelevisionDevice,
            isSwitching = switching,
            errorMessage = switchError,
            onSelectProfile = ::requestProfileSwitch,
            onCreateProfile = {
                if (!switching && profiles.size < ProfileStore.MAX_PROFILES) {
                    requestProfileManagement(startCreating = true)
                }
            },
            onManageProfiles = {
                requestProfileManagement(startCreating = false)
            },
            routingPreferences = profileStartup.routing ?: ProfileRoutingPreferences(),
            onRoutingChanged = { updated -> profileStartup = profileStartup.withRoutingPreferences(updated) },
            protectedProfileIds = protectedProfileIds,
            onBack = if (
                pickerRequestedFromApp &&
                !switching &&
                parentalCodeBootstrapAction == null &&
                parentalCodeAuthorizationAction == null &&
                pinUnlockCredentialProfileId == null
            ) {
                {
                    pickerRequestedFromApp = false
                    switchError = null
                }
            } else {
                null
            },
        )

            authenticated && !state.isProfileLibraryReady -> V6LoadingScreen(
                label = "جار تحميل مكتبة الملف الشخصي…",
            )

            activeProfile?.kind == ProfileKind.KIDS &&
                state.screen != HulkScreen.NOTIFICATION_CENTER -> KidsProfileExperience(
            viewModel = viewModel,
            isTelevisionDevice = isTelevisionDevice,
            profile = activeProfile,
            snapshot = kidsSnapshot,
            sourceLoading = kidsSourceLoading || kidsSourcePending,
            sourceError = kidsSourceError,
            onRetrySource = ::requestKidsSourceReload,
            onSwitchProfile = ::openProfilePickerFromApp,
            onActionNotice = { message, icon -> postAppNotice(message, icon) },
        )

            else -> CompositionLocalProvider(
                LocalProfileSwitchRequester provides ::openProfilePickerFromApp,
            ) {
                HulkApp(
                    viewModel = viewModel,
                    isTelevisionDevice = isTelevisionDevice,
                    navigationMemory = activeNavigationMemory,
                    catalogNavigationMemory = activeCatalogNavigationMemory,
                    homeMessagePresentation = homeMessagePresentation,
                    onOpenHomeAnnouncementDetail = { announcement ->
                        homeAnnouncementDetail = announcement
                    },
                    onOpenHomeUpdateDetail = {
                        homeUpdateDetailVersionCode = state.operations.update.latestVersionCode
                    },
                )
            }
            }
        }

        if (!operationsBlocked) {
            OperationsStatusBanner(
                operations = state.operations,
                isTv = isTelevisionDevice,
                modifier = Modifier.align(Alignment.TopCenter),
                suppressPersistentAnnouncement = homeOwnsPersistentAnnouncement,
            )

            val restoreAppContentFocus: () -> Unit = {
                if (isTelevisionDevice) {
                    notificationFocusScope.launch {
                        delay(90L)
                        runCatching { appContentFocusRequester.requestFocus() }
                    }
                }
            }

            when {
                // An explicit Home card action opens the existing complete message detail even
                // while the Home card owns that message.
                explicitAnnouncementDetail != null -> {
                    OperationsAnnouncementOverlay(
                        announcement = explicitAnnouncementDetail,
                        isTv = isTelevisionDevice,
                        onConfirm = {
                            homeAnnouncementDetail = null
                            viewModel.confirmOperationsAnnouncement(explicitAnnouncementDetail.id)
                            restoreAppContentFocus()
                        },
                    )
                }

                explicitOptionalUpdateDetail ->
                    OptionalUpdateOverlay(
                        operations = state.operations,
                        isTv = isTelevisionDevice,
                        onUpdate = viewModel::startOperationsUpdate,
                        onLater = {
                            homeUpdateDetailVersionCode = null
                            viewModel.dismissOptionalOperationsUpdate()
                            restoreAppContentFocus()
                        },
                        onOpenUnknownSourcesSettings = {
                            viewModel.openOperationsInstallSettings { message ->
                                postAppNotice(message, Icons.Rounded.Settings)
                            }
                        },
                    )

                // Automatic presentation stays exactly as before for every destination that does
                // not own the message; a latched overlay is never retracted by Home ownership.
                autoOptionalUpdate ->
                    OptionalUpdateOverlay(
                        operations = state.operations,
                        isTv = isTelevisionDevice,
                        onUpdate = viewModel::startOperationsUpdate,
                        onLater = {
                            viewModel.dismissOptionalOperationsUpdate()
                            restoreAppContentFocus()
                        },
                        onOpenUnknownSourcesSettings = {
                            viewModel.openOperationsInstallSettings { message ->
                                postAppNotice(message, Icons.Rounded.Settings)
                            }
                        },
                    )

                autoAnnouncement != null -> {
                    OperationsAnnouncementOverlay(
                        announcement = autoAnnouncement,
                        isTv = isTelevisionDevice,
                        onConfirm = {
                            viewModel.confirmOperationsAnnouncement(autoAnnouncement.id)
                            restoreAppContentFocus()
                        },
                    )
                }

                state.notificationPopup != null -> {
                    val popup = checkNotNull(state.notificationPopup)
                    NewEpisodeAlertOverlay(
                        popup = popup,
                        isTv = isTelevisionDevice,
                        onPresented = viewModel::confirmNotificationPopupPresented,
                        onPrimary = {
                            viewModel.activateNotificationPopup { message ->
                                message?.let {
                                    postAppNotice(it, Icons.Outlined.ErrorOutline)
                                }
                            }
                        },
                        onLater = {
                            viewModel.dismissNotificationPopup()
                            if (isTelevisionDevice) {
                                notificationFocusScope.launch {
                                    delay(90L)
                                    runCatching { appContentFocusRequester.requestFocus() }
                                }
                            }
                        },
                    )
                }
            }
        }
        appActionNotice?.let { event ->
            ScopedHomeActionNotice(
                notice = event.notice,
                isTv = isTelevisionDevice,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(1f)
                    .padding(bottom = if (isTelevisionDevice) 28.dp else 24.dp),
            )
        }
    }
    }
}

/** A notice event with its own identity so consecutive identical messages stay distinct. */
private data class AppNoticeEvent(
    val id: Long,
    val notice: HomeActionNotice,
)
