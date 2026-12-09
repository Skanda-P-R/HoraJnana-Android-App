package com.hora.jnana.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hora.jnana.DataStoreManager
import com.hora.jnana.models.LocationData
import com.hora.jnana.repository.HoraRepository
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.TranslationUtils
import kotlinx.coroutines.launch

@Composable
fun LocationsScreen(
    navController: NavController,
    repo: HoraRepository,
    dataStoreManager: DataStoreManager,
    lang: String = "en",
    locationMode: String = "gps",
    locationName: String? = null
) {
    val scope = rememberCoroutineScope()
    var locations by remember { mutableStateOf<List<LocationData>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun fetchLocations() {
        scope.launch {
            isLoading = true
            errorMessage = null
            val res = repo.fetchLocations()
            if (res.isSuccess) {
                val map = res.getOrNull() ?: emptyMap()
                locations = map.map { (name, data) ->
                    LocationData(
                        name = name,
                        latitude = (data["latitude"] as? Number)?.toDouble() ?: 0.0,
                        longitude = (data["longitude"] as? Number)?.toDouble() ?: 0.0,
                        timezone = data["timezone"]?.toString(),
                        description = data["description"]?.toString()
                    )
                }.sortedBy { it.name }
            } else {
                errorMessage = res.exceptionOrNull()?.message ?: "Internet required to use"
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        fetchLocations()
    }

    val filteredLocations = if (searchQuery.isEmpty()) {
        locations
    } else {
        locations.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Locations", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "locations") {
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
                ObservatorySearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = TranslationUtils.translate("Search", lang),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    val isGpsActive = locationMode == "gps"
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            LocationItem(
                                loc = LocationData(TranslationUtils.translate("Current Location", lang), 0.0, 0.0),
                                isCurrent = true,
                                isSelected = isGpsActive,
                                badgeLabel = TranslationUtils.translate("Active", lang),
                                onClick = {
                                    scope.launch {
                                        dataStoreManager.saveLocationMode("gps")
                                        if (navController.currentDestination?.route == "locations") {
                                            navController.navigateUp()
                                        }
                                    }
                                }
                            )
                        }
                        items(filteredLocations) { loc ->
                            val isSelected = locationMode == "manual" && locationName == loc.name
                            LocationItem(
                                loc = loc,
                                isCurrent = false,
                                isSelected = isSelected,
                                badgeLabel = TranslationUtils.translate("Selected", lang),
                                onClick = {
                                    scope.launch {
                                        dataStoreManager.saveLocation(loc.latitude, loc.longitude, loc.name, "manual")
                                        if (navController.currentDestination?.route == "locations") {
                                            navController.navigateUp()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                PersistentErrorBox(
                    error = errorMessage!!,
                    lang = lang,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
fun LocationItem(
    loc: LocationData,
    isCurrent: Boolean = false,
    isSelected: Boolean = false,
    badgeLabel: String = "",
    onClick: () -> Unit
) {
    val celestial = LocalCelestialColors.current
    val bgColor = if (isSelected) {
        lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primary, 0.08f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        celestial.border
    }

    ObservatoryCard(
        shape = RoundedCornerShape(16.dp),
        containerColor = bgColor,
        borderColor = borderColor,
        shadowElevation = if (isSelected) 0.dp else 1.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp)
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
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = loc.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isCurrent) "Use GPS" else "${loc.latitude}, ${loc.longitude}",
                        style = MaterialTheme.typography.bodySmall.merge(HoraMonoStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isSelected && badgeLabel.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                PillBadge(text = badgeLabel, style = PillBadgeStyle.SOLID)
            }
        }
    }
}
