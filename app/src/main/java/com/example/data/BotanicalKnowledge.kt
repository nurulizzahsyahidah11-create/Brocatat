package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class MorphologyTopic(
    val id: String,
    val category: String,
    val title: String,
    val latinOrTerm: String,
    val summary: String,
    val keyTraits: List<String>,
    val bryoPrompt: String,
)

@Immutable
data class StarterPrompt(
    val id: String,
    val shortLabel: String,
    val fullPrompt: String,
)

object BotanicalKnowledge {

    val starterPrompts: List<StarterPrompt> = listOf(
        StarterPrompt(
            id = "classes",
            shortLabel = "3 Kelas Bryophyta",
            fullPrompt = "Apa perbedaan utama antara lumut daun (Bryopsida), lumut hati (Marchantiopsida), dan lumut tanduk (Anthocerotopsida) dari segi morfologi dan sporofitnya?",
        ),
        StarterPrompt(
            id = "anatomy",
            shortLabel = "Morfologi Lumut",
            fullPrompt = "Jelaskan struktur dan fungsi bagian gametofit (rizoid, kauloid, filoid) serta sporofit (seta, kapsul, kaliptra, peristom) pada lumut daun.",
        ),
        StarterPrompt(
            id = "life_cycle",
            shortLabel = "Metagenesis Lumut",
            fullPrompt = "Bagaimana tahapan siklus hidup (metagenesis) tumbuhan lumut mulai dari spora, protonema, fase gametofit hingga terbentuknya sporofit?",
        ),
        StarterPrompt(
            id = "habitat_ecology",
            shortLabel = "Ekologi & Substrat",
            fullPrompt = "Apa perbedaan bentuk pertumbuhan lumut akrokarp dan pleurokarp, serta apa peran ekologis lumut dalam menjaga kelembapan tanah dan hutan?",
        ),
    )

    val morphologyTopics: List<MorphologyTopic> = listOf(
        MorphologyTopic(
            id = "gametofit_lumut",
            category = "Struktur Utama",
            title = "Fase Gametofit Dominan",
            latinOrTerm = "Rizoid • Kauloid • Filoid",
            summary = "Berbeda dari tumbuhan berpembuluh, fase hidup dominan Bryophyta adalah gametofit haploid (n) yang berfotosintesis dan menyerap air langsung lewat permukaan.",
            keyTraits = listOf(
                "Rizoid: benang penambat ke substrat (bukan akar sejati)",
                "Kauloid: sumbu menyerupai batang tanpa xilem-floem berlignin",
                "Filoid: helai mirip daun yang umumnya setebal satu lapis sel",
            ),
            bryoPrompt = "Jelaskan secara rinci anatomi gametofit lumut (rizoid, kauloid, filoid) serta perbedaan fungsi kosta dan sel lamina pada daun lumut.",
        ),
        MorphologyTopic(
            id = "sporofit_kapsul",
            category = "Reproduksi",
            title = "Sporofit & Mekanisme Spora",
            latinOrTerm = "Seta • Kapsul • Peristom",
            summary = "Sporofit diploid (2n) tumbuh menumpang pada gametofit betina untuk menghasilkan dan menyebarkan spora melalui kapsul (sporangium).",
            keyTraits = listOf(
                "Kaliptra: tudung pelindung kapsul muda",
                "Operkulum: tutup kapsul yang terlepas saat spora matang",
                "Gigi Peristom: struktur higroskopis pengatur pelepasan spora",
            ),
            bryoPrompt = "Bagaimana cara kerja gigi peristom dan operkulum pada kapsul lumut dalam menyebarkan spora berdasarkan perubahan kelembapan?",
        ),
        MorphologyTopic(
            id = "tiga_kelas_bryophyta",
            category = "Taksonomi",
            title = "Tiga Kelas Utama Bryophyta",
            latinOrTerm = "Bryopsida • Marchantiopsida • Anthocerotopsida",
            summary = "Kelompok lumut dibagi menjadi lumut daun berbatang semu, lumut hati bertalus atau berdaun pipih, dan lumut tanduk dengan sporofit memanjang.",
            keyTraits = listOf(
                "Bryopsida: simetri radial, protonema bercabang, ada peristom",
                "Marchantiopsida: talus dikotom, gemma cup, elatera di kapsul",
                "Anthocerotopsida: sporofit mirip tanduk, kloroplas tunggal besar",
            ),
            bryoPrompt = "Bandingkan ciri khas mikroskopis dan makroskopis antara Bryopsida, Marchantiopsida, dan Anthocerotopsida beserta contoh spesies di Indonesia.",
        ),
        MorphologyTopic(
            id = "ekologi_pertumbuhan_lumut",
            category = "Ekologi Lumut",
            title = "Pola Pertumbuhan & Substrat",
            latinOrTerm = "Akrokarp • Pleurokarp • Poikilohidrik",
            summary = "Lumut beradaptasi pada beragam substrat mulai dari kulit pohon, batuan, hingga tanah lembap dengan pola pertumbuhan tegak atau menjalar.",
            keyTraits = listOf(
                "Akrokarp: tumbuh tegak membentuk bantalan dengan sporofit di ujung",
                "Pleurokarp: tumbuh menjalar bercabang membentuk hamparan seperti karpet",
                "Poikilohidrik: mampu mengering saat kemarau lalu aktif kembali saat basah",
            ),
            bryoPrompt = "Jelaskan perbedaan lumut akrokarp dan pleurokarp serta bagaimana strategi fisiologis poikilohidrik membantu lumut bertahan di berbagai habitat.",
        ),
    )
}
