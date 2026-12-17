package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Immutable
import com.example.ai.ZoneSeverity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@Immutable
data class BryophytaSpeciesInfo(
    val name: String,
    val description: String,
    val tolerance: String,
)

@Immutable
data class ObservationRecord(
    val id: String = UUID.randomUUID().toString(),
    val location: String,
    val timestampMillis: Long,
    val formattedTime: String,
    val speciesName: String,
    val color: String,
    val form: String,
    val size: String,
    val texture: String,
    val condition: String,
    val notes: String,
    val chlorosisPercent: Int,
    val necrosisPercent: Int,
    val pollutionScore: Int,
    val zoneLabel: String,
    val severity: ZoneSeverity,
    val visualSummary: String,
    val recommendation: String,
    val photoPath: String? = null,
)

object ObservationCatalog {
    val speciesList: List<BryophytaSpeciesInfo> = listOf(
        BryophytaSpeciesInfo(
            name = "Bryum argenteum",
            description = "Lumut perak, hijau keperakan, sangat tahan polusi — sering di trotoar kota.",
            tolerance = "Tinggi",
        ),
        BryophytaSpeciesInfo(
            name = "Barbula unguiculata",
            description = "Lumut dinding berdaun sempit kehijauan, sering tumbuh di tembok semen & batu perkotaan.",
            tolerance = "Sedang–Tinggi",
        ),
        BryophytaSpeciesInfo(
            name = "Hyophila involuta",
            description = "Lumut batu bertepi daun menggulung saat kering, umum di kawasan tropis lembap.",
            tolerance = "Sedang",
        ),
        BryophytaSpeciesInfo(
            name = "Funaria hygrometrica",
            description = "Lumut kapsul miring yang mudah beradaptasi pada tanah terbuka atau area terganggu.",
            tolerance = "Sedang",
        ),
        BryophytaSpeciesInfo(
            name = "Marchantia polymorpha",
            description = "Lumut hati bertalus dengan gemma cup, menyukai substrat lembap dan teduh.",
            tolerance = "Rendah–Sedang",
        ),
        BryophytaSpeciesInfo(
            name = "Polytrichum commune",
            description = "Lumut rambut berbatang tegak, cukup peka terhadap paparan polutan udara asam.",
            tolerance = "Rendah",
        ),
        BryophytaSpeciesInfo(
            name = "Sphagnum sp.",
            description = "Lumut gambut yang sangat peka terhadap sulfur dioksida dan logam berat.",
            tolerance = "Sangat Rendah",
        ),
    )

    val colorOptions = listOf(
        "Hijau cerah",
        "Hijau keperakan",
        "Hijau kekuningan",
        "Kuning pucat",
        "Cokelat kehitaman",
    )

    val formOptions = listOf(
        "Bantalan (cushion)",
        "Karpet/hamparan (mat)",
        "Tegak berumpun (turf)",
        "Talus pipih (thalloid)",
    )

    val sizeOptions = listOf(
        "< 0,5 cm",
        "0,5–2 cm",
        "2–5 cm",
        "> 5 cm",
    )

    val textureOptions = listOf(
        "Lembut & lembap",
        "Agak kering",
        "Rapuh & kering",
        "Kaku & berdebu",
    )

    val conditionOptions = listOf(
        "Segar & sehat",
        "Sedikit menguning",
        "Banyak bercak gelap",
        "Kering & gosong",
    )
}

class ObservationStorage(private val context: Context) {

    private val recordsFile: File
        get() = File(context.filesDir, "bryocatat_observations.json")

    private val photosDir: File
        get() = File(context.filesDir, "observation_photos").apply { mkdirs() }

    suspend fun loadRecords(): List<ObservationRecord> = withContext(Dispatchers.IO) {
        if (!recordsFile.exists()) return@withContext emptyList()
        runCatching {
            val raw = recordsFile.readText()
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val sev = when (obj.optString("severity", "CLEAN").uppercase()) {
                        "POLLUTED" -> ZoneSeverity.POLLUTED
                        "WARNING" -> ZoneSeverity.WARNING
                        else -> ZoneSeverity.CLEAN
                    }
                    add(
                        ObservationRecord(
                            id = obj.optString("id"),
                            location = obj.optString("location"),
                            timestampMillis = obj.optLong("timestampMillis"),
                            formattedTime = obj.optString("formattedTime"),
                            speciesName = obj.optString("speciesName"),
                            color = obj.optString("color"),
                            form = obj.optString("form"),
                            size = obj.optString("size"),
                            texture = obj.optString("texture"),
                            condition = obj.optString("condition"),
                            notes = obj.optString("notes"),
                            chlorosisPercent = obj.optInt("chlorosisPercent"),
                            necrosisPercent = obj.optInt("necrosisPercent"),
                            pollutionScore = obj.optInt("pollutionScore"),
                            zoneLabel = obj.optString("zoneLabel"),
                            severity = sev,
                            visualSummary = obj.optString("visualSummary"),
                            recommendation = obj.optString("recommendation"),
                            photoPath = obj.optString("photoPath").takeIf { it.isNotBlank() },
                        )
                    )
                }
            }.sortedByDescending { it.timestampMillis }
        }.getOrElse { emptyList() }
    }

    suspend fun saveBitmap(recordId: String, bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = File(photosDir, "obs_$recordId.jpg")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            }
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun saveAllRecords(records: List<ObservationRecord>) = withContext(Dispatchers.IO) {
        runCatching {
            val array = JSONArray()
            records.forEach { r ->
                array.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("location", r.location)
                        put("timestampMillis", r.timestampMillis)
                        put("formattedTime", r.formattedTime)
                        put("speciesName", r.speciesName)
                        put("color", r.color)
                        put("form", r.form)
                        put("size", r.size)
                        put("texture", r.texture)
                        put("condition", r.condition)
                        put("notes", r.notes)
                        put("chlorosisPercent", r.chlorosisPercent)
                        put("necrosisPercent", r.necrosisPercent)
                        put("pollutionScore", r.pollutionScore)
                        put("zoneLabel", r.zoneLabel)
                        put("severity", r.severity.name)
                        put("visualSummary", r.visualSummary)
                        put("recommendation", r.recommendation)
                        put("photoPath", r.photoPath.orEmpty())
                    }
                )
            }
            recordsFile.writeText(array.toString())
        }
    }

    suspend fun deletePhoto(photoPath: String?) = withContext(Dispatchers.IO) {
        if (!photoPath.isNullOrBlank()) {
            runCatching { File(photoPath).delete() }
        }
    }

    suspend fun loadSavedBitmap(photoPath: String): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(photoPath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        }.getOrNull()
    }
}
