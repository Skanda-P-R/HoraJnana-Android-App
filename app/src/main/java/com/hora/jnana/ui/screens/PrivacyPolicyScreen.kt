package com.hora.jnana.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.hora.jnana.utils.TranslationUtils

@Composable
fun PrivacyPolicyScreen(navController: NavController, lang: String) {
    val uriHandler = LocalUriHandler.current

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ObservatoryTopBar(
                title = TranslationUtils.translate("Privacy", lang),
                showBack = true,
                onBack = {
                    if (navController.currentDestination?.route == "privacy_policy") {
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
                    title = if (lang == "kn") "HoraJnana ಗೌಪ್ಯತಾ ನೀತಿ" else "Privacy Policy for HoraJnana",
                    badgeText = "Dec 9, 2026"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (lang == "kn")
                        "HoraJnana (\"ನಾವು\" ಅಥವಾ \"ನಮ್ಮ\") ನಿಮ್ಮ ಗೌಪ್ಯತೆಯನ್ನು ಗೌರವಿಸುತ್ತದೆ. ನೀವು ನಮ್ಮ ಮೊಬೈಲ್ ಅಪ್ಲಿಕೇಶನ್ ಬಳಸುವಾಗ ನಿಮ್ಮ ಮಾಹಿತಿಯನ್ನು ನಾವು ಹೇಗೆ ನಿರ್ವಹಿಸುತ್ತೇವೆ ಎಂಬುದನ್ನು ಈ ಗೌಪ್ಯತಾ ನೀತಿಯು ವಿವರಿಸುತ್ತದೆ."
                    else
                        "HoraJnana (\"we\", \"us\", or \"our\") values your privacy. This Privacy Policy explains how we handle your information when you use our mobile application.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ObservatoryCard {
                SectionHeaderRow(
                    title = if (lang == "kn") "1. ಮಾಹಿತಿ ಸಂಗ್ರಹಣೆ ಮತ್ತು ಬಳಕೆ" else "1. Information Collection and Use"
                )
                Spacer(modifier = Modifier.height(8.dp))

                PolicySection(
                    title = if (lang == "kn") "ಸ್ಥಳ ಡೇಟಾ (ಅಂದಾಜು ಸ್ಥಳ)" else "Location Data",
                    content = if (lang == "kn")
                        "ನಿಮ್ಮ ಅಂದಾಜು ನಿರ್ದೇಶಾಂಕಗಳ ಆಧಾರದ ಮೇಲೆ ನಿಖರವಾದ ಪಂಚಾಂಗ ಮತ್ತು ಹೋರಾ ಲೆಕ್ಕಾಚಾರಗಳನ್ನು ಒದಗಿಸಲು HoraJnana ಕೇವಲ ಅಂದಾಜು ಸ್ಥಳ ಪ್ರವೇಶವನ್ನು (Coarse Location / ACCESS_COARSE_LOCATION) ಮಾತ್ರ ವಿನಂತಿಸುತ್ತದೆ. ನಿಖರವಾದ GPS ಸ್ಥಳವನ್ನು (Fine Location) ವಿನಂತಿಸಲಾಗುವುದಿಲ್ಲ ಅಥವಾ ಸಂಗ್ರಹಿಸಲಾಗುವುದಿಲ್ಲ.\n\n" +
                            "• ಸ್ಥಳೀಯ ಸಂಸ್ಕರಣೆ: ಸ್ಥಳೀಯ ಸೂರ್ಯೋದಯ, ಸೂರ್ಯಾಸ್ತ ಮತ್ತು ಇತರ ಆಕಾಶ ಘಟನೆಗಳನ್ನು ನಿರ್ಧರಿಸಲು ನಿಮ್ಮ ಅಂದಾಜು ನಿರ್ದೇಶಾಂಕಗಳನ್ನು ಅಪ್ಲಿಕೇಶನ್‌ನಲ್ಲಿ ಮಾತ್ರ ಬಳಸಲಾಗುತ್ತದೆ.\n" +
                            "• ಸರ್ವರ್ ಟ್ರ್ಯಾಕಿಂಗ್ ಇಲ್ಲ: ನಿಮ್ಮ ನೈಜ-ಸಮಯದ ಸ್ಥಳ ಡೇಟಾವನ್ನು ನಮ್ಮ ಸರ್ವರ್‌ಗಳಿಗೆ ಎಂದಿಗೂ ಕಳುಹಿಸಲಾಗುವುದಿಲ್ಲ ಅಥವಾ ಬಾಹ್ಯವಾಗಿ ಸಂಗ್ರಹಿಸಲಾಗುವುದಿಲ್ಲ.\n" +
                            "• ಹಸ್ತಚಾಲಿತ ಆಯ್ಕೆ: ನೀವು ಸ್ಥಳ ಅನುಮತಿಯನ್ನು ನೀಡಲು ಬಯಸದಿದ್ದರೆ, ಸ್ವಯಂಚಾಲಿತ ಸ್ಥಳ ಪತ್ತೆಯನ್ನು ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಬಹುದು ಮತ್ತು ನಮ್ಮ ಪಟ್ಟಿಯಿಂದ ಸ್ಥಳವನ್ನು ಹಸ್ತಚಾಲಿತವಾಗಿ ಆಯ್ಕೆ ಮಾಡಬಹುದು."
                    else
                        "HoraJnana requests only coarse (approximate) location access (ACCESS_COARSE_LOCATION) to provide accurate astrological (Panchanga) and Hora calculations based on your approximate coordinates. Fine or precise GPS location is not requested or collected.\n\n" +
                            "• Local Processing: Your approximate coordinates are used exclusively within the application to determine local Sunrise, Sunset, and other celestial events.\n" +
                            "• No Server Tracking: Your real-time location data is never sent to our servers or stored externally.\n" +
                            "• Manual Override: You can disable automatic location detection and manually select a location from our registry if you prefer not to grant location permissions."
                )

                PolicySection(
                    title = if (lang == "kn") "ದೃಢೀಕರಣ ಡೇಟಾ" else "Authentication Data",
                    content = if (lang == "kn")
                        "ದೃಢೀಕರಣಕ್ಕಾಗಿ ಅಪ್ಲಿಕೇಶನ್ ಅನನ್ಯ ಸಾಧನ ಗುರುತಿಸುವಿಕೆಯನ್ನು (Android ID) ಬಳಸುತ್ತದೆ.\n\n" +
                            "• ನಾವು ನಿಮ್ಮ ಹೆಸರು, ಇಮೇಲ್ ಅಥವಾ ಪ್ರೊಫೈಲ್ ಚಿತ್ರವನ್ನು ಸಂಗ್ರಹಿಸುವುದಿಲ್ಲ ಅಥವಾ ಉಳಿಸುವುದಿಲ್ಲ.\n" +
                            "• ಯಾವುದೇ ವೈಯಕ್ತಿಕ ಮಾಹಿತಿಯ ಅಗತ್ಯವಿಲ್ಲದೆ Hora API ಗೆ ನಿಮ್ಮ ಪ್ರವೇಶವನ್ನು ಸುರಕ್ಷಿತಗೊಳಿಸಲು ಮತ್ತು ನಿಮ್ಮ ಸೆಷನ್ ನಿರ್ವಹಿಸಲು ಮಾತ್ರ ಈ ಗುರುತಿಸುವಿಕೆಯನ್ನು ಬಳಸಲಾಗುತ್ತದೆ."
                    else
                        "The app uses a unique device identifier (Android ID) for authentication.\n\n" +
                            "• We do not collect or store your name, email, or profile picture.\n" +
                            "• This identifier is used solely to secure your access to the Hora API and manage your session without requiring personal information.",
                    isLast = true
                )
            }

            ObservatoryCard {
                SectionHeaderRow(
                    title = if (lang == "kn") "2. ಡೇಟಾ ಸಂಗ್ರಹಣೆ ಮತ್ತು ಸುರಕ್ಷತೆ" else "2. Data Storage and Security"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (lang == "kn")
                        "• ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮಾಡಿದ ಸಂಗ್ರಹಣೆ: ಉಳಿಸಿದ ಜನ್ಮ ಕುಂಡಲಿ ಡೇಟಾವನ್ನು ನಿಮ್ಮ ಸಾಧನದಲ್ಲಿ AES ಬಳಸಿ ಎನ್‌ಕ್ರಿಪ್ಟ್ ಮಾಡಲಾಗುತ್ತದೆ.\n" +
                            "• ಮೂರನೇ ವ್ಯಕ್ತಿಯೊಂದಿಗೆ ಹಂಚಿಕೆ ಇಲ್ಲ: ನಿಮ್ಮ ವೈಯಕ್ತಿಕ ಮಾಹಿತಿಯನ್ನು ನಾವು ಹೊರಗಿನವರಿಗೆ ಮಾರಾಟ ಮಾಡುವುದಿಲ್ಲ, ವಿನಿಮಯ ಮಾಡುವುದಿಲ್ಲ ಅಥವಾ ವರ್ಗಾಯಿಸುವುದಿಲ್ಲ.\n" +
                            "• ಬ್ಯಾಕಪ್ ನೀತಿ: ಅಪ್ಲಿಕೇಶನ್ ಅನ್‌ಇನ್‌ಸ್ಟಾಲ್ ಮಾಡಿದಾಗ ಸೂಕ್ಷ್ಮ ಡೇಟಾ ಅಳಿಸಲ್ಪಡುವುದನ್ನು ಖಚಿತಪಡಿಸಿಕೊಳ್ಳಲು ಅಪ್ಲಿಕೇಶನ್ ಬ್ಯಾಕಪ್ ಅನ್ನು ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಲಾಗಿದೆ."
                    else
                        "• Encrypted Storage: Saved Birth Kundali data is encrypted using AES on your device.\n" +
                            "• No Third-Party Sharing: We do not sell, trade, or otherwise transfer your personal information to outside parties.\n" +
                            "• Backup Policy: Application backup is disabled to ensure that sensitive data is wiped upon uninstallation.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ObservatoryCard {
                SectionHeaderRow(
                    title = if (lang == "kn") "3. ಮೂರನೇ ವ್ಯಕ್ತಿಯ ಸೇವೆಗಳು" else "3. Third-Party Services"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (lang == "kn")
                        "ನಮ್ಮ ಅಪ್ಲಿಕೇಶನ್ HoraJnana REST API ಅನ್ನು ಬಳಸುತ್ತದೆ. ನಿಮ್ಮ ಸಾಧನದ ಪ್ರವೇಶವನ್ನು ಪರಿಶೀಲಿಸಲು ಅಪ್ಲಿಕೇಶನ್ ನಿಮ್ಮ ದೃಢೀಕರಣ ಟೋಕನ್ ಅನ್ನು API ಗೆ ಕಳುಹಿಸಿದರೂ, ಅದು ನಿಮ್ಮ ಪ್ರಸ್ತುತ ಸಾಧನದ ಸ್ಥಳ ನಿರ್ದೇಶಾಂಕಗಳನ್ನು API ಸರ್ವರ್‌ಗೆ ಕಳುಹಿಸುವುದಿಲ್ಲ."
                    else
                        "Our app consumes the HoraJnana REST API. While the app sends your authentication token to the API to verify your device's access, it does not send your current device location coordinates to the API server.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "https://github.com/Skanda-P-R/HoraJnana-REST-API",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        uriHandler.openUri("https://github.com/Skanda-P-R/HoraJnana-REST-API")
                    }
                )
            }

            ObservatoryCard {
                SectionHeaderRow(
                    title = if (lang == "kn") "4. ನಿಮ್ಮ ಸಮ್ಮತಿ" else "4. Your Consent"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (lang == "kn")
                        "ನಮ್ಮ ಅಪ್ಲಿಕೇಶನ್ ಬಳಸುವ ಮೂಲಕ, ನೀವು ನಮ್ಮ ಗೌಪ್ಯತಾ ನೀತಿಗೆ ಸಮ್ಮತಿಸುತ್ತೀರಿ. ವಿವರಿಸಿದಂತೆ ಅಂದಾಜು ಸ್ಥಳ ಡೇಟಾದ ಬಳಕೆಗೆ ನೀವು ಒಪ್ಪದಿದ್ದರೆ, ನೀವು ಸ್ಥಳ ಅನುಮತಿಯನ್ನು ನಿರಾಕರಿಸಬಹುದು ಮತ್ತು ಹಸ್ತಚಾಲಿತ ಸ್ಥಳ ಆಯ್ಕೆ ವೈಶಿಷ್ಟ್ಯವನ್ನು ಬಳಸಬಹುದು."
                    else
                        "By using our app, you consent to our Privacy Policy. If you do not agree with the use of coarse location data as described, you may deny the location permission and use the manual location selection feature.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                PolicySection(
                    title = if (lang == "kn") "5. ನಮ್ಮನ್ನು ಸಂಪರ್ಕಿಸಿ" else "5. Contact Us",
                    content = if (lang == "kn")
                        "ಈ ಗೌಪ್ಯತಾ ನೀತಿಯ ಬಗ್ಗೆ ನಿಮಗೆ ಯಾವುದೇ ಪ್ರಶ್ನೆಗಳಿದ್ದರೆ, GitHub ರೆಪೊಸಿಟರಿ ಮೂಲಕ ನೀವು ಡೆವಲಪರ್ ಅನ್ನು ಸಂಪರ್ಕಿಸಬಹುದು."
                    else
                        "If you have any questions regarding this Privacy Policy, you can contact the developer via the GitHub repository.",
                    isLast = true
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "https://github.com/Skanda-P-R/HoraJnana-Android-App",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        uriHandler.openUri("https://github.com/Skanda-P-R/HoraJnana-Android-App")
                    }
                )
            }
        }
    }
}

@Composable
fun PolicySection(title: String, content: String, isLast: Boolean = false) {
    Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 14.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
