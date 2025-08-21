package com.app.praktikum_kel1_2.model.response

/**
 * Data class `NoteCreateResponse` merepresentasikan respon dari server
 * setelah berhasil atau gagal membuat catatan baru.
 *
 * @property code Kode status dari server (contoh: 200 untuk berhasil).
 * @property message Pesan dari server mengenai hasil permintaan.
 * @property data Objek [NoteItemCreate] yang berisi data catatan yang berhasil dibuat.
 */
data class NoteCreateResponse(
    val code: Int,
    val message: String,
    val data: NoteItemCreate
)


/**
 * Data class `NoteItemCreate` merepresentasikan struktur data
 * dari catatan yang berhasil dibuat dan dikembalikan oleh server.
 *
 * @property id_notes ID unik dari catatan.
 * @property title Judul dari catatan.
 * @property content Isi atau konten dari catatan.
 */
data class NoteItemCreate(
    val id_notes: String,
    val title: String,
    val content: String
)

