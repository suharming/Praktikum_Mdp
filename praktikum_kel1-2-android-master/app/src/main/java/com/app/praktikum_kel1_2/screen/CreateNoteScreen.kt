package com.app.praktikum_kel1_2.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.app.praktikum_kel1_2.model.request.NoteCreateRequest
import com.app.praktikum_kel1_2.navigation.Screen
import com.app.praktikum_kel1_2.service.api.ApiClient
import com.app.praktikum_kel1_2.utils.PreferenceManager
import kotlinx.coroutines.launch

/**
 * Composable function `CreateNoteScreen` bertanggung jawab untuk menampilkan
 * antarmuka pengguna (UI) guna membuat catatan baru.
 *
 * Fungsi ini menyediakan input berupa judul dan isi catatan, kemudian mengirimkannya
 * ke server menggunakan endpoint `createNotes`. Token autentikasi diambil dari
 * `PreferenceManager` dan disisipkan pada header permintaan.
 *
 * @param navController Objek [NavController] yang digunakan untuk navigasi antar layar.
 *
 * Alur kerja:
 * - Pengguna mengisi form judul dan isi catatan.
 * - Saat tombol "Simpan" ditekan, coroutine diluncurkan untuk mengambil token dari DataStore.
 * - Jika token tersedia, permintaan HTTP dikirim ke server menggunakan `ApiClient`.
 * - Jika berhasil, pengguna akan diarahkan kembali ke layar Home.
 * - Jika gagal, akan ditampilkan pesan kesalahan melalui `Toast`.
 *
 * Catatan:
 * - Token harus sudah tersimpan sebelumnya di DataStore, jika tidak, pengguna diminta untuk login ulang.
 * - Fungsi ini menggunakan pendekatan reaktif Compose dan coroutine untuk pengelolaan asynchronous.
 */
@Composable
fun CreateNoteScreen(navController: NavController) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("📝 Tambah Catatan", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Judul") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Isi Catatan") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    val token = PreferenceManager.getToken(context)
                    if (token.isNullOrEmpty()) {
                        Toast.makeText(context, "Token tidak ditemukan. Harap login ulang.", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    try {
                        val response = ApiClient.instance.createNotes(
                            token = "Bearer $token",
                            request = NoteCreateRequest(title, content)
                        )

                        if (response.isSuccessful) {
                            Toast.makeText(context, "Catatan berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Home.route)
                        } else {
                            Toast.makeText(context, "Gagal menambahkan catatan", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simpan")
        }
    }
}
