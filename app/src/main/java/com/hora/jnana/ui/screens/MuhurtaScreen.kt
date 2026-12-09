package com.hora.jnana.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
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
fun MuhurtaScreen(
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
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val columns = when {
        screenWidth >= 1024 -> 4
        screenWidth >= 600 -> 2
        else -> 1
    }

    fun fetchData() {
        scope.launch {
            state = PanchangaState(isLoading = true)
            val res = repo.fetchMuhurta(
                lat = location?.first,
                lon = location?.second,
                location = locationName,
                date = sdf.format(selectedDate.time),
                lang = lang
            )
            state = if (res.isSuccess) {
                repo.mergeToState(muhurtaJson = res.getOrNull()!!)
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
                title = TranslationUtils.translate("Muhurta", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "muhurta") {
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
                    val items = listOf(
                        Triple("Abhijit", state.abhijit, true),
                        Triple("Rahu Kalam", state.rahuKalam, false),
                        Triple("Gulika", state.gulika, false),
                        Triple("Yamaganda", state.yamaganda, false)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items.chunked(columns).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { (label, value, isAuspicious) ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        MuhurtaItem(
                                            label = label,
                                            value = value,
                                            lang = lang,
                                            isAuspicious = isAuspicious
                                        )
                                    }
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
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
fun MuhurtaItem(
    label: String,
    value: String,
    lang: String,
    isAuspicious: Boolean = false
) {
    val celestial = LocalCelestialColors.current
    val surface = MaterialTheme.colorScheme.surface
    val statusText = TranslationUtils.translate(if (isAuspicious) "Auspicious" else "Caution", lang)
    val badgeStyle = if (isAuspicious) PillBadgeStyle.AUSPICIOUS else PillBadgeStyle.WARNING
    val borderColor = if (isAuspicious) celestial.auspicious.copy(alpha = 0.32f) else celestial.warning.copy(alpha = 0.24f)
    val auspiciousStart = lerp(surface, celestial.auspicious, if (celestial.isDark) 0.14f else 0.10f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = surface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isAuspicious) 0.dp else 1.dp
    ) {
        val bgModifier = if (isAuspicious) {
            Modifier.background(
                Brush.linearGradient(
                    colors = listOf(auspiciousStart, surface)
                )
            )
        } else {
            Modifier
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(bgModifier)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = TranslationUtils.translate(label, lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                PillBadge(text = statusText, style = badgeStyle)
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.merge(HoraMonoStyle),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
