package com.example.forensics

import java.text.Normalizer
import kotlin.math.min

/**
 * Pure Kotlin 6-layer offline forensic scam & obfuscation analyzer.
 *
 * Execution order:
 * - Layers 1–4 inspect raw Unicode codePoints directly (preserving surrogate pairs, invisible tags,
 *   BiDi controls, and non-Latin scripts before any normalization).
 * - Skeleton reconstruction removes invisibles/tags/BiDi controls and converts confusables to Latin.
 * - Layer 5 inspects raw and cleaned URLs/domains (punycode, non-ASCII hosts, IPs, shorteners, TLDs).
 * - Layer 6 runs Spanish 2026 smishing heuristics exclusively on the cleaned skeleton text.
 */
object ScamDetector {

    private val invisibleCodePoints = setOf(
        0x200B, // ZWSP
        0x200C, // ZWNJ
        0x200D, // ZWJ
        0x200E, // LRM
        0x200F, // RLM
        0x00AD, // Soft Hyphen
        0xFEFF  // BOM / ZWNBSP
    )

    private val anomalousSpaceCodePoints = setOf(
        0x00A0, // NBSP
        0x202F, // Narrow NBSP
        0x3000  // Ideographic Space
    )

    private val shortenerDomains = setOf(
        "bit.ly", "tinyurl.com", "t.co", "cutt.ly", "rb.gy",
        "is.gd", "shorturl.at", "ow.ly", "goo.gl", "rebrand.ly", "t.ly"
    )

    private val riskyTlds = setOf(
        "xyz", "top", "vip", "click", "info", "support",
        "cam", "loan", "rest", "shop", "icu", "cfd", "sbs"
    )

    private data class CodePointNode(
        val cp: Int,
        val utf16Start: Int,
        val utf16End: Int
    )

    fun analyze(rawText: String): ScanAnalysisResult {
        val nodes = extractCodePoints(rawText)
        val findings = mutableListOf<LayerFinding>()
        val anomalies = mutableListOf<CharacterAnomaly>()
        val highlightSpans = mutableListOf<HighlightSpan>()

        val smuggledDecoded = StringBuilder()
        var tagCount = 0
        var invisibleCount = 0
        var anomalousSpaceCount = 0
        var bidiCount = 0
        var hasRlo = false

        val skeletonBuilder = StringBuilder()

        // Pass 1 (Layers 1–4): Analyze raw codePoints and build clean skeleton
        for (index in nodes.indices) {
            val node = nodes[index]
            val cp = node.cp
            val prevCp = if (index > 0) nodes[index - 1].cp else -1

            // Layer 1: ASCII Smuggling (Unicode Tags U+E0000..U+E007F)
            if (cp in 0xE0000..0xE007F) {
                tagCount++
                val mappedAscii = cp - 0xE0000
                if (mappedAscii in 0x20..0x7E) {
                    smuggledDecoded.append(mappedAscii.toChar())
                }
                val hex = formatCodePoint(cp)
                anomalies += CharacterAnomaly(
                    id = "tag_${node.utf16Start}",
                    displayToken = "[Tag]",
                    codePointHex = hex,
                    scriptOrCategory = "Etiqueta Unicode",
                    kind = AnomalyKind.UNICODE_TAG,
                    mappedToLatin = if (mappedAscii in 0x20..0x7E) mappedAscii.toChar().toString() else null,
                    descriptionEs = "Carácter invisible del bloque Tags ($hex) usado en ataques ASCII Smuggling.",
                    utf16Start = node.utf16Start,
                    utf16End = node.utf16End
                )
                highlightSpans += HighlightSpan(node.utf16Start, node.utf16End, AnomalyKind.UNICODE_TAG, hex)
                continue
            }

            // Layer 3: BiDi Spoofing (U+202A..U+202E, U+2066..U+2069)
            if (cp in 0x202A..0x202E || cp in 0x2066..0x2069) {
                bidiCount++
                if (cp == 0x202E) hasRlo = true
                val hex = formatCodePoint(cp)
                val label = if (cp == 0x202E) "RLO" else "BiDi"
                anomalies += CharacterAnomaly(
                    id = "bidi_${node.utf16Start}",
                    displayToken = "[$label]",
                    codePointHex = hex,
                    scriptOrCategory = "Control BiDi",
                    kind = AnomalyKind.BIDI_CONTROL,
                    mappedToLatin = null,
                    descriptionEs = "Control bidireccional ($hex) capaz de invertir el orden visual de un enlace o archivo (Trojan Source).",
                    utf16Start = node.utf16Start,
                    utf16End = node.utf16End
                )
                highlightSpans += HighlightSpan(node.utf16Start, node.utf16End, AnomalyKind.BIDI_CONTROL, hex)
                continue
            }

            // Layer 2a: Invisible & control characters
            val isVariationSelector = cp in 0xFE00..0xFE0F
            val isLegitEmojiVariation = cp == 0xFE0F && isLikelyEmojiBase(prevCp)
            if (cp in invisibleCodePoints || cp in 0x2060..0x2064 || (isVariationSelector && !isLegitEmojiVariation)) {
                invisibleCount++
                val hex = formatCodePoint(cp)
                anomalies += CharacterAnomaly(
                    id = "inv_${node.utf16Start}",
                    displayToken = "[Invisible]",
                    codePointHex = hex,
                    scriptOrCategory = invisibleLabel(cp),
                    kind = AnomalyKind.INVISIBLE,
                    mappedToLatin = null,
                    descriptionEs = "Carácter invisible ($hex) insertado para romper filtros o camuflar palabras.",
                    utf16Start = node.utf16Start,
                    utf16End = node.utf16End
                )
                highlightSpans += HighlightSpan(node.utf16Start, node.utf16End, AnomalyKind.INVISIBLE, hex)
                continue
            }

            // Layer 2b: Anomalous spaces
            if (cp in anomalousSpaceCodePoints || cp in 0x2000..0x200A) {
                anomalousSpaceCount++
                val hex = formatCodePoint(cp)
                anomalies += CharacterAnomaly(
                    id = "spc_${node.utf16Start}",
                    displayToken = "[Espacio]",
                    codePointHex = hex,
                    scriptOrCategory = "Espacio anómalo",
                    kind = AnomalyKind.ANOMALOUS_SPACE,
                    mappedToLatin = " ",
                    descriptionEs = "Espacio Unicode no estándar ($hex) utilizado para engañar analizadores.",
                    utf16Start = node.utf16Start,
                    utf16End = node.utf16End
                )
                highlightSpans += HighlightSpan(node.utf16Start, node.utf16End, AnomalyKind.ANOMALOUS_SPACE, hex)
                skeletonBuilder.append(' ')
                continue
            }

            // Layer 4: Confusables & Homoglyphs
            val confusable = ConfusablesMap.lookup(cp)
            if (confusable != null) {
                val rawStr = String(Character.toChars(cp))
                val hex = formatCodePoint(cp)
                anomalies += CharacterAnomaly(
                    id = "hom_${node.utf16Start}",
                    displayToken = rawStr,
                    codePointHex = hex,
                    scriptOrCategory = confusable.script,
                    kind = AnomalyKind.HOMOGLYPH,
                    mappedToLatin = confusable.latin,
                    descriptionEs = "Carácter ${confusable.script} ($hex) que imita a '${confusable.latin}' latina.",
                    utf16Start = node.utf16Start,
                    utf16End = node.utf16End
                )
                highlightSpans += HighlightSpan(node.utf16Start, node.utf16End, AnomalyKind.HOMOGLYPH, "$hex (${confusable.script})")
                skeletonBuilder.append(confusable.latin)
                continue
            }

            val unmappedNonLatinScript = ConfusablesMap.detectNonLatinSuspiciousScript(cp)
            if (unmappedNonLatinScript != null) {
                val rawStr = String(Character.toChars(cp))
                val hex = formatCodePoint(cp)
                anomalies += CharacterAnomaly(
                    id = "scr_${node.utf16Start}",
                    displayToken = rawStr,
                    codePointHex = hex,
                    scriptOrCategory = unmappedNonLatinScript,
                    kind = AnomalyKind.HOMOGLYPH,
                    mappedToLatin = rawStr,
                    descriptionEs = "Carácter del alfabeto $unmappedNonLatinScript ($hex) sospechoso en texto español/latino.",
                    utf16Start = node.utf16Start,
                    utf16End = node.utf16End
                )
                highlightSpans += HighlightSpan(node.utf16Start, node.utf16End, AnomalyKind.HOMOGLYPH, "$hex ($unmappedNonLatinScript)")
                skeletonBuilder.append(rawStr)
                continue
            }

            // Normal character (Spanish, English, German, French, punctuation, emojis)
            skeletonBuilder.appendCodePoint(cp)
        }

        val skeletonText = skeletonBuilder.toString().replace(Regex(" {2,}"), " ").trim()

        // Layer 1 Finding
        if (tagCount > 0) {
            val decoded = smuggledDecoded.toString().trim()
            val detail = if (decoded.isNotEmpty()) {
                "Se detectaron $tagCount etiquetas invisibles Unicode (U+E0000–U+E007F) ocultando texto: \"$decoded\"."
            } else {
                "Se detectaron $tagCount caracteres invisibles del bloque Unicode Tags (U+E0000–U+E007F)."
            }
            findings += LayerFinding(
                layer = DetectionLayer.ASCII_SMUGGLING,
                titleEs = "Etiquetas invisibles Unicode Tags",
                detailEs = detail,
                points = 45,
                isCritical = true
            )
        }

        // Layer 2 Finding
        if (invisibleCount > 0 || anomalousSpaceCount > 0) {
            val pts = when {
                invisibleCount >= 3 -> 28
                invisibleCount > 0 -> 20
                else -> 12
            }
            val parts = mutableListOf<String>()
            if (invisibleCount > 0) parts += "$invisibleCount caracteres invisibles (ZWSP/ZWNJ/BOM)"
            if (anomalousSpaceCount > 0) parts += "$anomalousSpaceCount espacios anómalos"
            findings += LayerFinding(
                layer = DetectionLayer.INVISIBLES_CONTROL,
                titleEs = "Caracteres ocultos o espacios raros",
                detailEs = "El mensaje inserta ${parts.joinToString(" y ")} para evadir filtros automáticos.",
                points = pts,
                isCritical = invisibleCount > 0
            )
        }

        // Layer 3 Finding
        if (bidiCount > 0) {
            findings += LayerFinding(
                layer = DetectionLayer.BIDI_SPOOFING,
                titleEs = if (hasRlo) "Ataque BiDi (RLO U+202E)" else "Controles bidireccionales ocultos",
                detailEs = "Se detectaron $bidiCount controles de dirección de texto capaces de invertir visualmente un dominio o extensión.",
                points = 50,
                isCritical = true
            )
        }

        // Layer 4 Mixed-script token/URL check on raw text
        val mixedScriptTokens = detectMixedScriptTokens(rawText)
        val homoglyphCount = anomalies.count { it.kind == AnomalyKind.HOMOGLYPH }
        if (mixedScriptTokens.isNotEmpty()) {
            val scripts = anomalies.filter { it.kind == AnomalyKind.HOMOGLYPH }
                .map { it.scriptOrCategory }
                .distinct()
                .joinToString(", ")
            findings += LayerFinding(
                layer = DetectionLayer.HOMOGLYPHS_MIXED_SCRIPT,
                titleEs = "Mezcla de alfabetos en palabras o enlaces",
                detailEs = "Se mezclaron letras latinas con caracteres $scripts en: ${mixedScriptTokens.take(3).joinToString(", ")}.",
                points = 40,
                isCritical = true
            )
        } else if (homoglyphCount > 0) {
            val scripts = anomalies.filter { it.kind == AnomalyKind.HOMOGLYPH }
                .map { it.scriptOrCategory }
                .distinct()
                .joinToString(", ")
            findings += LayerFinding(
                layer = DetectionLayer.HOMOGLYPHS_MIXED_SCRIPT,
                titleEs = "Caracteres de otro alfabeto detectados",
                detailEs = "Se encontraron $homoglyphCount caracteres ($scripts) que suplantan letras latinas.",
                points = 28,
                isCritical = true
            )
        }

        // Pass 2 (Layer 5): URLs, Punycode, IPs, Shorteners, Risky TLDs
        val rawUrls = extractUrls(rawText)
        val skeletonUrls = extractUrls(skeletonText)
        val allUrls = (rawUrls + skeletonUrls).distinct()
        var urlPoints = 0
        val urlReasons = mutableListOf<String>()

        val hasPunycode = allUrls.any { it.contains("xn--", ignoreCase = true) } ||
            rawText.contains("xn--", ignoreCase = true)
        if (hasPunycode) {
            urlPoints += 35
            urlReasons += "dominio Punycode (xn--)"
        }

        val hasNonAsciiDomain = rawUrls.any { url ->
            val host = extractHost(url)
            host.codePoints().anyMatch { it > 0x7F }
        }
        if (hasNonAsciiDomain) {
            urlPoints += 30
            urlReasons += "dominio con caracteres no ASCII"
        }

        val hasIpUrl = allUrls.any { url ->
            val host = extractHost(url)
            Regex("""^\d{1,3}(\.\d{1,3}){3}$""").matches(host)
        }
        if (hasIpUrl) {
            urlPoints += 30
            urlReasons += "enlace directo a dirección IP"
        }

        val foundShorteners = skeletonUrls.mapNotNull { url ->
            val host = extractHost(url).lowercase().removePrefix("www.")
            shortenerDomains.firstOrNull { host == it || host.endsWith(".$it") }
        }.distinct()
        if (foundShorteners.isNotEmpty()) {
            urlPoints += 22
            urlReasons += "acortador (${foundShorteners.joinToString(", ")})"
        }

        val foundRiskyTlds = skeletonUrls.mapNotNull { url ->
            val host = extractHost(url).lowercase()
            val tld = host.substringAfterLast('.', "")
            if (tld in riskyTlds) ".$tld" else null
        }.distinct()
        if (foundRiskyTlds.isNotEmpty()) {
            urlPoints += 22
            urlReasons += "extensión de riesgo (${foundRiskyTlds.joinToString(", ")})"
        }

        if (urlPoints > 0) {
            findings += LayerFinding(
                layer = DetectionLayer.URLS_PUNYCODE,
                titleEs = "Enlace sospechoso detectado",
                detailEs = "El enlace incluye ${urlReasons.joinToString(", ")}.",
                points = min(urlPoints, 45),
                isCritical = hasPunycode || hasNonAsciiDomain || hasIpUrl
            )
        }

        // Pass 3 (Layer 6): Spanish 2026 Smishing Heuristics ONLY on cleaned skeletonText
        val smishingResult = analyzeSpanishSmishing(skeletonText, hasAnyUrl = allUrls.isNotEmpty())
        findings += smishingResult.findings

        val rawScore = findings.sumOf { it.points }
        val score = rawScore.coerceIn(0, 100)
        val riskLevel = when {
            score >= 60 -> RiskLevel.HIGH
            score >= 25 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        val groupedChips = buildGroupedChips(anomalies)
        val (headline, explanation, recommendation) = buildHumanSummary(
            riskLevel = riskLevel,
            findings = findings,
            anomalies = anomalies,
            brands = smishingResult.brands,
            hasMicroPayment = smishingResult.hasMicroPayment,
            hasHijoEnApuros = smishingResult.hasHijoEnApuros
        )

        return ScanAnalysisResult(
            rawText = rawText,
            skeletonText = skeletonText,
            score = score,
            riskLevel = riskLevel,
            headlineEs = headline,
            explanationEs = explanation,
            recommendationEs = recommendation,
            findings = findings,
            characterAnomalies = anomalies,
            groupedChips = groupedChips,
            highlightSpans = highlightSpans,
            detectedUrls = skeletonUrls.ifEmpty { rawUrls },
            smishingBrands = smishingResult.brands,
            invisibleCount = invisibleCount + tagCount,
            smuggledAsciiPreview = smuggledDecoded.toString().takeIf { it.isNotBlank() }
        )
    }

    private data class SmishingEvalResult(
        val findings: List<LayerFinding>,
        val brands: List<String>,
        val hasMicroPayment: Boolean,
        val hasHijoEnApuros: Boolean
    )

    private fun analyzeSpanishSmishing(skeletonText: String, hasAnyUrl: Boolean): SmishingEvalResult {
        val folded = foldAccents(skeletonText).lowercase()
        val findings = mutableListOf<LayerFinding>()

        val brandPatterns = listOf(
            "DGT" to listOf("dgt", "direccion general de trafico"),
            "Hacienda" to listOf("hacienda", "agencia tributaria", "aeat"),
            "Seguridad Social" to listOf("seguridad social", "tgss"),
            "Tarjeta Sanitaria" to listOf("tarjeta sanitaria"),
            "Correos" to listOf("correos"),
            "DHL" to listOf("dhl"),
            "SEUR" to listOf("seur"),
            "Bizum" to listOf("bizum"),
            "BBVA" to listOf("bbva"),
            "Santander" to listOf("santander"),
            "CaixaBank" to listOf("caixabank", "caixa"),
            "ING" to listOf("ing direct", "banca ing", "cuenta ing", "ing.es")
        )

        val matchedBrands = brandPatterns.filter { (_, keywords) ->
            keywords.any { kw -> containsWordOrPhrase(folded, kw) }
        }.map { it.first }

        val urgencyKeywords = listOf(
            "24 horas", "48 horas", "24h", "ultimo aviso", "cuenta bloqueada",
            "tarjeta suspendida", "acceso suspendido", "embargo", "multa pendiente",
            "evitar recargo", "urgente", "inmediato", "caduca hoy", "retencion"
        )
        val matchedUrgency = urgencyKeywords.filter { folded.contains(it) }

        val microPayRegex = Regex("""\b([0-4][.,]\d{2})\s*(?:€|eur|euros)?\b""")
        val hasMicroAmount = microPayRegex.containsMatchIn(folded)
        val microKeywords = listOf("aduanas", "tasa de envio", "tasa aduanera", "desbloqueo", "gastos de entrega", "importe pendiente")
        val hasMicroContext = hasMicroAmount || microKeywords.any { folded.contains(it) }

        val otpKeywords = listOf("otp", "codigo de verificacion", "codigo sms", "clave de seguridad", "clave sms", "pin bancario", "confirmar identidad")
        val matchedOtp = otpKeywords.filter { folded.contains(it) }

        val hijoKeywords = listOf(
            "hola mama", "hola papa", "se me ha roto el movil",
            "movil nuevo", "nuevo numero", "numero temporal",
            "no me funciona whatsapp", "hazme un bizum", "transferencia urgente"
        )
        val matchedHijo = hijoKeywords.filter { folded.contains(it) }

        var smishingPoints = 0
        val notes = mutableListOf<String>()

        if (matchedBrands.isNotEmpty()) {
            smishingPoints += if (hasAnyUrl || matchedUrgency.isNotEmpty() || hasMicroContext) 24 else 14
            notes += "menciona entidades habituales en estafas (${matchedBrands.joinToString(", ")})"
        }
        if (matchedUrgency.isNotEmpty()) {
            smishingPoints += 18
            notes += "usa presión de urgencia (${matchedUrgency.take(2).joinToString(", ")})"
        }
        if (hasMicroContext) {
            smishingPoints += 22
            notes += "solicita un micro-pago o tasa de aduanas"
        }
        if (matchedOtp.isNotEmpty()) {
            smishingPoints += 20
            notes += "pide códigos OTP o claves privadas"
        }
        if (matchedHijo.isNotEmpty()) {
            smishingPoints += 36
            notes += "coincide con el patrón 'hijo en apuros' desde número nuevo"
        }

        if (smishingPoints > 0) {
            findings += LayerFinding(
                layer = DetectionLayer.SMISHING_HEURISTICS,
                titleEs = "Patrón de estafa SMS/WhatsApp",
                detailEs = "El texto limpio ${notes.joinToString("; ")}.",
                points = min(smishingPoints, 55),
                isCritical = matchedHijo.isNotEmpty() || (matchedBrands.isNotEmpty() && (hasMicroContext || matchedUrgency.isNotEmpty()))
            )
        }

        return SmishingEvalResult(
            findings = findings,
            brands = matchedBrands,
            hasMicroPayment = hasMicroContext,
            hasHijoEnApuros = matchedHijo.isNotEmpty()
        )
    }

    private fun buildGroupedChips(anomalies: List<CharacterAnomaly>): List<CharacterAnomaly> {
        val result = mutableListOf<CharacterAnomaly>()
        val homoglyphs = anomalies.filter { it.kind == AnomalyKind.HOMOGLYPH }
            .groupBy { "${it.displayToken}|${it.codePointHex}|${it.scriptOrCategory}" }
        for ((_, group) in homoglyphs) {
            val first = group.first()
            result += first.copy(count = group.size)
        }

        val invisibles = anomalies.filter { it.kind == AnomalyKind.INVISIBLE || it.kind == AnomalyKind.UNICODE_TAG }
        if (invisibles.isNotEmpty()) {
            result += CharacterAnomaly(
                id = "chip_invisibles",
                displayToken = "Invisibles",
                codePointHex = "${invisibles.size}",
                scriptOrCategory = if (invisibles.any { it.kind == AnomalyKind.UNICODE_TAG }) "Tags/Ocultos" else "Ocultos",
                kind = AnomalyKind.INVISIBLE,
                mappedToLatin = null,
                descriptionEs = "Se detectaron ${invisibles.size} caracteres invisibles o etiquetas Unicode.",
                utf16Start = invisibles.first().utf16Start,
                utf16End = invisibles.first().utf16End,
                count = invisibles.size
            )
        }

        val bidis = anomalies.filter { it.kind == AnomalyKind.BIDI_CONTROL }
        if (bidis.isNotEmpty()) {
            val first = bidis.first()
            result += first.copy(
                displayToken = "BiDi",
                count = bidis.size,
                descriptionEs = "Controles direccionales BiDi (${bidis.size}) que alteran el orden de lectura."
            )
        }

        val spaces = anomalies.filter { it.kind == AnomalyKind.ANOMALOUS_SPACE }
        if (spaces.isNotEmpty()) {
            result += CharacterAnomaly(
                id = "chip_spaces",
                displayToken = "Espacios",
                codePointHex = "${spaces.size}",
                scriptOrCategory = "Anómalos",
                kind = AnomalyKind.ANOMALOUS_SPACE,
                mappedToLatin = " ",
                descriptionEs = "Se encontraron ${spaces.size} espacios Unicode no estándar.",
                utf16Start = spaces.first().utf16Start,
                utf16End = spaces.first().utf16End,
                count = spaces.size
            )
        }

        return result
    }

    private fun buildHumanSummary(
        riskLevel: RiskLevel,
        findings: List<LayerFinding>,
        anomalies: List<CharacterAnomaly>,
        brands: List<String>,
        hasMicroPayment: Boolean,
        hasHijoEnApuros: Boolean
    ): Triple<String, String, String> {
        val hasHomoglyphs = findings.any { it.layer == DetectionLayer.HOMOGLYPHS_MIXED_SCRIPT }
        val hasBidi = findings.any { it.layer == DetectionLayer.BIDI_SPOOFING }
        val hasTags = findings.any { it.layer == DetectionLayer.ASCII_SMUGGLING }
        val hasInvisibles = findings.any { it.layer == DetectionLayer.INVISIBLES_CONTROL }

        if (riskLevel == RiskLevel.LOW && findings.isEmpty()) {
            return Triple(
                "Sin trampas ni señales de estafa",
                "No hemos detectado letras camufladas, caracteres invisibles, enlaces trucados ni patrones habituales de fraude.",
                "Aun así, verifica siempre el remitente oficial antes de compartir datos personales."
            )
        }

        val headline = when {
            hasBidi -> "Alerta: Texto invertido con control BiDi"
            hasTags -> "Alerta: Mensaje con código oculto (Tags)"
            hasHomoglyphs -> "Alerta: Letras camufladas detectadas"
            hasHijoEnApuros -> "Alerta: Posible estafa 'Hijo en apuros'"
            hasInvisibles -> "Precaución: Caracteres invisibles ocultos"
            riskLevel == RiskLevel.HIGH -> "Alerta: Posible intento de estafa"
            riskLevel == RiskLevel.MEDIUM -> "Precaución: Señales sospechosas"
            else -> "Riesgo bajo con ligeras anomalías"
        }

        val brandText = if (brands.isNotEmpty()) "suplanta a ${brands.joinToString("/")}" else "presenta indicios de fraude"
        val trickParts = mutableListOf<String>()
        if (hasHomoglyphs) {
            val scripts = anomalies.filter { it.kind == AnomalyKind.HOMOGLYPH }
                .map { it.scriptOrCategory.lowercase() }.distinct().joinToString(" y ")
            trickParts += "letras falsas ($scripts)"
        }
        if (hasBidi) trickParts += "controles BiDi"
        if (hasTags) trickParts += "etiquetas invisibles"
        if (hasInvisibles) trickParts += "caracteres ocultos"
        if (hasMicroPayment) trickParts += "un micro-pago sospechoso"

        val explanation = if (trickParts.isNotEmpty()) {
            "Este mensaje $brandText usando ${trickParts.joinToString(", ")}."
        } else {
            findings.firstOrNull()?.detailEs
                ?: "Se detectaron elementos inusuales en la estructura del mensaje."
        }

        val recommendation = when (riskLevel) {
            RiskLevel.HIGH -> "Es muy probable que sea falso. Borra el mensaje sin pulsar ningún enlace ni realizar pagos."
            RiskLevel.MEDIUM -> "No pulses enlaces directos ni envíes códigos. Comprueba el aviso entrando tú mismo en la app o web oficial."
            RiskLevel.LOW -> "Parece seguro, aunque mantén precaución si te solicitan pagos o datos sensibles."
        }

        return Triple(headline, explanation, recommendation)
    }

    private fun detectMixedScriptTokens(rawText: String): List<String> {
        val tokens = rawText.split(Regex("""\s+""")).filter { it.isNotBlank() }
        val mixed = mutableListOf<String>()
        for (token in tokens) {
            var hasLatin = false
            var hasNonLatinSuspicious = false
            val cps = token.codePoints().toArray()
            for (cp in cps) {
                if (ConfusablesMap.isStandardLatinLetter(cp)) {
                    hasLatin = true
                } else if (ConfusablesMap.lookup(cp) != null || ConfusablesMap.detectNonLatinSuspiciousScript(cp) != null) {
                    hasNonLatinSuspicious = true
                }
            }
            if (hasLatin && hasNonLatinSuspicious) {
                mixed += token
            }
        }
        return mixed
    }

    private fun extractUrls(text: String): List<String> {
        val urlRegex = Regex("""(?i)\b(?:https?://|www\.)[^\s<>"{}|\\^`\[\]]+|(?:[a-z0-9\u00A1-\uFFFF-]+\.)+(?:[a-z]{2,12}|xn--[a-z0-9]+)(?:/[^\s<>"{}|\\^`\[\]]*)?""")
        return urlRegex.findAll(text)
            .map { it.value.trimEnd('.', ',', ';', ')', '!', '?') }
            .filter { candidate ->
                val host = extractHost(candidate)
                host.contains('.') && !Regex("""^\d+[.,]\d+$""").matches(candidate)
            }
            .distinct()
            .toList()
    }

    private fun extractHost(url: String): String {
        val noScheme = url.substringAfter("://", url)
        return noScheme.substringBefore('/').substringBefore('?').substringBefore('#').substringBefore(':')
    }

    private fun extractCodePoints(text: String): List<CodePointNode> {
        val list = mutableListOf<CodePointNode>()
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            list += CodePointNode(cp = cp, utf16Start = i, utf16End = i + charCount)
            i += charCount
        }
        return list
    }

    private fun isLikelyEmojiBase(cp: Int): Boolean {
        if (cp <= 0) return false
        return cp in 0x2600..0x27BF || cp in 0x1F000..0x1FAFF || cp in 0x2300..0x23FF
    }

    private fun invisibleLabel(cp: Int): String = when (cp) {
        0x200B -> "ZWSP"
        0x200C -> "ZWNJ"
        0x200D -> "ZWJ"
        0x00AD -> "Soft Hyphen"
        0xFEFF -> "BOM"
        in 0x200E..0x200F -> "Marca dirección"
        in 0x2060..0x2064 -> "Separador invisible"
        in 0xFE00..0xFE0F -> "Selector variación"
        else -> "Invisible"
    }

    private fun foldAccents(input: String): String {
        val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
        return normalized.replace(Regex("""\p{InCombiningDiacriticalMarks}+"""), "")
    }

    private fun containsWordOrPhrase(haystack: String, needle: String): Boolean {
        val escaped = Regex.escape(needle)
        return Regex("""(?<![a-z0-9])$escaped(?![a-z0-9])""").containsMatchIn(haystack)
    }

    private fun formatCodePoint(cp: Int): String = "U+" + cp.toString(16).uppercase().padStart(4, '0')

    val samplePresets: List<SampleMessagePreset> = listOf(
        SampleMessagePreset(
            id = "correos_cyrillic",
            chipLabel = "Correos 1,99€",
            descriptionEs = "Homoglifos cirílicos + micro-pago",
            text = "C\u043Erre\u043Es: Tu paquete est\u00E1 retenido en aduanas. Abona 1,99\u20AC en 24 horas para evitar devoluci\u00F3n: https://b\u0430nco-correos.xyz/pago\u200B\u200B"
        ),
        SampleMessagePreset(
            id = "dgt_multa",
            chipLabel = "DGT Multa",
            descriptionEs = "Suplantación DGT + acortador",
            text = "DGT \u00DAltimo aviso: Tienes una multa pendiente de pago. Evita embargo en 24 horas aqu\u00ED: https://bit.ly/dgt-sancion-es"
        ),
        SampleMessagePreset(
            id = "hijo_apuros",
            chipLabel = "Hijo en apuros",
            descriptionEs = "Ingeniería social WhatsApp",
            text = "Hola mam\u00E1, se me ha roto el m\u00F3vil y este es mi nuevo n\u00FAmero. Necesito una transferencia urgente por Bizum, no puedo llamar."
        ),
        SampleMessagePreset(
            id = "bidi_tags",
            chipLabel = "BiDi + Tags",
            descriptionEs = "RLO U+202E + ASCII Smuggling",
            text = "BBVA: Verifica tu cuenta en https://bbva-seguro.\u202Emoc.es/otp \uDB40\uDC41\uDB40\uDC49"
        ),
        SampleMessagePreset(
            id = "safe_msg",
            chipLabel = "Mensaje seguro",
            descriptionEs = "Texto normal en español",
            text = "Hola Luc\u00EDa, \u00BFquedamos ma\u00F1ana a las 18:30 en la plaza para tomar un caf\u00E9? \u2615"
        )
    )
}
