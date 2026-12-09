package com.hora.jnana.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.hora.jnana.DataStoreManager
import com.hora.jnana.R
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.DateUtils
import com.hora.jnana.utils.NetworkUtils
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class TutorialOverlayState(
    val currentStep: Int = 0,
    val rects: List<Rect> = emptyList(),
    val settingsTileRect: Rect = Rect.Zero,
    val lang: String = "en",
    val onNext: () -> Unit = {},
    val onBack: () -> Unit = {},
    val onSkip: () -> Unit = {}
)

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel,
    location: Pair<Double, Double>?,
    locationName: String?,
    locationMode: String,
    lang: String = "en",
    forceTutorial: Boolean = false,
    onTutorialStateChange: (TutorialOverlayState?) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dataStoreManager = remember { DataStoreManager(context) }
    val tutorialShown by dataStoreManager.tutorialShownFlow.collectAsState(initial = true)

    var showWelcomeDialog by remember { mutableStateOf(false) }
    var isTutorialActive by remember { mutableStateOf(false) }
    var currentTutorialStep by remember { mutableIntStateOf(0) }
    var showWidgetPreview by remember { mutableStateOf(false) }

    var locationCardRect by remember { mutableStateOf(Rect.Zero) }
    var horaCardRect by remember { mutableStateOf(Rect.Zero) }
    var summaryCardRect by remember { mutableStateOf(Rect.Zero) }
    var menuGridRect by remember { mutableStateOf(Rect.Zero) }
    var settingsIconRect by remember { mutableStateOf(Rect.Zero) }
    var settingsTileRect by remember { mutableStateOf(Rect.Zero) }

    var hasHandledForcedTutorial by rememberSaveable { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val isWide = screenWidthDp >= 600
    val celestial = LocalCelestialColors.current

    LaunchedEffect(forceTutorial) {
        if (forceTutorial && !hasHandledForcedTutorial) {
            isTutorialActive = true
            currentTutorialStep = 0
            hasHandledForcedTutorial = true
        }
    }

    LaunchedEffect(tutorialShown) {
        if (!tutorialShown && !forceTutorial) {
            showWelcomeDialog = true
        }
    }

    val quantizedLocation = remember(location) {
        if (location == null) return@remember null
        val lat = (location.first * 1000).toInt() / 1000.0
        val lon = (location.second * 1000).toInt() / 1000.0
        lat to lon
    }

    var remainingDisplay by remember { mutableStateOf(state.remaining) }

    LaunchedEffect(state.horaEndsAt, state.remaining) {
        while (true) {
            val endsAtStr = state.horaEndsAt
            if (endsAtStr != null) {
                val endsAt = DateUtils.parseToMillis(endsAtStr)
                if (endsAt > 0) {
                    val now = System.currentTimeMillis()
                    if (now < endsAt) {
                        val diffMinutes = (endsAt - now) / 60000
                        remainingDisplay = if (diffMinutes > 0) "$diffMinutes min" else "< 1 min"
                    } else {
                        remainingDisplay = "0 min"
                        if (NetworkUtils.isOnline(context)) {
                            if (locationMode == "gps" && quantizedLocation != null) {
                                viewModel.refreshHoraOnly(context, quantizedLocation.first, quantizedLocation.second, null)
                            } else if (locationMode == "manual") {
                                viewModel.refreshHoraOnly(context, null, null, locationName)
                            }
                        }
                    }
                } else {
                    remainingDisplay = state.remaining
                }
            } else {
                remainingDisplay = state.remaining
            }
            delay(10000)
        }
    }

    LaunchedEffect(currentTutorialStep) {
        if (isTutorialActive && currentTutorialStep == 4) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    LaunchedEffect(
        isTutorialActive,
        currentTutorialStep,
        locationCardRect,
        horaCardRect,
        summaryCardRect,
        menuGridRect,
        settingsIconRect,
        settingsTileRect,
        lang
    ) {
        if (isTutorialActive) {
            onTutorialStateChange(
                TutorialOverlayState(
                    currentStep = currentTutorialStep,
                    rects = listOf(locationCardRect, horaCardRect, summaryCardRect, menuGridRect, settingsIconRect),
                    settingsTileRect = settingsTileRect,
                    lang = lang,
                    onNext = {
                        if (currentTutorialStep < 4) {
                            currentTutorialStep++
                        } else {
                            isTutorialActive = false
                            showWidgetPreview = true
                        }
                    },
                    onBack = {
                        if (currentTutorialStep > 0) {
                            currentTutorialStep--
                        }
                    },
                    onSkip = {
                        isTutorialActive = false
                        scope.launch { dataStoreManager.saveTutorialShown(true) }
                    }
                )
            )
        } else {
            onTutorialStateChange(null)
        }
    }

    DisposableEffect(Unit) {
        onDispose { onTutorialStateChange(null) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                ObservatoryTopBar(
                    title = TranslationUtils.translate("HoraJnana", lang),
                    showAppIcon = true,
                    actions = {
                        IconButton(
                            onClick = { navController.navigate("settings") },
                            enabled = !isTutorialActive,
                            modifier = Modifier.onGloballyPositioned { coords ->
                                settingsIconRect = Rect(coords.positionInRoot(), coords.size.toSize())
                            }
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Location Selector Pill
                    LocationCard(
                        name = locationName,
                        mode = locationMode,
                        lang = lang,
                        enabled = !isTutorialActive,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            locationCardRect = Rect(coords.positionInRoot(), coords.size.toSize())
                        }
                    ) {
                        navController.navigate("locations")
                    }

                    // Current Hora Celestial Hero Card
                    HomeHoraHeroCard(
                        horaSymbol = state.horaSymbol,
                        horaName = state.hora,
                        remainingDisplay = remainingDisplay,
                        lastUpdated = state.lastUpdated,
                        isOfflineAtZero = remainingDisplay == "0 min" && !NetworkUtils.isOnline(context),
                        lang = lang,
                        enabled = !isTutorialActive,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            horaCardRect = Rect(coords.positionInRoot(), coords.size.toSize())
                        },
                        onClick = { navController.navigate("hora_detail") }
                    )

                    // Today's Snapshot Grid Card
                    SummaryCard(
                        state = state,
                        lang = lang,
                        isWide = isWide,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            summaryCardRect = Rect(coords.positionInRoot(), coords.size.toSize())
                        }
                    )

                    // Bento Grid Eyebrow
                    Text(
                        text = TranslationUtils.translate("Explore Modules", lang).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Bento Module Grid (8 items)
                    Column(
                        modifier = Modifier.onGloballyPositioned { coords ->
                            menuGridRect = Rect(coords.positionInRoot(), coords.size.toSize())
                        },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val menuItems = listOf(
                            MenuItem(TranslationUtils.translate("Panchanga", lang), Icons.Default.CalendarMonth, "panchanga_detail"),
                            MenuItem(TranslationUtils.translate("Hora", lang), Icons.Default.Schedule, "hora_detail"),
                            MenuItem(TranslationUtils.translate("Solar & Celestial", lang), Icons.Default.WbSunny, "solar_celestial"),
                            MenuItem(TranslationUtils.translate("Muhurta", lang), Icons.Default.Timer, "muhurta"),
                            MenuItem(TranslationUtils.translate("Transit Kundali", lang), Icons.Default.Map, "transit_kundali"),
                            MenuItem(TranslationUtils.translate("Birth Kundali", lang), Icons.Default.Person, "birth_kundali"),
                            MenuItem(TranslationUtils.translate("Match Making", lang), Icons.Default.Favorite, "match_making"),
                            MenuItem(TranslationUtils.translate("Settings", lang), Icons.Default.Settings, "settings")
                        )

                        val columns = if (isWide) 4 else 2
                        menuItems.chunked(columns).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { item ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        MenuCard(
                                            item = item,
                                            enabled = !isTutorialActive,
                                            modifier = if (item.route == "settings") {
                                                Modifier.onGloballyPositioned { coords ->
                                                    settingsTileRect = Rect(coords.positionInRoot(), coords.size.toSize())
                                                }
                                            } else Modifier
                                        ) {
                                            navController.navigate(item.route)
                                        }
                                    }
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (state.isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                }

                if (state.error != null) {
                    PersistentErrorBox(
                        error = state.error!!,
                        lang = lang,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        if (showWelcomeDialog) {
            AlertDialog(
                onDismissRequest = {
                    showWelcomeDialog = false
                    scope.launch { dataStoreManager.saveTutorialShown(true) }
                },
                shape = RoundedCornerShape(26.dp),
                title = { Text(if (lang == "kn") "ಸ್ವಾಗತ!" else "Welcome!", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        if (lang == "kn") "ನೀವು ಅಪ್ಲಿಕೇಶನ್ ಟ್ಯುಟೋರಿಯಲ್ ಮೂಲಕ ಹೋಗಲು ಬಯಸುವಿರಾ?"
                        else "Would you like to go through the app tutorial?",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showWelcomeDialog = false
                            isTutorialActive = true
                            scope.launch { dataStoreManager.saveTutorialShown(true) }
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(if (lang == "kn") "ಹೌದು" else "Yes")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showWelcomeDialog = false
                            scope.launch { dataStoreManager.saveTutorialShown(true) }
                        }
                    ) {
                        Text(if (lang == "kn") "ಬೇಡ" else "Skip")
                    }
                }
            )
        }

        if (showWidgetPreview) {
            Dialog(onDismissRequest = {
                showWidgetPreview = false
                scope.launch { dataStoreManager.saveTutorialShown(true) }
            }) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, celestial.borderStrong),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (lang == "kn") "ಹೋಮ್ ಸ್ಕ್ರೀನ್ ವಿಜೆಟ್" else "Home Screen Widget",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Image(
                            painter = painterResource(id = R.drawable.preview_hora_widget),
                            contentDescription = "Widget Preview",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, celestial.borderStrong, RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (lang == "kn")
                                "ನೀವು ನಿಮ್ಮ ಹೋಮ್ ಸ್ಕ್ರೀನ್‌ಗೆ ಹೋರಾ ವಿಜೆಟ್ ಅನ್ನು ಸೇರಿಸಬಹುದು, ಇದು ಕ್ರಿಯಾತ್ಮಕವಾಗಿ ನವೀಕರಿಸಲ್ಪಡುತ್ತದೆ."
                            else "You can also add a Hora widget to your home screen which updates dynamically.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (lang == "kn")
                                "ಹೇಗೆ ಸೇರಿಸುವುದು: ಹೋಮ್ ಸ್ಕ್ರೀನ್ ಮೇಲೆ ಲಾಂಗ್ ಪ್ರೆಸ್ ಮಾಡಿ, 'ವಿಜೆಟ್ಸ್' ಆಯ್ಕೆಮಾಡಿ, 'HoraJnana' ಗಾಗಿ ಹುಡುಕಿ ಮತ್ತು ವಿಜೆಟ್ ಅನ್ನು ಎಳೆಯಿರಿ. ನೀವು ಅದನ್ನು ನಿಮಗೆ ಬೇಕಾದಂತೆ ಮರುಗಾತ್ರಗೊಳಿಸಬಹುದು."
                            else "How to add: Long press on your home screen, select 'Widgets', search for 'HoraJnana', and drag the widget to your screen. You can then resize it as you like.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = {
                                showWidgetPreview = false
                                scope.launch { dataStoreManager.saveTutorialShown(true) }
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(if (lang == "kn") "ಮುಗಿಸಿ" else "Finish", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(quantizedLocation, locationName, locationMode, lang) {
        if (locationMode == "gps") {
            viewModel.refresh(context, quantizedLocation?.first, quantizedLocation?.second, null, force = false)
        } else {
            viewModel.refresh(context, null, null, locationName, force = false)
        }
    }
}

@Composable
fun LocationCard(
    name: String?,
    mode: String,
    lang: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ObservatoryCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        onClick = if (enabled) onClick else null,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (mode == "gps") TranslationUtils.translate("Current Location", lang) else name ?: "Unknown",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text(
                            text = if (mode == "gps") "GPS Tracking" else "Manual Location",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            PillBadge(text = TranslationUtils.translate("Change", lang))
        }
    }
}

@Composable
fun HomeHoraHeroCard(
    horaSymbol: String,
    horaName: String,
    remainingDisplay: String,
    lastUpdated: String,
    isOfflineAtZero: Boolean,
    lang: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val celestial = LocalCelestialColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, primary.copy(alpha = 0.26f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.20f),
                            primary.copy(alpha = 0.06f),
                            surface
                        )
                    )
                )
        ) {
            // Decorative concentric celestial orbit rings
            Canvas(
                modifier = Modifier.matchParentSize()
            ) {
                val r = 95.dp.toPx()
                val c = Offset(size.width - 63.dp.toPx(), 63.dp.toPx())
                drawCircle(
                    color = primary.copy(alpha = 0.18f),
                    radius = r * 0.88f,
                    center = c,
                    style = Stroke(
                        width = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 14f), 0f)
                    )
                )
                drawCircle(
                    color = primary.copy(alpha = 0.18f),
                    radius = r * 0.64f,
                    center = c,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawCircle(
                    color = primary.copy(alpha = 0.18f),
                    radius = r * 0.38f,
                    center = c,
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)
                    )
                )
                drawCircle(
                    color = primary.copy(alpha = 0.28f),
                    radius = 4.dp.toPx(),
                    center = Offset(c.x, c.y - r * 0.88f)
                )
                drawCircle(
                    color = primary.copy(alpha = 0.28f),
                    radius = 3.5.dp.toPx(),
                    center = Offset(c.x + r * 0.56f, c.y + r * 0.30f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = TranslationUtils.translate("Current Hora", lang).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = primary
                        )
                    }
                    PillBadge(text = "${TranslationUtils.translate("Timeline", lang)} →")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$horaSymbol $horaName".trim(),
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, celestial.border),
                        shadowElevation = 1.dp
                    ) {
                        Text(
                            text = "${TranslationUtils.translate("Remaining", lang)}: $remainingDisplay",
                            style = MaterialTheme.typography.bodyMedium.merge(HoraMonoStyle),
                            fontWeight = FontWeight.Bold,
                            color = primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                if (isOfflineAtZero) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${TranslationUtils.translate("Updated", lang)}: $lastUpdated",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class MenuItem(val title: String, val icon: ImageVector, val route: String)

@Composable
fun MenuCard(
    item: MenuItem,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ObservatoryCard(
        modifier = modifier.height(140.dp),
        shape = RoundedCornerShape(20.dp),
        onClick = if (enabled) onClick else null,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SummaryCard(
    state: PanchangaState,
    lang: String,
    isWide: Boolean = false,
    modifier: Modifier = Modifier
) {
    ObservatoryCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        val tiles = listOf(
            Triple(Icons.Default.NightsStay, TranslationUtils.translate("Tithi", lang), state.tithi),
            Triple(Icons.Default.CalendarMonth, TranslationUtils.translate("Vara", lang), state.vara),
            Triple(Icons.Default.WbSunny, TranslationUtils.translate("Sunrise", lang), state.sunrise),
            Triple(Icons.Default.WbTwilight, TranslationUtils.translate("Sunset", lang), state.sunset)
        )
        val cols = if (isWide) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.chunked(cols).forEach { rowTiles ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowTiles.forEach { (icon, label, value) ->
                        SummaryMetricTile(
                            icon = icon,
                            label = label,
                            value = value,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val celestial = LocalCelestialColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, celestial.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.merge(HoraMonoStyle),
                    fontWeight = FontWeight.Bold,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun TutorialOverlay(
    currentStep: Int,
    rects: List<Rect>,
    settingsTileRect: Rect = Rect.Zero,
    lang: String,
    topPadding: Dp = 0.dp,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    val highlightRect = rects.getOrNull(currentStep) ?: Rect.Zero
    val isSettingsStep = currentStep == 4
    val activeRect = if (isSettingsStep && settingsTileRect != Rect.Zero) settingsTileRect else highlightRect
    val padding = 6.dp
    val cornerRadius = 16.dp
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {}
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val paddingPx = padding.toPx()
            val radiusPx = cornerRadius.toPx()

            val path = Path().apply {
                addRect(Rect(0f, 0f, size.width, size.height))
                if (activeRect != Rect.Zero) {
                    addRoundRect(
                        RoundRect(
                            rect = activeRect.inflate(paddingPx),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx)
                        )
                    )
                }
                fillType = PathFillType.EvenOdd
            }

            drawPath(path, color = Color.Black.copy(alpha = 0.74f))
        }

        TutorialTooltip(
            step = currentStep,
            highlightRect = activeRect,
            lang = lang,
            onNext = onNext,
            onBack = onBack,
            onSkip = onSkip
        )
    }
}

@Composable
fun TutorialTooltip(
    step: Int,
    highlightRect: Rect,
    lang: String,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val density = androidx.compose.ui.platform.LocalDensity.current
    val celestial = LocalCelestialColors.current

    val description = when (step) {
        0 -> if (lang == "kn") "ಇಲ್ಲಿ ನಿಮ್ಮ ಪ್ರಸ್ತುತ ಸ್ಥಳವನ್ನು ನೋಡಬಹುದು. ಸ್ಥಳವನ್ನು ಬದಲಾಯಿಸಲು ಇದರ ಮೇಲೆ ಕ್ಲಿಕ್ ಮಾಡಿ." else "Here you can see your current location. Click to change it."
        1 -> if (lang == "kn") "ಇದು ಪ್ರಸ್ತುತ ಹೋರಾ ಮತ್ತು ಅದು ಮುಗಿಯಲು ಉಳಿದಿರುವ ಸಮಯವನ್ನು ತೋರಿಸುತ್ತದೆ." else "This shows the current Hora and the time remaining for it to end."
        2 -> if (lang == "kn") "ಇದು ಇಂದಿನ ತಿಥಿ, ವಾರ, ಸೂರ್ಯೋದಯ ಮತ್ತು ಸೂರ್ಯಾಸ್ತದ ವಿವರಗಳನ್ನು ನೀಡುತ್ತದೆ." else "This provides today's Tithi, Vara, Sunrise, and Sunset details."
        3 -> if (lang == "kn") "ವಿವಿಧ ಜ್ಯೋತಿಷ್ಯ ವೈಶಿಷ್ಟ್ಯಗಳನ್ನು ಅನ್ವೇಷಿಸಲು ಈ ಬಟನ್‌ಗಳನ್ನು ಬಳಸಿ." else "Use these buttons to explore various astrological features."
        4 -> if (lang == "kn") "ಅಪ್ಲಿಕೇಶನ್ ಸೆಟ್ಟಿಂಗ್‌ಗಳನ್ನು ಬದಲಾಯಿಸಲು ಇಲ್ಲಿ ಕ್ಲಿಕ್ ಮಾಡಿ. ಇಲ್ಲಿಂದ ನೀವು ಮತ್ತೆ ಟ್ಯುಟೋರಿಯಲ್ ನೋಡಬಹುದು." else "Click here to change app settings. You can watch the tutorial again from here."
        else -> ""
    }

    val centerInDp = with(density) { highlightRect.center.y.toDp() }
    val isTopHalf = centerInDp < (screenHeight / 2)

    val alignment = if (step == 4) Alignment.TopCenter else if (isTopHalf) Alignment.BottomCenter else Alignment.TopCenter
    val topPadding = if (step == 4 || !isTopHalf) 90.dp else 0.dp
    val bottomPadding = if (isTopHalf && step != 4) 40.dp else 0.dp

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .align(alignment)
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 16.dp)
                .padding(top = topPadding, bottom = bottomPadding),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, celestial.borderStrong),
            shadowElevation = 10.dp
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                PillBadge(text = "${step + 1} / 5", mono = true)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onSkip) {
                        Text(if (lang == "kn") "ಬಿಟ್ಟುಬಿಡಿ" else "Skip", fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (step > 0) {
                            TextButton(onClick = onBack) {
                                Text(if (lang == "kn") "ಹಿಂದಕ್ಕೆ" else "Back", fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = onNext,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (step == 4) {
                                    if (lang == "kn") "ಮುಗಿಸಿ" else "Finish"
                                } else {
                                    if (lang == "kn") "ಮುಂದೆ" else "Next"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
