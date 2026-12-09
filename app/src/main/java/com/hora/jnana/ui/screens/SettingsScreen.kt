package com.hora.jnana.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hora.jnana.BuildConfig
import com.hora.jnana.DataStoreManager
import com.hora.jnana.data.AuthRepository
import com.hora.jnana.ui.theme.Green40
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.update.InAppUpdateManager
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.launch

private data class PresetPaletteSwatch(
    val name: String,
    val color: Color
)

private val PRESET_PALETTES = listOf(
    PresetPaletteSwatch("green", Color(0xFF2E7D32)),
    PresetPaletteSwatch("purple", Color(0xFF6650A4)),
    PresetPaletteSwatch("yellow", Color(0xFFD97706)),
    PresetPaletteSwatch("blue", Color(0xFF1E88E5)),
    PresetPaletteSwatch("red", Color(0xFFBA1A1A))
)

@Composable
fun SettingsScreen(
    navController: NavController,
    dataStoreManager: DataStoreManager,
    authRepository: AuthRepository,
    repo: com.hora.jnana.repository.HoraRepository,
    homeViewModel: HomeViewModel,
    birthViewModel: BirthViewModel,
    location: Pair<Double, Double>?,
    locationName: String?,
    locationMode: String,
    inAppUpdateManager: InAppUpdateManager? = null
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isLoggingOut by remember { mutableStateOf(false) }
    var isBackingUp by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val currentLang by dataStoreManager.langFlow.collectAsState(initial = "en")
    val currentTheme by dataStoreManager.themeFlow.collectAsState(initial = "green")
    val currentThemeMode by dataStoreManager.themeModeFlow.collectAsState(initial = "light")
    val currentChartStyle by dataStoreManager.chartStyleFlow.collectAsState(initial = "south")
    val currentAyanamsa by dataStoreManager.ayanamsaFlow.collectAsState(initial = "lahiri")
    val customColorHex by dataStoreManager.customThemeColorFlow.collectAsState(initial = null)
    val context = LocalContext.current
    val celestial = LocalCelestialColors.current
    val isTwoColumn = LocalConfiguration.current.screenWidthDp >= 840

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            kotlinx.coroutines.delay(3000)
            successMessage = null
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            isBackingUp = true
            birthViewModel.backupKundalis(it.toString()) { success, msg ->
                isBackingUp = false
                if (success) {
                    successMessage = if (currentLang == "kn") "ಬ್ಯಾಕಪ್ ಪೂರ್ಣಗೊಂಡಿದೆ" else msg ?: "Backup successful"
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (currentLang == "kn") "ಬ್ಯಾಕಪ್ ವಿಫಲವಾಗಿದೆ" else "Backup failed: $msg"
                        )
                    }
                }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            isRestoring = true
            birthViewModel.restoreKundalis(it.toString()) { success, msg ->
                isRestoring = false
                if (success) {
                    successMessage = if (currentLang == "kn") "ಮರುಸ್ಥಾಪನೆ ಪೂರ್ಣಗೊಂಡಿದೆ" else msg ?: "Restore successful"
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (currentLang == "kn") "ಮರುಸ್ಥಾಪನೆ ವಿಫಲವಾಗಿದೆ" else "Restore failed: $msg"
                        )
                    }
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Settings", currentLang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "settings") {
                        navController.navigateUp()
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            val appearanceColumn: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // 1. Language Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        SectionHeaderRow(title = TranslationUtils.translate("Language", currentLang))
                        Spacer(modifier = Modifier.height(6.dp))
                        val options = listOf("en" to "English", "kn" to "ಕನ್ನಡ")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            options.forEach { (code, label) ->
                                SelectableTile(
                                    selected = code == currentLang,
                                    onClick = { scope.launch { dataStoreManager.saveLang(code) } },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // 2. Theme Mode Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        SectionHeaderRow(title = TranslationUtils.translate("Theme Mode", currentLang))
                        Spacer(modifier = Modifier.height(6.dp))
                        val modeOptions = listOf(
                            "light" to TranslationUtils.translate("Light", currentLang),
                            "dark" to TranslationUtils.translate("Dark", currentLang),
                            "system" to TranslationUtils.translate("System", currentLang)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            modeOptions.forEach { (mode, label) ->
                                SelectableTile(
                                    selected = mode == currentThemeMode,
                                    onClick = { scope.launch { dataStoreManager.saveThemeMode(mode) } },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                                ) {
                                    ThemeModeCircle(
                                        mode = mode,
                                        isSelected = mode == currentThemeMode
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // 3. App Colour Palette Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        var showColorWheel by remember { mutableStateOf(false) }
                        val savedCustomColor = remember(customColorHex) {
                            try {
                                customColorHex?.let { Color(android.graphics.Color.parseColor(it)) } ?: Green40
                            } catch (_: Exception) {
                                Green40
                            }
                        }
                        var previewColor by remember { mutableStateOf(savedCustomColor) }
                        LaunchedEffect(savedCustomColor) {
                            previewColor = savedCustomColor
                        }
                        val previewHex = remember(previewColor) {
                            String.format("#%06X", (0xFFFFFF and previewColor.toArgb()))
                        }

                        val badgeLabel = when {
                            showColorWheel -> previewHex
                            currentTheme == "custom" && !customColorHex.isNullOrBlank() -> customColorHex!!
                            else -> currentTheme.uppercase()
                        }
                        SectionHeaderRow(
                            title = TranslationUtils.translate("App Colour Palette", currentLang),
                            badgeText = badgeLabel
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        showColorWheel = false
                                        scope.launch {
                                            dataStoreManager.saveTheme("green")
                                            dataStoreManager.saveCustomThemeColor(null)
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Green40)
                                        .border(
                                            width = if (currentTheme == "green") 2.5.dp else 1.5.dp,
                                            color = if (currentTheme == "green") MaterialTheme.colorScheme.onSurface else celestial.borderStrong,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (currentTheme == "green") {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = TranslationUtils.translate("Reset to Default Colour", currentLang),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PRESET_PALETTES.forEach { preset ->
                                    val isSelected = currentTheme == preset.name
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(preset.color)
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.5.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                showColorWheel = false
                                                scope.launch {
                                                    dataStoreManager.saveTheme(preset.name)
                                                    dataStoreManager.saveCustomThemeColor(null)
                                                }
                                            }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Collapsible "Select Custom Colour" trigger row
                        val isCustomActive = currentTheme == "custom" || showColorWheel
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showColorWheel = !showColorWheel },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCustomActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (isCustomActive) 1.5.dp else 1.dp,
                                color = if (isCustomActive) MaterialTheme.colorScheme.primary else celestial.border
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.sweepGradient(
                                                    listOf(
                                                        Color.Red, Color.Yellow, Color.Green,
                                                        Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                                                    )
                                                )
                                            )
                                            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (currentTheme == "custom") {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(savedCustomColor)
                                                    .border(1.dp, Color.White, CircleShape)
                                            )
                                        }
                                    }
                                    Text(
                                        text = TranslationUtils.translate("Select Custom Colour", currentLang),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCustomActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = if (showColorWheel) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = if (isCustomActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = showColorWheel) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ColorWheel(
                                    modifier = Modifier
                                        .size(192.dp)
                                        .clip(CircleShape)
                                        .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                    selectedColor = previewColor,
                                    onColorPreview = { color ->
                                        previewColor = color
                                    },
                                    onColorCommit = { finalColor ->
                                        previewColor = finalColor
                                        val hex = String.format("#%06X", (0xFFFFFF and finalColor.toArgb()))
                                        scope.launch {
                                            dataStoreManager.saveTheme("custom")
                                            dataStoreManager.saveCustomThemeColor(hex)
                                        }
                                    }
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(40.dp),
                                        shape = CircleShape,
                                        color = previewColor,
                                        border = BorderStroke(2.dp, celestial.borderStrong),
                                        shadowElevation = 2.dp
                                    ) {}
                                    Text(
                                        text = previewHex,
                                        style = MaterialTheme.typography.titleSmall.merge(HoraMonoStyle),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val astrologyAndAccountColumn: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // 4. Ayanamsa Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        SectionHeaderRow(title = TranslationUtils.translate("Ayanamsa", currentLang))
                        Spacer(modifier = Modifier.height(6.dp))
                        val ayanamsaOptions = listOf(
                            "lahiri" to TranslationUtils.translate("Lahiri", currentLang),
                            "raman" to TranslationUtils.translate("Raman", currentLang),
                            "krishnamurti" to TranslationUtils.translate("Krishnamurti", currentLang),
                            "fagan_bradley" to TranslationUtils.translate("Fagan Bradley", currentLang)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ayanamsaOptions.chunked(2).forEach { rowOptions ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowOptions.forEach { (value, label) ->
                                        SelectableTile(
                                            selected = currentAyanamsa == value,
                                            onClick = { scope.launch { dataStoreManager.saveAyanamsa(value) } },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(12.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                fontWeight = if (currentAyanamsa == value) FontWeight.Bold else FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Kundali Chart Style Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        SectionHeaderRow(title = TranslationUtils.translate("Kundali Chart Style", currentLang))
                        Spacer(modifier = Modifier.height(6.dp))
                        val chartOptions = listOf(
                            "north" to TranslationUtils.translate("North", currentLang),
                            "south" to TranslationUtils.translate("South", currentLang),
                            "east" to TranslationUtils.translate("East", currentLang)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chartOptions.forEach { (style, label) ->
                                SelectableTile(
                                    selected = currentChartStyle == style,
                                    onClick = { scope.launch { dataStoreManager.saveChartStyle(style) } },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when (style) {
                                            "north" -> NorthIndianChartIcon(color = LocalContentColor.current)
                                            "south" -> SouthIndianChartIcon(color = LocalContentColor.current)
                                            "east" -> EastIndianChartIcon(color = LocalContentColor.current)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // 6. Location & Backup/Restore Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        SectionHeaderRow(
                            title = "${TranslationUtils.translate("Location", currentLang)} & ${TranslationUtils.translate("Backup & Restore Kundalis", currentLang)}"
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = { navController.navigate("locations") },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = TranslationUtils.translate("Change Location", currentLang),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { backupLauncher.launch(null) },
                                enabled = !isBackingUp && !isRestoring,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                if (isBackingUp) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(TranslationUtils.translate("Backup", currentLang), fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { restoreLauncher.launch(null) },
                                enabled = !isBackingUp && !isRestoring,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                if (isRestoring) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.SettingsBackupRestore, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(TranslationUtils.translate("Restore", currentLang), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // 7. About & Help Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        SectionHeaderRow(
                            title = TranslationUtils.translate("About", currentLang),
                            badgeText = "v${BuildConfig.VERSION_NAME}"
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { navController.navigate("licenses") },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, celestial.borderStrong),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text(TranslationUtils.translate("Licenses", currentLang), fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { navController.navigate("privacy_policy") },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, celestial.borderStrong),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text(TranslationUtils.translate("Privacy", currentLang), fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                if (inAppUpdateManager != null) {
                                    isCheckingUpdate = true
                                    inAppUpdateManager.onUpdateResultListener = { isAvailable, msg ->
                                        isCheckingUpdate = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                msg ?: if (isAvailable) {
                                                    if (currentLang == "kn") "ಅಪ್‌ಡೇಟ್ ಪ್ರಾರಂಭಿಸಲಾಗುತ್ತಿದೆ..." else "Starting update..."
                                                } else {
                                                    if (currentLang == "kn") "ನಿಮ್ಮ ಬಳಿ ಇತ್ತೀಚಿನ ಆವೃತ್ತಿಯಿದೆ" else "You are using the latest version"
                                                }
                                            )
                                        }
                                    }
                                    inAppUpdateManager.checkForUpdates(isManualCheck = true)
                                }
                            },
                            enabled = !isCheckingUpdate && inAppUpdateManager != null,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, celestial.borderStrong),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (currentLang == "kn") "ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ..." else "Checking...")
                            } else {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (currentLang == "kn") "ಅಪ್‌ಡೇಟ್ ಪರಿಶೀಲಿಸಿ" else "Check for Updates",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                navController.navigate("home?forceTutorial=true") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(TranslationUtils.translate("Show Tutorial", currentLang), fontWeight = FontWeight.Bold)
                        }
                    }

                    // 8. Cache & Session Danger Card
                    ObservatoryCard(contentPadding = PaddingValues(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val quantizedLocation = if (location == null) null else {
                                        val lat = (location.first * 1000).toInt() / 1000.0
                                        val lon = (location.second * 1000).toInt() / 1000.0
                                        lat to lon
                                    }
                                    if (locationMode == "gps" && quantizedLocation != null) {
                                        homeViewModel.refresh(context, quantizedLocation.first, quantizedLocation.second, null, force = true)
                                    } else if (locationMode == "manual") {
                                        homeViewModel.refresh(context, null, null, locationName, force = true)
                                    }
                                    successMessage = if (currentLang == "kn") "ಕ್ಯಾಶ್ ನವೀಕರಿಸಲಾಗಿದೆ" else "Cache refreshed"
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, celestial.borderStrong),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text(
                                    text = TranslationUtils.translate("Refresh Cache", currentLang),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = { showResetDialog = true },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text(
                                    text = TranslationUtils.translate("Reset Settings", currentLang),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { showLogoutDialog = true },
                            enabled = !isLoggingOut,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            if (isLoggingOut) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = MaterialTheme.colorScheme.onError,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = TranslationUtils.translate("Logout", currentLang),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (isTwoColumn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(1f)) { appearanceColumn() }
                        Box(modifier = Modifier.weight(1f)) { astrologyAndAccountColumn() }
                    }
                } else {
                    appearanceColumn()
                    Spacer(modifier = Modifier.height(14.dp))
                    astrologyAndAccountColumn()
                }
            }

            if (showResetDialog) {
                AlertDialog(
                    onDismissRequest = { showResetDialog = false },
                    shape = RoundedCornerShape(26.dp),
                    title = { Text(TranslationUtils.translate("Reset Settings", currentLang), fontWeight = FontWeight.Bold) },
                    text = { Text(TranslationUtils.translate("Are you sure you want to reset all settings to default values?", currentLang)) },
                    confirmButton = {
                        Button(
                            onClick = {
                                scope.launch {
                                    dataStoreManager.resetSettings()
                                    successMessage = if (currentLang == "kn") "ಮರುಹೊಂದಿಸಲಾಗಿದೆ" else "Settings Reset"
                                    showResetDialog = false
                                }
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(TranslationUtils.translate("Reset", currentLang))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showResetDialog = false }) {
                            Text(TranslationUtils.translate("Cancel", currentLang))
                        }
                    }
                )
            }

            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { showLogoutDialog = false },
                    shape = RoundedCornerShape(26.dp),
                    title = { Text(if (currentLang == "kn") "ಲಾಗ್ ಔಟ್" else "Logout", fontWeight = FontWeight.Bold) },
                    text = { Text(if (currentLang == "kn") "ನೀವು ಖಚಿತವಾಗಿ ಲಾಗ್ ಔಟ್ ಮಾಡಲು ಬಯಸುವಿರಾ?" else "Are you sure you want to logout?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                showLogoutDialog = false
                                if (isLoggingOut) return@Button
                                isLoggingOut = true
                                scope.launch {
                                    val result = repo.logout()
                                    if (result.isSuccess) {
                                        authRepository.clearSessionToken()
                                        navController.navigate("login") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    } else {
                                        isLoggingOut = false
                                        snackbarHostState.showSnackbar(
                                            if (currentLang == "kn") "ಲಾಗ್ ಔಟ್ ವಿಫಲವಾಗಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
                                            else "Logout failed. Please try again."
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(if (currentLang == "kn") "ಹೌದು, ಲಾಗ್ ಔಟ್" else "Yes, Logout")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog = false }) {
                            Text(if (currentLang == "kn") "ರದ್ದುಮಾಡಿ" else "Cancel")
                        }
                    }
                )
            }

            if (successMessage != null) {
                SuccessBox(
                    message = successMessage!!,
                    lang = currentLang,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
fun ThemeModeCircle(
    mode: String,
    isSelected: Boolean
) {
    val celestial = LocalCelestialColors.current
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else celestial.borderStrong
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .border(
                width = if (isSelected) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = CircleShape
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (mode) {
                "light" -> {
                    drawCircle(color = Color.White)
                    drawCircle(color = Color.LightGray, style = Stroke(width = 1.dp.toPx()))
                }
                "dark" -> {
                    drawCircle(color = Color(0xFF141815))
                }
                "system" -> {
                    drawArc(
                        color = Color.White,
                        startAngle = 90f,
                        sweepAngle = 180f,
                        useCenter = true
                    )
                    drawArc(
                        color = Color(0xFF141815),
                        startAngle = 270f,
                        sweepAngle = 180f,
                        useCenter = true
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
fun ColorWheel(
    modifier: Modifier = Modifier,
    selectedColor: Color,
    onColorPreview: (Color) -> Unit,
    onColorCommit: (Color) -> Unit
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val currentOnPreview by rememberUpdatedState(onColorPreview)
    val currentOnCommit by rememberUpdatedState(onColorCommit)

    Box(
        modifier = modifier
            .onGloballyPositioned { size = it.size }
    ) {
        if (size.width > 0) {
            val widthPx = size.width.toFloat()
            val heightPx = size.height.toFloat()
            val radius = minOf(widthPx, heightPx) / 2f
            val center = Offset(widthPx / 2f, heightPx / 2f)

            val hsv = remember(selectedColor) {
                val hsvArr = FloatArray(3)
                android.graphics.Color.colorToHSV(selectedColor.toArgb(), hsvArr)
                hsvArr
            }

            val pointerOffset = remember(hsv, radius, center) {
                val angleRad = Math.toRadians(hsv[0].toDouble())
                val distance = hsv[1] * radius
                Offset(
                    x = center.x + (distance * Math.cos(angleRad)).toFloat(),
                    y = center.y + (distance * Math.sin(angleRad)).toFloat()
                )
            }

            // Static rainbow wheel layer (never redrawn during drag)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val colors = listOf(
                    Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                )
                drawCircle(
                    brush = Brush.sweepGradient(colors, center),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }

            // Lightweight pointer + gesture layer
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(radius, center) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()

                            fun computeColor(position: Offset): Color {
                                val dx = position.x - center.x
                                val dy = position.y - center.y
                                val distance = Math.sqrt((dx * dx + dy * dy).toDouble())
                                    .toFloat()
                                    .coerceAtMost(radius)
                                val angle = Math.atan2(dy.toDouble(), dx.toDouble()) * 180.0 / Math.PI
                                val normalizedAngle = if (angle < 0) (angle + 360.0).toFloat() else angle.toFloat()
                                val newHsv = floatArrayOf(normalizedAngle, (distance / radius).coerceIn(0f, 1f), 1f)
                                return Color(android.graphics.Color.HSVToColor(newHsv))
                            }

                            var lastColor = computeColor(down.position)
                            currentOnPreview(lastColor)

                            drag(down.id) { change ->
                                lastColor = computeColor(change.position)
                                currentOnPreview(lastColor)
                                change.consume()
                            }

                            currentOnCommit(lastColor)
                        }
                    }
            ) {
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = pointerOffset,
                    style = Stroke(width = 2.5.dp.toPx())
                )
                drawCircle(
                    color = Color.Black,
                    radius = 2.5.dp.toPx(),
                    center = pointerOffset
                )
            }
        }
    }
}
