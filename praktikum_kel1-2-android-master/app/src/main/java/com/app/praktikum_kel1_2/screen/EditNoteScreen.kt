package com.app.praktikum_kel1_2.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.app.praktikum_kel1_2.model.request.NoteUpdateRequest
import com.app.praktikum_kel1_2.model.viewModel.NotesViewModel
import com.app.praktikum_kel1_2.navigation.Screen
import com.app.praktikum_kel1_2.utils.PreferenceManager
import kotlinx.coroutines.launch

@Composable
fun EditNoteScreen(
    noteId: String,
    navController: NavController,
    viewModel: NotesViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notes by viewModel.notes.collectAsState()

    val note = notes.find { it.id_notes == noteId }

    var title by remember { mutableStateOf(TextFieldValue("")) }
    var content by remember { mutableStateOf(TextFieldValue("")) }
    var isLoading by remember { mutableStateOf(false) }
    var isNoteLoaded by remember { mutableStateOf(false) }

    // Saat pertama kali ditemukan, isi nilai awal form
    LaunchedEffect(note) {
        if (note != null && !isNoteLoaded) {
            title = TextFieldValue(note.title)
            content = TextFieldValue(note.content)
            isNoteLoaded = true
        }
    }

    // Tampilkan loading dulu kalau note belum ketemu
    if (!isNoteLoaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Jika setelah loading ternyata tetap null
    if (note == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("❌ Catatan tidak ditemukan")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "📝 Edit Catatan",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Judul") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Isi Catatan") },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                isLoading = true
                scope.launch {
                    val token = PreferenceManager.getToken(context) ?: ""
                    val response = viewModel.updateNote(
                        token = "Bearer $token",
                        request = NoteUpdateRequest(
                            id_notes = noteId,
                            title = title.text,
                            content = content.text
                        )
                    )
                    isLoading = false
                    if (response?.code() == 200) {
                        Toast.makeText(context, "✅ Catatan diperbarui", Toast.LENGTH_SHORT).show()
                        viewModel.getNotes()
                        navController.navigate(Screen.Home.route)
                    } else {
                        Toast.makeText(context, "❌ Gagal update", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(if (isLoading) "⏳ Menyimpan..." else "💾 Simpan Perubahan")
        }
    }
}
