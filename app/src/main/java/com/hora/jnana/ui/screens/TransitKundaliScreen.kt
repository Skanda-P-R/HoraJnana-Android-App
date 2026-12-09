package com.hora.jnana.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EditLocation
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.request.ImageRequest
import com.hora.jnana.models.ActiveDasha
import com.hora.jnana.models.DashaPeriod
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.DateUtils
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TransitKundaliScreen(
    navController: NavController,
    viewModel: TransitViewModel,
    location: Pair<Double, Double>?,
    locationName: String?,
    apiBase: String,
    sessionToken: String?,
    lang: String = "en",
    chartStyle: String = "south"
) {
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedTime by remember { mutableStateOf(Calendar.getInstance()) }

    var localLat by remember { mutableStateOf(location?.first) }
    var localLon by remember { mutableStateOf(location?.second) }
    var localLocName by remember { mutableStateOf(locationName) }
    var localChartStyle by remember { mutableStateOf(chartStyle) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showLocationSelector by remember { mutableStateOf(false) }
    var showStyleSelector by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    val state by viewModel.state.collectAsState()
    val selectedL1 by viewModel.selectedL1.collectAsState()
    val selectedL2 by viewModel.selectedL2.collectAsState()

    val pagerState = rememberPagerState(pageCount = { 4 })
    val coroutineScope = rememberCoroutineScope()
    val isFourColSelectors = LocalConfiguration.current.screenWidthDp >= 1024

    val sdfDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val sdfTime = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val displayDate = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    LaunchedEffect(selectedDate, selectedTime, localLat, localLon, localLocName, localChartStyle) {
        viewModel.fetchData(
            lat = localLat,
            lon = localLon,
            location = localLocName,
            date = sdfDate.format(selectedDate.time),
            time = sdfTime.format(selectedTime.time),
            lang = lang,
            apiBase = apiBase,
            depth = 3,
            chartStyle = localChartStyle,
            sessionToken = sessionToken
        )
    }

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

    if (showLocationSelector) {
        TransitLocationSelectorDialog(
            onDismiss = { showLocationSelector = false },
            locations = state.locations,
            isFetching = state.isFetchingLocations,
            onLocationSelected = { loc ->
                localLat = loc.latitude
                localLon = loc.longitude
                localLocName = loc.name
                showLocationSelector = false
            },
            lang = lang
        )
    }

    if (showStyleSelector) {
        ChartStyleSelectorDialog(
            onDismiss = { showStyleSelector = false },
            currentStyle = localChartStyle,
            onStyleSelected = { style ->
                localChartStyle = style
                showStyleSelector = false
            },
            lang = lang
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Transit Kundali", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "transit_kundali") {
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
                // Selectors Grid (2x2 on mobile, 4-in-row on >= 1024dp)
                val dateCard: @Composable (Modifier) -> Unit = { mod ->
                    SelectorPillCard(
                        icon = Icons.Default.CalendarToday,
                        label = "",
                        value = displayDate.format(selectedDate.time),
                        monoValue = true,
                        modifier = mod,
                        onClick = { showDatePicker = true }
                    )
                }
                val timeCard: @Composable (Modifier) -> Unit = { mod ->
                    SelectorPillCard(
                        icon = Icons.Default.Schedule,
                        label = "",
                        value = sdfTime.format(selectedTime.time),
                        monoValue = true,
                        modifier = mod,
                        onClick = { showTimePicker = true }
                    )
                }
                val locCard: @Composable (Modifier) -> Unit = { mod ->
                    SelectorPillCard(
                        icon = Icons.Default.EditLocation,
                        label = "",
                        value = localLocName ?: TranslationUtils.translate("Location", lang),
                        modifier = mod,
                        onClick = {
                            viewModel.fetchLocations()
                            showLocationSelector = true
                        }
                    )
                }
                val styleCard: @Composable (Modifier) -> Unit = { mod ->
                    SelectorPillCard(
                        icon = Icons.Default.Grid3x3,
                        label = "",
                        value = TranslationUtils.translate(localChartStyle.replaceFirstChar { it.uppercase() }, lang),
                        modifier = mod,
                        onClick = { showStyleSelector = true }
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isFourColSelectors) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            dateCard(Modifier.weight(1f))
                            timeCard(Modifier.weight(1f))
                            locCard(Modifier.weight(1f))
                            styleCard(Modifier.weight(1f))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            dateCard(Modifier.weight(1f))
                            timeCard(Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            locCard(Modifier.weight(1f))
                            styleCard(Modifier.weight(1f))
                        }
                    }
                }

                // Segmented Pill Tabs
                val tabTitles = listOf("Info", "Kundali", "Dasha", "Karakas").map {
                    TranslationUtils.translate(it, lang)
                }
                SegmentedTabBar(
                    tabs = tabTitles,
                    selectedIndex = pagerState.currentPage,
                    onSelect = { index ->
                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (state.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        val context = LocalContext.current
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.Top
                        ) { page ->
                            when (page) {
                                0 -> {
                                    val dasha = state.dashaResponse
                                    if (dasha != null) {
                                        KundaliInfoTabContent(
                                            dasha = dasha,
                                            kundali = state.kundaliResponse,
                                            lang = lang,
                                            formatDegrees = viewModel::formatDegrees,
                                            formatDecimalYears = viewModel::formatDecimalYears
                                        )
                                    }
                                }
                                1 -> {
                                    val url = state.chartUrl
                                    if (url != null) {
                                        val imageModel = remember(url, sessionToken) {
                                            ImageRequest.Builder(context)
                                                .data(url)
                                                .addHeader("Authorization", "Bearer $sessionToken")
                                                .build()
                                        }
                                        KundaliChartTabContent(
                                            imageModel = imageModel,
                                            contentDescription = "Transit Kundali",
                                            kundali = state.kundaliResponse,
                                            lang = lang,
                                            formatDegrees = viewModel::formatDegrees
                                        )
                                    }
                                }
                                2 -> {
                                    val dashaResp = state.dashaResponse
                                    if (dashaResp != null) {
                                        DashaTimelineTabContent(
                                            dashaResp = dashaResp,
                                            targetTimeMillis = DateUtils.parseToMillis(dashaResp.datetime),
                                            selectedL1 = selectedL1,
                                            selectedL2 = selectedL2,
                                            lang = lang,
                                            onResetL1 = { viewModel.selectL1(null) },
                                            onResetL2 = { viewModel.selectL2(null) },
                                            onSelectPeriod = { period ->
                                                if (period.level == 1) viewModel.selectL1(period)
                                                else if (period.level == 2) viewModel.selectL2(period)
                                            }
                                        )
                                    }
                                }
                                3 -> {
                                    KarakasTabContent(
                                        kundali = state.kundaliResponse,
                                        lang = lang,
                                        formatDegrees = viewModel::formatDegrees
                                    )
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
fun TransitLocationSelectorDialog(
    onDismiss: () -> Unit,
    locations: List<com.hora.jnana.models.LocationData>,
    isFetching: Boolean = false,
    onLocationSelected: (com.hora.jnana.models.LocationData) -> Unit,
    lang: String
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(searchQuery, locations) {
        locations.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }
    val celestial = LocalCelestialColors.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, celestial.borderStrong),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = TranslationUtils.translate("Select Location", lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                ObservatorySearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = TranslationUtils.translate("Search Location", lang),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )

                if (isFetching) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filtered.take(20).forEach { loc ->
                        ObservatoryCard(
                            shape = RoundedCornerShape(14.dp),
                            onClick = { onLocationSelected(loc) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = loc.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text(TranslationUtils.translate("Cancel", lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun isDashaActive(
    period: DashaPeriod,
    targetTimeMillis: Long,
    activeDasha: ActiveDasha?
): Boolean {
    val start = DateUtils.parseToMillis(period.start)
    val end = DateUtils.parseToMillis(period.end)

    val matchesTime = targetTimeMillis > 0 && start > 0 && end > 0 && (targetTimeMillis in start until end)
    val matchesLord = when (period.level) {
        1 -> activeDasha?.mahadasha?.equals(period.lord, ignoreCase = true) == true
        2 -> activeDasha?.antardasha?.equals(period.lord, ignoreCase = true) == true
        3 -> activeDasha?.pratyantardasha?.equals(period.lord, ignoreCase = true) == true
        else -> false
    }

    return if (targetTimeMillis > 0 && start > 0 && end > 0) {
        matchesTime
    } else {
        matchesLord
    }
}
