package com.app.praktikum_kel1_2.model.response

data class NoteUpdateResponse(
    val code: Int,
    val message: String,
    val data: NoteData
)

data class NoteData(
    val id_notes: String,
    val title: String,
    val content: String
)