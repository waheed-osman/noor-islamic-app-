package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RamadanDayEntity
import com.example.i18n.LocalAppStrings
import com.example.model.AppLanguage
import com.example.model.UserPreferences
import com.example.ui.theme.LocalNoorColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanScreen(
    preferences: UserPreferences,
    todayLog: RamadanDayEntity,
    onToggleFasting: () -> Unit,
    onUpdateTarawih: (Int) -> Unit,
    onToggleQiyam: () -> Unit,
    onToggleDeed: (Int) -> Unit,
    onToggleKhatmahJuz: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val noorColors = LocalNoorColors.current
    val lang = preferences.language

    val deeds = when (lang) {
        AppLanguage.AR -> listOf(
            "إخراج صدقة اليوم" to todayLog.sadaqahGiven,
            "إطعام أو قضاء حاجة مسلم" to todayLog.deedCharity,
            "برّ الوالدين والدعاء لهما" to todayLog.deedDuaParents,
            "الكلمة الطيبة وإدخال السرور" to todayLog.deedSmileKindness,
            "المحافظة على السنن الرواتب" to todayLog.deedSunnahPrayers
        )
        AppLanguage.EN -> listOf(
            "Give daily Sadaqah (charity)" to todayLog.sadaqahGiven,
            "Feed someone or assist a neighbor" to todayLog.deedCharity,
            "Make sincere Dua for parents" to todayLog.deedDuaParents,
            "Kind word & gentle smile" to todayLog.deedSmileKindness,
            "Pray Sunnah Rawatib" to todayLog.deedSunnahPrayers
        )
        AppLanguage.FR -> listOf(
            "Donner une Sadaqa aujourd'hui" to todayLog.sadaqahGiven,
            "Offrir un repas ou aider un proche" to todayLog.deedCharity,
            "Invoquer Allah pour ses parents" to todayLog.deedDuaParents,
            "Parole bienveillante & sourire" to todayLog.deedSmileKindness,
            "Accomplir les prières Sounnah" to todayLog.deedSunnahPrayers
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Illustrated Ramadan Header Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, noorColors.goldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.height(150.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ramadan_lantern),
                            contentDescription = strings.ramadanTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xCC091812),
                                            Color(0x66091812)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.NightlightRound,
                                    contentDescription = null,
                                    tint = noorColors.goldAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.ramadanTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = strings.khatmahProgress(preferences.completedKhatmahJuz.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFF7E7B4)
                            )
                        }
                    }
                }
            }

            // Fasting & Tarawih / Qiyam Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(strings.fastingToday, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (todayLog.isFasting) strings.fastingYes else strings.fastingNo,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (todayLog.isFasting) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = todayLog.isFasting,
                                onCheckedChange = { onToggleFasting() },
                                modifier = Modifier.testTag("ramadan_fasting_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.tarawihRakaat, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdateTarawih(-2) },
                                    modifier = Modifier.testTag("tarawih_minus_btn")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${todayLog.tarawihRakaat}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onUpdateTarawih(2) },
                                    modifier = Modifier.testTag("tarawih_plus_btn")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleQiyam() },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.qiyamDone, style = MaterialTheme.typography.titleMedium)
                            Checkbox(
                                checked = todayLog.qiyamDone,
                                onCheckedChange = { onToggleQiyam() },
                                modifier = Modifier.testTag("ramadan_qiyam_checkbox")
                            )
                        }
                    }
                }
            }

            // Sadaqah & Good Deeds Checklist
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(strings.sadaqahAndDeeds, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        deeds.forEachIndexed { idx, (label, checked) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleDeed(idx) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = { onToggleDeed(idx) })
                                Text(label, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }

            // 30-Juz Khatmah Tracker Grid
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.khatmahTracker, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${preferences.completedKhatmahJuz.size}/30",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { preferences.completedKhatmahJuz.size / 30f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            maxItemsInEachRow = 6
                        ) {
                            for (juz in 1..30) {
                                val done = preferences.completedKhatmahJuz.contains(juz)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (done) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("khatmah_juz_$juz")
                                        .clickable { onToggleKhatmahJuz(juz) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (done) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Juz $juz",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "$juz",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
