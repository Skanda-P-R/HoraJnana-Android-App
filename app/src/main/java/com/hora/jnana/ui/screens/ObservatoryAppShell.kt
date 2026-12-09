package com.hora.jnana.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hora.jnana.R
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.TranslationUtils

private data class ShellNavItem(
    val route: String,
    val labelKey: String,
    val mobileLabelKey: String? = null,
    val icon: ImageVector,
    val group: String
)

private val SHELL_NAV_ITEMS = listOf(
    ShellNavItem("home", "HoraJnana", "Home", Icons.Default.Home, "daily"),
    ShellNavItem("panchanga_detail", "Panchanga", null, Icons.Default.CalendarMonth, "daily"),
    ShellNavItem("hora_detail", "Hora", null, Icons.Default.Schedule, "daily"),
    ShellNavItem("solar_celestial", "Solar & Celestial", null, Icons.Default.WbSunny, "daily"),
    ShellNavItem("muhurta", "Muhurta", null, Icons.Default.Timer, "daily"),
    ShellNavItem("transit_kundali", "Transit Kundali", "Transit", Icons.Default.Map, "kundali"),
    ShellNavItem("birth_kundali", "Birth Kundali", "Birth", Icons.Default.Person, "kundali"),
    ShellNavItem("match_making", "Match Making", null, Icons.Default.Favorite, "kundali")
)

private val MOBILE_BAR_ROUTES = listOf(
    "home",
    "panchanga_detail",
    "hora_detail",
    "birth_kundali",
    "transit_kundali"
)

@Composable
fun ObservatoryAppShell(
    activeRoute: String,
    showNav: Boolean,
    lang: String,
    onNavigate: (String) -> Unit,
    content: @Composable () -> Unit
) {
    if (!showNav) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
        return
    }

    val isExpanded = LocalConfiguration.current.screenWidthDp >= 840
    val celestial = LocalCelestialColors.current

    if (isExpanded) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Persistent Left Sidebar Rail (matching Web App >= 840px)
            Surface(
                modifier = Modifier
                    .width(248.dp)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, celestial.border),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 18.dp)
                ) {
                    // Brand Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_horajnana_logo),
                            contentDescription = "HoraJnana",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = TranslationUtils.translate("HoraJnana", lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = TranslationUtils.translate("Vedic Ephemeris", lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = celestial.border)
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SidebarSectionLabel(TranslationUtils.translate("Daily", lang))
                        SHELL_NAV_ITEMS.filter { it.group == "daily" }.forEach { item ->
                            val label = if (item.route == "home") {
                                TranslationUtils.translate(item.mobileLabelKey ?: item.labelKey, lang)
                            } else {
                                TranslationUtils.translate(item.labelKey, lang)
                            }
                            SidebarNavItemRow(
                                label = label,
                                icon = item.icon,
                                isActive = activeRoute == item.route,
                                onClick = { if (activeRoute != item.route) onNavigate(item.route) }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        SidebarSectionLabel(TranslationUtils.translate("Kundali", lang))
                        SHELL_NAV_ITEMS.filter { it.group == "kundali" }.forEach { item ->
                            SidebarNavItemRow(
                                label = TranslationUtils.translate(item.labelKey, lang),
                                icon = item.icon,
                                isActive = activeRoute == item.route,
                                onClick = { if (activeRoute != item.route) onNavigate(item.route) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(thickness = 1.dp, color = celestial.border)
                    Spacer(modifier = Modifier.height(10.dp))

                    SidebarNavItemRow(
                        label = TranslationUtils.translate("Locations", lang),
                        icon = Icons.Default.LocationOn,
                        isActive = activeRoute == "locations",
                        onClick = { if (activeRoute != "locations") onNavigate("locations") }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SidebarNavItemRow(
                        label = TranslationUtils.translate("Settings", lang),
                        icon = Icons.Default.Settings,
                        isActive = activeRoute == "settings",
                        onClick = { if (activeRoute != "settings") onNavigate("settings") }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                content()
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }

            // Docked Frosted Bottom Navigation Bar (matching Web App < 840px)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 6.dp
            ) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = celestial.border)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(68.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val mobileItems = MOBILE_BAR_ROUTES.mapNotNull { route ->
                            SHELL_NAV_ITEMS.find { it.route == route }
                        }
                        mobileItems.forEach { item ->
                            val isActive = activeRoute == item.route
                            val label = TranslationUtils.translate(
                                item.mobileLabelKey ?: item.labelKey,
                                lang
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (activeRoute != item.route) onNavigate(item.route)
                                    }
                                    .padding(vertical = 6.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(48.dp)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isActive) MaterialTheme.colorScheme.primaryContainer
                                            else Color.Transparent
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = label,
                                        tint = if (isActive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
        modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun SidebarNavItemRow(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        contentColor = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
