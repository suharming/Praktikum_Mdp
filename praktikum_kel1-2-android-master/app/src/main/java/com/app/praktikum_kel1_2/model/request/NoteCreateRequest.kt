package com.app.praktikum_kel1_2.model.request

/**
 * Data class `NoteCreateRequest` merepresentasikan data
 * yang dikirimkan klien untuk membuat catatan baru.
 *
 * @property title Judul dari catatan.
 * @property content Isi atau konten dari catatan.
 */
data class NoteCreateRequest(
    val title: String,
    val content: String
)
