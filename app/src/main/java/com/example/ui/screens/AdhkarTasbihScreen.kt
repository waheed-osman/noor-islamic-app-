package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PreloadedAdhkarData
import com.example.data.local.TasbihCounterEntity
import com.example.i18n.LocalAppStrings
import com.example.model.AdhkarCategory
import com.example.model.AppLanguage
import com.example.model.DhikrItem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun AdhkarTasbihScreen(
    language: AppLanguage,
    selectedCategory: AdhkarCategory,
    adhkarProgress: Map<String, Int>,
    tasbihCounters: List<TasbihCounterEntity>,
    selectedTasbihId: String,
    lifetimeTasbihTotal: Long,
    onSelectCategory: (AdhkarCategory) -> Unit,
    onIncrementAdhkar: (DhikrItem) -> Unit,
    onResetAdhkar: (String) -> Unit,
    onSelectTasbih: (String) -> Unit,
    onIncrementTasbih: (String) -> Unit,
    onResetTasbihSession: (String) -> Unit,
    onAddCustomTasbih: (String, Int) -> Unit,
    onDeleteCustomTasbih: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Adhkar, 1 = Digital Tasbih

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                SegmentedButton(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("tab_adhkar")
                ) {
                    Text(strings.adhkarTab)
                }
                SegmentedButton(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("tab_tasbih")
                ) {
                    Text(strings.tasbihTab)
                }
            }

            if (activeSubTab == 0) {
                AdhkarListView(
                    language = language,
                    selectedCategory = selectedCategory,
                    adhkarProgress = adhkarProgress,
                    onSelectCategory = onSelectCategory,
                    onIncrementAdhkar = onIncrementAdhkar,
                    onResetAdhkar = onResetAdhkar
                )
            } else {
                DigitalTasbihView(
                    language = language,
                    counters = tasbihCounters,
                    selectedId = selectedTasbihId,
                    lifetimeTotal = lifetimeTasbihTotal,
                    onSelectTasbih = onSelectTasbih,
                    onIncrementTasbih = onIncrementTasbih,
                    onResetSession = onResetTasbihSession,
                    onAddCustom = onAddCustomTasbih,
                    onDeleteCustom = onDeleteCustomTasbih
                )
            }
        }
    }
}

@Composable
private fun AdhkarListView(
    language: AppLanguage,
    selectedCategory: AdhkarCategory,
    adhkarProgress: Map<String, Int>,
    onSelectCategory: (AdhkarCategory) -> Unit,
    onIncrementAdhkar: (DhikrItem) -> Unit,
    onResetAdhkar: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current
    val haptic = LocalHapticFeedback.current
    val filtered = remember(selectedCategory) {
        PreloadedAdhkarData.items.filter { it.category == selectedCategory }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdhkarCategory.entries.forEach { cat ->
                FilterChip(
                    selected = cat == selectedCategory,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(strings.adhkarCategoryName(cat)) },
                    modifier = Modifier.testTag("adhkar_cat_${cat.id}")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                val count = adhkarProgress[item.id] ?: 0
                val completed = count >= item.targetCount
                val scale by animateFloatAsState(
                    targetValue = if (completed) 0.99f else 1f,
                    animationSpec = spring(),
                    label = "adhkarScale"
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (completed) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale)
                        .testTag("adhkar_card_${item.id}")
                        .clickable {
                            if (!completed) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onIncrementAdhkar(item)
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = item.arabicText,
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 38.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (language != AppLanguage.AR) {
                            Text(
                                text = item.transliteration,
                                style = MaterialTheme.typography.bodyMedium,
                                color = noorColors.goldAccent,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = item.meaning(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${strings.sourceLabel}: ${item.virtue(language)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (completed) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    if (completed) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.completedLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Text(
                                            text = "$count / ${item.targetCount}  •  ${strings.tapToCount}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onResetAdhkar(item.id) },
                                modifier = Modifier.testTag("adhkar_reset_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = strings.resetLabel,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun DigitalTasbihView(
    language: AppLanguage,
    counters: List<TasbihCounterEntity>,
    selectedId: String,
    lifetimeTotal: Long,
    onSelectTasbih: (String) -> Unit,
    onIncrementTasbih: (String) -> Unit,
    onResetSession: (String) -> Unit,
    onAddCustom: (String, Int) -> Unit,
    onDeleteCustom: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current
    val haptic = LocalHapticFeedback.current
    var showAddDialog by remember { mutableStateOf(false) }

    val active = counters.firstOrNull { it.id == selectedId } ?: counters.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                counters.forEach { counter ->
                    val label = when (language) {
                        AppLanguage.AR -> counter.titleAr
                        AppLanguage.EN -> counter.titleEn
                        AppLanguage.FR -> counter.titleFr
                    }
                    FilterChip(
                        selected = active?.id == counter.id,
                        onClick = { onSelectTasbih(counter.id) },
                        label = { Text(label) },
                        trailingIcon = if (counter.isCustom) {
                            {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteCustom(counter.id) }
                                )
                            }
                        } else null
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = { showAddDialog = true },
                    label = { Text(strings.addCustomDhikr) },
                    leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("add_custom_dhikr_btn")
                )
            }
        }

        if (active != null) {
            item {
                val progress = if (active.targetCount > 0) {
                    ((active.sessionCount % active.targetCount).toFloat() / active.targetCount).let {
                        if (active.sessionCount > 0 && active.sessionCount % active.targetCount == 0) 1f else it
                    }
                } else 0f

                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                val goldColor = noorColors.goldAccent

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = active.arabicPhrase,
                            fontFamily = AmiriFontFamily,
                            fontSize = 30.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        // Interactive Tasbih Tap Ring
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .testTag("tasbih_tap_circle")
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onIncrementTasbih(active.id)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 14.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = if (progress >= 1f) goldColor else primaryColor,
                                    startAngle = -90f,
                                    sweepAngle = progress * 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.size(164.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${active.sessionCount}",
                                        style = MaterialTheme.typography.displayLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${strings.targetLabel}: ${active.targetCount}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.sessionLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${active.sessionCount}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.lifetimeLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$lifetimeTotal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = goldColor)
                            }
                            IconButton(
                                onClick = { onResetSession(active.id) },
                                modifier = Modifier.testTag("tasbih_reset_btn")
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = strings.resetLabel)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var phrase by remember { mutableStateOf("") }
        var targetStr by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addCustomDhikr) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = phrase,
                        onValueChange = { phrase = it },
                        label = { Text(strings.customDhikrHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.targetCountHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val t = targetStr.toIntOrNull() ?: 33
                        if (phrase.isNotBlank()) {
                            onAddCustom(phrase, t)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(strings.saveLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}
