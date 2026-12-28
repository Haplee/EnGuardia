package com.example.forensics

internal data class ConfusableInfo(
    val latin: String,
    val script: String
)

internal object ConfusablesMap {

    // Cyrillic lookalikes (lowercase + uppercase)
    private val cyrillicMap: Map<Int, String> = mapOf(
        0x0430 to "a", // а
        0x0435 to "e", // е
        0x043E to "o", // о
        0x0440 to "p", // р
        0x0441 to "c", // с
        0x0443 to "y", // у
        0x0445 to "x", // х
        0x0456 to "i", // і
        0x0458 to "j", // ј
        0x0455 to "s", // ѕ
        0x0501 to "d", // ԁ
        0x04BB to "h", // һ
        0x051D to "w", // ԝ
        0x04CF to "l", // ӏ
        0x043A to "k", // к
        0x043C to "m", // м
        0x043D to "h", // н
        0x0442 to "t", // т
        0x0432 to "b", // в
        0x0454 to "e", // є
        0x0457 to "i", // ї
        0x0491 to "r", // ґ
        0x04AF to "y", // ү
        0x04B1 to "y", // ұ
        0x04E9 to "o", // ө
        0x04D9 to "a", // ә
        // Uppercase
        0x0410 to "A", // А
        0x0412 to "B", // В
        0x0415 to "E", // Е
        0x0417 to "3", // З
        0x041A to "K", // К
        0x041C to "M", // М
        0x041D to "H", // Н
        0x041E to "O", // О
        0x0420 to "P", // Р
        0x0421 to "C", // С
        0x0422 to "T", // Т
        0x0423 to "Y", // У
        0x0425 to "X", // Х
        0x0406 to "I", // І
        0x0408 to "J", // Ј
        0x0405 to "S", // Ѕ
        0x04C0 to "I", // Ӏ
        0x0510 to "E", // Ԑ
        0x051A to "Q", // Ԛ
        0x051C to "W", // Ԝ
        0x04AE to "Y"  // Ү
    )

    // Greek lookalikes
    private val greekMap: Map<Int, String> = mapOf(
        0x03B1 to "a", // α
        0x03B2 to "b", // β
        0x03B5 to "e", // ε
        0x03B7 to "n", // η
        0x03B9 to "i", // ι
        0x03BA to "k", // κ
        0x03BD to "v", // ν
        0x03BF to "o", // ο
        0x03C1 to "p", // ρ
        0x03C4 to "t", // τ
        0x03C5 to "u", // υ
        0x03C7 to "x", // χ
        0x03F2 to "c", // ϲ
        0x03F3 to "j", // ϳ
        // Uppercase
        0x0391 to "A", // Α
        0x0392 to "B", // Β
        0x0395 to "E", // Ε
        0x0396 to "Z", // Ζ
        0x0397 to "H", // Η
        0x0399 to "I", // Ι
        0x039A to "K", // Κ
        0x039C to "M", // Μ
        0x039D to "N", // Ν
        0x039F to "O", // Ο
        0x03A1 to "P", // Ρ
        0x03A4 to "T", // Τ
        0x03A5 to "Y", // Υ
        0x03A7 to "X", // Χ
        0x03F9 to "C"  // Ϲ
    )

    // Armenian lookalikes
    private val armenianMap: Map<Int, String> = mapOf(
        0x0561 to "w", // ա
        0x0563 to "q", // գ
        0x0566 to "q", // զ
        0x0570 to "h", // հ
        0x0578 to "n", // ո
        0x057A to "u", // պ
        0x057D to "u", // ս
        0x0581 to "g", // ց
        0x0584 to "q", // ք
        0x0585 to "o", // օ
        0x0540 to "Z", // Հ
        0x0548 to "N", // Ո
        0x054D to "U", // Ս
        0x0555 to "O", // Օ
        0x054F to "S"  // Տ
    )

    // Cherokee lookalikes
    private val cherokeeMap: Map<Int, String> = mapOf(
        0x13AA to "A", // Ꭺ
        0x13F4 to "B", // Ᏼ
        0x13DF to "C", // Ꮯ
        0x13A0 to "D", // Ꭰ
        0x13AC to "E", // Ꭼ
        0x13C0 to "G", // Ꮐ
        0x13BB to "H", // Ꮋ
        0x13AB to "J", // Ꭻ
        0x13E6 to "K", // Ꮶ
        0x13DE to "L", // Ꮮ
        0x13B9 to "M", // Ꮉ
        0x13A3 to "O", // Ꭳ
        0x13E2 to "P", // Ꮲ
        0x13C6 to "Q", // Ꮖ
        0x13A1 to "R", // Ꭱ
        0x13DA to "S", // Ꮪ
        0x13A2 to "T", // Ꭲ
        0x13A4 to "U", // Ꭴ
        0x13D9 to "V", // Ꮩ
        0x13B3 to "W", // Ꮃ
        0x13A9 to "Y", // Ꭹ
        0x13C3 to "Z", // Ꮓ
        0x13A5 to "i", // Ꭵ
        0x13CF to "b", // Ꮟ
        0x13F7 to "y"  // ᏷
    )

    // Runic lookalikes
    private val runicMap: Map<Int, String> = mapOf(
        0x16A0 to "F", // ᚠ
        0x16A2 to "U", // ᚢ
        0x16B1 to "R", // ᚱ
        0x16B2 to "K", // ᚲ
        0x16B3 to "C", // ᚳ
        0x16BA to "H", // ᚺ
        0x16C1 to "I", // ᛁ
        0x16CB to "S", // ᛋ
        0x16CA to "S", // ᛊ
        0x16CF to "T", // ᛏ
        0x16D2 to "B", // ᛒ
        0x16D6 to "M", // ᛖ
        0x16DA to "L", // ᛚ
        0x16DE to "D", // ᛞ
        0x16DF to "O"  // ᛟ
    )

    // IPA / Latin Extended lookalikes sometimes abused as confusables
    private val extraLookalikeMap: Map<Int, ConfusableInfo> = mapOf(
        0x0261 to ConfusableInfo("g", "Fonético/IPA"), // ɡ
        0x0131 to ConfusableInfo("i", "Latín sin punto"), // ı
        // BMP exceptions for Mathematical Alphanumeric Symbols
        0x2102 to ConfusableInfo("C", "Matemático"),
        0x210B to ConfusableInfo("H", "Matemático"),
        0x210C to ConfusableInfo("H", "Matemático"),
        0x210D to ConfusableInfo("H", "Matemático"),
        0x210E to ConfusableInfo("h", "Matemático"),
        0x210F to ConfusableInfo("h", "Matemático"),
        0x2110 to ConfusableInfo("I", "Matemático"),
        0x2111 to ConfusableInfo("I", "Matemático"),
        0x2112 to ConfusableInfo("L", "Matemático"),
        0x2113 to ConfusableInfo("l", "Matemático"),
        0x2115 to ConfusableInfo("N", "Matemático"),
        0x2119 to ConfusableInfo("P", "Matemático"),
        0x211A to ConfusableInfo("Q", "Matemático"),
        0x211B to ConfusableInfo("R", "Matemático"),
        0x211C to ConfusableInfo("R", "Matemático"),
        0x211D to ConfusableInfo("R", "Matemático"),
        0x2124 to ConfusableInfo("Z", "Matemático"),
        0x2128 to ConfusableInfo("Z", "Matemático"),
        0x212C to ConfusableInfo("B", "Matemático"),
        0x212D to ConfusableInfo("C", "Matemático"),
        0x212F to ConfusableInfo("e", "Matemático"),
        0x2130 to ConfusableInfo("E", "Matemático"),
        0x2131 to ConfusableInfo("F", "Matemático"),
        0x2133 to ConfusableInfo("M", "Matemático"),
        0x2134 to ConfusableInfo("o", "Matemático")
    )

    fun lookup(cp: Int): ConfusableInfo? {
        cyrillicMap[cp]?.let { return ConfusableInfo(it, "Cirílico") }
        greekMap[cp]?.let { return ConfusableInfo(it, "Griego") }
        armenianMap[cp]?.let { return ConfusableInfo(it, "Armenio") }
        cherokeeMap[cp]?.let { return ConfusableInfo(it, "Cherokee") }
        runicMap[cp]?.let { return ConfusableInfo(it, "Rúnico") }
        extraLookalikeMap[cp]?.let { return it }

        // Fullwidth ASCII (U+FF01..U+FF5E)
        if (cp in 0xFF01..0xFF5E) {
            val ascii = (cp - 0xFEE0).toChar().toString()
            return ConfusableInfo(ascii, "Fullwidth")
        }

        // Mathematical Alphanumeric Symbols (U+1D400..U+1D7FF)
        mapMathAlphanumeric(cp)?.let {
            return ConfusableInfo(it, "Matemático")
        }

        return null
    }

    /**
     * Detects script name even if the character isn't in the lookalike map,
     * so non-mapped Cyrillic/Greek/Armenian/Cherokee/Runic letters in mixed tokens are still flagged.
     */
    fun detectNonLatinSuspiciousScript(cp: Int): String? {
        return when (cp) {
            in 0x0400..0x04FF, in 0x0500..0x052F -> "Cirílico"
            in 0x0370..0x03FF -> "Griego"
            in 0x0530..0x058F -> "Armenio"
            in 0x13A0..0x13FF -> "Cherokee"
            in 0x16A0..0x16FF -> "Rúnico"
            in 0xFF00..0xFFEF -> "Fullwidth"
            in 0x1D400..0x1D7FF -> "Matemático"
            else -> null
        }
    }

    fun isStandardLatinLetter(cp: Int): Boolean {
        if (cp in 'A'.code..'Z'.code || cp in 'a'.code..'z'.code) return true
        // Latin-1 Supplement letters (Spanish/French/German: áéíóúüñçäöüßàèìòùâêîôû etc.)
        if (cp in 0x00C0..0x00D6 || cp in 0x00D8..0x00F6 || cp in 0x00F8..0x00FF) return true
        return false
    }

    private fun mapMathAlphanumeric(cp: Int): String? {
        // Letters: 13 styles x 52 letters (A-Z, a-z) from U+1D400..U+1D6A3
        if (cp in 0x1D400..0x1D6A3) {
            val offset = (cp - 0x1D400) % 52
            val ascii = if (offset < 26) ('A'.code + offset) else ('a'.code + (offset - 26))
            return ascii.toChar().toString()
        }
        // Dotless mathematical i/j: U+1D6A4, U+1D6A5
        if (cp == 0x1D6A4) return "i"
        if (cp == 0x1D6A5) return "j"

        // Digits: 5 styles x 10 digits from U+1D7CE..U+1D7FF
        if (cp in 0x1D7CE..0x1D7FF) {
            val offset = (cp - 0x1D7CE) % 10
            return ('0'.code + offset).toChar().toString()
        }
        return null
    }
}
