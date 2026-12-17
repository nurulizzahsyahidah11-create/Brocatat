package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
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
import kotlinx.coroutines.launch

private val ScientificCardBorder = Color(0xFFDCE4DE)
private val ScientificSoftTint = Color(0xFFF1F5F1)
private val DarkFlowBackground = Color(0xFF153B29)

private data class ResearchFlowStep(
    val stepLabel: String,
    val title: String,
    val detail: String,
    val icon: ImageVector,
)

private data class AngleCardData(
    val code: String,
    val icon: ImageVector,
    val title: String,
    val description: String,
)

private val ThreeAnglesData = listOf(
    AngleCardData(
        code = "A",
        icon = Icons.Rounded.Eco,
        title = "Karakteristik Bryophyta",
        description = "Lumut adalah tumbuhan tak berbuluh dengan tubuh sederhana. Ia melekat pada substrat menggunakan rizoid, memiliki batang semu (kauloid) dan daun semu (filoid) yang umumnya setebal satu lapis sel, serta sangat bergantung pada kelembapan.",
    ),
    AngleCardData(
        code = "B",
        icon = Icons.Rounded.Visibility,
        title = "Bryophyta sebagai Bioindikator",
        description = "Tanpa kutikula tebal, lumut menyerap udara dan zat terlarut langsung dari lingkungan. Sifat ini membuatnya berpotensi membantu mengindikasikan perubahan kondisi lingkungan, termasuk kemungkinan paparan polutan udara.",
    ),
    AngleCardData(
        code = "C",
        icon = Icons.Rounded.CenterFocusWeak,
        title = "Analisis Morfologi",
        description = "Pengamatan dilakukan pada warna, bentuk koloni, ukuran, tekstur, kondisi daun semu, serta karakter fisik lain seperti perubahan warna atau bercak yang mungkin muncul pada jaringan.",
    ),
)

private val ResearchFlowSteps = listOf(
    ResearchFlowStep(
        stepLabel = "Tahap 1",
        title = "Pengamatan\nLingkungan",
        detail = "Mengamati karakteristik lokasi tumbuh, paparan kendaraan atau industri, naungan cahaya, kelembapan, dan jenis substrat.",
        icon = Icons.Rounded.Eco,
    ),
    ResearchFlowStep(
        stepLabel = "Tahap 2",
        title = "Pengambilan\nSampel Bryophyta",
        detail = "Memilih dan mendokumentasikan koloni Bryophyta dari dinding, batu, tanah, atau kulit pohon di tiap titik pengamatan.",
        icon = Icons.Rounded.BugReport,
    ),
    ResearchFlowStep(
        stepLabel = "Tahap 3",
        title = "Identifikasi\nMorfologi",
        detail = "Mengamati warna, bentuk, ukuran, tekstur, serta tanda visual klorosis maupun bercak nekrosis pada filoid dan kaulid.",
        icon = Icons.Rounded.Biotech,
    ),
    ResearchFlowStep(
        stepLabel = "Tahap 4",
        title = "Dokumentasi dan\nAnalisis",
        detail = "Merekam foto spesimen dan parameter pengamatan dalam ruang digital terstruktur untuk membandingkan skor antarlokasi.",
        icon = Icons.Rounded.CameraAlt,
    ),
    ResearchFlowStep(
        stepLabel = "Tahap 5",
        title = "Interpretasi Hasil",
        detail = "Menyusun informasi pendukung indikasi kualitas udara secara hati-hati bersama faktor lingkungan penyerta.",
        icon = Icons.Rounded.Lightbulb,
    ),
)

@Composable
fun HomeScreen(
    onOpenObservation: () -> Unit,
    onOpenChat: () -> Unit = onOpenObservation,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var enlargedPhoto by remember { mutableStateOf<VisualComparisonItem?>(null) }

    fun scrollToIndex(index: Int) {
        scope.launch {
            listState.animateScrollToItem(index)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HomeBoneWhite),
    ) {
        // Sticky website top navbar matching https://s.id/bryocatat
        HomeWebsiteTopBar(
            onOpenObservation = onOpenObservation,
            onJumpWhyMoss = { scrollToIndex(6) },
            onJumpIntro = { scrollToIndex(1) },
            onJumpBryophyta = { scrollToIndex(2) },
            onJumpFlow = { scrollToIndex(4) },
            onJumpInnovation = { scrollToIndex(5) },
            onJumpTeam = { scrollToIndex(11) },
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 0.dp),
        ) {
            // Item 0: HERO SECTION
            item(key = "hero") {
                HeroSection(
                    onExploreResearch = { scrollToIndex(1) },
                    onLearnBryophyta = { scrollToIndex(2) },
                )
            }

            // Item 1: 01 — PENGANTAR
            item(key = "intro") {
                IntroSection()
            }

            // Item 2: 02 — MENGENAL BRYOPHYTA (Tiga Sudut Pandang Pengamatan)
            item(key = "bryophyta") {
                MengenalBryophytaSection()
            }

            // Item 3: 03 — TUJUAN (Mengapa Penelitian Ini Dilakukan?)
            item(key = "goals") {
                ResearchGoalsSection()
            }

            // Item 4: 04 — ALUR PENELITIAN (Dark Forest Green full-bleed)
            item(key = "flow") {
                ResearchFlowSection()
            }

            // Item 5: GAGASAN INOVASI: bryocatat (Soft Mint full-bleed + interactive AI simulator)
            item(key = "innovation") {
                GagasanInovasiSection(
                    onOpenObservation = onOpenObservation,
                    onOpenChat = onOpenChat,
                )
            }

            // Item 6: EDUKASI — BRYOPHYTA & UDARA (Header + A Pengantar Ilmiah)
            item(key = "why_moss_intro") {
                EducationHeaderAndIntroSection()
            }

            // Item 7: B — DASAR ILMIAH (4 cards with watermarks 1-4)
            item(key = "why_moss_basis") {
                WhyBioindicatorSection()
            }

            // Item 8: C — PERBANDINGAN VISUAL (3 moss photos + lightbox)
            item(key = "why_moss_comparison") {
                VisualComparisonSection(onZoomPhoto = { enlargedPhoto = it })
            }

            // Item 9: D — MENGENAL PERUBAHAN MORFOLOGI LUMUT (Anatomy diagram + 01-05 dark-green accordion)
            item(key = "why_moss_morphology") {
                MorphologyDiagramAndAccordionSection()
            }

            // Item 10: E — DIAGRAM ALUR + Perlu Diingat! + REFERENSI + Actions
            item(key = "why_moss_flow") {
                PollutionFlowAndReferencesSection(
                    onBackToTop = { scrollToIndex(0) },
                    onContinueToObservation = onOpenObservation,
                )
            }

            // Item 11: TIM PENYUSUN
            item(key = "team") {
                ResearchTeamSection()
            }

            // Item 12: BAGIAN PENUTUP
            item(key = "closing") {
                ClosingSection(onStartExploring = onOpenObservation)
            }

            // Item 13: FOOTER
            item(key = "footer") {
                HomeFooterSection()
            }
        }
    }

    enlargedPhoto?.let { item ->
        VisualComparisonLightboxDialog(
            item = item,
            onDismiss = { enlargedPhoto = null },
        )
    }
}

@Composable
private fun HomeWebsiteTopBar(
    onOpenObservation: () -> Unit,
    onJumpWhyMoss: () -> Unit,
    onJumpIntro: () -> Unit,
    onJumpBryophyta: () -> Unit,
    onJumpFlow: () -> Unit,
    onJumpInnovation: () -> Unit,
    onJumpTeam: () -> Unit,
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_bryocatat_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(34.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "bryocatat",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                    ),
                    color = HomeForest,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onOpenObservation,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeForest,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_top_observation_button"),
                ) {
                    Text(
                        text = stringResource(R.string.home_top_cta),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = ScientificCardBorder)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavQuickLink(stringResource(R.string.home_nav_why_moss), onClick = onJumpWhyMoss)
                NavQuickLink(stringResource(R.string.home_nav_intro), onClick = onJumpIntro)
                NavQuickLink(stringResource(R.string.home_nav_bryophyta), onClick = onJumpBryophyta)
                NavQuickLink(stringResource(R.string.home_nav_flow), onClick = onJumpFlow)
                NavQuickLink(stringResource(R.string.home_nav_innovation), onClick = onJumpInnovation)
                NavQuickLink(stringResource(R.string.home_nav_team), onClick = onJumpTeam)
            }
            HorizontalDivider(thickness = 1.dp, color = ScientificCardBorder)
        }
    }
}

@Composable
private fun NavQuickLink(
    label: String,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
            ),
            color = HomeCharcoal,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun HeroSection(
    onExploreResearch: () -> Unit,
    onLearnBryophyta: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 520.dp)
            .background(HomeForest),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_bryophyta_1797479045384),
            contentDescription = stringResource(R.string.hero_banner_cd),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD4142B1E),
                            Color(0x9C1B4332),
                            Color(0xDE102419),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 46.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.home_hero_kicker),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.8.sp,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                ),
                color = Color(0xFFD5E0D7),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.home_hero_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    lineHeight = 46.sp,
                ),
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.home_hero_subtitle),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FrauncesFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Normal,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                ),
                color = Color(0xFFEAF3EC),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.home_hero_desc),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 24.sp,
                ),
                color = Color(0xFFDDE7DF),
            )
            Spacer(modifier = Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onExploreResearch,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HomeBoneWhite,
                        contentColor = HomeForest,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_explore_button"),
                ) {
                    Text(
                        text = stringResource(R.string.home_btn_explore),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onLearnBryophyta,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, Color(0xCCFFFFFF)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0x26FFFFFF),
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_learn_button"),
                ) {
                    Text(
                        text = stringResource(R.string.home_btn_learn),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun IntroSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 34.dp),
    ) {
        Text(
            text = "01 — PENGANTAR",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.home_intro_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 35.sp,
            ),
            color = HomeForest,
        )
        Spacer(modifier = Modifier.height(18.dp))

        // Vertical accent bar + paragraphs matching website screenshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFC8D5CB)),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Bryophyta merupakan kelompok tumbuhan sederhana yang memiliki hubungan erat dengan kondisi lingkungan sekitar. Karakteristiknya yang bergantung pada kelembapan dan mampu menyerap zat dari lingkungan menjadikannya organisme yang menarik untuk dikaji dalam pemantauan kualitas udara.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                    ),
                    color = HomeCharcoal,
                )
                Text(
                    text = "Melalui pendekatan analisis morfologi, penelitian ini berupaya mengidentifikasi ciri-ciri Bryophyta dan mengamati kemungkinan perubahan yang berkaitan dengan kondisi lingkungan tempat tumbuhnya.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                    ),
                    color = HomeCharcoal,
                )
            }
        }
    }
}

@Composable
private fun MengenalBryophytaSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ScientificSoftTint)
            .padding(horizontal = 22.dp, vertical = 34.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "02 — MENGENAL BRYOPHYTA",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Text(
            text = "Tiga Sudut Pandang Pengamatan",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 34.sp,
            ),
            color = HomeForest,
        )

        ThreeAnglesData.forEach { card ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ScientificCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(HomeForest, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = card.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Text(
                            text = card.code,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = Color(0xFFAAB8AE),
                        )
                    }
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                        ),
                        color = HomeForest,
                    )
                    Text(
                        text = card.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 22.5.sp,
                        ),
                        color = HomeCharcoal,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResearchGoalsSection() {
    val goals = listOf(
        "Mengenali karakteristik morfologi Bryophyta pada lingkungan yang berbeda-beda.",
        "Mengkaji potensi Bryophyta sebagai bioindikator pencemaran udara.",
        "Mendokumentasikan hasil pengamatan sebagai informasi pendukung pemantauan lingkungan.",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 34.dp),
    ) {
        Text(
            text = "03 — TUJUAN",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_goals_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 34.sp,
            ),
            color = HomeForest,
        )
        Spacer(modifier = Modifier.height(18.dp))

        HorizontalDivider(thickness = 1.dp, color = ScientificCardBorder)
        goals.forEachIndexed { index, goalText ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "0${index + 1}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                    ),
                    color = Color(0xFFAAB8AE),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Rounded.TrackChanges,
                    contentDescription = null,
                    tint = HomeMoss,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = goalText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        lineHeight = 22.5.sp,
                    ),
                    color = HomeCharcoal,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(thickness = 1.dp, color = ScientificCardBorder)
        }
    }
}

@Composable
private fun ResearchFlowSection() {
    var selectedFlowIdx by remember { mutableIntStateOf(0) }
    val selectedStep = ResearchFlowSteps[selectedFlowIdx]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkFlowBackground)
            .padding(vertical = 36.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 22.dp)) {
            Text(
                text = "04 — ALUR PENELITIAN",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                color = Color(0xFFA5C2B0),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Dari Lapangan Menuju Pemahaman",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    lineHeight = 34.sp,
                ),
                color = Color.White,
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Horizontal timeline matching dark forest website section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ResearchFlowSteps.forEachIndexed { index, step ->
                val isSelected = selectedFlowIdx == index
                Row(verticalAlignment = Alignment.Top) {
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedFlowIdx = index }
                            .padding(vertical = 4.dp)
                            .testTag("home_dark_flow_step_${index + 1}"),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    color = if (isSelected) Color(0xFF2D6A4F) else Color(0xFF1F4D36),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = Color.Transparent,
                                shape = CircleShape,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color(0xFF477860),
                                ),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = step.stepLabel,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = step.stepLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA5C2B0),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                            ),
                            color = Color.White,
                        )
                    }

                    if (index < ResearchFlowSteps.lastIndex) {
                        Box(
                            modifier = Modifier
                                .padding(top = 22.dp, end = 6.dp)
                                .width(26.dp)
                                .height(1.dp)
                                .background(Color(0xFF477860)),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Interactive detail pill on dark forest card
        Surface(
            color = Color(0xFF1D4B34),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF396951)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${selectedStep.stepLabel} • ${selectedStep.title.replace('\n', ' ')}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFD8F3DC),
                )
                Text(
                    text = selectedStep.detail,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                    ),
                    color = Color(0xFFE5F0E8),
                )
            }
        }
    }
}

@Composable
private fun ClosingSection(
    onStartExploring: () -> Unit,
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ScientificCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 22.dp),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.home_closing_quote),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FrauncesFontFamily,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 26.sp,
                ),
                color = HomeForest,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onStartExploring,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeForest,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_start_exploring_button"),
            ) {
                Text(stringResource(R.string.home_closing_cta))
                Spacer(modifier = Modifier.width(8.dp))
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
private fun HomeFooterSection() {
    Surface(
        color = HomeForest,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.home_footer_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FrauncesFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                ),
                color = Color.White,
            )
            Text(
                text = stringResource(R.string.home_footer_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD5E6DA),
            )
            HorizontalDivider(
                thickness = 1.dp,
                color = Color(0x33FFFFFF),
                modifier = Modifier.padding(vertical = 6.dp),
            )
            Text(
                text = stringResource(R.string.home_footer_devs),
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = Color(0xFFE6F2EA),
            )
            Text(
                text = stringResource(R.string.home_footer_copy),
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFB4D0BE),
            )
        }
    }
}
