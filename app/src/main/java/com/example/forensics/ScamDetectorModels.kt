package com.example.forensics

enum class RiskLevel(val labelEs: String) {
    LOW("Riesgo Bajo"),
    MEDIUM("Riesgo Medio"),
    HIGH("Riesgo Alto")
}

enum class DetectionLayer(val number: Int, val labelEs: String) {
    ASCII_SMUGGLING(1, "Capa 1 · ASCII Smuggling"),
    INVISIBLES_CONTROL(2, "Capa 2 · Invisibles y Espacios"),
    BIDI_SPOOFING(3, "Capa 3 · BiDi Spoofing"),
    HOMOGLYPHS_MIXED_SCRIPT(4, "Capa 4 · Homoglifos y Scripts"),
    URLS_PUNYCODE(5, "Capa 5 · URLs y Acortadores"),
    SMISHING_HEURISTICS(6, "Capa 6 · Patrones Smishing ES")
}

enum class AnomalyKind(val badgePrefix: String) {
    UNICODE_TAG("Tag"),
    INVISIBLE("Invisible"),
    ANOMALOUS_SPACE("Espacio"),
    BIDI_CONTROL("BiDi"),
    HOMOGLYPH("Homoglifo")
}

data class CharacterAnomaly(
    val id: String,
    val displayToken: String,
    val codePointHex: String,
    val scriptOrCategory: String,
    val kind: AnomalyKind,
    val mappedToLatin: String?,
    val descriptionEs: String,
    val utf16Start: Int,
    val utf16End: Int,
    val count: Int = 1
)

data class HighlightSpan(
    val start: Int,
    val end: Int,
    val kind: AnomalyKind,
    val label: String
)

data class LayerFinding(
    val layer: DetectionLayer,
    val titleEs: String,
    val detailEs: String,
    val points: Int,
    val isCritical: Boolean
)

data class ScanAnalysisResult(
    val rawText: String,
    val skeletonText: String,
    val score: Int,
    val riskLevel: RiskLevel,
    val headlineEs: String,
    val explanationEs: String,
    val recommendationEs: String,
    val findings: List<LayerFinding>,
    val characterAnomalies: List<CharacterAnomaly>,
    val groupedChips: List<CharacterAnomaly>,
    val highlightSpans: List<HighlightSpan>,
    val detectedUrls: List<String>,
    val smishingBrands: List<String>,
    val invisibleCount: Int,
    val smuggledAsciiPreview: String?,
    val analyzedAtMillis: Long = System.currentTimeMillis()
)

data class SampleMessagePreset(
    val id: String,
    val chipLabel: String,
    val descriptionEs: String,
    val text: String
)
