package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.MossDiagnosisResult
import com.example.ai.ZoneSeverity
import com.example.data.ObservationCatalog
import com.example.data.ObservationRecord
import com.example.ui.components.createTempCameraImageUri
import com.example.ui.components.decodeOrientedMossBitmap
import com.example.ui.theme.CleanDarkText
import com.example.ui.theme.CleanPastelGreen
import com.example.ui.theme.CleanSoftBg
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.MatchaDeep
import com.example.ui.theme.MatchaSoftBg
import com.example.ui.theme.MatchaYellow
import com.example.ui.theme.MatchaYellowContainer
import com.example.ui.theme.MatchaYellowText
import com.example.ui.theme.NecrosisDarkText
import com.example.ui.theme.NecrosisPastelRed
import com.example.ui.theme.NecrosisSoftBg
import com.example.viewmodel.BryoUiState
import com.example.viewmodel.DiagnosisUiState
import com.example.viewmodel.LocationAverageStat
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun ObservationWorkspaceScreen(
    uiState: BryoUiState,
    onSelectPhoto: (Bitmap?) -> Unit,
    onLocationChange: (String) -> Unit,
    onTimestampChange: (Long) -> Unit,
    onSpeciesChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onFormChange: (String) -> Unit,
    onSizeChange: (String) -> Unit,
    onTextureChange: (String) -> Unit,
    onConditionChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onProcessDiagnosis: () -> Unit,
    onDeleteRecord: (String) -> Unit,
    onClearAllRecords: () -> Unit,
    onLoadRecordPhoto: suspend (String) -> Bitmap?,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var inspectedRecord by remember { mutableStateOf<ObservationRecord?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bitmap = decodeOrientedMossBitmap(context, uri)
                if (bitmap != null) {
                    onSelectPhoto(bitmap)
                } else {
                    Toast.makeText(context, "Gagal membaca file gambar yang dipilih.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val fallbackGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (uri != null) {
            scope.launch {
                val bitmap = decodeOrientedMossBitmap(context, uri)
                if (bitmap != null) {
                    onSelectPhoto(bitmap)
                } else {
                    Toast.makeText(context, "Gagal membaca file gambar dari perangkat.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val bitmap = decodeOrientedMossBitmap(context, uri)
                if (bitmap != null) {
                    onSelectPhoto(bitmap)
                } else {
                    Toast.makeText(context, "Gagal memproses hasil foto kamera.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun launchGallery() {
        runCatching {
            galleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }.onFailure {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            runCatching { fallbackGalleryLauncher.launch(intent) }
                .onFailure {
                    Toast.makeText(context, "Tidak ada aplikasi galeri untuk memilih foto.", Toast.LENGTH_SHORT).show()
                }
        }
    }

    fun launchCamera() {
        val uri = createTempCameraImageUri(context, prefix = "bryo_obs_")
        if (uri == null) {
            Toast.makeText(context, "Gagal menyiapkan berkas foto kamera.", Toast.LENGTH_SHORT).show()
            return
        }
        pendingCameraUri = uri
        runCatching { cameraLauncher.launch(uri) }
            .onFailure {
                Toast.makeText(context, "Kamera tidak tersedia di perangkat ini. Gunakan Pilih dari Galeri.", Toast.LENGTH_SHORT).show()
            }
    }

    fun openDateTimePicker() {
        val cal = Calendar.getInstance().apply {
            timeInMillis = uiState.observationTimestampMillis
        }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month)
                cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        cal.set(Calendar.MINUTE, minute)
                        onTimestampChange(cal.timeInMillis)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true,
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    val diagnosisResult = (uiState.diagnosisState as? DiagnosisUiState.Success)?.result
    LaunchedEffect(diagnosisResult) {
        if (diagnosisResult != null) {
            listState.animateScrollToItem(1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MatchaSoftBg)
            .imePadding(),
    ) {
        ObservationTopHeader(onGoHome = onGoHome)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Item 0: Input & Analisis Morfologi Card
                item(key = "input_form") {
                    ObservationInputFormCard(
                        uiState = uiState,
                        onOpenPhotoChooser = { showPhotoSourceDialog = true },
                        onClearPhoto = { onSelectPhoto(null) },
                        onLocationChange = onLocationChange,
                        onOpenDateTimePicker = ::openDateTimePicker,
                        onSpeciesChange = onSpeciesChange,
                        onColorChange = onColorChange,
                        onFormChange = onFormChange,
                        onSizeChange = onSizeChange,
                        onTextureChange = onTextureChange,
                        onConditionChange = onConditionChange,
                        onNotesChange = onNotesChange,
                        onProcessDiagnosis = onProcessDiagnosis,
                    )
                }

                // Item 1: Hasil Diagnosis AI (muncul setelah PROSES DIAGNOSIS diklik)
                item(key = "diagnosis_result") {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = diagnosisResult != null,
                        enter = fadeIn(tween(300)) + expandVertically(tween(350)),
                    ) {
                        if (diagnosisResult != null) {
                            DiagnosisResultCard(result = diagnosisResult)
                        }
                    }
                }

                // Item 2: Indikator Pencemaran Live Table
                item(key = "indicator_table") {
                    PollutionIndicatorTableCard(
                        uiState = uiState,
                        diagnosisResult = diagnosisResult,
                    )
                }

                // Item 3: Analisis Data Antarlokasi
                item(key = "location_analysis") {
                    LocationComparisonCard(stats = uiState.locationAverages)
                }

                // Item 4: Rekam Jejak Pencemaran
                item(key = "history_records") {
                    HistoryRecordsCard(
                        records = uiState.savedRecords,
                        onDeleteRecord = onDeleteRecord,
                        onClearAll = onClearAllRecords,
                        onInspectRecord = { inspectedRecord = it },
                    )
                }

                // Item 5: Dokumentasi Foto Tersimpan
                item(key = "documentation") {
                    DocumentationGalleryCard(
                        records = uiState.savedRecords.filter { !it.photoPath.isNullOrBlank() },
                        onLoadPhoto = onLoadRecordPhoto,
                        onInspectRecord = { inspectedRecord = it },
                    )
                }

                // Item 6: 3 Zona Kualitas Udara
                item(key = "zones_guide") {
                    ThreeAirQualityZonesCard()
                }

                // Item 7: Panduan Ilmiah (SO2 & Pb)
                item(key = "scientific_guide") {
                    ScientificGuideCard()
                }
            }
        }
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Pilih Sumber Foto Lumut",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showPhotoSourceDialog = false
                            launchGallery()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MatchaDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("obs_pick_gallery_button"),
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.obs_pick_gallery))
                    }
                    OutlinedButton(
                        onClick = {
                            showPhotoSourceDialog = false
                            launchCamera()
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MatchaDeep),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MatchaDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("obs_pick_camera_button"),
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.obs_pick_camera))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showPhotoSourceDialog = false },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text("Batal")
                }
            },
        )
    }

    val recordToShow = inspectedRecord
    if (recordToShow != null) {
        RecordDetailDialog(
            record = recordToShow,
            onLoadPhoto = onLoadRecordPhoto,
            onDismiss = { inspectedRecord = null },
        )
    }
}

@Composable
private fun ObservationTopHeader(
    onGoHome: () -> Unit,
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    color = MatchaDeep,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = MatchaSoftBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onGoHome() }
                        .minimumInteractiveComponentSize()
                        .testTag("obs_home_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 5.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(MatchaDeep, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Biotech,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = stringResource(R.string.tab_home),
                            tint = MatchaDeep,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun ObservationInputFormCard(
    uiState: BryoUiState,
    onOpenPhotoChooser: () -> Unit,
    onClearPhoto: () -> Unit,
    onLocationChange: (String) -> Unit,
    onOpenDateTimePicker: () -> Unit,
    onSpeciesChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onFormChange: (String) -> Unit,
    onSizeChange: (String) -> Unit,
    onTextureChange: (String) -> Unit,
    onConditionChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onProcessDiagnosis: () -> Unit,
) {
    val speciesInfo = remember(uiState.selectedSpecies) {
        ObservationCatalog.speciesList.find { it.name == uiState.selectedSpecies }
            ?: ObservationCatalog.speciesList.first()
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Section 1: Unggah Foto Lumut
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Unggah Foto Lumut",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
            }
            Text(
                text = "Ambil foto close-up lumut di dinding, batu, atau batang pohon.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (uiState.observationImage == null) {
                DashedPhotoDropBox(onClick = onOpenPhotoChooser)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenPhotoChooser() },
                ) {
                    Image(
                        bitmap = uiState.observationImage.asImageBitmap(),
                        contentDescription = stringResource(R.string.attached_specimen_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    FilledIconButton(
                        onClick = onClearPhoto,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.92f),
                            contentColor = MatchaDeep,
                        ),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.remove_photo_cd),
                        )
                    }
                }
            }

            // Section 2: Lokasi
            FieldLabel(icon = Icons.Rounded.Science, text = "Lokasi", isLocation = true)
            OutlinedTextField(
                value = uiState.observationLocation,
                onValueChange = onLocationChange,
                placeholder = { Text("cth. Taman Sekolah", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = mintFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("obs_location_input"),
            )

            // Section 3: Waktu (interactive Date + Time Picker)
            FieldLabel(icon = Icons.Rounded.Schedule, text = "Waktu")
            Surface(
                color = MatchaSoftBg.copy(alpha = 0.7f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .clickable { onOpenDateTimePicker() }
                    .minimumInteractiveComponentSize()
                    .testTag("obs_time_picker"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = uiState.formattedObservationTime,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = "Ubah waktu",
                        tint = MatchaDeep,
                    )
                }
            }

            // Section 4: Identifikasi Bryophyta
            FieldLabel(icon = Icons.Rounded.MenuBook, text = "Identifikasi Bryophyta")
            BryoDropdownField(
                selectedValue = uiState.selectedSpecies,
                options = ObservationCatalog.speciesList.map { it.name },
                onOptionSelected = onSpeciesChange,
                testTag = "obs_species_dropdown",
            )
            Surface(
                color = MatchaSoftBg.copy(alpha = 0.85f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = buildAnnotatedString {
                        append(speciesInfo.description)
                        append(" · Toleransi polusi: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MatchaDeep)) {
                            append(speciesInfo.tolerance)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp),
                )
            }

            // Section 5: Analisis Morfologi (5 interactive dropdowns)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Biotech,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Analisis Morfologi",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontSize = 18.sp,
                    ),
                    color = MatchaDeep,
                )
            }

            Text(text = "Warna", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            BryoDropdownField(
                selectedValue = uiState.selectedColor,
                options = ObservationCatalog.colorOptions,
                onOptionSelected = onColorChange,
                testTag = "obs_color_dropdown",
            )

            Text(text = "Bentuk", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            BryoDropdownField(
                selectedValue = uiState.selectedForm,
                options = ObservationCatalog.formOptions,
                onOptionSelected = onFormChange,
                testTag = "obs_form_dropdown",
            )

            Text(text = "Ukuran", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            BryoDropdownField(
                selectedValue = uiState.selectedSize,
                options = ObservationCatalog.sizeOptions,
                onOptionSelected = onSizeChange,
                testTag = "obs_size_dropdown",
            )

            Text(text = "Tekstur", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            BryoDropdownField(
                selectedValue = uiState.selectedTexture,
                options = ObservationCatalog.textureOptions,
                onOptionSelected = onTextureChange,
                testTag = "obs_texture_dropdown",
            )

            Text(text = "Kondisi Fisik", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            BryoDropdownField(
                selectedValue = uiState.selectedCondition,
                options = ObservationCatalog.conditionOptions,
                onOptionSelected = onConditionChange,
                testTag = "obs_condition_dropdown",
            )

            // Section 6: Catatan Pengamatan
            FieldLabel(icon = Icons.Rounded.MenuBook, text = "Catatan Pengamatan")
            OutlinedTextField(
                value = uiState.observationNotes,
                onValueChange = onNotesChange,
                placeholder = {
                    Text(
                        text = "cth. dekat jalan raya, banyak kendaraan lewat",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(20.dp),
                colors = mintFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("obs_notes_input"),
            )

            // Section 7: Big Dark Green CTA Button
            val isAnalyzing = uiState.diagnosisState is DiagnosisUiState.Analyzing
            Button(
                onClick = onProcessDiagnosis,
                enabled = !isAnalyzing,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MatchaDeep,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("obs_process_diagnosis_button"),
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(
                        color = MatchaYellow,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.obs_processing),
                        style = MaterialTheme.typography.labelLarge,
                    )
                } else {
                    Text(
                        text = "🚀 PROSES DIAGNOSIS\nREKAM JEJAK",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = FredokaFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                        ),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (uiState.diagnosisState is DiagnosisUiState.Error) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.diagnosisState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashedPhotoDropBox(onClick: () -> Unit) {
    val dashColor = MatchaDeep.copy(alpha = 0.45f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MatchaSoftBg.copy(alpha = 0.7f))
            .clickable { onClick() }
            .minimumInteractiveComponentSize()
            .testTag("obs_photo_dropzone"),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = dashColor,
                style = Stroke(
                    width = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f),
                ),
                cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = null,
                tint = MatchaDeep.copy(alpha = 0.75f),
                modifier = Modifier.size(44.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Upload,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Klik untuk memilih foto",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FredokaFontFamily,
                    ),
                    color = MatchaDeep,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BryoDropdownField(
    selectedValue: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    testTag: String,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(50),
            colors = mintFieldColors(),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .fillMaxWidth()
                .testTag(testTag),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun DiagnosisResultCard(result: MossDiagnosisResult) {
    var startAnimation by remember(result) { mutableStateOf(false) }
    LaunchedEffect(result) {
        startAnimation = true
    }

    val animatedChlorosis by animateFloatAsState(
        targetValue = if (startAnimation) result.chlorosisPercent / 100f else 0f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "chlorosisAnim",
    )
    val animatedNecrosis by animateFloatAsState(
        targetValue = if (startAnimation) result.necrosisPercent / 100f else 0f,
        animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
        label = "necrosisAnim",
    )

    val (bg, border, textColor) = when (result.severity) {
        ZoneSeverity.CLEAN -> Triple(CleanSoftBg, CleanPastelGreen, CleanDarkText)
        ZoneSeverity.WARNING -> Triple(MatchaYellowContainer, MatchaYellow, MatchaYellowText)
        ZoneSeverity.POLLUTED -> Triple(NecrosisSoftBg, NecrosisPastelRed, NecrosisDarkText)
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.5.dp, border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("obs_result_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Hasil Diagnosis AI",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, border),
                ) {
                    Text(
                        text = "Skor ${result.pollutionScore}/100",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = FredokaFontFamily),
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Surface(
                color = bg,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(border, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = result.zoneBadge,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FredokaFontFamily),
                            color = textColor,
                        )
                        Text(
                            text = result.zoneSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = textColor,
                        )
                    }
                }
            }

            AnimatedMeterBar(
                label = "Tingkat Klorosis (Kerusakan Pigmen)",
                progress = animatedChlorosis,
                fillColor = MatchaYellow,
                trackColor = MatchaYellowContainer,
                textColor = MatchaYellowText,
            )

            AnimatedMeterBar(
                label = "Tingkat Nekrosis (Bercak Hitam/Kematian Sel)",
                progress = animatedNecrosis,
                fillColor = NecrosisPastelRed,
                trackColor = NecrosisSoftBg,
                textColor = NecrosisDarkText,
            )

            Surface(
                color = MatchaSoftBg.copy(alpha = 0.7f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = result.visualSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = result.recommendation,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MatchaDeep,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedMeterBar(
    label: String,
    progress: Float,
    fillColor: Color,
    trackColor: Color,
    textColor: Color,
) {
    val pct = "${(progress * 100f).roundToInt()}%"
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = pct,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = textColor,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(50))
                .background(trackColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(fillColor),
            )
        }
    }
}

@Composable
private fun PollutionIndicatorTableCard(
    uiState: BryoUiState,
    diagnosisResult: MossDiagnosisResult?,
) {
    val rows = listOf(
        Triple("Klorosis (pigmen pudar)", "SO₂, NOₓ (industri)", diagnosisResult?.let { "${it.chlorosisPercent}%" } ?: "-"),
        Triple("Nekrosis (bercak hitam)", "Pb, logam berat (kendaraan)", diagnosisResult?.let { "${it.necrosisPercent}%" } ?: "-"),
        Triple("Warna lumut", "Kuning/cokelat = stres polutan", uiState.selectedColor),
        Triple("Tekstur", "Rapuh/kering = paparan asam", uiState.selectedTexture),
        Triple("Kondisi fisik", "Banyak bercak = akumulasi partikel", uiState.selectedCondition),
        Triple("Ukuran/kerapatan", "Kecil & jarang = udara buruk", uiState.selectedSize),
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Indikator Pencemaran",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Parameter",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Kaitan Pencemar",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.1f),
                )
                Text(
                    text = "Pengamatanmu",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.95f),
                )
            }

            rows.forEachIndexed { index, (param, pollutant, observed) ->
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = param,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = pollutant,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1.1f),
                    )
                    Text(
                        text = observed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MatchaDeep,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.95f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationComparisonCard(stats: List<LocationAverageStat>) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Analisis Data Antarlokasi",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
            }
            Text(
                text = "Rata-rata skor polusi tiap lokasi, dari yang paling tercemar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (stats.isEmpty()) {
                Text(
                    text = "Belum ada data. Simpan pengamatan dari beberapa lokasi untuk membandingkan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    stats.forEach { stat ->
                        val barColor = when {
                            stat.averageScore <= 29 -> CleanPastelGreen
                            stat.averageScore <= 54 -> MatchaYellow
                            else -> NecrosisPastelRed
                        }
                        val trackColor = when {
                            stat.averageScore <= 29 -> CleanSoftBg
                            stat.averageScore <= 54 -> MatchaYellowContainer
                            else -> NecrosisSoftBg
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${stat.location} (${stat.count}x)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Skor ${stat.averageScore}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = FredokaFontFamily),
                                    color = MatchaDeep,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(trackColor),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((stat.averageScore / 100f).coerceIn(0.05f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor),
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
private fun HistoryRecordsCard(
    records: List<ObservationRecord>,
    onDeleteRecord: (String) -> Unit,
    onClearAll: () -> Unit,
    onInspectRecord: (ObservationRecord) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MatchaDeep,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Rekam Jejak Pencemaran",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                        color = MatchaDeep,
                    )
                }
                if (records.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text("Hapus Semua", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Text(
                text = "Tersimpan otomatis di perangkat ini, urut dari yang terbaru.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (records.isEmpty()) {
                Text(
                    text = "Belum ada rekam jejak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    records.forEach { rec ->
                        val (badgeBg, badgeColor, badgeText) = when (rec.severity) {
                            ZoneSeverity.CLEAN -> Triple(CleanSoftBg, CleanPastelGreen, CleanDarkText)
                            ZoneSeverity.WARNING -> Triple(MatchaYellowContainer, MatchaYellow, MatchaYellowText)
                            ZoneSeverity.POLLUTED -> Triple(NecrosisSoftBg, NecrosisPastelRed, NecrosisDarkText)
                        }
                        Surface(
                            color = badgeBg.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onInspectRecord(rec) },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${rec.location} • ${rec.zoneLabel} (${rec.pollutionScore})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = FredokaFontFamily),
                                        color = badgeText,
                                    )
                                    Text(
                                        text = rec.speciesName,
                                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${rec.formattedTime} · Klorosis ${rec.chlorosisPercent}% · Nekrosis ${rec.necrosisPercent}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteRecord(rec.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus catatan",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentationGalleryCard(
    records: List<ObservationRecord>,
    onLoadPhoto: suspend (String) -> Bitmap?,
    onInspectRecord: (ObservationRecord) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Dokumentasi",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
            }

            if (records.isEmpty()) {
                Text(
                    text = "Belum ada foto tersimpan. Lakukan diagnosis untuk menyimpan dokumentasi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val rows = records.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { rec ->
                                DocumentationThumbCard(
                                    record = rec,
                                    onLoadPhoto = onLoadPhoto,
                                    onClick = { onInspectRecord(rec) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentationThumbCard(
    record: ObservationRecord,
    onLoadPhoto: suspend (String) -> Bitmap?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val path = record.photoPath.orEmpty()
    val bitmap by produceState<Bitmap?>(initialValue = null, path) {
        value = if (path.isNotBlank()) onLoadPhoto(path) else null
    }

    Surface(
        color = MatchaSoftBg.copy(alpha = 0.6f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(MatchaSoftBg),
                contentAlignment = Alignment.Center,
            ) {
                val bmp = bitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = record.location,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = MatchaDeep.copy(alpha = 0.45f),
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = record.location,
                    style = MaterialTheme.typography.labelLarge,
                    color = MatchaDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = record.zoneLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ThreeAirQualityZonesCard() {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Traffic,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "3 Zona Kualitas Udara",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
            }
            Text(
                text = "Cara bacanya gampang: rata-rata Klorosis & Nekrosis jadi Skor Polusi, lalu cocokkan warnanya seperti lampu lalu lintas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            ZoneLegendCard(
                dotColor = Color(0xFF7CB342),
                bgColor = CleanSoftBg,
                borderColor = MatchaDeep,
                titleColor = CleanDarkText,
                title = "Zona Aman",
                scoreLine = "Skor 0–29 · Udara Bersih",
                description = "Lumut hijau cerah. Aman bermain, belajar, dan olahraga di luar.",
            )
            ZoneLegendCard(
                dotColor = MatchaYellow,
                bgColor = MatchaYellowContainer,
                borderColor = MatchaYellow,
                titleColor = MatchaYellowText,
                title = "Zona Sedang",
                scoreLine = "Skor 30–54 · Mulai Tercemar",
                description = "Lumut mulai menguning. Kurangi aktivitas berat di luar dan tanam pohon peneduh.",
            )
            ZoneLegendCard(
                dotColor = Color(0xFFE53935),
                bgColor = NecrosisSoftBg,
                borderColor = NecrosisPastelRed,
                titleColor = NecrosisDarkText,
                title = "Zona Tidak Aman",
                scoreLine = "Skor 55–100 · Tercemar Berat",
                description = "Lumut bercak gosong. Hindari lama di luar dan laporkan sumber polusi.",
            )
        }
    }
}

@Composable
private fun ZoneLegendCard(
    dotColor: Color,
    bgColor: Color,
    borderColor: Color,
    titleColor: Color,
    title: String,
    scoreLine: String,
    description: String,
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(dotColor, CircleShape),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                color = titleColor,
            )
            Text(
                text = scoreLine,
                style = MaterialTheme.typography.labelLarge,
                color = titleColor.copy(alpha = 0.85f),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ScientificGuideCard() {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Science,
                    contentDescription = null,
                    tint = MatchaDeep,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Panduan Ilmiah",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                    color = MatchaDeep,
                )
            }

            // Klorosis yellow box
            Surface(
                color = MatchaYellowContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Factory,
                            contentDescription = null,
                            tint = MatchaDeep,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Klorosis",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FredokaFontFamily),
                            color = MatchaDeep,
                        )
                    }
                    Text(
                        text = buildAnnotatedString {
                            append("Daun lumut menguning/pucat karena gas industri ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("sulfur dioksida (SO₂)")
                            }
                            append(". Gas ini membentuk asam di jaringan dan menghancurkan molekul klorofil.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Nekrosis pink/red box
            Surface(
                color = NecrosisSoftBg,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = MatchaDeep,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nekrosis",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FredokaFontFamily),
                            color = MatchaDeep,
                        )
                    }
                    Text(
                        text = buildAnnotatedString {
                            append("Muncul bercak hitam gosong akibat kematian sel. Dipicu ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("logam berat timbal (Pb)")
                            }
                            append(" dari emisi kendaraan yang terakumulasi di lumut.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Text(
                text = "Lumut tak punya kutikula tebal sehingga menyerap polutan langsung dari udara — menjadikannya bioindikator alami yang sangat peka.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RecordDetailDialog(
    record: ObservationRecord,
    onLoadPhoto: suspend (String) -> Bitmap?,
    onDismiss: () -> Unit,
) {
    val path = record.photoPath.orEmpty()
    val bitmap by produceState<Bitmap?>(initialValue = null, path) {
        value = if (path.isNotBlank()) onLoadPhoto(path) else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = record.location,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FredokaFontFamily),
                color = MatchaDeep,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val bmp = bitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = record.location,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                }
                Text(
                    text = "${record.zoneLabel} • Skor Polusi ${record.pollutionScore}/100",
                    style = MaterialTheme.typography.labelLarge,
                    color = MatchaDeep,
                )
                Text(
                    text = "Spesies: ${record.speciesName} • ${record.formattedTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Klorosis: ${record.chlorosisPercent}% | Nekrosis: ${record.necrosisPercent}%",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = "Morfologi: ${record.color}, ${record.form}, ${record.size}, ${record.texture}, ${record.condition}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = record.visualSummary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        },
    )
}

@Composable
private fun FieldLabel(
    icon: ImageVector,
    text: String,
    isLocation: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isLocation) Color(0xFFD32F2F) else MatchaDeep,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FredokaFontFamily,
                fontSize = 15.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun mintFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MatchaDeep,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedContainerColor = MatchaSoftBg.copy(alpha = 0.7f),
    unfocusedContainerColor = MatchaSoftBg.copy(alpha = 0.7f),
)
