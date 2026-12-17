package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HomeBoneWhite
import com.example.ui.theme.HomeCharcoal
import com.example.ui.theme.HomeForest
import com.example.ui.theme.HomeMoss
import com.example.ui.theme.MatchaYellow
import com.example.ui.theme.NecrosisPastelRed

private val MintSectionBackground = Color(0xFFD8F3DC)
private val InnovationBorder = Color(0xFFCCE7D2)
private val SimulationBoxBg = Color(0xFFF0F9F2)

private data class InnovationSimulationPreset(
    val shortLabel: String,
    val chlorosisPct: Int,
    val necrosisPct: Int,
    val statusText: String,
    val badgeBg: Color,
    val badgeBorder: Color,
    val dotColor: Color,
    val badgeText: Color,
)

private data class TeamMemberProfile(
    val name: String,
    val icon: ImageVector,
)

private val SimulationPresets = listOf(
    InnovationSimulationPreset(
        shortLabel = "Ambang Batas",
        chlorosisPct = 45,
        necrosisPct = 20,
        statusText = "Indeks Udara: Ambang Batas (Polusi Sedang)",
        badgeBg = Color(0xFFFEF3C7),
        badgeBorder = Color(0xFFF59E0B),
        dotColor = Color(0xFFD97706),
        badgeText = Color(0xFF92400E),
    ),
    InnovationSimulationPreset(
        shortLabel = "Zona Aman",
        chlorosisPct = 12,
        necrosisPct = 6,
        statusText = "Indeks Udara: Zona Aman (Relatif Bersih)",
        badgeBg = Color(0xFFDCFCE7),
        badgeBorder = Color(0xFF4ADE80),
        dotColor = Color(0xFF16A34A),
        badgeText = Color(0xFF166534),
    ),
    InnovationSimulationPreset(
        shortLabel = "Terpolusi Tinggi",
        chlorosisPct = 78,
        necrosisPct = 64,
        statusText = "Indeks Udara: Zona Tidak Aman (Tercemar Berat)",
        badgeBg = Color(0xFFFEE2E2),
        badgeBorder = Color(0xFFF87171),
        dotColor = Color(0xFFDC2626),
        badgeText = Color(0xFF991B1B),
    ),
)

private val ResearchTeamMembers = listOf(
    TeamMemberProfile("Nurul Izzah Syahidah", Icons.Rounded.Eco),
    TeamMemberProfile("Mush'ab Ariib Al Atqo'", Icons.Rounded.Analytics),
    TeamMemberProfile("Renni Juniarti", Icons.Rounded.Biotech),
    TeamMemberProfile("Dedek Kurniawan", Icons.Rounded.Science),
)

@Composable
fun GagasanInovasiSection(
    onOpenObservation: () -> Unit,
    onOpenChat: () -> Unit,
) {
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    val preset = SimulationPresets[selectedPresetIdx]

    val animatedChlorosis by animateFloatAsState(
        targetValue = preset.chlorosisPct / 100f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "sim_chlorosis",
    )
    val animatedNecrosis by animateFloatAsState(
        targetValue = preset.necrosisPct / 100f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "sim_necrosis",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MintSectionBackground)
            .padding(horizontal = 22.dp, vertical = 34.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "GAGASAN INOVASI",
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = HomeForest,
        )
        Text(
            text = "Gagasan Inovasi: bryocatat",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
            ),
            color = HomeForest,
        )
        Text(
            text = "Mentransformasi Data Lapangan Menjadi Sistem Pemetaan Digital Berbasis Kecerdasan Buatan dan Partisipasi Publik.",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.5.sp,
                lineHeight = 23.sp,
            ),
            color = Color(0xFF284B37),
        )

        // Fitur 01 Card: Pemindai Morfologi AI (Visi Komputer) + Interactive Simulator
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, InnovationBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(HomeForest, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DocumentScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Fitur 01",
                            style = MaterialTheme.typography.labelMedium,
                            color = HomeMoss,
                        )
                        Text(
                            text = "Pemindai Morfologi AI (Visi Komputer)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.5.sp,
                            ),
                            color = HomeForest,
                        )
                    }
                }

                Text(
                    text = "Platform ini mengintegrasikan algoritma kecerdasan buatan untuk mendeteksi indikasi kerusakan morfologi lumut secara otomatis. Warga cukup memotret lumut dengan smartphone, lalu sistem membaca pola warna dan tekstur jaringannya untuk menggambarkan tingkat indikasi kerusakan.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                    ),
                    color = HomeCharcoal,
                )

                // Interactive Simulator Card
                Surface(
                    color = SimulationBoxBg,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, InnovationBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = HomeMoss,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "SIMULASI TAMPILAN HASIL",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = HomeMoss,
                            )
                        }

                        // Interactive preset switcher pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SimulationPresets.forEachIndexed { idx, item ->
                                val selected = idx == selectedPresetIdx
                                Surface(
                                    color = if (selected) HomeForest else Color.White,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, if (selected) HomeForest else InnovationBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedPresetIdx = idx }
                                        .testTag("home_sim_preset_$idx"),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = item.shortLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                            ),
                                            color = if (selected) Color.White else HomeForest,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        // Chlorosis bar
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Tingkat Klorosis (Kerusakan Klorofil akibat Emisi Industri SO₂)",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                    ),
                                    color = HomeCharcoal,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${preset.chlorosisPct} %",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = HomeForest,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFFEF0C3)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedChlorosis)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(MatchaYellow),
                                )
                            }
                        }

                        // Necrosis bar
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Tingkat Nekrosis (Kematian Jaringan Sel akibat Logam Berat Pb)",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                    ),
                                    color = HomeCharcoal,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${preset.necrosisPct} %",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = HomeForest,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFFCDAD3)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedNecrosis)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(NecrosisPastelRed),
                                )
                            }
                        }

                        // Status Pill Badge
                        Surface(
                            color = preset.badgeBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, preset.badgeBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(preset.dotColor, CircleShape),
                                )
                                Text(
                                    text = preset.statusText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                    ),
                                    color = preset.badgeText,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onOpenObservation,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeForest,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("home_innovation_open_obs_button"),
                ) {
                    Text("Coba Pemindai di Ruang Pengamatan")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // Fitur 02 & Fitur 03 Cards
        InnovationSecondaryFeatureCard(
            numberLabel = "Fitur 02",
            icon = Icons.Rounded.Map,
            title = "Pemetaan & Rekam Jejak Antarlokasi",
            description = "Menghimpun catatan lokasi, waktu pengamatan, spesies Bryophyta, serta rata-rata skor indikasi pencemaran antartitik sebagai arsip perbandingan lingkungan.",
            ctaLabel = "Lihat Rekam Jejak",
            onClick = onOpenObservation,
            testTag = "home_innovation_feature_2_btn",
        )

        InnovationSecondaryFeatureCard(
            numberLabel = "Fitur 03",
            icon = Icons.Rounded.Forum,
            title = "Asisten Edukasi & Atlas Morfologi",
            description = "Membantu pelajar dan pengamat warga memahami taksonomi lumut daun, hati, dan tanduk serta menanyakan gejala morfologi lapangan bersama Bryo AI.",
            ctaLabel = "Buka Tanya Bryo",
            onClick = onOpenChat,
            testTag = "home_innovation_feature_3_btn",
        )
    }
}

@Composable
private fun InnovationSecondaryFeatureCard(
    numberLabel: String,
    icon: ImageVector,
    title: String,
    description: String,
    ctaLabel: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, InnovationBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(HomeForest, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = numberLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = HomeMoss,
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        ),
                        color = HomeForest,
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 21.5.sp,
                ),
                color = HomeCharcoal,
            )
            OutlinedButton(
                onClick = onClick,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, InnovationBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HomeForest),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(testTag),
            ) {
                Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun ResearchTeamSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 32.dp),
    ) {
        Text(
            text = "TIM PENYUSUN",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.home_team_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
            ),
            color = HomeForest,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.home_team_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = HomeMoss,
        )
        Spacer(modifier = Modifier.height(18.dp))

        val rows = ResearchTeamMembers.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEach { member ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFDCE4DE)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEFF4F0)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = member.icon,
                                        contentDescription = null,
                                        tint = HomeForest,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = HomeForest,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.home_team_caption),
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
            color = HomeMoss,
        )
    }
}
