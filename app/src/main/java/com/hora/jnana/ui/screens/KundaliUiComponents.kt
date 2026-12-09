package com.hora.jnana.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.hora.jnana.models.ActiveDasha
import com.hora.jnana.models.DashaPeriod
import com.hora.jnana.models.DashaResponse
import com.hora.jnana.models.KundaliResponse
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.ui.theme.LocalCelestialColors
import com.hora.jnana.utils.DateUtils
import com.hora.jnana.utils.TranslationUtils
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun KundaliInfoTabContent(
    dasha: DashaResponse,
    kundali: KundaliResponse?,
    lang: String,
    formatDegrees: (Double) -> String,
    formatDecimalYears: (Double) -> String,
    extraTopCard: (@Composable () -> Unit)? = null
) {
    val isTwoCol = LocalConfiguration.current.screenWidthDp >= 600
    val cards = mutableListOf<@Composable () -> Unit>()

    if (extraTopCard != null) {
        cards.add(extraTopCard)
    }

    cards.add {
        ObservatoryCard {
            SectionHeaderRow(title = TranslationUtils.translate("Moon Information", lang))
            DetailRow(
                label = TranslationUtils.translate("Rashi", lang),
                value = dasha.moon.rasi,
                showDivider = true
            )
            val padaText = if (dasha.moon.nakshatraPada != null) ", ${dasha.moon.nakshatraPada}" else ""
            DetailRow(
                label = TranslationUtils.translate("Nakshatra, Pada", lang),
                value = "${dasha.moon.nakshatra}$padaText",
                showDivider = kundali?.lagna != null
            )
            kundali?.lagna?.let { lagna ->
                DetailRow(
                    label = TranslationUtils.translate("Lagna", lang),
                    value = formatDegrees(lagna.degreeInRasi),
                    monoValue = true,
                    showDivider = false
                )
            }
        }
    }

    cards.add {
        ObservatoryCard {
            SectionHeaderRow(title = TranslationUtils.translate("Balance of Dasha", lang))
            DetailRow(
                label = TranslationUtils.translate("Lord", lang),
                value = dasha.dashaBalance.lord,
                showDivider = true
            )
            DetailRow(
                label = TranslationUtils.translate("Remaining", lang),
                value = formatDecimalYears(dasha.dashaBalance.remainingYears),
                monoValue = true,
                showDivider = false
            )
        }
    }

    cards.add {
        ObservatoryCard {
            SectionHeaderRow(title = TranslationUtils.translate("Active Dasha", lang))
            val hasAntar = dasha.activeDasha.antardasha != null
            val hasPratyantar = dasha.activeDasha.pratyantardasha != null
            DetailRow(
                label = TranslationUtils.translate("Mahadasha", lang),
                value = dasha.activeDasha.mahadasha,
                showDivider = hasAntar || hasPratyantar
            )
            dasha.activeDasha.antardasha?.let {
                DetailRow(
                    label = TranslationUtils.translate("Antardasha", lang),
                    value = it,
                    showDivider = hasPratyantar
                )
            }
            dasha.activeDasha.pratyantardasha?.let {
                DetailRow(
                    label = TranslationUtils.translate("Pratyantardasha", lang),
                    value = it,
                    showDivider = false
                )
            }
        }
    }

    if (kundali != null) {
        val yogi = kundali.yogiAvayogi
        cards.add {
            ObservatoryCard {
                SectionHeaderRow(title = TranslationUtils.translate("Yogi and Aviyogi", lang))
                DetailRow(TranslationUtils.translate("Yogi", lang), yogi.yogiPlanet, showDivider = true)
                DetailRow(TranslationUtils.translate("Avayogi", lang), yogi.avayogiPlanet, showDivider = true)
                DetailRow(TranslationUtils.translate("Duplicate Yogi", lang), yogi.duplicateYogi, showDivider = false)
            }
        }

        cards.add {
            ObservatoryCard {
                SectionHeaderRow(title = TranslationUtils.translate("Chara Karakas", lang))
                DetailRow(TranslationUtils.translate("Atmakaraka", lang), kundali.atmakaraka.planet, showDivider = true)
                DetailRow(TranslationUtils.translate("Darakaraka", lang), kundali.darakaraka.planet, showDivider = false)
            }
        }

        kundali.panchaPakshi?.let { pakshi ->
            cards.add {
                ObservatoryCard {
                    SectionHeaderRow(title = TranslationUtils.translate("Pancha Pakshi", lang))
                    DetailRow(
                        TranslationUtils.translate("Bird", lang),
                        TranslationUtils.translate(pakshi.bird, lang),
                        showDivider = true
                    )
                    DetailRow(
                        TranslationUtils.translate("Element", lang),
                        TranslationUtils.translate(pakshi.element, lang),
                        showDivider = false
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isTwoCol) {
            cards.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { cardFn ->
                        Box(modifier = Modifier.weight(1f)) { cardFn() }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            cards.forEach { it() }
        }

        if (kundali != null) {
            val p = kundali.panchanga
            ObservatoryCard {
                SectionHeaderRow(title = TranslationUtils.translate("Panchanga", lang))
                if (isTwoCol) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            DetailRow(TranslationUtils.translate("Samvatsara", lang), p["samvatsara"] ?: "--")
                            DetailRow(TranslationUtils.translate("Ayana", lang), p["ayana"] ?: "--")
                            DetailRow(TranslationUtils.translate("Rutu", lang), p["rutu"] ?: "--")
                            DetailRow(TranslationUtils.translate("Masa", lang), p["masa"] ?: "--")
                            DetailRow(TranslationUtils.translate("Paksha", lang), p["paksha"] ?: "--", showDivider = false)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            DetailRow(TranslationUtils.translate("Vara", lang), p["vara"] ?: "--")
                            DetailRow(TranslationUtils.translate("Tithi", lang), p["tithi"] ?: "--")
                            DetailRow(TranslationUtils.translate("Nakshatra", lang), p["nakshatra"] ?: "--")
                            DetailRow(TranslationUtils.translate("Yoga", lang), p["yoga"] ?: "--")
                            DetailRow(TranslationUtils.translate("Karana", lang), p["karana"] ?: "--", showDivider = false)
                        }
                    }
                } else {
                    DetailRow(TranslationUtils.translate("Samvatsara", lang), p["samvatsara"] ?: "--")
                    DetailRow(TranslationUtils.translate("Ayana", lang), p["ayana"] ?: "--")
                    DetailRow(TranslationUtils.translate("Rutu", lang), p["rutu"] ?: "--")
                    DetailRow(TranslationUtils.translate("Masa", lang), p["masa"] ?: "--")
                    DetailRow(TranslationUtils.translate("Paksha", lang), p["paksha"] ?: "--")
                    DetailRow(TranslationUtils.translate("Vara", lang), p["vara"] ?: "--")
                    DetailRow(TranslationUtils.translate("Tithi", lang), p["tithi"] ?: "--")
                    DetailRow(TranslationUtils.translate("Nakshatra", lang), p["nakshatra"] ?: "--")
                    DetailRow(TranslationUtils.translate("Yoga", lang), p["yoga"] ?: "--")
                    DetailRow(TranslationUtils.translate("Karana", lang), p["karana"] ?: "--", showDivider = false)
                }
            }
        }
    }
}

@Composable
fun KundaliChartTabContent(
    imageModel: Any?,
    contentDescription: String,
    kundali: KundaliResponse?,
    lang: String,
    formatDegrees: (Double) -> String
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val isSplit = screenWidth >= 840
    val isTwoColPlanets = screenWidth >= 600
    val lagna = kundali?.lagna
    val planets = kundali?.planets ?: emptyList()

    val planetCards = mutableListOf<@Composable () -> Unit>()
    lagna?.let { l ->
        planetCards.add {
            PrimaryGradientCard {
                SectionHeaderRow(
                    title = TranslationUtils.translate("Lagna", lang),
                    badgeText = l.rasi,
                    dividerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                )
                DetailRow(TranslationUtils.translate("Rashi", lang), l.rasi, showDivider = true)
                DetailRow(
                    TranslationUtils.translate("Degree", lang),
                    formatDegrees(l.degreeInRasi),
                    monoValue = true,
                    showDivider = false
                )
            }
        }
    }

    planets.forEach { planet ->
        planetCards.add {
            ObservatoryCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = TranslationUtils.translate(planet.planet, lang).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (planet.retrograde) {
                        PillBadge(
                            text = TranslationUtils.translate("Retrograde", lang),
                            style = PillBadgeStyle.WARNING
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = LocalCelestialColors.current.border)
                Spacer(modifier = Modifier.height(4.dp))
                DetailRow(TranslationUtils.translate("Rashi", lang), planet.rasi, showDivider = true)
                DetailRow(
                    TranslationUtils.translate("Degree", lang),
                    formatDegrees(planet.degreeInRasi),
                    monoValue = true,
                    showDivider = false
                )
            }
        }
    }

    val chartPreview: @Composable (Modifier) -> Unit = { mod ->
        ObservatoryCard(
            modifier = mod,
            shape = RoundedCornerShape(26.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )
            }
        }
    }

    val planetsGrid: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isTwoColPlanets) {
                planetCards.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cardFn ->
                            Box(modifier = Modifier.weight(1f)) { cardFn() }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                planetCards.forEach { it() }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isSplit) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top
            ) {
                chartPreview(Modifier.widthIn(min = 300.dp, max = 420.dp).weight(0.45f))
                if (planetCards.isNotEmpty()) {
                    planetsGrid(Modifier.weight(0.55f))
                }
            }
        } else {
            chartPreview(Modifier.fillMaxWidth())
            if (planetCards.isNotEmpty()) {
                planetsGrid(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun DashaTimelineTabContent(
    dashaResp: DashaResponse,
    targetTimeMillis: Long,
    selectedL1: DashaPeriod?,
    selectedL2: DashaPeriod?,
    lang: String,
    onResetL1: () -> Unit,
    onResetL2: () -> Unit,
    onSelectPeriod: (DashaPeriod) -> Unit
) {
    val timeline = dashaResp.timeline
    val activeDasha = dashaResp.activeDasha

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (selectedL1 != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onResetL1),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = "L1: ${TranslationUtils.translate(selectedL1.lord, lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (selectedL2 != null) {
                        Text(
                            text = "›",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onResetL2),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "L2: ${TranslationUtils.translate(selectedL2.lord, lang)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        val displayList = when {
            selectedL2 != null -> selectedL2.subPeriods
            selectedL1 != null -> selectedL1.subPeriods
            else -> timeline
        }
        val canClick = selectedL2 == null

        displayList.forEach { period ->
            val isActive = isDashaActive(period, targetTimeMillis, activeDasha)
            val clickable = canClick && period.subPeriods.isNotEmpty()
            DashaPeriodCard(
                period = period,
                isActive = isActive,
                clickable = clickable,
                lang = lang,
                onClick = { onSelectPeriod(period) }
            )
        }
    }
}

@Composable
fun DashaPeriodCard(
    period: DashaPeriod,
    isActive: Boolean,
    clickable: Boolean,
    lang: String,
    onClick: () -> Unit
) {
    val rawStart = period.start.split("T").first()
    val rawEnd = period.end.split("T").first()
    val formatRaw = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val formatDisplay = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())

    val startDate = try {
        val date = formatRaw.parse(rawStart)
        if (date != null) formatDisplay.format(date) else rawStart
    } catch (_: Exception) {
        rawStart
    }

    val endDate = try {
        val date = formatRaw.parse(rawEnd)
        if (date != null) formatDisplay.format(date) else rawEnd
    } catch (_: Exception) {
        rawEnd
    }

    val cardContent: @Composable ColumnScope.() -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = TranslationUtils.translate(period.lord, lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    if (isActive) {
                        PillBadge(
                            text = TranslationUtils.translate("Active", lang),
                            style = PillBadgeStyle.SOLID
                        )
                    }
                }
                Text(
                    text = "$startDate → $endDate",
                    style = MaterialTheme.typography.bodySmall.merge(HoraMonoStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (clickable) {
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Expand",
                        tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (isActive) {
        PrimaryGradientCard(
            shape = RoundedCornerShape(16.dp),
            borderColor = MaterialTheme.colorScheme.primary,
            borderWidth = 2.dp,
            onClick = if (clickable) onClick else null,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            content = cardContent
        )
    } else {
        ObservatoryCard(
            shape = RoundedCornerShape(16.dp),
            onClick = if (clickable) onClick else null,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            content = cardContent
        )
    }
}

@Composable
fun KarakasTabContent(
    kundali: KundaliResponse?,
    lang: String,
    formatDegrees: (Double) -> String
) {
    val karakas = kundali?.charaKarakas ?: emptyList()
    val isTwoCol = LocalConfiguration.current.screenWidthDp >= 600

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (karakas.isEmpty()) {
            ObservatoryCard {
                Text(
                    text = TranslationUtils.translate("No Karakas data available", lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (isTwoCol) {
            karakas.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    pair.forEach { karaka ->
                        Box(modifier = Modifier.weight(1f)) {
                            KarakaCardItem(karaka, lang, formatDegrees)
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            karakas.forEach { karaka ->
                KarakaCardItem(karaka, lang, formatDegrees)
            }
        }
    }
}

@Composable
private fun KarakaCardItem(
    karaka: com.hora.jnana.models.KarakaInfo,
    lang: String,
    formatDegrees: (Double) -> String
) {
    ObservatoryCard {
        SectionHeaderRow(
            title = TranslationUtils.translate(karaka.karaka, lang),
            badgeText = karaka.planet
        )
        DetailRow(TranslationUtils.translate("Planet", lang), karaka.planet)
        DetailRow(
            TranslationUtils.translate("Degree", lang),
            formatDegrees(karaka.degreeInRasi),
            monoValue = true
        )
        DetailRow(TranslationUtils.translate("Rashi", lang), karaka.rasi)
        DetailRow(
            TranslationUtils.translate("Nakshatra, Pada", lang),
            "${karaka.nakshatra}, ${karaka.pada}",
            showDivider = false
        )
        if (karaka.signification.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = karaka.signification,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}
