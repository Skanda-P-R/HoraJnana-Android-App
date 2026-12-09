package com.hora.jnana.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hora.jnana.DataStoreManager
import com.hora.jnana.ui.theme.LocalCelestialColors
import kotlinx.coroutines.launch

@Composable
fun LocationPermissionScreen(
    navController: NavController,
    dataStoreManager: DataStoreManager,
    lang: String,
    onPermissionGranted: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val celestial = LocalCelestialColors.current
    val primary = MaterialTheme.colorScheme.primary

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scope.launch {
                dataStoreManager.savePrivacyAccepted(true)
                onPermissionGranted()
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "locOrbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "locOrbitAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(500f, 0f),
                    radius = 1200f
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, celestial.border),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(orbitAngle)
                    ) {
                        drawCircle(
                            color = primary.copy(alpha = 0.35f),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        primary.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .border(1.dp, primary.copy(alpha = 0.25f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(38.dp),
                            tint = primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = if (lang == "kn") "ಸ್ಥಳದ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ" else "Location Permission Required",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (lang == "kn")
                        "ನಿಮ್ಮ ಪ್ರಸ್ತುತ ಅಂದಾಜು ಸ್ಥಳಕ್ಕೆ ಅನುಗುಣವಾಗಿ ನಿಖರವಾದ ಪಂಚಾಂಗ ಮತ್ತು ಹೋರಾ ಸಮಯವನ್ನು ಲೆಕ್ಕಹಾಕಲು ನಮಗೆ ನಿಮ್ಮ ಸಾಧನದ ಅಂದಾಜು ಸ್ಥಳದ ಅನುಮತಿಯ ಅಗತ್ಯವಿದೆ.\n\nನಿಮ್ಮ ಸ್ಥಳವನ್ನು ಸರ್ವರ್‌ಗೆ ಕಳುಹಿಸಲಾಗುವುದಿಲ್ಲ ಮತ್ತು ಅಪ್ಲಿಕೇಶನ್‌ನಲ್ಲಿ ಮಾತ್ರ ಬಳಸಲಾಗುತ್ತದೆ."
                    else
                        "To calculate accurate Panchanga and Hora timings for your approximate location, we need access to your device's coarse location.\n\nYour location data remains on your device and is never sent to our servers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 340.dp)
                )

                Spacer(modifier = Modifier.height(26.dp))

                Button(
                    onClick = {
                        launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (lang == "kn") "ಒಪ್ಪಿಕೊಳ್ಳಿ ಮತ್ತು ಅನುಮತಿ ನೀಡಿ" else "Accept & Grant Permission",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = { navController.navigate("privacy_policy") },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (lang == "kn") "ಗೌಪ್ಯತಾ ನೀತಿಯನ್ನು ಓದಿ" else "Read Privacy Policy",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
