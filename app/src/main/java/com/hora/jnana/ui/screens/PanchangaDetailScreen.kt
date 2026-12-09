package com.hora.jnana.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hora.jnana.repository.HoraRepository
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PanchangaDetailScreen(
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
    val isTwoCol = LocalConfiguration.current.screenWidthDp >= 600

    fun fetchData() {
        scope.launch {
            state = PanchangaState(isLoading = true)
            val res = repo.fetchPanchanga(
                lat = location?.first,
                lon = location?.second,
                location = locationName,
                date = sdf.format(selectedDate.time),
                lang = lang
            )
            state = if (res.isSuccess) {
                repo.mergeToState(panchangaJson = res.getOrNull()!!)
            } else {
                state.copy(isLoading = false, error = res.exceptionOrNull()?.message)
            }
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
                title = TranslationUtils.translate("Panchanga", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "panchanga_detail") {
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
                    val limbsCard: @Composable () -> Unit = {
                        PanchangaSection(
                            title = TranslationUtils.translate("Limbs", lang),
                            icon = Icons.Default.AutoAwesome,
                            badgeText = "5 ${TranslationUtils.translate("Limbs", lang)}",
                            items = listOf(
                                LimbData(TranslationUtils.translate("Tithi", lang), state.tithi, state.tithiEnds),
                                LimbData(TranslationUtils.translate("Nakshatra", lang), state.nakshatra, state.nakshatraEnds),
                                LimbData(TranslationUtils.translate("Yoga", lang), state.yoga, state.yogaEnds, state.yogaList),
                                LimbData(TranslationUtils.translate("Karana", lang), state.karana, state.karanaEnds, state.karanaList),
                                LimbData(TranslationUtils.translate("Vara", lang), state.vara, state.varaEnds)
                            ),
                            lang = lang
                        )
                    }

                    val calendarCard: @Composable () -> Unit = {
                        PanchangaSection(
                            title = TranslationUtils.translate("Calendar", lang),
                            icon = Icons.Default.CalendarMonth,
                            badgeText = null,
                            items = listOf(
                                LimbData(TranslationUtils.translate("Samvatsara", lang), state.samvatsara, state.samvatsaraEnds),
                                LimbData(TranslationUtils.translate("Ayana", lang), state.ayana, state.ayanaEnds),
                                LimbData(TranslationUtils.translate("Rutu", lang), state.rutu, state.rutuEnds),
                                LimbData(TranslationUtils.translate("Masa", lang), state.masa, state.masaEnds),
                                LimbData(TranslationUtils.translate("Paksha", lang), state.paksha, state.pakshaEnds)
                            ),
                            lang = lang
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (isTwoCol) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(modifier = Modifier.weight(1f)) { limbsCard() }
                                Box(modifier = Modifier.weight(1f)) { calendarCard() }
                            }
                        } else {
                            limbsCard()
                            calendarCard()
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

data class LimbData(
    val label: String,
    val value: String,
    val ends: String = "",
    val subItems: List<LimbSubItem> = emptyList()
)

@Composable
fun PanchangaSection(
    title: String,
    items: List<LimbData>,
    lang: String,
    icon: ImageVector? = null,
    badgeText: String? = null
) {
    val celestial = LocalCelestialColors.current
    ObservatoryCard {
        SectionHeaderRow(title = title, icon = icon, badgeText = badgeText)
        items.forEachIndexed { idx, item ->
            val isLast = idx == items.lastIndex
            if (item.subItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item.subItems.forEach { sub ->
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = sub.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End
                                )
                                if (sub.endsAt.isNotEmpty()) {
                                    EndsPillBadge("${TranslationUtils.translate("Ends", lang)}: ${sub.endsAt}")
                                }
                            }
                        }
                    }
                }
                if (!isLast) {
                    HorizontalDivider(thickness = 1.dp, color = celestial.border)
                }
            } else {
                DetailRow(
                    label = item.label,
                    value = item.value,
                    endsText = if (item.ends.isNotEmpty()) "${TranslationUtils.translate("Ends", lang)}: ${item.ends}" else null,
                    showDivider = !isLast
                )
            }
        }
    }
}
