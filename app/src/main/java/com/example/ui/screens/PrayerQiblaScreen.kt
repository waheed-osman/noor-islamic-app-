package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.CityDirectory
import com.example.i18n.LocalAppStrings
import com.example.model.AsrMethod
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DailyPrayerSchedule
import com.example.model.UserPreferences
import com.example.ui.components.ShimmerLoadingCard
import com.example.ui.theme.LocalNoorColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerQiblaScreen(
    preferences: UserPreferences,
    schedule: DailyPrayerSchedule,
    isFetching: Boolean,
    compassHeading: Float,
    compassAvailable: Boolean,
    onStartCompass: () -> Unit,
    onStopCompass: () -> Unit,
    onDetectGps: (String) -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onSelectCalcMethod: (CalculationMethod) -> Unit,
    onSelectAsrMethod: (AsrMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current
    val context = LocalContext.current
    val lang = preferences.language

    DisposableEffect(Unit) {
        onStartCompass()
        onDispose { onStopCompass() }
    }

    var showCitySheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fine = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            onDetectGps(strings.locationPermissionDenied)
        } else {
            onDetectGps(strings.locationPermissionDenied)
        }
    }

    val qiblaBearing = schedule.qiblaBearingDegrees.toFloat()
    val needleRelativeAngle = if (compassAvailable) {
        (qiblaBearing - compassHeading + 360f) % 360f
    } else {
        qiblaBearing
    }
    val angularDiff = minOf(needleRelativeAngle, 360f - needleRelativeAngle)
    val isFacingQibla = compassAvailable && angularDiff <= 7f

    val animatedNeedle by animateFloatAsState(
        targetValue = needleRelativeAngle,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
        label = "qiblaNeedle"
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Location & Method Controls
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = schedule.location.displayName(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${schedule.hijriDate.formatted(lang)} • ${schedule.gregorianDateFormatted}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (schedule.isFromRemoteApi) strings.syncedBadge else strings.offlineBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val hasFine = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    val hasCoarse = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasFine || hasCoarse) {
                                        onDetectGps(strings.locationPermissionDenied)
                                    } else {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_gps_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.detectLocation, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { showCitySheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_city_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.selectCity, maxLines = 1)
                            }
                        }

                        AssistChip(
                            onClick = { showMethodSheet = true },
                            label = {
                                Text(
                                    "${preferences.calculationMethod.label(lang)} • ${preferences.asrMethod.label(lang)}",
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.testTag("prayer_method_chip")
                        )
                    }
                }
            }

            // Live Countdown + Daily Prayer Schedule Table
            item {
                if (isFetching && schedule.prayers.isEmpty()) {
                    ShimmerLoadingCard(heightDp = 220)
                } else {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.prayerScheduleTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "${strings.remainingLabel}: ${schedule.countdownText}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            schedule.prayers.forEachIndexed { idx, item ->
                                val rowBg = if (item.isNext) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    Color.Transparent
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = rowBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = strings.prayerName(item.prayer),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = if (item.isNext) FontWeight.Bold else FontWeight.Medium,
                                                color = if (item.isNext) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            if (item.isNext) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.primary
                                                ) {
                                                    Text(
                                                        text = strings.nextPrayerLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = item.time24,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.isNext) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                                if (idx < schedule.prayers.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Qibla Compass
            item {
                val primaryColor = MaterialTheme.colorScheme.primary
                val goldColor = noorColors.goldAccent
                val ringBg = MaterialTheme.colorScheme.surfaceContainerLow
                val tickColor = MaterialTheme.colorScheme.onSurfaceVariant

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (isFacingQibla) 2.dp else 1.dp,
                        color = if (isFacingQibla) primaryColor else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qibla_compass_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Explore, contentDescription = null, tint = primaryColor)
                            Text(
                                text = strings.qiblaCompassTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier.size(230.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val radius = size.minDimension / 2f - 10.dp.toPx()
                                val center = Offset(size.width / 2f, size.height / 2f)

                                // Outer compass disc
                                drawCircle(
                                    color = if (isFacingQibla) primaryColor.copy(alpha = 0.1f) else ringBg,
                                    radius = radius,
                                    center = center
                                )
                                drawCircle(
                                    color = if (isFacingQibla) primaryColor else goldColor.copy(alpha = 0.65f),
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = 3.dp.toPx())
                                )

                                // Degree ticks
                                for (deg in 0 until 360 step 15) {
                                    val rad = Math.toRadians(deg.toDouble() - 90.0)
                                    val inner = if (deg % 90 == 0) radius - 16.dp.toPx() else radius - 8.dp.toPx()
                                    drawLine(
                                        color = if (deg == 0) goldColor else tickColor.copy(alpha = 0.45f),
                                        start = Offset(
                                            center.x + (inner * cos(rad)).toFloat(),
                                            center.y + (inner * sin(rad)).toFloat()
                                        ),
                                        end = Offset(
                                            center.x + (radius * cos(rad)).toFloat(),
                                            center.y + (radius * sin(rad)).toFloat()
                                        ),
                                        strokeWidth = if (deg % 90 == 0) 2.5.dp.toPx() else 1.dp.toPx()
                                    )
                                }

                                // Rotating Qibla Pointer Needle
                                rotate(degrees = animatedNeedle, pivot = center) {
                                    val needlePath = Path().apply {
                                        moveTo(center.x, center.y - radius + 22.dp.toPx())
                                        lineTo(center.x - 14.dp.toPx(), center.y + 12.dp.toPx())
                                        lineTo(center.x, center.y)
                                        lineTo(center.x + 14.dp.toPx(), center.y + 12.dp.toPx())
                                        close()
                                    }
                                    drawPath(
                                        path = needlePath,
                                        color = if (isFacingQibla) primaryColor else goldColor
                                    )
                                    // Kaaba square emblem near tip
                                    drawRect(
                                        color = Color(0xFF1A1A1A),
                                        topLeft = Offset(center.x - 9.dp.toPx(), center.y - radius + 34.dp.toPx()),
                                        size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx())
                                    )
                                    drawLine(
                                        color = goldColor,
                                        start = Offset(center.x - 9.dp.toPx(), center.y - radius + 40.dp.toPx()),
                                        end = Offset(center.x + 9.dp.toPx(), center.y - radius + 40.dp.toPx()),
                                        strokeWidth = 2.dp.toPx()
                                    )
                                }

                                drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = center)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${strings.qiblaAngleLabel}: ${schedule.qiblaBearingDegrees.roundToInt()}°",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Text(
                                text = strings.distanceToKaaba(schedule.distanceToKaabaKm),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = when {
                                !compassAvailable -> strings.compassUnavailable
                                isFacingQibla -> strings.facingQiblaMsg
                                else -> strings.turnTowardsQibla
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isFacingQibla) FontWeight.Bold else FontWeight.Normal,
                            color = if (isFacingQibla) primaryColor else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = goldColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.calibrationGuide,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showCitySheet) {
        var citySearch by remember { mutableStateOf("") }
        val filteredCities = remember(citySearch) {
            val q = citySearch.trim()
            if (q.isEmpty()) CityDirectory.cities
            else CityDirectory.cities.filter {
                it.cityAr.contains(q, true) ||
                    it.cityEn.contains(q, true) ||
                    it.cityFr.contains(q, true) ||
                    it.countryEn.contains(q, true) ||
                    it.countryAr.contains(q, true)
            }
        }
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.selectCity, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = citySearch,
                    onValueChange = { citySearch = it },
                    placeholder = { Text(strings.searchCityHint) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("city_search_input")
                )
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredCities) { city ->
                        val selected = abs(city.latitude - schedule.location.latitude) < 0.01 &&
                            abs(city.longitude - schedule.location.longitude) < 0.01
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCitySheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(city.displayName(lang), style = MaterialTheme.typography.bodyLarge)
                                if (selected) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(onDismissRequest = { showMethodSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.calculationMethodLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                CalculationMethod.entries.forEach { method ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCalcMethod(method) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = preferences.calculationMethod == method,
                            onClick = { onSelectCalcMethod(method) }
                        )
                        Text(method.label(lang), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                HorizontalDivider()
                Text(strings.asrMethodLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                AsrMethod.entries.forEach { asr ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAsrMethod(asr) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = preferences.asrMethod == asr,
                            onClick = { onSelectAsrMethod(asr) }
                        )
                        Text(asr.label(lang), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
