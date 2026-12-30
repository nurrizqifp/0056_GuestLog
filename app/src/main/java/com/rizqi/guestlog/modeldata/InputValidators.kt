package com.rizqi.guestlog.modeldata

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

object InputValidators {
    private val containsDigitRegex = Regex("""\d""")
    private val letterRegex = Regex("""[A-Za-zÀ-ÿ]""")
    private val asciiLetterRegex = Regex("""[a-zA-Z]""")
    private val personNameAllowedRegex = Regex("""^[A-Za-zÀ-ÿ][A-Za-zÀ-ÿ '.,&-]*[A-Za-zÀ-ÿ.]$""")
    private val personRepeatedPunctRegex = Regex("""([.,'&-])\1|(?!\.,)[.,'&-]{2}""")
    private val structuredTitleAllowedRegex = Regex("""^[A-Za-zÀ-ÿ0-9][A-Za-zÀ-ÿ0-9 .,'&/():#-]*$""")
    private val addressAllowedRegex = Regex("""^[A-Za-zÀ-ÿ0-9][A-Za-zÀ-ÿ0-9 .,'&/():#\r\n-]*$""")
    private val whitespaceRegex = Regex("""\s""")
    private val controlTabNewlineRegex = Regex("""[\t\r\n]""")
    private val multiSpaceRegex = Regex(""" +""")
    private val kecPrefixRegex = Regex("""^Kec\.\s+""", RegexOption.IGNORE_CASE)
    private val emailRegex = Regex(
        """^[a-zA-Z0-9](?:[a-zA-Z0-9._%+-]{0,62}[a-zA-Z0-9])?@(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\.)+[a-zA-Z]{2,}$"""
    )
    private val strictIsoDateFormatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
        .withResolverStyle(ResolverStyle.STRICT)
    private val strictTimeFormatter = DateTimeFormatter.ofPattern("HH:mm[:ss]")
        .withResolverStyle(ResolverStyle.STRICT)

    fun normalizeSpaces(value: String): String =
        value.trim().replace(multiSpaceRegex, " ")

    fun hasMinLetters(value: String, min: Int = 2): Boolean {
        return letterRegex.findAll(value).count() >= min
    }

    private fun countLetters(value: String): Int = letterRegex.findAll(value).count()
    private fun countDigits(value: String): Int = containsDigitRegex.findAll(value).count()

    fun validatePersonName(
        value: String,
        minLen: Int,
        maxLen: Int,
        label: String
    ): String? {
        val trimmed = normalizeSpaces(value)
        return when {
            trimmed.isEmpty() -> "$label wajib diisi"
            containsDigitRegex.containsMatchIn(trimmed) -> "$label tidak boleh mengandung angka"
            trimmed.length < minLen -> "$label minimal $minLen karakter"
            trimmed.length > maxLen -> "$label maksimal $maxLen karakter"
            !hasMinLetters(trimmed, 2) -> "$label harus mengandung minimal 2 huruf"
            !personNameAllowedRegex.matches(trimmed) ||
                personRepeatedPunctRegex.containsMatchIn(trimmed) ||
                controlTabNewlineRegex.containsMatchIn(trimmed) -> {
                "$label hanya boleh berisi huruf dan tanda baca nama yang wajar"
            }
            else -> null
        }
    }

    fun validateEmail(value: String): String? {
        val trimmed = value.trim().lowercase()
        if (trimmed.isEmpty()) return "Email wajib diisi"
        if (trimmed.length > 100) return "Email maksimal 100 karakter"
        if (trimmed.contains("..") || !emailRegex.matches(trimmed)) {
            return "Format email tidak valid"
        }
        val localPart = trimmed.substringBefore('@')
        val domain = trimmed.substringAfter('@')
        if (!asciiLetterRegex.containsMatchIn(localPart)) {
            return "Bagian nama email (sebelum @) harus mengandung huruf"
        }
        val lastDotIdx = domain.lastIndexOf('.')
        val domainBody = if (lastDotIdx >= 0) domain.substring(0, lastDotIdx) else domain
        if (!asciiLetterRegex.containsMatchIn(domainBody)) {
            return "Domain email harus mengandung huruf"
        }
        return null
    }

    fun validatePassword(
        value: String,
        minLen: Int = 8,
        maxLen: Int = 72
    ): String? {
        return when {
            value.isEmpty() -> "Kata sandi wajib diisi"
            value.length < minLen -> "Kata sandi minimal $minLen karakter"
            value.length > maxLen -> "Kata sandi maksimal $maxLen karakter"
            whitespaceRegex.containsMatchIn(value) -> "Kata sandi tidak boleh mengandung spasi"
            else -> null
        }
    }

    fun validateLoginPassword(value: String): String? {
        return if (value.trim().isEmpty()) "Kata sandi wajib diisi" else null
    }

    fun validateStructuredTitle(
        value: String,
        minLen: Int,
        maxLen: Int,
        label: String,
        requireLettersGteDigits: Boolean = true
    ): String? {
        val trimmed = normalizeSpaces(value)
        return when {
            trimmed.isEmpty() -> "$label wajib diisi"
            trimmed.contains('<') || trimmed.contains('>') -> "$label tidak boleh mengandung karakter < atau >"
            trimmed.length < minLen -> "$label minimal $minLen karakter"
            trimmed.length > maxLen -> "$label maksimal $maxLen karakter"
            !structuredTitleAllowedRegex.matches(trimmed) -> "$label mengandung karakter yang tidak valid"
            !hasMinLetters(trimmed, 2) -> "$label harus mengandung minimal 2 huruf"
            requireLettersGteDigits && countLetters(trimmed) < countDigits(trimmed) -> {
                "$label tidak boleh didominasi angka"
            }
            else -> null
        }
    }

    fun isStructuredIndonesianAddress(value: String): Boolean {
        val parts = value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size < 4) return false
        val provincePart = parts.last()
        val regencyPart = parts[parts.size - 2]
        val districtRaw = parts[parts.size - 3]
        if (!kecPrefixRegex.containsMatchIn(districtRaw)) return false
        val districtPart = districtRaw.replace(kecPrefixRegex, "").trim()
        val villagePart = parts.dropLast(3).joinToString(", ").trim()
        return hasMinLetters(villagePart, 2) &&
            hasMinLetters(districtPart, 2) &&
            hasMinLetters(regencyPart, 2) &&
            hasMinLetters(provincePart, 2)
    }

    fun validateAddress(value: String, maxLen: Int, required: Boolean = true): String? {
        val trimmed = normalizeSpaces(value)
        if (trimmed.isEmpty()) {
            return if (required) "Alamat wajib dipilih hingga Kelurahan / Desa" else null
        }
        return when {
            trimmed.contains('<') || trimmed.contains('>') -> "Alamat tidak boleh mengandung karakter < atau >"
            trimmed.length > maxLen -> "Alamat maksimal $maxLen karakter"
            !addressAllowedRegex.matches(trimmed) -> "Alamat mengandung karakter yang tidak valid"
            !hasMinLetters(trimmed, 2) -> "Alamat harus mengandung minimal 2 huruf"
            !isStructuredIndonesianAddress(trimmed) -> {
                "Alamat harus berformat wilayah resmi (Kelurahan/Desa, Kec. Kecamatan, Kabupaten/Kota, Provinsi)"
            }
            else -> null
        }
    }

    fun validateMeaningfulText(
        value: String,
        minLen: Int,
        maxLen: Int,
        required: Boolean,
        label: String,
        minLetters: Int = 2
    ): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) {
            return if (required) "$label wajib diisi" else null
        }
        if (trimmed.contains('<') || trimmed.contains('>')) {
            return "$label tidak boleh mengandung karakter < atau >"
        }
        if (trimmed.length < minLen) return "$label minimal $minLen karakter"
        if (trimmed.length > maxLen) return "$label maksimal $maxLen karakter"
        if (!hasMinLetters(trimmed, minLetters)) {
            return "$label harus mengandung minimal $minLetters huruf"
        }
        return null
    }

    fun validateIsoDate(value: String, allowPast: Boolean): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return "Tanggal wajib diisi"
        val parsed = runCatching {
            LocalDate.parse(trimmed, strictIsoDateFormatter)
        }.getOrNull() ?: return "Tanggal tidak valid (gunakan format YYYY-MM-DD)"
        if (!allowPast && parsed.isBefore(LocalDate.now())) {
            return "Tanggal tidak boleh sebelum hari ini"
        }
        return null
    }

    fun validateTime24h(
        value: String,
        eventDateIso: String? = null,
        allowPastTime: Boolean = true
    ): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return "Waktu wajib diisi"
        val parsed = runCatching {
            LocalTime.parse(trimmed, strictTimeFormatter)
        }.getOrNull() ?: return "Waktu tidak valid (gunakan format HH:mm 24 jam)"
        if (!allowPastTime && eventDateIso == LocalDate.now().toString() && parsed.isBefore(LocalTime.now())) {
            return "Waktu acara untuk hari ini tidak boleh sudah lewat"
        }
        return null
    }

    fun sanitizeConfirmationCode(value: String): String {
        return value.uppercase().filter { it.isLetterOrDigit() }.take(8)
    }
}
