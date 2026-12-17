package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RemoveModerator
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.HomeBoneWhite
import com.example.ui.theme.HomeCharcoal
import com.example.ui.theme.HomeForest
import com.example.ui.theme.HomeMoss
import kotlin.math.roundToInt

private val EduCardBorder = Color(0xFFDCE4DE)
private val EduSoftWatermark = Color(0xFFE7EDE8)
private val EduMintNoteBg = Color(0xFFD8F3DC)
private val EduCautionBg = Color(0xFFFEF3C7)
private val EduCautionBorder = Color(0xFFF59E0B)

data class VisualComparisonItem(
    val badge: String,
    val title: String,
    val desc: String,
    @DrawableRes val imageRes: Int,
    val badgeBg: Color,
    val badgeFg: Color,
    val testTag: String,
)

private data class BioindicatorBasisItem(
    val number: String,
    val icon: ImageVector,
    val title: String,
    val desc: String,
)

private data class AnatomyHotspot(
    val id: String,
    val label: String,
    val description: String,
    val anchorXFraction: Float,
    val anchorYFraction: Float,
    val isRightSide: Boolean,
    val dotColor: Color,
    val darkBadge: Boolean = false,
)

private data class MorphologyObservationItem(
    val num: String,
    val title: String,
    val description: String,
)

private data class PollutionFlowDetailStep(
    val num: String,
    val uppercaseTitle: String,
    val displayTitle: String,
    val description: String,
)

private val BioindicatorBasisList = listOf(
    BioindicatorBasisItem(
        number = "1",
        icon = Icons.Rounded.RemoveModerator,
        title = "Tidak Memiliki Kutikula Sejati",
        desc = "Lumut tidak memiliki lapisan kutikula pelindung yang berkembang seperti pada banyak tumbuhan berpembuluh. Hal ini memungkinkan terjadinya interaksi langsung antara permukaan tubuh lumut dan lingkungan. [1]",
    ),
    BioindicatorBasisItem(
        number = "2",
        icon = Icons.Rounded.WaterDrop,
        title = "Menyerap Zat dari Lingkungan",
        desc = "Lumut dapat menyerap udara dan zat terlarut melalui permukaan tubuhnya. Sebagian besar polutan di atmosfer juga dapat terakumulasi pada jaringan lumut. [2]",
    ),
    BioindicatorBasisItem(
        number = "3",
        icon = Icons.Rounded.Thermostat,
        title = "Sensitif terhadap Perubahan Lingkungan",
        desc = "Pertumbuhan dan kondisi fisiologis lumut dapat dipengaruhi oleh perubahan kelembaban, suhu, cahaya, serta paparan polutan. [3]",
    ),
    BioindicatorBasisItem(
        number = "4",
        icon = Icons.Rounded.Inventory2,
        title = "Mampu menyimpan Informasi Paparan",
        desc = "Beberapa jenis lumut dapat mengakumulasi unsur tertentu dari atmosfer sehingga dapat digunakan dalam penelitian biomonitoring lingkungan. [4]",
    ),
)

val HomeVisualComparisonItems = listOf(
    VisualComparisonItem(
        badge = "Kategori 1",
        title = "Lingkungan dengan Kualitas Udara Relatif Baik",
        desc = "Lumut dapat menunjukkan warna hijau dan pertumbuhan yang baik ketika kondisi habitat mendukung. Namun, kondisi ini juga dipengaruhi kelembapan, cahaya, dan faktor lingkungan lainnya.",
        imageRes = R.drawable.img_moss_category_1_1797481087569,
        badgeBg = Color(0xFFDCFCE7),
        badgeFg = Color(0xFF166534),
        testTag = "home_comparison_photo_1",
    ),
    VisualComparisonItem(
        badge = "Kategori 2",
        title = "Lingkungan dengan Paparan Polutan",
        desc = "Paparan polutan tertentu dapat berkaitan dengan perubahan kondisi fisiologis dan karakter morfologi lumut. Perubahan tersebut perlu diamati dan dibandingkan dengan faktor lingkungan lainnya.",
        imageRes = R.drawable.img_moss_category_2_1797481088033,
        badgeBg = Color(0xFFFEF3C7),
        badgeFg = Color(0xFF92400E),
        testTag = "home_comparison_photo_2",
    ),
    VisualComparisonItem(
        badge = "Kategori 3",
        title = "Lingkungan dengan Paparan Polutan Lebih Tinggi",
        desc = "Pada kondisi paparan tertentu, beberapa jenis lumut dapat menunjukkan gangguan pertumbuhan atau perubahan karakteristik. Namun, kondisi tersebut tidak dapat dijadikan bukti tunggal tingkat polusi udara.",
        imageRes = R.drawable.img_moss_category_3_1797481089294,
        badgeBg = Color(0xFFFEE2E2),
        badgeFg = Color(0xFF991B1B),
        testTag = "home_comparison_photo_3",
    ),
)

private val AnatomyHotspots = listOf(
    AnatomyHotspot(
        id = "kaliptra",
        label = "Kaliptra (jilbab)",
        description = "Tudung pelindung tipis di ujung sporangium muda yang melindungi kapsul spora selama fase awal perkembangan sporofit.",
        anchorXFraction = 0.48f,
        anchorYFraction = 0.10f,
        isRightSide = true,
        dotColor = Color(0xFF1B4332),
    ),
    AnatomyHotspot(
        id = "kapsul",
        label = "Kapsul (sporangium)",
        description = "Struktur penghasil dan penyimpanan spora di bagian puncak sporofit sebelum spora dilepaskan ke udara.",
        anchorXFraction = 0.49f,
        anchorYFraction = 0.16f,
        isRightSide = false,
        dotColor = Color(0xFF8C7A5B),
    ),
    AnatomyHotspot(
        id = "seta",
        label = "Seta (tangkai)",
        description = "Tangkai ramping penyangga kapsul spora yang mengangkat sporangium ke atas agar penyebaran spora lebih optimal.",
        anchorXFraction = 0.50f,
        anchorYFraction = 0.30f,
        isRightSide = true,
        dotColor = Color(0xFF1B4332),
    ),
    AnatomyHotspot(
        id = "filid",
        label = "Filid (daun semu)",
        description = "Struktur menyerupai daun setebal satu lapis sel tanpa kutikula tebal; bagian paling cepat menunjukkan klorosis dan nekrosis saat terpapar polutan.",
        anchorXFraction = 0.52f,
        anchorYFraction = 0.51f,
        isRightSide = true,
        dotColor = Color(0xFFE9B44C),
        darkBadge = true,
    ),
    AnatomyHotspot(
        id = "kaulid",
        label = "Kaulid (batang semu)",
        description = "Sumbu batang semu tempat tumbuhnya filid yang tersusun spiral tanpa jaringan pembuluh sejati (xilem maupun floem).",
        anchorXFraction = 0.50f,
        anchorYFraction = 0.67f,
        isRightSide = false,
        dotColor = Color(0xFFE9B44C),
        darkBadge = true,
    ),
    AnatomyHotspot(
        id = "rizoid",
        label = "Rizoid",
        description = "Struktur halus menyerupai akar di dasar tubuh lumut yang berfungsi menambatkan koloni pada substrat batu, kulit pohon, atau dinding.",
        anchorXFraction = 0.51f,
        anchorYFraction = 0.87f,
        isRightSide = true,
        dotColor = Color(0xFF1B4332),
    ),
)

private val MorphologyItems = listOf(
    MorphologyObservationItem(
        num = "01",
        title = "Warna tubuh",
        description = "Mengamati variasi warna hijau, korosif/klorosis (menguning), hingga kecokelatan atau kehitaman pada filid dan kaulid.",
    ),
    MorphologyObservationItem(
        num = "02",
        title = "Daun semu (filid)",
        description = "Memeriksa keutuhan helai daun semu, ujung yang mengering atau mengeriting, serta ada tidaknya bercak hitam pada jaringan tipisnya.",
    ),
    MorphologyObservationItem(
        num = "03",
        title = "Batang semu (kaulid)",
        description = "Mengamati kekuatan, kekakuan, arah pertumbuhan, serta perubahan warna pada kaulid yang menopang daun semu.",
    ),
    MorphologyObservationItem(
        num = "04",
        title = "Pertumbuhan Kerapatan",
        description = "Menilai seberapa rapat bantalan atau hamparan koloni lumut tumbuh menutupi permukaan substrat di lokasi pengamatan.",
    ),
    MorphologyObservationItem(
        num = "05",
        title = "Kondisi jaringan",
        description = "Melihat tekstur keseluruhan koloni apakah segar lembap, kusam kering, rapuh, atau terdapat bagian jaringan yang mengalami nekrosis.",
    ),
)

private val PollutionFlowDetailSteps = listOf(
    PollutionFlowDetailStep(
        num = "1",
        uppercaseTitle = "SUMBER POLUTAN DI UDARA",
        displayTitle = "Sumber Polutan di Udara",
        description = "Aktivitas seperti kendaraan bermotor, industri, dan pembakaran dapat melepaskan gas serta partikel ke atmosfer.",
    ),
    PollutionFlowDetailStep(
        num = "2",
        uppercaseTitle = "PAPARAN POLUTAN TERHADAP LINGKUNGAN",
        displayTitle = "Paparan Polutan terhadap Lingkungan",
        description = "Gas buang (seperti SO₂) dan partikel logam berat (seperti Pb) menyebar bersama udara lalu mengendap di permukaan substrat dan vegetasi kota.",
    ),
    PollutionFlowDetailStep(
        num = "3",
        uppercaseTitle = "INTERAKSI POLUTAN DENGAN BRYOPHYTA",
        displayTitle = "Interaksi Polutan dengan Bryophyta",
        description = "Karena tidak memiliki kutikula sejati maupun akar sejati, permukaan filoid lumut menyerap air hujan, embun, serta partikel terlarut langsung ke jaringannya.",
    ),
    PollutionFlowDetailStep(
        num = "4",
        uppercaseTitle = "PENGAMATAN DAN IDENTIFIKASI MORFOLOGI",
        displayTitle = "Pengamatan dan Identifikasi Morfologi",
        description = "Perubahan visual pada warna (klorosis), bercak gelap (nekrosis), kondisi filid, serta kerapatan koloni dicatat dan difoto secara sistematis.",
    ),
    PollutionFlowDetailStep(
        num = "5",
        uppercaseTitle = "ANALISIS DATA DAN PERBANDINGAN",
        displayTitle = "Analisis Data dan Perbandingan",
        description = "Hasil catatan lapangan dibandingkan antarlokasi dan antarspesies bersama kondisi mikrohabitat seperti kelembapan, cahaya, dan jenis substrat.",
    ),
    PollutionFlowDetailStep(
        num = "6",
        uppercaseTitle = "INTERPRETASI KONDISI LINGKUNGAN",
        displayTitle = "Interpretasi Kondisi Lingkungan",
        description = "Pola perubahan morfologi ditafsirkan secara hati-hati sebagai informasi pendukung indikasi kualitas udara, bukan kesimpulan tunggal tanpa data lingkungan.",
    ),
)

private val WebsiteReferences = listOf(
    "[1] Glime, JM (2017). Ekologi Bryophyta. Volume 1: Ekologi Fisiologis. Universitas Teknologi Michigan & Asosiasi Bryologi Internasional.",
    "[2] Tyler, G. (1990). Bryophyta dan logam berat: tinjauan literatur. Jurnal Botani Linnean Society, 104(1–3), 231–253.",
    "[3] Govindapyari, H., Leleeka, M., Nivedita, M., & Uniyal, PL (2010). Bryophyta: indikator dan agen pemantauan polusi. NeBIO, 1(1), 35–41.",
    "[4] Harmens, H., Norris, DA, Steinnes, E., dkk. (2010). Lumut sebagai biomonitor pengendapan logam berat atmosfer: Pola spasial dan tren temporal di Eropa. Pencemaran Lingkungan, 158(10), 3144–3156.",
    "[5] Markert, BA, Breure, AM, & Zechmeister, HG (Eds.). (2003). Bioindikator dan Biomonitor: Prinsip, Konsep dan Aplikasi. Elsevier.",
)

@Composable
fun EducationHeaderAndIntroSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 32.dp),
    ) {
        Text(
            text = "EDUKASI — BRYOPHYTA & UDARA",
            style = MaterialTheme.typography.labelMedium.copy(
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = HomeMoss,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "MENGAPA LUMUT BISA MENJADI PENDETEKSI PENCEMARAN UDARA?",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 34.sp,
            ),
            color = HomeForest,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "“Organisme kecil yang menyimpan informasi besar tentang kondisi lingkungan.”",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FrauncesFontFamily,
                fontStyle = FontStyle.Italic,
                lineHeight = 24.sp,
            ),
            color = HomeMoss,
        )
        Spacer(modifier = Modifier.height(22.dp))

        // Card A — Pengantar Ilmiah
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, EduCardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "A",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                    ),
                    color = Color(0xFFAAB8AE),
                    modifier = Modifier.padding(end = 16.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Pengantar Ilmiah",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        ),
                        color = HomeForest,
                    )
                    Text(
                        text = "Bryophyta atau tumbuhan lumut merupakan kelompok tumbuhan sederhana yang memiliki ciri-ciri unik. Sebagian besar lumut tidak mempunyai sistem pembuluh darah sejati dan tidak memiliki akar sejati. Udara serta zat terlarut dapat diserap melalui permukaan tubuhnya. [1]",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 23.sp,
                        ),
                        color = HomeCharcoal,
                    )
                    Text(
                        text = "Karakteristik tersebut membuat lumut berinteraksi erat dengan lingkungan di sekitarnya. Partikel dan unsur tertentu dari atmosfer dapat terakumulasi pada jaringan lumut. Oleh karena itu, beberapa jenis Bryophyta berpotensi dimanfaatkan sebagai bioindikator untuk membantu mengamati kondisi polusi udara. [2] [3]",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 23.sp,
                        ),
                        color = HomeCharcoal,
                    )
                }
            }
        }
    }
}

@Composable
fun WhyBioindicatorSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "B — DASAR ILMIAH",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Text(
            text = "Mengapa Bryophyta Dapat Menjadi Bioindikator?",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                lineHeight = 32.sp,
            ),
            color = HomeForest,
        )

        BioindicatorBasisList.forEach { item ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, EduCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = item.number,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 54.sp,
                        ),
                        color = EduSoftWatermark,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 18.dp),
                    )
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(HomeForest, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            ),
                            color = HomeForest,
                        )
                        Text(
                            text = item.desc,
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
}

@Composable
fun VisualComparisonSection(
    onZoomPhoto: (VisualComparisonItem) -> Unit,
) {
    val disclaimerText = buildAnnotatedString {
        append("Foto di bawah adalah ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = HomeForest)) {
            append("ilustrasi visual")
        }
        append(" untuk membantu pemahaman, ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = HomeForest)) {
            append("bukan hasil pengamatan lapangan")
        }
        append(" penelitian ini. Klik foto untuk memperbesar.")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "C — PERBANDINGAN VISUAL",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Text(
            text = "Bagaimana Kondisi Lumut di Lingkungan Berbeda?",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                lineHeight = 32.sp,
            ),
            color = HomeForest,
        )
        Text(
            text = disclaimerText,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.5.sp,
                lineHeight = 22.sp,
            ),
            color = HomeCharcoal,
        )

        HomeVisualComparisonItems.forEach { item ->
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, EduCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clickable { onZoomPhoto(item) }
                            .testTag(item.testTag),
                    ) {
                        Image(
                            painter = painterResource(id = item.imageRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = Color(0xECFFFFFF),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = "ILUSTRASI VISUAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp,
                                    fontSize = 10.5.sp,
                                ),
                                color = HomeCharcoal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                        Surface(
                            color = Color(0xB81B4332),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomIn,
                                    contentDescription = "Perbesar foto",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            color = item.badgeBg,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = item.badge,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = item.badgeFg,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 27.sp,
                            ),
                            color = HomeForest,
                        )
                        Text(
                            text = item.desc,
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
}

@Composable
fun MorphologyDiagramAndAccordionSection() {
    var selectedPart by remember { mutableStateOf(AnatomyHotspots[3]) } // Filid default highlight
    var expandedMorphologyIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "D — MENGENAL PERUBAHAN MORFOLOGI LUMUT",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
            color = HomeMoss,
        )
        Text(
            text = "Apa yang Kita Amati dari Tubuh Lumut?",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                lineHeight = 32.sp,
            ),
            color = HomeForest,
        )

        // Botanical schematic diagram card with clickable anatomy tags
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, EduCardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 3.8f)
                        .background(HomeBoneWhite),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_moss_anatomy_diagram_1797481327129),
                        contentDescription = "Ilustrasi skematis anatomi lumut daun Bryopsida",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp),
                    )

                    val boxWidthPx = constraints.maxWidth.toFloat()
                    val boxHeightPx = constraints.maxHeight.toFloat()

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        AnatomyHotspots.forEach { spot ->
                            val ax = spot.anchorXFraction * size.width
                            val ay = spot.anchorYFraction * size.height
                            val lx = if (spot.isRightSide) size.width * 0.61f else size.width * 0.39f
                            drawLine(
                                color = Color(0xFF9EB0A3),
                                start = Offset(ax, ay),
                                end = Offset(lx, ay),
                                strokeWidth = 2.dp.toPx(),
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5.dp.toPx(),
                                center = Offset(ax, ay),
                            )
                            drawCircle(
                                color = spot.dotColor,
                                radius = 3.5.dp.toPx(),
                                center = Offset(ax, ay),
                            )
                        }
                    }

                    AnatomyHotspots.forEach { spot ->
                        val isSelected = selectedPart.id == spot.id
                        val yPx = (spot.anchorYFraction * boxHeightPx).roundToInt()
                        val xPx = if (spot.isRightSide) {
                            (boxWidthPx * 0.60f).roundToInt()
                        } else {
                            (boxWidthPx * 0.04f).roundToInt()
                        }

                        Surface(
                            color = when {
                                isSelected || spot.darkBadge -> HomeForest
                                else -> Color.White
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected || spot.darkBadge) HomeForest else EduCardBorder,
                            ),
                            shadowElevation = if (isSelected) 3.dp else 1.dp,
                            modifier = Modifier
                                .offset { IntOffset(xPx, (yPx - 36).coerceAtLeast(8)) }
                                .minimumInteractiveComponentSize()
                                .clickable { selectedPart = spot }
                                .testTag("anatomy_badge_${spot.id}"),
                        ) {
                            Text(
                                text = spot.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp,
                                ),
                                color = if (isSelected || spot.darkBadge) Color.White else HomeForest,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                // Selected anatomy callout caption + schematic footer
                Surface(
                    color = Color(0xFFF3F7F4),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = selectedPart.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = HomeForest,
                        )
                        Text(
                            text = selectedPart.description,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = HomeCharcoal,
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = EduCardBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Ilustrasi skematis lumut daun (Bryopsida)",
                        style = MaterialTheme.typography.labelSmall,
                        color = HomeMoss,
                    )
                    Text(
                        text = "ILUSTRASI VISUAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = HomeMoss,
                    )
                }
            }
        }

        // 01–05 Interactive Accordion
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphologyItems.forEachIndexed { index, item ->
                val isSelected = expandedMorphologyIndex == index
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) HomeForest else Color.White,
                    label = "morph_bg_$index",
                )
                val numColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFF9BBBA8) else Color(0xFFAAB8AE),
                    label = "morph_num_$index",
                )
                val titleColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else HomeForest,
                    label = "morph_title_$index",
                )

                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isSelected) HomeForest else EduCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { expandedMorphologyIndex = index }
                        .testTag("home_morph_accordion_${index + 1}"),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.num,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                ),
                                color = numColor,
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 17.sp,
                                ),
                                color = titleColor,
                            )
                        }
                        if (isSelected) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                ),
                                color = Color(0xFFE5EFE8),
                            )
                        }
                    }
                }
            }
        }

        // Microscope & macro colony thumbnail strip
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, EduCardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_moss_category_1_1797481087569),
                    contentDescription = "Contoh foto makro koloni lumut",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 76.dp, height = 56.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "Foto makro koloni membantu mengamati warna dan kerapatan pertumbuhan. Pengamatan jaringan yang lebih rinci memerlukan mikroskop.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    ),
                    color = HomeCharcoal,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun PollutionFlowAndReferencesSection(
    onBackToTop: () -> Unit,
    onContinueToObservation: () -> Unit,
) {
    var selectedFlowIndex by remember { mutableIntStateOf(0) }
    val activeStep = PollutionFlowDetailSteps[selectedFlowIndex]

    val evidenceNote = buildAnnotatedString {
        append("Pengamatan morfologi perlu ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = HomeForest)) {
            append("didukung data kualitas udara")
        }
        append(" atau ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = HomeForest)) {
            append("analisis kandungan polutan")
        }
        append(" pada jaringan lumut agar kesimpulan penelitian lebih kuat. [4] [5]")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeBoneWhite)
            .padding(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "E — DIAGRAM ALUR",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Text(
            text = "Bagaimana Lumut Membantu Membaca Pencemaran Udara?",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FrauncesFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                lineHeight = 32.sp,
            ),
            color = HomeForest,
        )
        Text(
            text = "Klik setiap tahap untuk melihat penjelasannya.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
            color = HomeMoss,
        )

        // 1..6 interactive steps
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PollutionFlowDetailSteps.forEachIndexed { index, step ->
                val isSelected = selectedFlowIndex == index
                Surface(
                    color = if (isSelected) HomeForest else Color.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isSelected) HomeForest else EduCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedFlowIndex = index }
                        .testTag("home_pollution_flow_step_${index + 1}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(
                                    color = if (isSelected) Color.White else Color(0xFFEFF4F0),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = step.num,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = HomeForest,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = step.uppercaseTitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                fontSize = 12.sp,
                            ),
                            color = if (isSelected) Color.White else HomeForest,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (index < PollutionFlowDetailSteps.lastIndex) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = Color(0xFF9EB0A3),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        // Interactive detail card (Tahap X dari 6)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, EduCardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Tahap ${activeStep.num} dari 6",
                    style = MaterialTheme.typography.labelMedium,
                    color = HomeMoss,
                )
                Text(
                    text = activeStep.displayTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                    ),
                    color = HomeForest,
                )
                Text(
                    text = activeStep.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 22.5.sp,
                    ),
                    color = HomeCharcoal,
                )
            }
        }

        // Mint Note Box
        Surface(
            color = EduMintNoteBg,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFB7E4C7)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = evidenceNote,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                ),
                color = HomeForest,
                modifier = Modifier.padding(16.dp),
            )
        }

        // Warm Yellow Caution Card (Perlu Diingat!)
        Surface(
            color = EduCautionBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, EduCautionBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFF92400E),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Perlu Diingat!",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color(0xFF1F2937),
                    )
                    Text(
                        text = "Perubahan morfologi lumut tidak selalu disebabkan oleh pencemaran udara. Kelembapan, intensitas cahaya, suhu, jenis substrat, dan karakteristik spesies juga dapat mempengaruhi kondisi lumut. Oleh karena itu, Bryophyta digunakan sebagai organisme bioindikator dengan mempertimbangkan berbagai faktor lingkungan. [1]",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                        ),
                        color = Color(0xFF374151),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(thickness = 1.dp, color = EduCardBorder)
        Spacer(modifier = Modifier.height(4.dp))

        // REFERENSI Section
        Text(
            text = "REFERENSI",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
            color = HomeMoss,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WebsiteReferences.forEach { ref ->
                Text(
                    text = ref,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    ),
                    color = HomeMoss,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom Buttons: Kembali ke Beranda + Lanjut ke Analisis Morfologi
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onBackToTop,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, EduCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = HomeForest,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("home_back_top_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Kembali ke Beranda",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                onClick = onContinueToObservation,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeForest,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1.15f)
                    .minimumInteractiveComponentSize()
                    .testTag("home_continue_analysis_button"),
            ) {
                Text(
                    text = "Lanjut ke Analisis Morfologi",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
fun VisualComparisonLightboxDialog(
    item: VisualComparisonItem,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
        ) {
            Column {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f),
                    )
                    Surface(
                        color = Color(0xECFFFFFF),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "ILUSTRASI VISUAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                            ),
                            color = HomeCharcoal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xCC1B4332), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup pratinjau foto",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = item.badgeBg,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = item.badge,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = item.badgeFg,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = HomeForest,
                    )
                    Text(
                        text = item.desc,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = HomeCharcoal,
                    )
                }
            }
        }
    }
}
