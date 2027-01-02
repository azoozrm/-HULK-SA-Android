package sa.hulksa.player.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import sa.hulksa.player.HulkScreen
import sa.hulksa.player.HulkUiState
import sa.hulksa.player.HulkViewModel
import sa.hulksa.player.MainDestination
import sa.hulksa.player.VoiceSearchOwner
import sa.hulksa.player.ui.components.EntryActionButton
import sa.hulksa.player.ui.components.EntryBackAction
import sa.hulksa.player.ui.components.goldFocusEdge
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.components.v6SheetSurface
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6SurfaceColors
import java.util.Locale

internal class VoiceSearchRequestGate {
    data class Request(
        val generation: Long,
        val owner: VoiceSearchOwner,
    )

    private var generation = 0L
    private var context: VoiceSearchOwner? = null
    private var active: Request? = null

    @Synchronized
    fun updateContext(owner: VoiceSearchOwner?): Boolean {
        if (context == owner) return false
        generation += 1L
        context = owner
        active = null
        return true
    }

    @Synchronized
    fun begin(owner: VoiceSearchOwner): Request {
        if (context != owner) {
            generation += 1L
            context = owner
            active = null
        }
        generation += 1L
        return Request(generation = generation, owner = owner).also { active = it }
    }

    @Synchronized
    fun isCurrent(request: Request, currentOwner: VoiceSearchOwner?): Boolean =
        active == request && context == request.owner && currentOwner == request.owner

    @Synchronized
    fun complete(request: Request) {
        if (active == request) active = null
    }

    @Synchronized
    fun invalidate() {
        generation += 1L
        context = null
        active = null
    }
}

/** Exact authored copy for real voice outcomes, kept free of terminal punctuation. */
internal object VoiceSearchCopy {
    const val NO_MATCH = "لم يتم التعرف على صوت واضح ، حاول مرة اخرى"
    const val MICROPHONE_DENIED = "يلزم السماح بالميكروفون لاستخدام البحث الصوتي"
    const val PERMISSION_LAUNCH_FAILED = "تعذر طلب صلاحية الميكروفون ، حاول مرة اخرى"
    const val RECOGNITION_UNAVAILABLE = "البحث الصوتي غير متاح على هذا الجهاز"
    const val SERVICE_FAILED = "تعذر تشغيل البحث الصوتي ، حاول مرة اخرى"
    const val INSUFFICIENT_PERMISSION = "تعذر استخدام الميكروفون ، تحقق من الصلاحية"
    const val OTHER_FAILURE = "تعذر اكمال البحث الصوتي ، حاول مرة اخرى"
    const val LISTENING = "أستمع إليك…"
    const val TITLE = "البحث الصوتي"
}

/** Semantic class of a real voice-search outcome, mapped to a shared notice glyph by the app. */
internal enum class VoiceSearchFeedbackGlyph {
    VOICE,
    ERROR,
}

/**
 * One real voice-search outcome scoped to the owner that requested it. The sequence keeps
 * consecutive identical outcomes distinct events for the shared notice host.
 */
internal data class VoiceSearchFeedback(
    val owner: VoiceSearchOwner,
    val message: String,
    val glyph: VoiceSearchFeedbackGlyph,
    val sequence: Long,
)

/**
 * Production V6 voice presentation state. [Listening] is published only after the production
 * launcher owns a live recognition request; [Error] carries the exact retry query so retry reuses
 * the same recognition/permission path instead of injecting a synthetic result.
 */
internal sealed interface VoiceSearchUiState {
    data object Idle : VoiceSearchUiState
    data class Listening(val query: String) : VoiceSearchUiState
    data class Error(val message: String, val query: String) : VoiceSearchUiState
}

/**
 * Platform boundary for recognition and microphone permission. Production uses
 * [AndroidVoiceSearchPlatform]; isolated Compose/JVM tests substitute a controlled implementation
 * while exercising the real [VoiceSearchDelegate] lifecycle and real presentation.
 */
internal interface VoiceSearchRecognizer {
    fun startListening(languageTag: String?)
    fun cancel()
    fun destroy()
}

internal interface VoiceSearchRecognitionCallbacks {
    fun onError(error: Int)
    fun onResults(candidates: List<String>?)
    fun onPartialResults(candidates: List<String>?)
}

internal interface VoiceSearchPlatform {
    fun isRecognitionAvailable(): Boolean
    fun hasRecordAudioPermission(): Boolean
    fun requestRecordAudioPermission(onResult: (Boolean) -> Unit)
    fun createRecognizer(callbacks: VoiceSearchRecognitionCallbacks): VoiceSearchRecognizer?
}

private class AndroidVoiceSearchPlatform(
    private val activity: ComponentActivity,
) : VoiceSearchPlatform {
    private var pendingPermission: ((Boolean) -> Unit)? = null
    private val permissionLauncher = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val callback = pendingPermission
        pendingPermission = null
        callback?.invoke(granted)
    }

    override fun isRecognitionAvailable(): Boolean =
        runCatching { SpeechRecognizer.isRecognitionAvailable(activity) }.getOrDefault(false)

    override fun hasRecordAudioPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
            activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    override fun requestRecordAudioPermission(onResult: (Boolean) -> Unit) {
        pendingPermission = onResult
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    override fun createRecognizer(callbacks: VoiceSearchRecognitionCallbacks): VoiceSearchRecognizer {
        val recognizer = SpeechRecognizer.createSpeechRecognizer(activity)
        recognizer.setRecognitionListener(
            object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit

                override fun onError(error: Int) = callbacks.onError(error)

                override fun onResults(results: Bundle?) = callbacks.onResults(
                    results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION),
                )

                override fun onPartialResults(partialResults: Bundle?) = callbacks.onPartialResults(
                    partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION),
                )
            },
        )
        return object : VoiceSearchRecognizer {
            override fun startListening(languageTag: String?) {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                    languageTag?.let { putExtra(RecognizerIntent.EXTRA_LANGUAGE, it) }
                }
                recognizer.startListening(intent)
            }

            override fun cancel() {
                runCatching { recognizer.cancel() }
            }

            override fun destroy() {
                runCatching { recognizer.destroy() }
            }
        }
    }
}

internal class VoiceSearchDelegate(
    private val activity: ComponentActivity,
    private val ownerProvider: () -> VoiceSearchOwner?,
    private val onTranscript: (VoiceSearchOwner, String) -> Unit,
    private val onFeedback: (VoiceSearchFeedback) -> Unit = {},
    private val platform: VoiceSearchPlatform = AndroidVoiceSearchPlatform(activity),
) : DefaultLifecycleObserver {
    private data class PendingRecognition(
        val request: VoiceSearchRequestGate.Request,
        val query: String,
    )

    private val requestGate = VoiceSearchRequestGate()
    private var activeRecognizer: VoiceSearchRecognizer? = null
    private var activeRequest: VoiceSearchRequestGate.Request? = null
    private var pendingRecognition: PendingRecognition? = null
    private var permissionRequestInFlight = false
    private var feedbackSequence = 0L
    private var lastQuery = ""

    private val _uiState = mutableStateOf<VoiceSearchUiState>(VoiceSearchUiState.Idle)
    val uiState: State<VoiceSearchUiState> get() = _uiState

    init {
        activity.lifecycle.addObserver(this)
    }

    fun updateContext(owner: VoiceSearchOwner?) {
        if (requestGate.updateContext(owner)) {
            pendingRecognition = null
            releaseRecognizer(cancel = true)
            _uiState.value = VoiceSearchUiState.Idle
        }
    }

    fun launch(currentQuery: String) {
        val owner = ownerProvider() ?: return
        if (!activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        if (!platform.isRecognitionAvailable()) {
            lastQuery = currentQuery
            showMessage(
                VoiceSearchCopy.RECOGNITION_UNAVAILABLE,
                VoiceSearchFeedbackGlyph.ERROR,
            )
            return
        }

        updateContext(owner)
        pendingRecognition?.let { requestGate.complete(it.request) }
        pendingRecognition = null
        releaseRecognizer(cancel = true)
        val request = requestGate.begin(owner)
        lastQuery = currentQuery

        if (!platform.hasRecordAudioPermission()) {
            pendingRecognition = PendingRecognition(request, currentQuery)
            if (!permissionRequestInFlight) {
                permissionRequestInFlight = true
                try {
                    platform.requestRecordAudioPermission { granted ->
                        permissionRequestInFlight = false
                        val pending = pendingRecognition
                        pendingRecognition = null
                        if (pending == null || !isCurrent(pending.request)) return@requestRecordAudioPermission
                        if (granted) {
                            startRecognition(pending)
                        } else if (isCurrent(pending.request)) {
                            requestGate.complete(pending.request)
                            showMessage(
                                VoiceSearchCopy.MICROPHONE_DENIED,
                                VoiceSearchFeedbackGlyph.VOICE,
                            )
                        }
                    }
                } catch (_: RuntimeException) {
                    permissionRequestInFlight = false
                    pendingRecognition = null
                    requestGate.complete(request)
                    showMessage(
                        VoiceSearchCopy.PERMISSION_LAUNCH_FAILED,
                        VoiceSearchFeedbackGlyph.ERROR,
                    )
                }
            }
            return
        }

        startRecognition(PendingRecognition(request, currentQuery))
    }

    /** User cancellation from the V6 voice presentation; no result or feedback is emitted. */
    fun cancel() {
        pendingRecognition?.let { requestGate.complete(it.request) }
        pendingRecognition = null
        releaseRecognizer(cancel = true)
        requestGate.invalidate()
        _uiState.value = VoiceSearchUiState.Idle
    }

    override fun onStop(owner: LifecycleOwner) {
        invalidate()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        invalidate()
        activity.lifecycle.removeObserver(this)
    }

    private fun invalidate() {
        pendingRecognition = null
        releaseRecognizer(cancel = true)
        requestGate.invalidate()
        _uiState.value = VoiceSearchUiState.Idle
    }

    private fun startRecognition(pending: PendingRecognition) {
        if (!isCurrent(pending.request)) return

        val recognizer = try {
            platform.createRecognizer(
                object : VoiceSearchRecognitionCallbacks {
                    override fun onError(error: Int) {
                        handleError(recognizer = null, pending = pending, error = error)
                    }

                    override fun onResults(candidates: List<String>?) {
                        handleResults(pending = pending, candidates = candidates)
                    }

                    override fun onPartialResults(candidates: List<String>?) {
                        if (!isCurrentRecognizer(pending.request)) return
                        firstVoiceSearchTranscript(candidates)?.let { transcript ->
                            onTranscript(pending.request.owner, transcript)
                        }
                    }
                },
            )
        } catch (_: RuntimeException) {
            if (isCurrent(pending.request)) {
                requestGate.complete(pending.request)
                showMessage(
                    VoiceSearchCopy.SERVICE_FAILED,
                    VoiceSearchFeedbackGlyph.ERROR,
                )
            }
            return
        }

        if (recognizer == null) {
            if (isCurrent(pending.request)) {
                requestGate.complete(pending.request)
                showMessage(
                    VoiceSearchCopy.SERVICE_FAILED,
                    VoiceSearchFeedbackGlyph.ERROR,
                )
            }
            return
        }
        activeRecognizer = recognizer
        activeRequest = pending.request
        _uiState.value = VoiceSearchUiState.Listening(pending.query)
        val languageTag = preferredVoiceSearchLanguageTag(
            query = pending.query,
            deviceLanguageTag = Locale.getDefault().toLanguageTag(),
        )
        try {
            recognizer.startListening(languageTag)
        } catch (_: RuntimeException) {
            releaseRecognizer(cancel = false)
            if (isCurrent(pending.request)) {
                requestGate.complete(pending.request)
                showMessage(
                    VoiceSearchCopy.SERVICE_FAILED,
                    VoiceSearchFeedbackGlyph.ERROR,
                )
            }
        }
    }

    private fun handleError(
        recognizer: VoiceSearchRecognizer?,
        pending: PendingRecognition,
        error: Int,
    ) {
        if (!isCurrentRecognizer(pending.request)) return
        releaseRecognizer(cancel = false)
        requestGate.complete(pending.request)
        when (error) {
            SpeechRecognizer.ERROR_NO_MATCH,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
            -> showMessage(
                VoiceSearchCopy.NO_MATCH,
                VoiceSearchFeedbackGlyph.VOICE,
            )

            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                showMessage(
                    VoiceSearchCopy.INSUFFICIENT_PERMISSION,
                    VoiceSearchFeedbackGlyph.ERROR,
                )

            else -> showMessage(
                VoiceSearchCopy.OTHER_FAILURE,
                VoiceSearchFeedbackGlyph.ERROR,
            )
        }
    }

    private fun handleResults(
        pending: PendingRecognition,
        candidates: List<String>?,
    ) {
        if (!isCurrentRecognizer(pending.request)) return
        val transcript = firstVoiceSearchTranscript(candidates)
        releaseRecognizer(cancel = false)
        requestGate.complete(pending.request)
        if (transcript == null) {
            showMessage(
                VoiceSearchCopy.NO_MATCH,
                VoiceSearchFeedbackGlyph.VOICE,
            )
        } else {
            _uiState.value = VoiceSearchUiState.Idle
            onTranscript(pending.request.owner, transcript)
        }
    }

    private fun isCurrent(request: VoiceSearchRequestGate.Request): Boolean =
        activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
            requestGate.isCurrent(request, ownerProvider())

    private fun isCurrentRecognizer(request: VoiceSearchRequestGate.Request): Boolean =
        activeRecognizer != null && activeRequest == request && isCurrent(request)

    private fun releaseRecognizer(cancel: Boolean) {
        val recognizer = activeRecognizer
        activeRecognizer = null
        activeRequest = null
        if (recognizer == null) return
        if (cancel) {
            runCatching { recognizer.cancel() }
        }
        runCatching { recognizer.destroy() }
    }

    private fun showMessage(message: String, glyph: VoiceSearchFeedbackGlyph) {
        if (!activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        val owner = ownerProvider() ?: return
        _uiState.value = VoiceSearchUiState.Error(message = message, query = lastQuery)
        feedbackSequence += 1L
        onFeedback(
            VoiceSearchFeedback(
                owner = owner,
                message = message,
                glyph = glyph,
                sequence = feedbackSequence,
            ),
        )
    }
}

internal fun firstVoiceSearchTranscript(candidates: List<String>?): String? =
    candidates
        .orEmpty()
        .asSequence()
        .map(String::trim)
        .firstOrNull(String::isNotBlank)

internal fun preferredVoiceSearchLanguageTag(
    query: String,
    deviceLanguageTag: String,
): String? {
    val value = query.trim()
    if (value.any(::isArabicVoiceCharacter)) return "ar-SA"
    if (value.any(::isLatinVoiceCharacter)) return "en-US"

    return when (Locale.forLanguageTag(deviceLanguageTag).language.lowercase(Locale.ROOT)) {
        "ar" -> "ar-SA"
        "en" -> "en-US"
        else -> null
    }
}

private fun isArabicVoiceCharacter(character: Char): Boolean =
    character in '\u0600'..'\u06FF' ||
        character in '\u0750'..'\u077F' ||
        character in '\u08A0'..'\u08FF'

private fun isLatinVoiceCharacter(character: Char): Boolean =
    character in 'A'..'Z' || character in 'a'..'z'

internal fun isVoiceSearchHardwareKey(keyCode: Int): Boolean =
    keyCode == KeyEvent.KEYCODE_SEARCH ||
        keyCode == KeyEvent.KEYCODE_ASSIST ||
        keyCode == KeyEvent.KEYCODE_VOICE_ASSIST

internal fun isVoiceSearchDestination(state: HulkUiState): Boolean =
    state.screen == HulkScreen.MAIN &&
        state.account != null &&
        state.destination == MainDestination.SEARCH

internal val LocalVoiceSearchLauncher = staticCompositionLocalOf<((String) -> Unit)?> { null }

internal val LocalVoiceSearchFeedback = staticCompositionLocalOf<MutableState<VoiceSearchFeedback?>?> { null }

@Suppress("UNUSED_PARAMETER")
@Composable
internal fun VoiceSearchAppLayer(
    viewModel: HulkViewModel? = null,
    isTv: Boolean,
    onVoiceSearch: (String) -> Unit,
    voiceFeedback: MutableState<VoiceSearchFeedback?>? = null,
    voiceState: State<VoiceSearchUiState>? = null,
    onCancelVoiceSearch: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val state = voiceState?.value
    val modal = state != null && state != VoiceSearchUiState.Idle
    CompositionLocalProvider(
        LocalVoiceSearchLauncher provides onVoiceSearch,
        LocalVoiceSearchFeedback provides voiceFeedback,
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (modal) Modifier.clearAndSetSemantics { } else Modifier),
            ) {
                content()
            }
            if (modal && state != null) {
                VoiceSearchPresentationOverlay(
                    state = state,
                    onRetry = { query -> onVoiceSearch(query) },
                    onCancel = { onCancelVoiceSearch?.invoke() },
                )
            }
        }
    }
}

@Composable
private fun VoiceSearchPresentationOverlay(
    state: VoiceSearchUiState,
    onRetry: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val v6 = LocalHulkV6Colors.current
    val colors = v6SurfaceColors()
    val metrics = sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics.current
    val isTv = sa.hulksa.player.ui.adaptive.LocalAdaptiveUi.current.isTelevision
    val cancelRequester = remember { FocusRequester() }
    val retryRequester = remember { FocusRequester() }
    val shape = RoundedCornerShape((metrics.unitDp * 1.85f).coerceIn(14f, 30f).dp)
    var dialogPlaced by remember { mutableStateOf(false) }
    LaunchedEffect(state is VoiceSearchUiState.Error, dialogPlaced) {
        if (!dialogPlaced) return@LaunchedEffect
        repeat(3) {
            withFrameNanos { }
            val focused = runCatching { cancelRequester.requestFocus() }.getOrDefault(false)
            if (focused) return@LaunchedEffect
        }
    }
    BackHandler { onCancel() }
    val listening = state is VoiceSearchUiState.Listening
    val query = when (state) {
        is VoiceSearchUiState.Listening -> state.query
        is VoiceSearchUiState.Error -> state.query
        VoiceSearchUiState.Idle -> ""
    }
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
            .semantics { contentDescription = VoiceSearchCopy.TITLE }
            .testTag("v6-voice-dialog-scrim"),
        contentAlignment = Alignment.Center,
    ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .widthIn(max = if (isTv) 560.dp else 380.dp)
                    .fillMaxWidth()
                    .v6SheetSurface(shape)
                    .focusGroup()
                    .onGloballyPositioned { dialogPlaced = true }
                    .testTag("v6-voice-dialog")
                    .padding(horizontal = if (isTv) 26.dp else 20.dp, vertical = if (isTv) 22.dp else 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = VoiceSearchCopy.TITLE,
                            color = colors.text,
                            fontSize = if (isTv) 22.sp else 19.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                        )
                        if (listening && query.isNotBlank()) {
                            Text(
                                text = sa.hulksa.player.ui.theme.v6BidiIsolate(query),
                                color = colors.textMuted,
                                fontSize = if (isTv) 12.sp else 11.sp,
                                maxLines = 2,
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size((metrics.unitDp * 2.8f).coerceIn(40f, 54f).dp)
                            .clip(CircleShape)
                            .background(v6.tint)
                            .border(1.dp, v6.action.copy(alpha = .45f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = v6.action,
                            modifier = Modifier.size(if (isTv) 24.dp else 21.dp),
                        )
                    }
                }
                Spacer(Modifier.height(if (isTv) 18.dp else 14.dp))
                if (listening) {
                    VoiceListeningWaves(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isTv) 58.dp else 46.dp)
                            .testTag("v6-voice-waves"),
                    )
                    Spacer(Modifier.height(if (isTv) 14.dp else 10.dp))
                    Text(
                        text = VoiceSearchCopy.LISTENING,
                        color = colors.text,
                        fontSize = if (isTv) 16.sp else 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("v6-voice-listening-label"),
                    )
                    Spacer(Modifier.height(if (isTv) 18.dp else 14.dp))
                    EntryActionButton(
                        text = "الغاء",
                        onClick = onCancel,
                        outlined = true,
                        minHeightDp = 48,
                        modifier = Modifier
                            .focusRequester(cancelRequester)
                            .focusProperties {
                                up = FocusRequester.Cancel
                                down = FocusRequester.Cancel
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            }
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown &&
                                    event.key == Key.Back
                                ) {
                                    onCancel()
                                    true
                                } else {
                                    false
                                }
                            }
                            .testTag("v6-voice-cancel"),
                    )
                } else {
                    val message = (state as? VoiceSearchUiState.Error)?.message
                        ?: VoiceSearchCopy.OTHER_FAILURE
                    Text(
                        text = message,
                        color = colors.text,
                        fontSize = if (isTv) 15.sp else 14.sp,
                        lineHeight = if (isTv) 22.sp else 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("v6-voice-error-message"),
                    )
                    Spacer(Modifier.height(if (isTv) 18.dp else 14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EntryActionButton(
                            text = "اعادة المحاولة",
                            onClick = { onRetry(query) },
                            primary = true,
                            minHeightDp = 48,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(retryRequester)
                                .focusProperties {
                                    up = FocusRequester.Cancel
                                    down = FocusRequester.Cancel
                                    left = cancelRequester
                                    right = FocusRequester.Cancel
                                }
                                .testTag("v6-voice-retry"),
                        )
                        EntryActionButton(
                            text = "الغاء",
                            onClick = onCancel,
                            outlined = true,
                            minHeightDp = 48,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(cancelRequester)
                                .focusProperties {
                                    up = FocusRequester.Cancel
                                    down = FocusRequester.Cancel
                                    left = FocusRequester.Cancel
                                    right = retryRequester
                                }
                                .testTag("v6-voice-cancel"),
                        )
                    }
                }
            }
    }
}

@Composable
private fun VoiceListeningWaves(modifier: Modifier = Modifier) {
    val v6 = LocalHulkV6Colors.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Deterministic static representation of the approved listening waveform; no infinite
        // animation, so reduced-motion and isolated lab captures stay stable.
        repeat(21) { index ->
            val heightDp = (14 + (index * 13) % 45).dp
            Box(
                Modifier
                    .width(3.dp)
                    .height(heightDp)
                    .clip(CircleShape)
                    .background(
                        if (index % 4 == 0) v6.action else v6.action.copy(alpha = .62f),
                    ),
            )
        }
    }
}

@Composable
internal fun InlineVoiceSearchAction(
    query: String,
    isTv: Boolean,
    requester: FocusRequester,
    searchFieldRequester: FocusRequester,
    downRequester: FocusRequester?,
    modifier: Modifier = Modifier,
    onFocused: (() -> Unit)? = null,
) {
    val launchVoiceSearch = LocalVoiceSearchLauncher.current ?: return
    val colors = LocalHulkColors.current
    var focused by remember { mutableStateOf(false) }

    val tvFocusModifier = if (isTv) {
        Modifier
            .focusRequester(requester)
            .focusProperties {
                right = searchFieldRequester
                left = FocusRequester.Cancel
                up = FocusRequester.Cancel
                down = downRequester ?: FocusRequester.Cancel
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    when (event.key) {
                        Key.Enter, Key.DirectionCenter -> {
                            launchVoiceSearch(query)
                            runCatching { searchFieldRequester.requestFocus() }
                            true
                        }
                        Key.DirectionRight -> {
                            runCatching { searchFieldRequester.requestFocus() }
                            true
                        }
                        Key.DirectionDown -> {
                            downRequester?.let { runCatching { it.requestFocus() } }
                            true
                        }
                        Key.DirectionLeft, Key.DirectionUp -> true
                        else -> false
                    }
                }
            }
    } else {
        Modifier
    }

    val v6 = LocalHulkV6Colors.current
    val tvUnit = sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics.current.unitDp
    val compactPhone = sa.hulksa.player.ui.adaptive.LocalAdaptiveUi.current.screenWidthDp < 600
    Box(
        modifier = modifier
            .size(
                when {
                    isTv -> (tvUnit * 2.95f).dp
                    compactPhone -> 36.dp
                    else -> 40.dp
                },
            )
            .then(tvFocusModifier)
            .clip(CircleShape)
            .background(v6.utility)
            .then(
                if (isTv) {
                    Modifier.v6FocusEdge(
                        shape = CircleShape,
                        visible = focused,
                        unitDp = tvUnit,
                        isTelevision = true,
                    )
                } else {
                    Modifier.goldFocusEdge(shape = CircleShape, visible = focused)
                },
            )
            .border(
                width = if (focused) 0.dp else 1.dp,
                color = if (focused) Color.Transparent else v6.rule,
                shape = CircleShape,
            )
            .semantics { contentDescription = "بحث صوتي" }
            .clickable(role = Role.Button) {
                launchVoiceSearch(query)
                if (isTv) runCatching { searchFieldRequester.requestFocus() }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Mic,
            contentDescription = null,
            tint = Color(0xFFDFDACE),
            modifier = Modifier.size(
                when {
                    isTv -> (tvUnit * 1.47f).dp
                    compactPhone -> 18.dp
                    else -> 20.dp
                },
            ),
        )
    }
}
