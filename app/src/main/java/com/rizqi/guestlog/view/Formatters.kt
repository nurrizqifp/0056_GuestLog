package com.rizqi.guestlog.view

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val indonesianLocale = Locale.forLanguageTag("id-ID")
private val indonesianDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", indonesianLocale)
private val indonesianDateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", indonesianLocale)

fun formatStatusLabel(status: String): String = when (status.uppercase(Locale.ROOT)) {
    "MENUNGGU_AKTIVASI" -> "Menunggu Aktivasi"
    "AKTIF" -> "Aktif"
    "NONAKTIF" -> "Nonaktif"
    "ARSIP" -> "Arsip"
    "MENUNGGU" -> "Menunggu"
    "TERVERIFIKASI" -> "Terverifikasi"
    "DITOLAK" -> "Ditolak"
    "HADIR" -> "Hadir"
    "TIDAK_HADIR" -> "Tidak Hadir"
    "PANITIA" -> "Panitia"
    "MEMPELAI" -> "Mempelai"
    else -> status.replace('_', ' ').lowercase(indonesianLocale)
        .replaceFirstChar { it.titlecase(indonesianLocale) }
}

fun formatDateIndonesian(isoDate: String): String {
    return runCatching {
        LocalDate.parse(isoDate.trim().take(10)).format(indonesianDateFormatter)
    }.getOrDefault(isoDate)
}

fun formatIsoTimestamp(isoTimestamp: String?): String {
    if (isoTimestamp.isNullOrBlank()) return "-"
    return runCatching {
        Instant.parse(isoTimestamp.trim())
            .atZone(ZoneId.systemDefault())
            .format(indonesianDateTimeFormatter)
    }.getOrElse {
        isoTimestamp.take(16).replace('T', ' ')
    }
}

fun formatTimeShort(timeStr: String): String {
    val short = timeStr.trim().take(5)
    return if (short.isNotEmpty()) "$short WIB" else "-"
}

fun formatFileSize(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(indonesianLocale, "%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format(indonesianLocale, "%.1f MB", mb)
}

fun formatEpochMillis(millis: Long): String {
    return runCatching {
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .format(indonesianDateTimeFormatter)
    }.getOrDefault("-")
}

fun resolveUriFileName(
    context: Context,
    uri: Uri,
    fallback: String = "Berkas terpilih"
): String {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
    }.getOrNull() ?: uri.lastPathSegment.orEmpty().ifBlank { fallback }
}
