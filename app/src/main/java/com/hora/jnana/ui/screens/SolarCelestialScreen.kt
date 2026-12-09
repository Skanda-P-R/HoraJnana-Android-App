package com.hora.jnana.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hora.jnana.repository.HoraRepository
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SolarCelestialScreen(
    navController: NavController,
    repo: HoraRepository,
    location: Pair<Double, Double>?,
    locationName: String?,
    lang: String = "en"
) {
    val scope = rememberCoroutineScope()
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var state by remember { mutableStateOf(PanchangaState(isLoading = true)) }
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val displaySdf = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()) }
    val isThreeCol = LocalConfiguration.current.screenWidthDp >= 840

    fun fetchData() {
        scope.launch {
            state = PanchangaState(isLoading = true)

            val dayRes = repo.fetchDay(
                lat = location?.first,
                lon = location?.second,
                location = locationName,
                date = sdf.format(selectedDate.time),
                lang = lang
            )
            val panRes = repo.fetchPanchanga(
                lat = location?.first,
                lon = location?.second,
                location = locationName,
                date = sdf.format(selectedDate.time),
                lang = lang
            )

            state = repo.mergeToState(
                dayJson = dayRes.getOrNull(),
                panchangaJson = panRes.getOrNull()
            ).copy(
                isLoading = false,
                error = if (dayRes.isFailure) dayRes.exceptionOrNull()?.message else null
            )
        }
    }

    LaunchedEffect(selectedDate, location, locationName) {
        fetchData()
    }

    val isToday = remember(selectedDate) {
        val today = Calendar.getInstance()
        sdf.format(selectedDate.time) == sdf.format(today.time)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Solar & Celestial", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "solar_celestial") {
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
            Column(modifier = Modifier.fillMaxSize()) {
                DateSelector(
                    dateStr = displaySdf.format(selectedDate.time),
                    onPrevious = {
                        val cal = selectedDate.clone() as Calendar
                        cal.add(Calendar.DAY_OF_YEAR, -1)
                        selectedDate = cal
                    },
                    onNext = {
                        val cal = selectedDate.clone() as Calendar
                        cal.add(Calendar.DAY_OF_YEAR, 1)
                        selectedDate = cal
                    },
                    onDateSelected = { selectedDate = it },
                    lang = lang,
                    isToday = isToday,
                    onTodayClick = { selectedDate = Calendar.getInstance() }
                )

                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    val daySec = state.dayDuration.toDoubleOrNull()?.toInt() ?: 43200
                    val nightSec = state.nightDuration.toDoubleOrNull()?.toInt() ?: 43200
                    val dayPct = ((daySec.toFloat() / (daySec + nightSec).coerceAtLeast(1)) * 100)
                        .toInt()
                        .coerceIn(10, 90)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SolarArcBannerCard(
                            sunrise = state.sunrise,
                            solarNoon = formatTime(state.solarNoonAt),
                            sunset = state.sunset,
                            lang = lang
                        )

                        val eventsCard: @Composable () -> Unit = {
                            SolarSection(
                                title = TranslationUtils.translate("Solar Events", lang),
                                icon = Icons.Default.WbSunny,
                                items = listOf(
                                    TranslationUtils.translate("Sunrise", lang) to state.sunrise,
                                    TranslationUtils.translate("Sunset", lang) to state.sunset,
                                    TranslationUtils.translate("Solar Noon", lang) to formatTime(state.solarNoonAt),
                                    TranslationUtils.translate("Daylight Midpoint", lang) to formatTime(state.daylightMidpointAt)
                                ),
                                monoValues = true
                            )
                        }

                        val durationsCard: @Composable () -> Unit = {
                            ObservatoryCard {
                                SectionHeaderRow(
                                    title = TranslationUtils.translate("Durations", lang),
                                    icon = Icons.Default.Schedule,
                                    badgeText = "$dayPct% / ${100 - dayPct}%"
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(dayPct / 100f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                DetailRow(
                                    label = TranslationUtils.translate("Day Duration", lang),
                                    value = formatDuration(state.dayDuration),
                                    monoValue = true,
                                    showDivider = true
                                )
                                DetailRow(
                                    label = TranslationUtils.translate("Night Duration", lang),
                                    value = formatDuration(state.nightDuration),
                                    monoValue = true,
                                    showDivider = false
                                )
                            }
                        }

                        val celestialCard: @Composable () -> Unit = {
                            SolarSection(
                                title = TranslationUtils.translate("Celestial", lang),
                                icon = Icons.Default.Public,
                                items = listOf(
                                    TranslationUtils.translate("Sun Rasi", lang) to state.sunRasi,
                                    TranslationUtils.translate("Moon Rasi", lang) to state.moonRasi
                                ),
                                monoValues = false
                            )
                        }

                        if (isThreeCol) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(modifier = Modifier.weight(1f)) { eventsCard() }
                                Box(modifier = Modifier.weight(1f)) { durationsCard() }
                                Box(modifier = Modifier.weight(1f)) { celestialCard() }
                            }
                        } else {
                            eventsCard()
                            durationsCard()
                            celestialCard()
                        }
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
private fun SolarArcBannerCard(
    sunrise: String,
    solarNoon: String,
    sunset: String,
    lang: String
) {
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline
    val surface = MaterialTheme.colorScheme.surface
    val celestial = LocalCelestialColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, primary.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(primary.copy(alpha = 0.14f), surface)
                    )
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                val w = size.width
                val h = size.height
                val horizonY = h * 0.82f
                val arcLeft = w * 0.11f
                val arcRight = w * 0.89f
                val arcWidth = arcRight - arcLeft
                val arcHeight = (h * 0.68f) * 2f
                val arcTop = horizonY - arcHeight / 2f

                // Horizon dashed line
                drawLine(
                    color = celestial.borderStrong,
                    start = Offset(w * 0.05f, horizonY),
                    end = Offset(w * 0.95f, horizonY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )

                // Faint full trajectory arc
                drawArc(
                    color = primary.copy(alpha = 0.25f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = Size(arcWidth, arcHeight),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Active morning-to-noon arc
                drawArc(
                    color = primary,
                    startAngle = 180f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = Size(arcWidth, arcHeight),
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Sunrise & Sunset dots
                drawCircle(color = primary, radius = 5.dp.toPx(), center = Offset(arcLeft, horizonY))
                drawCircle(color = outline, radius = 5.dp.toPx(), center = Offset(arcRight, horizonY))

                // Midday Sun Orb & Halo
                val sunCenter = Offset(w / 2f, arcTop)
                drawCircle(color = primary.copy(alpha = 0.18f), radius = 16.dp.toPx(), center = sunCenter)
                drawCircle(color = primary, radius = 10.dp.toPx(), center = sunCenter)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = TranslationUtils.translate("Sunrise", lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = sunrise,
                        style = MaterialTheme.typography.bodyLarge.merge(HoraMonoStyle),
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = TranslationUtils.translate("Solar Noon", lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = solarNoon,
                        style = MaterialTheme.typography.bodyLarge.merge(HoraMonoStyle),
                        fontWeight = FontWeight.Bold,
                        color = primary,
                        textAlign = TextAlign.Center
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = TranslationUtils.translate("Sunset", lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = sunset,
                        style = MaterialTheme.typography.bodyLarge.merge(HoraMonoStyle),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun formatTime(iso: String): String {
    return iso.split("T").lastOrNull()?.take(8) ?: iso
}

fun formatDuration(secondsStr: String): String {
    val totalSeconds = secondsStr.toDoubleOrNull()?.toInt() ?: return secondsStr
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}

@Composable
fun SolarSection(
    title: String,
    items: List<Pair<String, String>>,
    icon: ImageVector? = null,
    monoValues: Boolean = false
) {
    ObservatoryCard {
        SectionHeaderRow(title = title, icon = icon)
        items.forEachIndexed { idx, (label, value) ->
            DetailRow(
                label = label,
                value = value,
                monoValue = monoValues,
                showDivider = idx < items.lastIndex
            )
        }
    }
}
