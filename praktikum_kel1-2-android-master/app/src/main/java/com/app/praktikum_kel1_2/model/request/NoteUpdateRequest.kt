package com.app.praktikum_kel1_2.model.request

data class NoteUpdateRequest(
    val id_notes: String,
    val title: String,
    val content: String
)
