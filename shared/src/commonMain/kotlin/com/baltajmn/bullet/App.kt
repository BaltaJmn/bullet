package com.baltajmn.bullet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.baltajmn.bullet.billing.Billing
import com.baltajmn.bullet.data.BobbinRepository
import com.baltajmn.bullet.data.Lock
import com.baltajmn.bullet.data.PREF_GUIDE_SEEN
import com.baltajmn.bullet.data.NEW_SESSION_AFTER_MINUTES
import com.baltajmn.bullet.data.CALM_BEFORE_ASK_MS
import com.baltajmn.bullet.data.Offers
import com.baltajmn.bullet.data.RATING_WAIT_MS
import com.baltajmn.bullet.data.askReviewIfDue
import com.baltajmn.bullet.data.noteFirstLaunch
import com.baltajmn.bullet.data.Prefs
import com.baltajmn.bullet.ads.AdTray
import com.baltajmn.bullet.ads.Ads
import com.baltajmn.bullet.data.Reminders
import com.baltajmn.bullet.data.Route
import com.baltajmn.bullet.data.syncWidgets
import com.baltajmn.bullet.i18n.S
import com.baltajmn.bullet.model.FUTURE_MONTHS
import com.baltajmn.bullet.model.FUTURE_MONTHS_MAX
import com.baltajmn.bullet.model.Place
import com.baltajmn.bullet.model.ReviewScope
import com.baltajmn.bullet.model.monthOf
import com.baltajmn.bullet.ui.CollectionScreen
import com.baltajmn.bullet.ui.EntrySheetHost
import com.baltajmn.bullet.ui.EntrySheetState
import com.baltajmn.bullet.ui.FutureReviewScreen
import com.baltajmn.bullet.ui.FutureScreen
import com.baltajmn.bullet.ui.Glyph
import com.baltajmn.bullet.ui.GlyphIcon
import com.baltajmn.bullet.ui.GuideScreen
import com.baltajmn.bullet.ui.IndexScreen
import com.baltajmn.bullet.ui.KeyScreen
import com.baltajmn.bullet.ui.LockScreen
import com.baltajmn.bullet.ui.MonthScreen
import com.baltajmn.bullet.ui.NotebookScreen
import com.baltajmn.bullet.ui.YearSummaryScreen
import com.baltajmn.bullet.ui.SiblingReviewScreen
import com.baltajmn.bullet.data.ReadBackup
import com.baltajmn.bullet.data.ImportProblem
import com.baltajmn.bullet.data.ListPacket
import com.baltajmn.bullet.data.PacketRead
import com.baltajmn.bullet.data.readPacket
import com.baltajmn.bullet.ui.MessageDialog
import com.baltajmn.bullet.ui.ReceiveSheet
import com.baltajmn.bullet.ui.importProblemText
import com.baltajmn.bullet.ui.KeyAction
import com.baltajmn.bullet.ui.keyAction
import com.baltajmn.bullet.data.onIos
import com.baltajmn.bullet.i18n.systemFirstDayOfWeek
import com.baltajmn.bullet.model.firstDayOfWeek
import com.baltajmn.bullet.model.lastWeekAllowed
import com.baltajmn.bullet.model.monthsWithContent
import com.baltajmn.bullet.model.weekStart
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import com.baltajmn.bullet.ui.LinkText
import com.baltajmn.bullet.ui.proOr
import com.baltajmn.bullet.ui.Paywall
import com.baltajmn.bullet.ui.ProDialog
import com.baltajmn.bullet.ui.SyncConflictDialog
import com.baltajmn.bullet.data.Sync
import com.baltajmn.bullet.ui.ReviewScreen
import com.baltajmn.bullet.ui.SearchScreen
import com.baltajmn.bullet.ui.SettingsScreen
import com.baltajmn.bullet.ui.TodayScreen
import com.baltajmn.bullet.ui.theme.BobbinTheme
import com.baltajmn.bullet.ui.theme.Type
import com.baltajmn.bullet.ui.theme.activeCover
import com.baltajmn.bullet.ui.theme.coverSoft
import com.baltajmn.bullet.ui.theme.page
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.monthsUntil

/**
 * Eleven destinations and no more (SPEC 5, docs/pantallas.md 3): four tabs at the bottom, and
 * everything else opens as a single screen above them. GUIDE is the first start's only one that
 * opens on its own (docs/pantallas.md 13.1).
 */
enum class Screen { TODAY, MONTH, FUTURE, INDEX, COLLECTION, REVIEW, SEARCH, KEY, SETTINGS, GUIDE }

private val TABS = listOf(Screen.TODAY, Screen.MONTH, Screen.FUTURE, Screen.INDEX)

/** A minute in the background. Short enough to protect, long enough to answer the door (docs/tecnico.md 6.15). */
val RELOCK_AFTER = 60.seconds

/** How long the end of the guide waits for the price before it gives up on showing Pro. */
private val WELCOME_WAIT = 2.seconds

private val AD_MIN_HEIGHT = 600.dp

/** Whether coming back after [away] asks again. Stepping out to the permission dialog or a share sheet does not. */
fun relocks(lockOn: Boolean, away: Duration?): Boolean = lockOn && away != null && away >= RELOCK_AFTER

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App() {
    remember {
        noteFirstLaunch()
        Offers.begin()
        BobbinRepository.ensureLoaded()
        Ads.decide()
        Billing.configure()
        Sync.start()
    }
    val scope = rememberCoroutineScope()
    // A cold start always asks (docs/tecnico.md 6.15).
    var locked by remember { mutableStateOf(BobbinRepository.journal.settings.lockOn) }
    var backgroundAt by remember { mutableStateOf<TimeSource.Monotonic.ValueTimeMark?>(null) }
    var proCheck by remember { mutableStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        backgroundAt = TimeSource.Monotonic.markNow()
        scope.launch { BobbinRepository.flush() }
    }
    val lockOn = BobbinRepository.journal.settings.lockOn
    LaunchedEffect(lockOn) { Lock.setHidesPreview(lockOn) }

    var today by remember { mutableStateOf(BobbinRepository.today()) }
    var viewedDay by remember { mutableStateOf(today) }
    // Hoy as a week (docs/pantallas.md 23.13): kept for the session, Día at every start.
    var weekMode by remember { mutableStateOf(false) }
    var viewedWeek by remember { mutableStateOf(today) }
    var viewedMonth by remember { mutableStateOf(monthOf(today)) }
    var futureShown by remember { mutableStateOf(FUTURE_MONTHS) }
    // The place a link just pointed at, until the page that owns it has scrolled to it (docs/pantallas.md 5.5).
    var linkTo by remember { mutableStateOf<Place?>(null) }
    // Which review REVIEW is showing: a scope from one of the three lines of docs/tecnico.md 6.6, or
    // the Future Log one of 11.4, which has no scope because its queue is the Future Log itself.
    var reviewScope by remember { mutableStateOf<ReviewScope?>(null) }
    var reviewFutureLog by remember { mutableStateOf(false) }
    var reviewNotebook by remember { mutableStateOf(false) }
    var reviewYear by remember { mutableStateOf(false) }
    var reviewSibling by remember { mutableStateOf<ReadBackup.Sibling?>(null) }
    // A list someone sent, waiting on its sheet, or why it could not be read (docs/pantallas.md 23.11).
    var receiving by remember { mutableStateOf<ListPacket?>(null) }
    var receiveProblem by remember { mutableStateOf<ImportProblem?>(null) }
    var openCollection by remember { mutableStateOf<String?>(null) }
    var collectionJustCreated by remember { mutableStateOf(false) }
    // Coming back to the foreground is the only guaranteed moment a backgrounded app can catch a
    // day change (docs/tecnico.md 6.1, test 38). If Hoy was showing today, it follows to the new
    // one, and Mes to the new month; a past day or month someone was reading stays put.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (relocks(BobbinRepository.journal.settings.lockOn, backgroundAt?.elapsedNow())) locked = true
        // A long time away is a new session for the one-Pro-surface-per-session rule.
        backgroundAt?.let { Offers.resumed(away = it.elapsedNow() >= NEW_SESSION_AFTER_MINUTES.minutes) }
        backgroundAt = null
        val wasToday = viewedDay == today
        val wasThisWeek = viewedWeek == today
        val wasThisMonth = viewedMonth == monthOf(today)
        today = BobbinRepository.today()
        if (wasToday) viewedDay = today
        if (wasThisWeek) viewedWeek = today
        if (wasThisMonth) viewedMonth = monthOf(today)
        // A change of clock, of zone or of permission is only seen from here (docs/tecnico.md 6.12).
        Reminders.sync()
        // The widgets may be showing yesterday, or a Pro that the store has since confirmed (6.13).
        syncWidgets(BobbinRepository.journal, BobbinRepository.isPro, today)
        proCheck++
        Sync.later()
    }
    // A purchase or a refund on another device (docs/tecnico.md 6.16). A failure keeps the known Pro.
    LaunchedEffect(proCheck) {
        Billing.refresh()
        Ads.refreshSwitch()
    }
    // The day the reminder offer was shown on (docs/pantallas.md 6.3): it goes with the answer, with
    // the day, or with the process, and `reminderOffered` makes sure it never comes back.
    var reminderOfferOn by remember { mutableStateOf<LocalDate?>(null) }
    var focusToday by remember { mutableStateOf(0) }
    // Once per new install, when the guide ends: whoever buys does it in the first minutes, and until now had to
    // go looking for it. Only with a price at hand; a store that is slow or away leaves Hoy with its keyboard.
    var welcome by remember { mutableStateOf(false) }
    LaunchedEffect(welcome) {
        if (!welcome) return@LaunchedEffect
        val pack = withTimeoutOrNull(WELCOME_WAIT) { Billing.proPackage() }
        welcome = false
        if (pack != null && !Paywall.open) Paywall.show("welcome", onClosed = { focusToday++ }) else focusToday++
    }

    var tab by remember { mutableStateOf(Screen.TODAY) }
    // At most one screen open above the tab bar (docs/pantallas.md 3): each one owns its own
    // BackHandler, so one that still has a sheet or a dialog of its own open can close that first.
    // A failed read counts as seen: a guide shown twice is worse than one never shown.
    var overlay by remember { mutableStateOf(if (runCatching { Prefs.bool(PREF_GUIDE_SEEN) }.getOrDefault(true)) null else Screen.GUIDE) }
    // The composer underneath keeps its focus otherwise, and its keyboard stays up over Ajustes. A
    // screen that wants the keyboard (Buscar, a list just created) asks for it again in its own effect.
    val focusManager = LocalFocusManager.current
    LaunchedEffect(overlay) { if (overlay != null) focusManager.clearFocus() }

    /** [created] is true only straight from the Index's own capture row, which is when it opens focused. */
    fun goToCollection(id: String, created: Boolean) {
        openCollection = id
        collectionJustCreated = created
        overlay = Screen.COLLECTION
    }

    /**
     * Closes what is on top and forgets what it was showing, whether by touch, Esc, a shortcut or a link:
     * a review flag left behind would open the wrong screen the next time REVIEW opens.
     */
    fun closeOverlay() {
        // The guide counts as seen however it is closed, not only from its own button.
        if (overlay == Screen.GUIDE) runCatching { Prefs.setBool(PREF_GUIDE_SEEN, true) }
        overlay = null
        reviewFutureLog = false
        reviewNotebook = false
        reviewYear = false
        reviewSibling = null
        reviewScope = null
        openCollection = null
    }

    /** Hoy on today, as a day: where a shortcut, a link, the guide or a review sends someone to write. */
    fun showToday() {
        closeOverlay()
        tab = Screen.TODAY
        weekMode = false
        viewedDay = today
    }

    fun openReview(scope: ReviewScope) {
        closeOverlay()
        reviewScope = scope
        overlay = Screen.REVIEW
    }

    /** A migrated or scheduled task's link (docs/pantallas.md 5.5): the tab that owns [place], pointed at it. Colección joins with #30. */
    fun goTo(place: Place) {
        linkTo = place
        when (place) {
            is Place.Daily -> { tab = Screen.TODAY; weekMode = false; viewedDay = place.date }
            is Place.Monthly -> { tab = Screen.MONTH; viewedMonth = place.month }
            is Place.Future -> {
                tab = Screen.FUTURE
                // A task can be scheduled further out than the six blocks Futuro opens with, and the
                // link has to reach the block it actually landed in (docs/pantallas.md 8).
                val away = monthOf(today).monthsUntil(place.month)
                if (away > futureShown) futureShown = minOf(away, FUTURE_MONTHS_MAX)
            }
            is Place.InCollection -> goToCollection(place.id, created = false)
        }
    }

    // A link from a widget or the notification, whether it started the app or found it running
    // (docs/tecnico.md 7). Read and cleared at once, so a recomposition never follows it twice. With
    // the lock on it waits for the unlock, so nothing opens behind the lock screen (docs/pantallas.md 3).
    val link = Route.pending
    LaunchedEffect(link, locked) {
        if (link == null || locked) return@LaunchedEffect
        Route.pending = null
        val now = BobbinRepository.today()
        when (link.screen) {
            "today" -> {
                showToday()
                viewedDay = now
                if (link.focus) focusToday++
            }
            "review" -> openReview(ReviewScope.Day(now))
            "pro" -> {
                closeOverlay()
                tab = Screen.TODAY
                viewedDay = now
                Paywall.show("link")
            }
            "receive" -> when (val read = readPacket(link.payload.orEmpty())) {
                is PacketRead.Ok -> receiving = read.packet
                PacketRead.TooNew -> receiveProblem = ImportProblem.LIST_TOO_NEW
                PacketRead.Damaged -> receiveProblem = ImportProblem.LIST_DAMAGED
                PacketRead.Empty -> receiveProblem = ImportProblem.LIST_EMPTY
            }
        }
    }

    // Nothing left to pop once the overlay is closed: Mes, Futuro e Índice fall back to Hoy, and
    // Hoy looking at another day falls back to today. On today, in Hoy, this lets the system close
    // the app (docs/pantallas.md 3: "Atrás").
    BackHandler(!locked && overlay == null && (tab != Screen.TODAY || viewedDay != today || weekMode)) {
        when {
            tab != Screen.TODAY -> tab = Screen.TODAY
            weekMode -> weekMode = false
            else -> viewedDay = today
        }
    }

    // A task finished on a good day wants the rating; it waits for a calm screen (no keyboard, sheet,
    // dialog or other screen) held for a moment, and the wait restarts if anything opens meanwhile.
    val imeUp = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val calm = !locked && overlay == null && receiving == null && receiveProblem == null && !imeUp &&
        EntrySheetState.id == null && !Paywall.open && Sync.conflict == null
    // iPhone has no back button to lower the keyboard, and with it up the tabs are hidden: dragging the page,
    // or touching a gap in it, lowers it (docs/pantallas.md 3).
    val lowerOnDrag = remember(focusManager) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f) focusManager.clearFocus()
                return Offset.Zero
            }
        }
    }
    val ratingWanted = Offers.ratingWanted
    LaunchedEffect(ratingWanted, calm) {
        if (!ratingWanted || !calm) return@LaunchedEffect
        delay(CALM_BEFORE_ASK_MS)
        val fresh = kotlin.time.Clock.System.now().toEpochMilliseconds() - Offers.ratingWantedAtMs < RATING_WAIT_MS
        askReviewIfDue(goodMoment = fresh, today = BobbinRepository.today(), overlayOpen = false)
    }

    /**
     * A hardware keyboard (docs/tecnico.md 12.15): the same moves as a finger, from the root so a focused
     * composer does not swallow them. Esc closes what is on top, and otherwise does what back does.
     */
    fun onKey(action: KeyAction): Boolean {
        val first = firstDayOfWeek(BobbinRepository.journal.settings, systemFirstDayOfWeek())
        val thisMonth = monthOf(today)
        when (action) {
            KeyAction.WRITE -> { showToday(); focusToday++ }
            KeyAction.SEARCH -> overlay = Screen.SEARCH
            KeyAction.TODAY -> { closeOverlay(); tab = Screen.TODAY }
            KeyAction.MONTH -> { closeOverlay(); tab = Screen.MONTH }
            KeyAction.FUTURE -> { closeOverlay(); tab = Screen.FUTURE }
            KeyAction.INDEX -> { closeOverlay(); tab = Screen.INDEX }
            KeyAction.PREVIOUS, KeyAction.NEXT -> {
                if (overlay != null) return false
                val step = if (action == KeyAction.NEXT) 1 else -1
                when {
                    tab == Screen.TODAY && weekMode -> {
                        val next = weekStart(viewedWeek, first).plus(7 * step, DateTimeUnit.DAY)
                        if (next <= lastWeekAllowed(today, first)) viewedWeek = next
                    }
                    tab == Screen.TODAY -> {
                        val next = viewedDay.plus(step, DateTimeUnit.DAY)
                        if (next <= today.plus(1, DateTimeUnit.DAY)) viewedDay = next
                    }
                    tab == Screen.MONTH -> {
                        val next = viewedMonth.plus(step, DateTimeUnit.MONTH)
                        val oldest = (BobbinRepository.journal.monthsWithContent() + thisMonth).min()
                        if (next in oldest..thisMonth) viewedMonth = next
                    }
                    else -> return false
                }
            }
            KeyAction.BACK -> when {
                overlay != null -> closeOverlay()
                tab != Screen.TODAY -> tab = Screen.TODAY
                weekMode -> weekMode = false
                viewedDay != today -> viewedDay = today
                else -> return false
            }
        }
        return true
    }

    BobbinTheme {
        Box(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).onPreviewKeyEvent { e ->
                e.type == KeyEventType.KeyDown && !locked &&
                    keyAction(e.key, e.isMetaPressed, e.isCtrlPressed, onIos)?.let(::onKey) == true
            },
        ) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier.weight(1f).fillMaxWidth().nestedScroll(lowerOnDrag)
                        .pointerInput(focusManager) { detectTapGestures { focusManager.clearFocus() } },
                ) {
                    when (tab) {
                        Screen.TODAY -> TodayScreen(
                            today = today,
                            viewedDay = viewedDay,
                            onViewedDayChange = { viewedDay = it },
                            onSearch = { overlay = Screen.SEARCH },
                            onSettings = { overlay = Screen.SETTINGS },
                            onReview = ::openReview,
                            onNavigateTo = ::goTo,
                            reminderOfferOn = reminderOfferOn,
                            onReminderOffer = { reminderOfferOn = it },
                            focusSignal = focusToday,
                            // Under the guide the keyboard would come up behind it.
                            autoFocus = overlay != Screen.GUIDE && !welcome && !(Paywall.open && Paywall.from == "welcome"),
                            weekMode = weekMode,
                            onWeekModeChange = { weekMode = it },
                            viewedWeek = viewedWeek,
                            onViewedWeekChange = { viewedWeek = it },
                        )
                        Screen.INDEX -> IndexScreen(
                            today = today,
                            onSearch = { overlay = Screen.SEARCH },
                            onSettings = { overlay = Screen.SETTINGS },
                            onOpenMonth = { tab = Screen.MONTH; viewedMonth = it },
                            onOpenCollection = { goToCollection(it, created = false) },
                            onCreated = { goToCollection(it, created = true) },
                        )
                        Screen.FUTURE -> FutureScreen(
                            today = today,
                            shown = futureShown,
                            onShownChange = { futureShown = it },
                            onSearch = { overlay = Screen.SEARCH },
                            onSettings = { overlay = Screen.SETTINGS },
                            onNavigateTo = ::goTo,
                            linkTo = linkTo,
                            onLinkHandled = { linkTo = null },
                        )
                        Screen.MONTH -> MonthScreen(
                            today = today,
                            viewedMonth = viewedMonth,
                            onViewedMonthChange = { viewedMonth = it },
                            onSearch = { overlay = Screen.SEARCH },
                            onSettings = { overlay = Screen.SETTINGS },
                            onNavigateTo = ::goTo,
                            onReview = ::openReview,
                            onFutureReview = { reviewScope = null; reviewFutureLog = true; overlay = Screen.REVIEW },
                            linkTo = linkTo,
                            onLinkHandled = { linkTo = null },
                        )
                        else -> Unit
                    }
                }
                // The composer takes the bottom while writing (docs/pantallas.md 5.1).
                if (!imeUp) {
                    // On a phone lying down the strip would take half the page.
                    val tall = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } >= AD_MIN_HEIGHT
                    if (tall) AdTray(calm)
                    TabBar(active = tab, onSelect = { tab = it })
                }
            }

            val dismiss = { closeOverlay() }
            overlay?.let { screen ->
                val scope = reviewScope
                val collection = openCollection
                val sibling = reviewSibling
                when {
                    screen == Screen.REVIEW && reviewFutureLog -> FutureReviewScreen(today = today, onClose = dismiss)
                    // A new notebook is a review whose scope is the whole notebook (docs/pantallas.md 23.2).
                    screen == Screen.REVIEW && reviewNotebook -> NotebookScreen(
                        today = today,
                        onClose = { reviewNotebook = false; overlay = Screen.SETTINGS },
                    ) {
                        // The year summary as the last step of a new notebook (docs/pantallas.md 23.8).
                        LinkText(S.yearSummaryRow, { proOr("year_notebook") { reviewNotebook = false; reviewYear = true } })
                    }
                    screen == Screen.REVIEW && reviewYear -> YearSummaryScreen(today = today, onClose = { reviewYear = false; overlay = Screen.SETTINGS })
                    screen == Screen.REVIEW && sibling != null -> SiblingReviewScreen(sibling, today, onClose = { reviewSibling = null; overlay = Screen.SETTINGS })
                    screen == Screen.REVIEW && scope != null -> ReviewScreen(
                        scope = scope,
                        today = today,
                        onClose = dismiss,
                        onToToday = { showToday() },
                    )
                    screen == Screen.KEY -> KeyScreen(onBack = { overlay = Screen.SETTINGS })
                    screen == Screen.SETTINGS -> SettingsScreen(
                        onBack = dismiss,
                        onKey = { overlay = Screen.KEY },
                        onGuide = { overlay = Screen.GUIDE },
                        onNotebook = { reviewNotebook = true; overlay = Screen.REVIEW },
                        onYearSummary = { proOr("year") { reviewYear = true; overlay = Screen.REVIEW } },
                        onSibling = { reviewSibling = it; overlay = Screen.REVIEW },
                        onList = { receiving = it },
                    )
                    screen == Screen.GUIDE -> GuideScreen(today) {
                        val firstTime = runCatching { !Prefs.bool(PREF_GUIDE_SEEN) }.getOrDefault(false)
                        showToday()
                        if (firstTime && !BobbinRepository.isPro) welcome = true else focusToday++
                    }
                    screen == Screen.SEARCH -> SearchScreen(
                        today = today,
                        onBack = dismiss,
                        onOpenGroup = { place -> dismiss(); goTo(place) },
                        onNavigateTo = { place -> dismiss(); goTo(place) },
                    )
                    screen == Screen.COLLECTION && collection != null -> CollectionScreen(
                        id = collection,
                        today = today,
                        justCreated = collectionJustCreated,
                        onBack = dismiss,
                        onNavigateTo = { place -> dismiss(); goTo(place) },
                    )
                    // A review or a collection with nothing to show: close instead of an empty page.
                    else -> LaunchedEffect(screen) { dismiss() }
                }
            }

            // One sheet for every row of every page, so it survives the page it was opened from.
            EntrySheetHost(today, onNavigateTo = { place -> dismiss(); goTo(place) })

            if (!locked) {
                receiving?.let { packet ->
                    ReceiveSheet(packet, onDone = { id -> receiving = null; goToCollection(id, created = false) }, onClose = { receiving = null })
                }
                receiveProblem?.let { MessageDialog(title = S.importFailedTitle, text = importProblemText(it), onDismiss = { receiveProblem = null }) }
            }

            // A dialog is a window of its own and would float over the lock screen, so it waits for the unlock.
            if (Paywall.open && !locked) ProDialog()
            if (!locked) SyncConflictDialog()

            // Painted last, so it covers every screen, sheet and overlay underneath.
            if (locked) LockScreen { locked = false }
        }
    }
}

/**
 * docs/pantallas.md 3.1: four equal tabs, each an icon over its word, the active one on a wash of the
 * cover. Their scale stops at 1.5, so at 200 % the four one-word labels still fit a quarter each.
 */
@Composable
private fun TabBar(active: Screen, onSelect: (Screen) -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, minOf(density.fontScale, 1.5f))) {
        TabRow(active, onSelect)
    }
}

@Composable
private fun TabRow(active: Screen, onSelect: (Screen) -> Unit) {
    val line = MaterialTheme.colorScheme.outline
    val wash = coverSoft(activeCover(BobbinRepository.journal.settings, BobbinRepository.isPro))
    Row(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind { drawLine(line, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx()) }
            .navigationBarsPadding()
            // The line goes the whole width; the four tabs share the width of the page (docs/pantallas.md 21).
            .page()
            .padding(top = 6.dp, bottom = 6.dp),
    ) {
        TABS.forEach { screen ->
            val isActive = screen == active
            val ink = if (isActive) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
            Column(
                Modifier.weight(1f).heightIn(min = 56.dp)
                    .semantics { selected = isActive }
                    .clickable(role = Role.Tab, onClick = { onSelect(screen) }),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier.width(52.dp).height(30.dp).clip(RoundedCornerShape(15.dp)).background(if (isActive) wash else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) { GlyphIcon(tabGlyph(screen), size = 21.dp, tint = ink) }
                Text(
                    tabLabel(screen),
                    style = Type.Secondary.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = ink,
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
    }
}

private fun tabGlyph(screen: Screen): Glyph = when (screen) {
    Screen.TODAY -> Glyph.TODAY
    Screen.MONTH -> Glyph.MONTH
    Screen.FUTURE -> Glyph.FUTURE
    else -> Glyph.INDEX
}

private fun tabLabel(screen: Screen): String = when (screen) {
    Screen.TODAY -> S.tabToday
    Screen.MONTH -> S.tabMonth
    Screen.FUTURE -> S.tabFuture
    Screen.INDEX -> S.tabIndex
    else -> error("$screen is not a tab")
}
