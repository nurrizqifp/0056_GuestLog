package com.rizqi.guestlog.modeldata

data class DownloadedCsvFile(
    val uriString: String,
    val displayName: String,
    val sizeBytes: Long,
    val dateModifiedMillis: Long,
    val isMediaStore: Boolean
)
