package com.app.praktikum_kel1_2.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.app.praktikum_kel1_2.model.viewModel.NotesViewModel
import com.app.praktikum_kel1_2.navigation.Screen
import com.app.praktikum_kel1_2.utils.PreferenceManager
import kotlinx.coroutines.launch

@Composable
fun DetailNoteScreen(
    noteId: String,
    navController: NavController,
    viewModel: NotesViewModel = viewModel()
) {
    val notes by viewModel.notes.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var userId by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    // Mengambil userId dari DataStore
    LaunchedEffect(Unit) {
        userId = PreferenceManager.getUserId(context)
    }

    // Tampilkan loading saat data belum siap
    if (userId == null || notes.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Cari note berdasarkan ID
    val note = notes.find { it.id_notes == noteId }

    if (note == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "❌ Catatan tidak ditemukan.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Red
            )
        }
        return
    }

    // Konten utama jika note ditemukan
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = note.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "📅 Dibuat pada: ${note.created_at}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )
        Text(
            text = "✍️ Oleh: ${note.nm_lengkap}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = note.content,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Tampilkan tombol aksi hanya jika user adalah pemilik note
        if (note.id_user == userId) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Button(
                    onClick = {
                        navController.navigate(Screen.EditNote.passId(note.id_notes))
                    }
                ) {
                    Text("✏️ Edit")
                }

                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("🗑️ Hapus", color = Color.White)
                }
            }
        }
    }

    // Dialog konfirmasi penghapusan
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Apakah Anda yakin ingin menghapus catatan ini?") },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    coroutineScope.launch {
                        val token = PreferenceManager.getToken(context)
                        token?.let {
                            viewModel.deleteNote("Bearer $it", noteId) { success ->
                                if (success) {
                                    Toast.makeText(context, "Catatan berhasil dihapus ✅", Toast.LENGTH_SHORT).show()
                                    viewModel.getNotes()
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Home.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else {
                                    Toast.makeText(context, "Gagal menghapus catatan ❌", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } ?: run {
                            Toast.makeText(context, "Token tidak ditemukan. Silakan login ulang.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}