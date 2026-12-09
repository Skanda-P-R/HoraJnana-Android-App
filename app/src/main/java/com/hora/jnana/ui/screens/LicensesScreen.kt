package com.hora.jnana.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.hora.jnana.ui.theme.HoraMonoStyle
import com.hora.jnana.utils.TranslationUtils

@Composable
fun LicensesScreen(navController: NavController, lang: String) {
    val uriHandler = LocalUriHandler.current
    val isTwoCol = LocalConfiguration.current.screenWidthDp >= 600

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Licenses", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "licenses") {
                        navController.navigateUp()
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ObservatoryCard {
                SectionHeaderRow(
                    title = "HoraJnana — AGPL v3",
                    badgeText = "Open Source"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "This application is open-source and licensed under the GNU Affero General Public License v3.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { uriHandler.openUri("https://github.com/Skanda-P-R/HoraJnana-Android-App") },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (lang == "kn") "ಮೂಲ ಕೋಡ್" else "Source Code",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = { uriHandler.openUri("https://github.com/Skanda-P-R/HoraJnana-REST-API") },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (lang == "kn") "ಬ್ಯಾಕೆಂಡ್ ಕೋಡ್" else "Backend Code",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            val swissCard: @Composable () -> Unit = {
                ObservatoryCard {
                    SectionHeaderRow(title = "Swiss Ephemeris")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This app consumes data from a backend utilizing the Swiss Ephemeris.\n\n" +
                            "Swiss Ephemeris is copyright © Astrodienst AG, Switzerland.\n" +
                            "It is licensed under the GNU AGPL.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Official Website: https://www.astro.com/swisseph/",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            uriHandler.openUri("https://www.astro.com/swisseph/")
                        }
                    )
                }
            }

            val creditsCard: @Composable () -> Unit = {
                ObservatoryCard {
                    SectionHeaderRow(title = "Open Source Credits")
                    Spacer(modifier = Modifier.height(6.dp))
                    val credits = listOf(
                        "Jetpack Compose (Apache 2.0)",
                        "Retrofit & OkHttp (Apache 2.0)",
                        "Coil (Apache 2.0)",
                        "Moshi (Apache 2.0)",
                        "Kotlin Coroutines (Apache 2.0)",
                        "Google Play Services (Location)",
                        "Plus Jakarta Sans Font (SIL OFL 1.1)",
                        "JetBrains Mono Font (SIL OFL 1.1)",
                        "Noto Sans Kannada Font (SIL OFL 1.1)"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        credits.forEach { credit ->
                            Text(
                                text = "• $credit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (isTwoCol) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) { swissCard() }
                    Box(modifier = Modifier.weight(1f)) { creditsCard() }
                }
            } else {
                swissCard()
                creditsCard()
            }

            ObservatoryCard {
                SectionHeaderRow(title = "Full AGPL v3 License Text")
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    Text(
                        text = agplLicenseText,
                        style = MaterialTheme.typography.bodySmall.merge(HoraMonoStyle),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private val agplLicenseText = """
                    GNU AFFERO GENERAL PUBLIC LICENSE
                       Version 3, 19 November 2007

 Copyright (C) 2007 Free Software Foundation, Inc. <https://fsf.org/>
 Everyone is permitted to copy and distribute verbatim copies
 of this license document, but changing it is not allowed.

                            Preamble

  The GNU Affero General Public License is a free, copyleft license for
software and other kinds of works, specifically designed to ensure
cooperation with the community in the case of network server software.

  The licenses for most software and other practical works are designed
to take away your freedom to share and change the works. By contrast,
our general public licenses are intended to guarantee your freedom to
share and change all versions of a program--to make sure it remains free
software for all its users.
...
(Remaining text available in project root LICENSE file)
""".trimIndent()
