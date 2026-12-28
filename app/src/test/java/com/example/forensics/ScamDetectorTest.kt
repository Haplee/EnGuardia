package com.example.forensics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScamDetectorTest {

    @Test
    fun `layer 1 detects Unicode Tags surrogate pairs U+E0000-U+E007F and decodes hidden ASCII`() {
        // Encodes "HID" using Unicode Tags (U+E0048, U+E0049, U+E0044)
        val hiddenTags = String(intArrayOf(0xE0048, 0xE0049, 0xE0044), 0, 3)
        val input = "Aviso normal$hiddenTags para revisar"

        val result = ScamDetector.analyze(input)

        assertTrue(result.findings.any { it.layer == DetectionLayer.ASCII_SMUGGLING && it.points >= 45 })
        assertEquals("HID", result.smuggledAsciiPreview)
        assertEquals("Aviso normal para revisar", result.skeletonText)
        assertTrue(result.score >= 45)
    }

    @Test
    fun `layer 2 detects invisible characters and anomalous spaces while cleaning skeleton`() {
        val input = "b\u200Ba\u200Cn\u00ADc\uFEFFo\u00A0seguro"

        val result = ScamDetector.analyze(input)

        assertTrue(result.findings.any { it.layer == DetectionLayer.INVISIBLES_CONTROL })
        assertEquals(4, result.invisibleCount)
        assertEquals("banco seguro", result.skeletonText)
    }

    @Test
    fun `layer 3 detects BiDi RLO U+202E Trojan Source spoofing with critical penalty`() {
        val input = "Descarga factura_\u202Efdp.exe"

        val result = ScamDetector.analyze(input)

        val bidiFinding = result.findings.firstOrNull { it.layer == DetectionLayer.BIDI_SPOOFING }
        assertTrue(bidiFinding != null && bidiFinding.isCritical && bidiFinding.points >= 50)
        assertTrue(result.characterAnomalies.any { it.codePointHex == "U+202E" && it.kind == AnomalyKind.BIDI_CONTROL })
    }

    @Test
    fun `layer 4 detects mixed Latin and Cyrillic homoglyph in same word or domain and converts skeleton`() {
        val input = "Entra en https://b\u0430nco-c\u043Erreos.com ahora"

        val result = ScamDetector.analyze(input)

        val layer4 = result.findings.firstOrNull { it.layer == DetectionLayer.HOMOGLYPHS_MIXED_SCRIPT }
        assertTrue(layer4 != null && layer4.points >= 40)
        assertTrue(result.characterAnomalies.any { it.codePointHex == "U+0430" && it.scriptOrCategory == "Cirílico" })
        assertTrue(result.characterAnomalies.any { it.codePointHex == "U+043E" && it.scriptOrCategory == "Cirílico" })
        assertEquals("Entra en https://banco-correos.com ahora", result.skeletonText)
    }

    @Test
    fun `layer 4 detects mathematical alphanumeric surrogate pairs and fullwidth characters`() {
        // Mathematical bold 'b' (U+1D41B) + fullwidth 'a' (U+FF41) + "nco"
        val mathB = String(Character.toChars(0x1D41B))
        val fullA = "\uFF41"
        val input = "Tu ${mathB}${fullA}nco te avisa"

        val result = ScamDetector.analyze(input)

        assertTrue(result.findings.any { it.layer == DetectionLayer.HOMOGLYPHS_MIXED_SCRIPT })
        assertEquals("Tu banco te avisa", result.skeletonText)
    }

    @Test
    fun `layer 5 detects punycode, shorteners, direct IP, and risky TLDs`() {
        val input = "Revisa https://xn--correos-9za.xyz/pago o https://bit.ly/3xFake o http://45.12.88.10/login"

        val result = ScamDetector.analyze(input)

        val urlFinding = result.findings.firstOrNull { it.layer == DetectionLayer.URLS_PUNYCODE }
        assertTrue(urlFinding != null && urlFinding.isCritical)
        assertTrue(result.detectedUrls.size >= 3)
    }

    @Test
    fun `layer 6 detects Spanish smishing templates on cleaned skeleton even when heavily obfuscated`() {
        // Obfuscated "Correos" with Cyrillic 'o' + ZWSP + "aduanas 1,99€ 24 horas"
        val input = "C\u043E\u200Brre\u043Es: Tu env\u00EDo est\u00E1 retenido en aduanas. Paga 1,99\u20AC en 24 horas en https://correos-pago.xyz"

        val result = ScamDetector.analyze(input)

        assertEquals(RiskLevel.HIGH, result.riskLevel)
        assertTrue(result.score >= 80)
        assertTrue(result.smishingBrands.contains("Correos"))
        assertTrue(result.findings.any { it.layer == DetectionLayer.SMISHING_HEURISTICS })
        assertTrue(result.skeletonText.startsWith("Correos:"))
    }

    @Test
    fun `layer 6 detects DGT and Hijo en apuros templates`() {
        val dgt = ScamDetector.analyze("DGT Último aviso: multa pendiente, evita embargo en 24 horas en https://bit.ly/dgt")
        assertEquals(RiskLevel.HIGH, dgt.riskLevel)
        assertTrue(dgt.smishingBrands.contains("DGT"))

        val hijo = ScamDetector.analyze("Hola mamá, se me ha roto el móvil, este es mi nuevo número, hazme un bizum urgente")
        assertTrue(hijo.score >= 50)
        assertTrue(hijo.findings.any { it.layer == DetectionLayer.SMISHING_HEURISTICS })
    }

    @Test
    fun `legitimate Spanish, English, French, German messages with accents and emojis are rated LOW`() {
        val spanish = ScamDetector.analyze("¡Hola! ¿Cómo estás? El café cuesta 2,50€ en Madrid, nos vemos mañana por la tarde ☕")
        assertEquals(RiskLevel.LOW, spanish.riskLevel)
        assertTrue(spanish.score < 25)
        assertTrue(spanish.characterAnomalies.isEmpty())

        val multi = ScamDetector.analyze("Café crème à Paris, Straße in München & meeting at 5pm! ⚠️")
        assertEquals(RiskLevel.LOW, multi.riskLevel)
        assertFalse(multi.findings.any { it.isCritical })
    }
}
