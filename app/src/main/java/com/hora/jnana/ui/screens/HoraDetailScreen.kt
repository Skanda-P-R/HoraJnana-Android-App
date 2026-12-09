package com.hora.jnana.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hora.jnana.repository.HoraRepository
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.DateUtils
import com.hora.jnana.utils.NetworkUtils
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoraDetailScreen(
    navController: NavController,
    repo: HoraRepository,
    location: Pair<Double, Double>?,
    locationName: String?,
    lang: String = "en"
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedTime by remember { mutableStateOf(Calendar.getInstance()) }

    var state by remember { mutableStateOf(PanchangaState(isLoading = true)) }
    var remainingDisplay by remember { mutableStateOf(state.remaining) }

    val sdfDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val sdfTime = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val displayDate = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val isTwoCol = LocalConfiguration.current.screenWidthDp >= 600

    fun fetchData(force: Boolean = false, silent: Boolean = false) {
        scope.launch {
            if (!silent) state = PanchangaState(isLoading = true)
            val res = repo.fetchHora(
                lat = location?.first,
                lon = location?.second,
                location = locationName,
                date = sdfDate.format(selectedDate.time),
                time = sdfTime.format(selectedTime.time),
                lang = lang,
                force = force
            )
            val newState = if (res.isSuccess) {
                repo.mergeToState(
                    horaJson = res.getOrNull(),
                    targetTimeMillis = selectedTime.timeInMillis
                )
            } else {
                state.copy(isLoading = false, error = res.exceptionOrNull()?.message)
            }
            state = newState
            remainingDisplay = newState.remaining
        }
    }

    LaunchedEffect(selectedDate, selectedTime, location, locationName) {
        fetchData()
    }

    LaunchedEffect(state.horaEndsAt) {
        while (true) {
            val today = Calendar.getInstance()
            val isCurrentTime = sdfDate.format(selectedDate.time) == sdfDate.format(today.time) &&
                Math.abs(selectedTime.timeInMillis - today.timeInMillis) < 600000

            if (isCurrentTime) {
                fetchData(force = false, silent = true)
            } else {
                remainingDisplay = state.remaining
            }
            delay(10000)
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = it
                        selectedDate = cal
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(TranslationUtils.translate("Cancel", lang))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        TimeSelectorDialog(
            onDismiss = { showTimePicker = false },
            onTimeSelected = { h, m ->
                val cal = Calendar.getInstance()
                cal.set(Calendar.HOUR_OF_DAY, h)
                cal.set(Calendar.MINUTE, m)
                selectedTime = cal
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Hora", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "hora_detail") {
                        navController.navigateUp()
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Date & Time Selector Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SelectorPillCard(
                        icon = Icons.Default.CalendarToday,
                        label = TranslationUtils.translate("Date", lang),
                        value = displayDate.format(selectedDate.time),
                        monoValue = true,
                        modifier = Modifier.weight(1f),
                        onClick = { showDatePicker = true }
                    )
                    SelectorPillCard(
                        icon = Icons.Default.Schedule,
                        label = TranslationUtils.translate("Time", lang),
                        value = sdfTime.format(selectedTime.time),
                        monoValue = true,
                        modifier = Modifier.weight(1f),
                        onClick = { showTimePicker = true }
                    )
                }

                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    HoraDetailHeroCard(
                        horaSymbol = state.horaSymbol,
                        horaName = state.hora,
                        horaEnds = state.horaEnds,
                        remainingDisplay = remainingDisplay,
                        lastUpdated = state.lastUpdated,
                        isOfflineAtZero = remainingDisplay == "0 min" && !NetworkUtils.isOnline(context),
                        lang = lang
                    )

                    val daySection: @Composable () -> Unit = {
                        HoraListSection(
                            title = TranslationUtils.translate("Day Hora", lang),
                            icon = Icons.Default.WbSunny,
                            list = state.dayHoraList,
                            currentHora = state.hora
                        )
                    }
                    val nightSection: @Composable () -> Unit = {
                        HoraListSection(
                            title = TranslationUtils.translate("Night Hora", lang),
                            icon = Icons.Default.NightsStay,
                            list = state.nightHoraList,
                            currentHora = state.hora
                        )
                    }

                    if (isTwoCol) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(modifier = Modifier.weight(1f)) { daySection() }
                            Box(modifier = Modifier.weight(1f)) { nightSection() }
                        }
                    } else {
                        daySection()
                        nightSection()
                    }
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
}

@Composable
private fun HoraDetailHeroCard(
    horaSymbol: String,
    horaName: String,
    horaEnds: String,
    remainingDisplay: String,
    lastUpdated: String,
    isOfflineAtZero: Boolean,
    lang: String
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val celestial = LocalCelestialColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp)),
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
            Canvas(
                modifier = Modifier.matchParentSize()
            ) {
                val r = 90.dp.toPx()
                val c = Offset(size.width - 60.dp.toPx(), 60.dp.toPx())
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
                    radius = r * 0.60f,
                    center = c,
                    style = Stroke(width = 1.2.dp.toPx())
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
                    Text(
                        text = TranslationUtils.translate("Current Hora", lang).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = primary
                    )
                    PillBadge(
                        text = "${TranslationUtils.translate("Ends", lang)}: $horaEnds",
                        mono = true
                    )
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

@Composable
fun HoraListSection(
    title: String,
    list: List<com.hora.jnana.models.HoraListItem>,
    currentHora: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    ObservatoryCard {
        SectionHeaderRow(
            title = title,
            icon = icon,
            badgeText = list.size.toString()
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (list.isEmpty()) {
            Text(
                text = "No hora items available",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        } else {
            val now = System.currentTimeMillis()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                list.forEach { item ->
                    val start = DateUtils.parseToMillis(item.startsAt)
                    val end = DateUtils.parseToMillis(item.endsAt)
                    val isCurrent = if (start > 0 && end > 0) {
                        now in start until end
                    } else {
                        item.planet == currentHora
                    }
                    HoraRow(item, isCurrent)
                }
            }
        }
    }
}

@Composable
fun HoraRow(item: com.hora.jnana.models.HoraListItem, isCurrent: Boolean) {
    val celestial = LocalCelestialColors.current
    val inactiveBg = lerp(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.onSurface,
        0.025f
    )
    val activeBg = lerp(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.primary,
        0.10f
    )
    val bgColor = if (isCurrent) activeBg else inactiveBg
    val textColor = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val timeColor = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = if (isCurrent) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, celestial.border)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${item.symbol} ${item.planet}".trim(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor
            )
            Text(
                text = "${item.starts ?: ""} - ${item.ends}",
                style = MaterialTheme.typography.bodySmall.merge(HoraMonoStyle),
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                color = timeColor
            )
        }
    }
}
