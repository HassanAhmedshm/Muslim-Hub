@file:OptIn(ExperimentalLayoutApi::class)

package com.muslimhub.app.ui.qiblah

import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muslimhub.app.core.theme.LocalAppLanguage
import com.muslimhub.app.core.theme.LocalAppStrings
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.ui.components.ResponsiveScreenContainer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblahScreen(
    settings: UserSettings,
    onOpenCityPicker: () -> Unit
) {
    val vm: QiblahViewModel = viewModel()
    val reading by vm.reading.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val haptic = LocalHapticFeedback.current

    var showCalibrateDialog by remember { mutableStateOf(false) }

    DisposableEffect(settings.latitude, settings.longitude) {
        val mgr = CompassSensorManager(context, settings.latitude, settings.longitude) {
            vm.updateReading(it)
        }
        mgr.start()
        onDispose { mgr.stop() }
    }

    val distanceKm = vm.distanceToMakkahKm(settings).roundToInt()
    val qiblahDeg = if (distanceKm < 1) 0f else vm.qiblahBearing(settings).toFloat()

    // Continuous unwrapped target rotation for dial so 0/360 never jumps
    var continuousDialAngle by remember { mutableFloatStateOf(-reading.azimuthDegrees) }
    LaunchedEffect(reading.azimuthDegrees) {
        val targetDial = -reading.azimuthDegrees
        val delta = CompassSensorManager.shortestAngleDelta(continuousDialAngle, targetDial)
        continuousDialAngle += delta
    }

    val animatedDialAngle by animateFloatAsState(
        targetValue = continuousDialAngle,
        animationSpec = tween(durationMillis = 140),
        label = "compassDial"
    )

    val alignmentDelta = CompassSensorManager.shortestAngleDelta(reading.azimuthDegrees, qiblahDeg)
    val isAligned = reading.hasSensor && abs(alignmentDelta) <= 5f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 14.dp)
    ) {
        ResponsiveScreenContainer {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.qiblahTitle,
                    style = MaterialTheme.typography.headlineMedium
                )
                OutlinedButton(onClick = { showCalibrateDialog = true }) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.calibrateCompass)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Location + Bearing + Distance Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenCityPicker)
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = settings.cityDisplayName(lang),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Text(
                            text = "${strings.distanceToMakkahLabel}: $distanceKm ${strings.kmUnit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${qiblahDeg.roundToInt()}°",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.qiblahBearingLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Alignment Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isAligned) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isAligned) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = when {
                            !reading.hasSensor -> strings.noMagnetometerWarning
                            isAligned -> strings.facingQiblah
                            alignmentDelta > 0f -> "${strings.turnRight} (${abs(alignmentDelta).roundToInt()}°)"
                            else -> "${strings.turnLeft} (${abs(alignmentDelta).roundToInt()}°)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isAligned) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Responsive Compass Dial
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val dialSize = (maxWidth * 0.72f).coerceIn(200.dp, 280.dp)
                val primaryColor = MaterialTheme.colorScheme.primary
                val goldColor = MaterialTheme.colorScheme.secondary
                val ringColor = MaterialTheme.colorScheme.outlineVariant
                val surfaceColor = MaterialTheme.colorScheme.surface
                val tickColor = MaterialTheme.colorScheme.onSurfaceVariant

                val cardinalTextPaint = remember(tickColor) {
                    android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 32f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                }

                Box(
                    modifier = Modifier.size(dialSize),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f - 12f

                        // Fixed top indicator line (device heading)
                        drawLine(
                            color = if (isAligned) primaryColor else goldColor,
                            start = Offset(center.x, 4f),
                            end = Offset(center.x, 22f),
                            strokeWidth = 6f
                        )

                        // Outer circle
                        drawCircle(
                            color = surfaceColor,
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            color = if (isAligned) primaryColor else ringColor,
                            radius = radius,
                            center = center,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = if (isAligned) 8f else 4f
                            )
                        )

                        // Rotating dial
                        rotate(degrees = animatedDialAngle, pivot = center) {
                            for (deg in 0 until 360 step 15) {
                                val rad = Math.toRadians(deg.toDouble() - 90.0)
                                val isMajor = deg % 90 == 0
                                val inner = if (isMajor) radius - 22f else radius - 12f
                                val start = Offset(
                                    center.x + (inner * cos(rad)).toFloat(),
                                    center.y + (inner * sin(rad)).toFloat()
                                )
                                val end = Offset(
                                    center.x + ((radius - 4f) * cos(rad)).toFloat(),
                                    center.y + ((radius - 4f) * sin(rad)).toFloat()
                                )
                                drawLine(
                                    color = if (deg == 0) Color(0xFFBA1A1A) else tickColor.copy(alpha = if (isMajor) 0.85f else 0.4f),
                                    start = start,
                                    end = end,
                                    strokeWidth = if (isMajor) 4f else 2f
                                )
                            }

                            // Cardinal letters (N/E/S/W or ش/ق/ج/غ)
                            val cardinals = listOf(
                                0 to strings.cardinalN,
                                90 to strings.cardinalE,
                                180 to strings.cardinalS,
                                270 to strings.cardinalW
                            )
                            val labelRadius = radius - 34f
                            cardinals.forEach { (deg, letter) ->
                                val rad = Math.toRadians(deg.toDouble() - 90.0)
                                val lx = center.x + (labelRadius * cos(rad)).toFloat()
                                val ly = center.y + (labelRadius * sin(rad)).toFloat() + 11f
                                cardinalTextPaint.color = if (deg == 0) Color(0xFFBA1A1A).toArgb() else tickColor.toArgb()
                                drawContext.canvas.nativeCanvas.drawText(letter, lx, ly, cardinalTextPaint)
                            }

                            // Qiblah Arrow pointing toward qiblahDeg on the dial (kept inside cardinal ring)
                            rotate(degrees = qiblahDeg, pivot = center) {
                                val tipY = center.y - radius * 0.54f
                                val arrowPath = Path().apply {
                                    moveTo(center.x, tipY)
                                    lineTo(center.x - 16f, center.y - radius * 0.22f)
                                    lineTo(center.x, center.y - radius * 0.29f)
                                    lineTo(center.x + 16f, center.y - radius * 0.22f)
                                    close()
                                }
                                drawPath(
                                    path = arrowPath,
                                    color = if (isAligned) primaryColor else goldColor
                                )
                                drawLine(
                                    color = if (isAligned) primaryColor else goldColor,
                                    start = Offset(center.x, center.y + radius * 0.24f),
                                    end = Offset(center.x, tipY + 10f),
                                    strokeWidth = 6f
                                )
                                // Kaaba square icon cleanly inside cardinal ring
                                drawRect(
                                    color = Color(0xFF141D1B),
                                    topLeft = Offset(center.x - 10f, tipY - 24f),
                                    size = androidx.compose.ui.geometry.Size(20f, 20f)
                                )
                                drawLine(
                                    color = Color(0xFFE5C17B),
                                    start = Offset(center.x - 10f, tipY - 17f),
                                    end = Offset(center.x + 10f, tipY - 17f),
                                    strokeWidth = 3f
                                )
                            }
                        }

                        drawCircle(
                            color = primaryColor,
                            radius = 9f,
                            center = center
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Accuracy Chip
            if (reading.hasSensor) {
                val accText = when (reading.accuracy) {
                    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> strings.sensorAccuracyHigh
                    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> strings.sensorAccuracyMedium
                    else -> strings.sensorAccuracyLow
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = accText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showCalibrateDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrateDialog = false },
            title = { Text(strings.calibrateTitle) },
            text = { Text(strings.calibrateBody) },
            confirmButton = {
                TextButton(onClick = { showCalibrateDialog = false }) {
                    Text(strings.gotIt)
                }
            }
        )
    }
}
