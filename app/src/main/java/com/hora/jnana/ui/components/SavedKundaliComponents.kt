package com.hora.jnana.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hora.jnana.models.LocationData
import com.hora.jnana.models.SavedKundaliMeta
import com.hora.jnana.ui.screens.ObservatorySearchBar
import com.hora.jnana.ui.screens.PersistentErrorBox
import com.hora.jnana.ui.screens.SelectorPillCard
import com.hora.jnana.ui.screens.SuccessBox
import com.hora.jnana.ui.screens.TimeSelectorDialog
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SavedKundalisDialog(
    onDismiss: () -> Unit,
    savedKundalis: List<SavedKundaliMeta>,
    isListing: Boolean,
    onSelect: (Uri) -> Unit,
    onDelete: (Uri) -> Unit,
    onAddProfile: (String, String, String, String) -> Unit,
    onUpdateProfile: (Uri, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    lang: String,
    locations: List<LocationData> = emptyList(),
    onToggleAddForm: (Boolean) -> Unit = {},
    error: String? = null,
    success: String? = null,
    onClearSuccess: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddForm by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<SavedKundaliMeta?>(null) }
    val celestial = LocalCelestialColors.current

    LaunchedEffect(success) {
        if (success != null) {
            delay(3000)
            onClearSuccess()
        }
    }

    val filtered = remember(searchQuery, savedKundalis) {
        if (searchQuery.isEmpty()) savedKundalis
        else {
            savedKundalis.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.date.contains(searchQuery, ignoreCase = true) ||
                    it.time.contains(searchQuery, ignoreCase = true) ||
                    (it.locationName?.contains(searchQuery, ignoreCase = true) == true)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, celestial.borderStrong),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(vertical = 12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = TranslationUtils.translate("Saved Kundalis", lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        if (showAddForm || editingProfile != null) {
                            showAddForm = false
                            editingProfile = null
                            onToggleAddForm(false)
                        } else {
                            showAddForm = true
                            onToggleAddForm(true)
                        }
                    }) {
                        Icon(
                            if (showAddForm || editingProfile != null) Icons.AutoMirrored.Filled.List else Icons.Default.Add,
                            contentDescription = "Add Profile"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (error != null) {
                    PersistentErrorBox(error = error, lang = lang)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (success != null) {
                    SuccessBox(message = success, lang = lang)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (showAddForm || editingProfile != null) {
                    AddProfileForm(
                        lang = lang,
                        locations = locations,
                        initialMeta = editingProfile,
                        onAdd = { n, d, t, p ->
                            if (editingProfile != null) {
                                onUpdateProfile(editingProfile!!.uri, n, d, t, p)
                                editingProfile = null
                            } else {
                                onAddProfile(n, d, t, p)
                                showAddForm = false
                            }
                        },
                        onCancel = {
                            showAddForm = false
                            editingProfile = null
                        }
                    )
                } else {
                    ObservatorySearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = TranslationUtils.translate("Search Name, Date, or Place", lang),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isListing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = TranslationUtils.translate("No saved kundalis found", lang),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered) { item ->
                                SavedKundaliItem(
                                    meta = item,
                                    onClick = { onSelect(item.uri); onDismiss() },
                                    onEdit = {
                                        editingProfile = item
                                        onToggleAddForm(true)
                                    },
                                    onDelete = { onDelete(item.uri) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProfileForm(
    lang: String,
    locations: List<LocationData>,
    initialMeta: SavedKundaliMeta? = null,
    onAdd: (String, String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf(initialMeta?.name ?: "") }
    var dob by remember { mutableStateOf(initialMeta?.date ?: "") }
    var tob by remember { mutableStateOf(initialMeta?.time ?: "") }
    var pob by remember { mutableStateOf(initialMeta?.locationName ?: "") }

    LaunchedEffect(initialMeta) {
        if (initialMeta != null) {
            name = initialMeta.name
            dob = initialMeta.date
            tob = initialMeta.time
            pob = initialMeta.locationName ?: ""
        }
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var locationSearch by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val celestial = LocalCelestialColors.current

    val sdfDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val sdfTime = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = it
                        dob = sdfDate.format(cal.time)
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
                cal.set(Calendar.SECOND, 0)
                tob = sdfTime.format(cal.time)
                showTimePicker = false
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val title = if (initialMeta != null) "Edit Profile" else "Add New Profile"
        Text(
            text = TranslationUtils.translate(title, lang).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = TranslationUtils.translate("Name", lang).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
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
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectorPillCard(
                icon = Icons.Default.CalendarToday,
                label = TranslationUtils.translate("Birth Date", lang),
                value = dob.ifEmpty { TranslationUtils.translate("Birth Date", lang) },
                monoValue = dob.isNotEmpty(),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f),
                onClick = { showDatePicker = true }
            )
            SelectorPillCard(
                icon = Icons.Default.Schedule,
                label = TranslationUtils.translate("Birth Time", lang),
                value = tob.ifEmpty { TranslationUtils.translate("Birth Time", lang) },
                monoValue = tob.isNotEmpty(),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f),
                onClick = { showTimePicker = true }
            )
        }

        val filteredLocations = locations.filter { it.name.contains(locationSearch, ignoreCase = true) }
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
                    value = if (expanded) locationSearch else pob,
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
                                    pob = loc.name
                                    locationSearch = loc.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
            Button(
                onClick = onCancel,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Text(TranslationUtils.translate("Cancel", lang), fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onAdd(name, dob, tob, pob) },
                enabled = name.isNotEmpty() && dob.isNotEmpty() && tob.isNotEmpty() && pob.isNotEmpty(),
                shape = RoundedCornerShape(50)
            ) {
                val buttonText = if (initialMeta != null) "Save" else "Add"
                Text(TranslationUtils.translate(buttonText, lang), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SavedKundaliItem(
    meta: SavedKundaliMeta,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val celestial = LocalCelestialColors.current
    val initial = (meta.name.trim().firstOrNull() ?: 'K').uppercaseChar().toString()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, celestial.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meta.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${meta.date}, ${meta.time} | ${meta.locationName ?: "--"}",
                    style = MaterialTheme.typography.bodySmall.merge(HoraMonoStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}
