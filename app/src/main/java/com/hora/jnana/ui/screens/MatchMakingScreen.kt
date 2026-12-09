package com.hora.jnana.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.hora.jnana.models.KootaInfo
import com.hora.jnana.models.MatchMakingResponse
import com.hora.jnana.models.SavedKundali
import com.hora.jnana.ui.components.SavedKundalisDialog
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MatchMakingScreen(
    navController: NavController,
    viewModel: MatchMakingViewModel,
    lang: String = "en",
    savePath: String? = null
) {
    val state by viewModel.state.collectAsState()

    var showGroomDialog by remember { mutableStateOf(false) }
    var showBrideDialog by remember { mutableStateOf(false) }
    var profileToDelete by remember { mutableStateOf<Uri?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Match Making", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "match_making") {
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.result == null) {
                    SelectionSection(
                        groom = state.groom,
                        bride = state.bride,
                        onSelectGroom = { showGroomDialog = true; viewModel.loadSavedFiles(savePath) },
                        onSelectBride = { showBrideDialog = true; viewModel.loadSavedFiles(savePath) },
                        lang = lang
                    )

                    Button(
                        onClick = { viewModel.submit(lang) },
                        enabled = state.groom != null && state.bride != null && !state.isLoading,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = TranslationUtils.translate("Submit", lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                } else {
                    MinimizedSelectionBar(
                        groomName = state.groom?.name ?: "",
                        brideName = state.bride?.name ?: "",
                        onReset = { viewModel.resetResult() },
                        lang = lang
                    )

                    MatchResultContent(state.result!!, lang)
                }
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

    if (showGroomDialog) {
        SavedKundalisDialog(
            onDismiss = { showGroomDialog = false },
            savedKundalis = state.savedProfiles,
            isListing = state.isListingFiles,
            onSelect = { uri -> viewModel.selectGroom(uri) },
            onDelete = { profileToDelete = it },
            onAddProfile = { n, d, t, p -> viewModel.savePartialProfile(n, d, t, p) },
            onUpdateProfile = { uri, n, d, t, p -> viewModel.updatePartialProfile(uri, n, d, t, p, savePath) },
            lang = lang,
            locations = state.locations,
            onToggleAddForm = { if (it && state.locations.isEmpty()) viewModel.fetchLocations() },
            error = state.error,
            success = state.success,
            onClearSuccess = { viewModel.clearSuccess() }
        )
    }

    if (showBrideDialog) {
        SavedKundalisDialog(
            onDismiss = { showBrideDialog = false },
            savedKundalis = state.savedProfiles,
            isListing = state.isListingFiles,
            onSelect = { uri -> viewModel.selectBride(uri) },
            onDelete = { profileToDelete = it },
            onAddProfile = { n, d, t, p -> viewModel.savePartialProfile(n, d, t, p) },
            onUpdateProfile = { uri, n, d, t, p -> viewModel.updatePartialProfile(uri, n, d, t, p, savePath) },
            lang = lang,
            locations = state.locations,
            onToggleAddForm = { if (it && state.locations.isEmpty()) viewModel.fetchLocations() },
            error = state.error,
            success = state.success,
            onClearSuccess = { viewModel.clearSuccess() }
        )
    }

    if (profileToDelete != null) {
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text(TranslationUtils.translate("Delete Saved Kundali?", lang), fontWeight = FontWeight.Bold) },
            text = { Text(TranslationUtils.translate("Are you sure you want to delete this kundali?", lang)) },
            confirmButton = {
                Button(
                    onClick = {
                        val uri = profileToDelete!!
                        profileToDelete = null
                        viewModel.deleteSavedProfile(uri, savePath)
                        scope.launch { snackbarHostState.showSnackbar(if (lang == "kn") "ಅಳಿಸಲಾಗಿದೆ" else "Deleted") }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(TranslationUtils.translate("Delete", lang)) }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) {
                    Text(TranslationUtils.translate("Cancel", lang))
                }
            }
        )
    }
}

@Composable
fun SelectionSection(
    groom: SavedKundali?,
    bride: SavedKundali?,
    onSelectGroom: () -> Unit,
    onSelectBride: () -> Unit,
    lang: String
) {
    val isTwoCol = LocalConfiguration.current.screenWidthDp >= 600
    val groomBox: @Composable () -> Unit = {
        SelectionBox(
            label = TranslationUtils.translate("Select Groom's Kundali", lang),
            profile = groom,
            onClick = onSelectGroom,
            icon = Icons.Default.Person,
            lang = lang
        )
    }
    val brideBox: @Composable () -> Unit = {
        SelectionBox(
            label = TranslationUtils.translate("Select Bride's Kundali", lang),
            profile = bride,
            onClick = onSelectBride,
            icon = Icons.Default.PersonOutline,
            lang = lang
        )
    }

    if (isTwoCol) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) { groomBox() }
            Box(modifier = Modifier.weight(1f)) { brideBox() }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            groomBox()
            brideBox()
        }
    }
}

@Composable
fun SelectionBox(
    label: String,
    profile: SavedKundali?,
    onClick: () -> Unit,
    icon: ImageVector,
    lang: String
) {
    val subText = if (profile != null) {
        val locPart = if (!profile.locationName.isNullOrBlank()) " · ${profile.locationName}" else ""
        "${profile.date} · ${profile.time}$locPart"
    } else {
        TranslationUtils.translate("Tap to pick from Saved Kundalis", lang)
    }

    val boxContent: @Composable ColumnScope.() -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = profile?.name?.ifBlank { null } ?: TranslationUtils.translate("Not Selected", lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (profile != null) {
        PrimaryGradientCard(
            onClick = onClick,
            contentPadding = PaddingValues(18.dp),
            content = boxContent
        )
    } else {
        ObservatoryCard(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            onClick = onClick,
            contentPadding = PaddingValues(18.dp),
            content = boxContent
        )
    }
}

@Composable
fun MinimizedSelectionBar(groomName: String, brideName: String, onReset: () -> Unit, lang: String) {
    ObservatoryCard(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "$groomName & $brideName",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onReset,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = TranslationUtils.translate("Change", lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MatchResultContent(result: MatchMakingResponse, lang: String) {
    val obtained = result.gunaMilan.totalPoints
    val maxPts = result.gunaMilan.maxPoints.coerceAtLeast(1.0)
    val ratio = (obtained / maxPts).toFloat().coerceIn(0f, 1f)
    val primary = MaterialTheme.colorScheme.primary
    val isTwoCol = LocalConfiguration.current.screenWidthDp >= 600

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Radial Guna Milan Score Card
        PrimaryGradientCard(
            shape = RoundedCornerShape(26.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(148.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 11.dp.toPx()
                        drawArc(
                            color = primary.copy(alpha = 0.16f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primary,
                            startAngle = -90f,
                            sweepAngle = 360f * ratio,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.US, "%.1f", obtained),
                            style = MaterialTheme.typography.displayMedium.merge(HoraMonoStyle),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "/ ${String.format(Locale.US, "%.1f", result.gunaMilan.maxPoints)}",
                            style = MaterialTheme.typography.labelSmall.merge(HoraMonoStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = result.gunaMilan.result,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = primary,
                    textAlign = TextAlign.Center
                )
                if (result.gunaMilan.summaryMessage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = result.gunaMilan.summaryMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.widthIn(max = 540.dp)
                    )
                }
            }
        }

        // 8 Kootas Bento Grid
        val kootaList = result.kootas.values.toList()
        if (isTwoCol) {
            kootaList.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { koota ->
                        Box(modifier = Modifier.weight(1f)) {
                            KootaCard(koota, lang)
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            kootaList.forEach { koota ->
                KootaCard(koota, lang)
            }
        }
    }
}

@Composable
fun KootaCard(koota: KootaInfo, lang: String) {
    val maxPts = koota.maxPoints.coerceAtLeast(1.0)
    val pct = (koota.obtainedPoints / maxPts).toFloat().coerceIn(0f, 1f)
    val title = "${TranslationUtils.translate(koota.name, lang)} ${TranslationUtils.translate("Koota", lang)}"

    ObservatoryCard {
        SectionHeaderRow(
            title = title,
            badgeText = "${String.format(Locale.US, "%.1f", koota.obtainedPoints)} / ${String.format(Locale.US, "%.1f", koota.maxPoints)}"
        )

        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        DetailRow(TranslationUtils.translate("Groom Attribute", lang), koota.groomAttribute)
        DetailRow(TranslationUtils.translate("Bride Attribute", lang), koota.brideAttribute, showDivider = false)

        if (koota.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = koota.description,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}
