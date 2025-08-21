package com.app.praktikum_kel1_2.model.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.praktikum_kel1_2.model.request.NoteDeleteRequest
import com.app.praktikum_kel1_2.model.request.NoteUpdateRequest
import com.app.praktikum_kel1_2.model.response.NoteItem
import com.app.praktikum_kel1_2.model.response.NoteUpdateResponse
import com.app.praktikum_kel1_2.service.api.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Response

/**
 * ViewModel yang bertanggung jawab untuk mengelola dan menyediakan data catatan (notes)
 * ke UI layer menggunakan pendekatan reactive berbasis StateFlow.
 *
 * ViewModel ini akan secara otomatis mengambil data catatan saat diinisialisasi.
 */
class NotesViewModel : ViewModel() {

    /**
     * State internal yang menyimpan daftar catatan yang dapat berubah sewaktu-waktu.
     * Hanya dapat diubah di dalam ViewModel.
     */
    private val _notes = MutableStateFlow<List<NoteItem>>(emptyList())

    /**
     * State publik yang terekspos ke UI untuk mengamati daftar catatan.
     * Bersifat immutable agar aman digunakan di luar ViewModel.
     */
    val notes: StateFlow<List<NoteItem>> = _notes

    /**
     * Fungsi untuk mengambil data catatan dari API secara asynchronous
     * menggunakan coroutine. Data yang berhasil diambil akan disimpan
     * ke dalam [_notes]. Jika terjadi error, akan dicatat ke log sistem.
     */
    fun getNotes() {
        viewModelScope.launch {
            try {
                val response = ApiClient.instance.getAllNotes()
                _notes.value = response.data.notes
            } catch (e: Exception) {
                Log.e("GetNotesError", "Gagal Mengambil Data Catatan", e)
            }
        }
    }

    /**
     * Blok inisialisasi yang dipanggil saat ViewModel pertama kali dibuat.
     * Memicu pengambilan data catatan dari server.
     */
    init {
        getNotes()
    }


    /**
     * Mengirim permintaan untuk memperbarui catatan dan memperbarui state lokal jika berhasil.
     */
    suspend fun updateNote(token: String, request: NoteUpdateRequest): Response<NoteUpdateResponse>? {
        return try {
            val response = ApiClient.instance.updateNote(token, request)
            if (response.isSuccessful) {
                // Update list lokal
                val updatedList = _notes.value.map {
                    if (it.id_notes == request.id_notes) {
                        it.copy(title = request.title, content = request.content)
                    } else it
                }
                _notes.value = updatedList
            }
            response
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Menghapus catatan berdasarkan ID dan memperbarui state lokal.
     */
    fun deleteNote(token: String, noteId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val request = NoteDeleteRequest(id_notes = noteId)
                val response = ApiClient.instance.deleteNote(token, request)
                if (response.isSuccessful) {
                    _notes.value = _notes.value.filter { it.id_notes != noteId }
                    onResult(true)
                } else {
                    onResult(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }
    }
}
