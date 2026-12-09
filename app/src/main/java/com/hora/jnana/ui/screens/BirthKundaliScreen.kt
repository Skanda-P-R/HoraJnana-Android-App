package com.hora.jnana.ui.screens

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.request.ImageRequest
import com.hora.jnana.ui.components.SavedKundalisDialog
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BirthKundaliScreen(
    navController: NavController,
    viewModel: BirthViewModel,
    location: Pair<Double, Double>?,
    locationName: String?,
    apiBase: String,
    sessionToken: String?,
    lang: String = "en",
    savePath: String? = null,
    chartStyle: String = "south"
) {
    val state by viewModel.state.collectAsState()

    var nameInput by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<Calendar?>(null) }
    var selectedTime by remember { mutableStateOf<Calendar?>(null) }
    var showChart by remember { mutableStateOf(false) }
    var localChartStyle by remember { mutableStateOf(chartStyle) }

    var locationSearch by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedLocName by remember { mutableStateOf(locationName ?: "") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showStyleSelector by remember { mutableStateOf(false) }
    var showSavedDialog by remember { mutableStateOf(false) }
    var kundaliToDelete by remember { mutableStateOf<Uri?>(null) }

    val datePickerState = rememberDatePickerState()
    val selectedL1 by viewModel.selectedL1.collectAsState()
    val selectedL2 by viewModel.selectedL2.collectAsState()

    val pagerState = rememberPagerState(pageCount = { 4 })

    val sdfDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val sdfTime = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val celestial = LocalCelestialColors.current

    LaunchedEffect(Unit) {
        viewModel.resetState()
        viewModel.fetchLocations()
        nameInput = ""
        selectedDate = null
        selectedTime = null
        selectedLocName = locationName ?: ""
        locationSearch = ""
        showChart = false
    }

    LaunchedEffect(state.inputName) {
        nameInput = state.inputName
    }

    LaunchedEffect(localChartStyle, showChart) {
        if (showChart && selectedDate != null && selectedTime != null) {
            if (localChartStyle != state.chartStyle || state.dashaResponse == null || (state.chartUrl == null && state.svgContent == null)) {
                val finalLocName = if (selectedLocName.isNotEmpty()) selectedLocName else locationName
                viewModel.fetchData(
                    lat = if (finalLocName == null) location?.first else null,
                    lon = if (finalLocName == null) location?.second else null,
                    location = finalLocName,
                    date = sdfDate.format(selectedDate!!.time),
                    time = sdfTime.format(selectedTime!!.time),
                    name = nameInput,
                    lang = lang,
                    apiBase = apiBase,
                    depth = 3,
                    chartStyle = localChartStyle,
                    sessionToken = sessionToken
                )
            }
        }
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

    if (showSavedDialog) {
        SavedKundalisDialog(
            onDismiss = { showSavedDialog = false },
            savedKundalis = state.savedKundalis,
            isListing = state.isListingFiles,
            onSelect = { uri ->
                viewModel.loadKundali(uri) { success, msg ->
                    if (success) {
                        showChart = true
                        val loadedState = viewModel.state.value
                        nameInput = loadedState.inputName
                        selectedLocName = loadedState.inputLocationName ?: ""
                        try {
                            val calDate = Calendar.getInstance()
                            calDate.time = sdfDate.parse(loadedState.inputDate)!!
                            selectedDate = calDate
                            val calTime = Calendar.getInstance()
                            calTime.time = sdfTime.parse(loadedState.inputTime)!!
                            selectedTime = calTime
                        } catch (_: Exception) {}
                        localChartStyle = loadedState.chartStyle
                        scope.launch { snackbarHostState.showSnackbar("Loaded: ${loadedState.inputName}") }
                    } else {
                        scope.launch { snackbarHostState.showSnackbar("Load failed: $msg") }
                    }
                }
            },
            onDelete = { kundaliToDelete = it },
            onAddProfile = { n, d, t, p ->
                viewModel.savePartialProfile(n, d, t, p, null, null) { _, _ -> viewModel.loadSavedFiles(savePath) }
            },
            onUpdateProfile = { uri, n, d, t, p ->
                viewModel.updatePartialProfile(uri, n, d, t, p, savePath) { success, msg ->
                    if (success) scope.launch { snackbarHostState.showSnackbar(msg ?: "Updated") }
                }
            },
            lang = lang,
            locations = state.locations,
            onToggleAddForm = { if (it && state.locations.isEmpty()) viewModel.fetchLocations() },
            error = state.error,
            success = state.success,
            onClearSuccess = { viewModel.clearSuccess() }
        )
    }

    if (kundaliToDelete != null) {
        AlertDialog(
            onDismissRequest = { kundaliToDelete = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text(TranslationUtils.translate("Delete Saved Kundali?", lang), fontWeight = FontWeight.Bold) },
            text = { Text(TranslationUtils.translate("Are you sure you want to delete this kundali?", lang)) },
            confirmButton = {
                Button(
                    onClick = {
                        val uri = kundaliToDelete!!
                        kundaliToDelete = null
                        viewModel.deleteSavedKundali(uri, savePath) { success ->
                            scope.launch {
                                snackbarHostState.showSnackbar(if (success) "Deleted" else "Delete failed")
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(TranslationUtils.translate("Delete", lang)) }
            },
            dismissButton = {
                TextButton(onClick = { kundaliToDelete = null }) {
                    Text(TranslationUtils.translate("Cancel", lang))
                }
            }
        )
    }

    val topTitle = if (showChart && nameInput.isNotBlank()) {
        "$nameInput — ${TranslationUtils.translate("Birth Kundali", lang)}"
    } else {
        TranslationUtils.translate("Birth Kundali", lang)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ObservatoryTopBar(
                title = topTitle,
                showBack = true,
                onBack = {
                    if (showChart) {
                        showChart = false
                    } else if (navController.currentDestination?.route == "birth_kundali") {
                        navController.navigateUp()
                    }
                },
                actions = {
                    if (showChart) {
                        IconButton(onClick = { showStyleSelector = true }) {
                            Icon(Icons.Default.Grid3x3, contentDescription = "Chart Style")
                        }
                        IconButton(onClick = {
                            viewModel.saveKundali { success, msg ->
                                scope.launch { snackbarHostState.showSnackbar(if (success) msg ?: "Saved!" else "Save failed: $msg") }
                            }
                        }) {
                            Icon(Icons.Default.Save, contentDescription = "Save")
                        }
                    } else {
                        IconButton(onClick = {
                            showSavedDialog = true
                            viewModel.loadSavedFiles(savePath)
                        }) {
                            Icon(Icons.Default.FolderOpen, contentDescription = "Load")
                        }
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
            if (!showChart) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Load Saved Details Banner Card
                    PrimaryGradientCard(
                        onClick = {
                            showSavedDialog = true
                            viewModel.loadSavedFiles(savePath)
                        },
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                                        imageVector = Icons.Default.FolderOpen,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = TranslationUtils.translate("Load Saved Details", lang),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = TranslationUtils.translate("Saved Kundalis", lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Birth Details Form Card
                    ObservatoryCard {
                        SectionHeaderRow(title = TranslationUtils.translate("Entered Details", lang))
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = TranslationUtils.translate("Name", lang).uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    placeholder = { Text(TranslationUtils.translate("Name", lang)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        unfocusedBorderColor = celestial.border
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SelectorPillCard(
                                    icon = Icons.Default.CalendarToday,
                                    label = TranslationUtils.translate("Birth Date", lang),
                                    value = selectedDate?.let { sdfDate.format(it.time) }
                                        ?: TranslationUtils.translate("Birth Date", lang),
                                    monoValue = selectedDate != null,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.weight(1f),
                                    onClick = { showDatePicker = true }
                                )
                                SelectorPillCard(
                                    icon = Icons.Default.Schedule,
                                    label = TranslationUtils.translate("Birth Time", lang),
                                    value = selectedTime?.let { sdfTime.format(it.time) }
                                        ?: TranslationUtils.translate("Birth Time", lang),
                                    monoValue = selectedTime != null,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.weight(1f),
                                    onClick = { showTimePicker = true }
                                )
                            }

                            val filteredLocations = state.locations.filter {
                                it.name.contains(locationSearch, ignoreCase = true)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = TranslationUtils.translate("Place of Birth", lang).uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                ExposedDropdownMenuBox(
                                    expanded = expanded,
                                    onExpandedChange = { expanded = !expanded },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = if (expanded) locationSearch else selectedLocName,
                                        onValueChange = {
                                            locationSearch = it
                                            if (!expanded) expanded = true
                                        },
                                        placeholder = { Text(TranslationUtils.translate("Search Location", lang)) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            unfocusedBorderColor = celestial.border
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                    )

                                    if (filteredLocations.isNotEmpty()) {
                                        ExposedDropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false }
                                        ) {
                                            filteredLocations.take(10).forEach { loc ->
                                                DropdownMenuItem(
                                                    text = { Text(loc.name) },
                                                    onClick = {
                                                        selectedLocName = loc.name
                                                        locationSearch = loc.name
                                                        expanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    if (selectedDate != null && selectedTime != null) {
                                        val finalLocName = if (selectedLocName.isNotEmpty()) selectedLocName else locationName
                                        viewModel.fetchData(
                                            lat = if (finalLocName == null) location?.first else null,
                                            lon = if (finalLocName == null) location?.second else null,
                                            location = finalLocName,
                                            date = sdfDate.format(selectedDate!!.time),
                                            time = sdfTime.format(selectedTime!!.time),
                                            name = nameInput,
                                            lang = lang,
                                            apiBase = apiBase,
                                            depth = 3,
                                            chartStyle = localChartStyle,
                                            sessionToken = sessionToken
                                        )
                                        showChart = true
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = TranslationUtils.translate("Submit", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    val tabTitles = listOf("Info", "Kundali", "Dasha", "Karakas").map {
                        TranslationUtils.translate(it, lang)
                    }
                    SegmentedTabBar(
                        tabs = tabTitles,
                        selectedIndex = pagerState.currentPage,
                        onSelect = { index ->
                            scope.launch { pagerState.animateScrollToPage(index) }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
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
                                            val enteredCard: @Composable () -> Unit = {
                                                ObservatoryCard {
                                                    SectionHeaderRow(title = TranslationUtils.translate("Entered Details", lang))
                                                    DetailRow(
                                                        label = TranslationUtils.translate("Name", lang),
                                                        value = state.inputName.ifEmpty { "--" }
                                                    )
                                                    DetailRow(
                                                        label = TranslationUtils.translate("Date", lang),
                                                        value = state.inputDate,
                                                        monoValue = true
                                                    )
                                                    val hasLoc = !state.inputLocationName.isNullOrBlank()
                                                    DetailRow(
                                                        label = TranslationUtils.translate("Time", lang),
                                                        value = state.inputTime,
                                                        monoValue = true,
                                                        showDivider = hasLoc
                                                    )
                                                    if (hasLoc) {
                                                        DetailRow(
                                                            label = TranslationUtils.translate("Location", lang),
                                                            value = state.inputLocationName!!,
                                                            showDivider = false
                                                        )
                                                    }
                                                }
                                            }
                                            KundaliInfoTabContent(
                                                dasha = dasha,
                                                kundali = state.kundaliResponse,
                                                lang = lang,
                                                formatDegrees = viewModel::formatDegrees,
                                                formatDecimalYears = viewModel::formatDecimalYears,
                                                extraTopCard = enteredCard
                                            )
                                        }
                                    }
                                    1 -> {
                                        val model = remember(state.chartUrl, state.svgContent, sessionToken) {
                                            if (!state.svgContent.isNullOrEmpty()) {
                                                state.svgContent!!.toByteArray()
                                            } else {
                                                ImageRequest.Builder(context)
                                                    .data(state.chartUrl)
                                                    .addHeader("Authorization", "Bearer $sessionToken")
                                                    .build()
                                            }
                                        }
                                        KundaliChartTabContent(
                                            imageModel = model,
                                            contentDescription = "Birth Kundali",
                                            kundali = state.kundaliResponse,
                                            lang = lang,
                                            formatDegrees = viewModel::formatDegrees
                                        )
                                    }
                                    2 -> {
                                        val dashaResp = state.dashaResponse
                                        if (dashaResp != null) {
                                            DashaTimelineTabContent(
                                                dashaResp = dashaResp,
                                                targetTimeMillis = System.currentTimeMillis(),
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
