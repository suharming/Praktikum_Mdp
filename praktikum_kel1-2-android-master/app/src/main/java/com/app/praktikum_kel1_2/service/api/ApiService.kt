package com.app.praktikum_kel1_2.service.api

import com.app.praktikum_kel1_2.model.request.LoginRequest
import com.app.praktikum_kel1_2.model.request.NoteCreateRequest
import com.app.praktikum_kel1_2.model.request.NoteDeleteRequest
import com.app.praktikum_kel1_2.model.request.NoteUpdateRequest
import com.app.praktikum_kel1_2.model.request.RegisterRequest
import com.app.praktikum_kel1_2.model.response.LoginResponse
import com.app.praktikum_kel1_2.model.response.NoteCreateResponse
import com.app.praktikum_kel1_2.model.response.NoteDeleteResponse
import com.app.praktikum_kel1_2.model.response.NoteUpdateResponse
import com.app.praktikum_kel1_2.model.response.NotesResponse
import com.app.praktikum_kel1_2.model.response.RegisterResponse
import retrofit2.Response
import retrofit2.http.*

/**
 * Interface `ApiService` mendefinisikan seluruh endpoint API
 * yang digunakan untuk berkomunikasi dengan backend server.
 *
 * Seluruh fungsi bersifat `suspend`, yang berarti harus dipanggil
 * di dalam coroutine untuk mendukung operasi asynchronous.
 */
interface ApiService {

    /**
     * Mengirimkan permintaan registrasi pengguna baru ke server.
     *
     * @param request Objek [RegisterRequest] yang berisi email, username, dan password.
     * @return Objek [Response]<[RegisterResponse]> berisi hasil registrasi dari server.
     */
    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    /**
     * Melakukan login dengan mengirimkan data kredensial pengguna ke server.
     *
     * @param request Objek [LoginRequest] berisi username dan password.
     * @return Objek [Response]<[LoginResponse]> yang berisi token autentikasi dan data pengguna.
     */
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    /**
     * Mengambil seluruh data catatan (notes) dari server.
     *
     * Endpoint ini tidak memerlukan parameter, namun biasanya membutuhkan header Authorization.
     *
     * @return Objek [NotesResponse] yang berisi daftar catatan.
     */
    @GET("api/notes")
    suspend fun getAllNotes(): NotesResponse

    /**
     * Mengirimkan data catatan baru ke server untuk disimpan.
     *
     * @param token Token autentikasi dalam header Authorization (format: "Bearer {token}").
     * @param request Objek [NoteCreateRequest] yang berisi data catatan yang ingin dibuat.
     * @return Objek [Response]<[NoteCreateResponse]> yang berisi status dan data catatan yang berhasil dibuat.
     */
    @POST("api/notes")
    suspend fun createNotes(
        @Header("Authorization") token: String,
        @Body request: NoteCreateRequest
    ): Response<NoteCreateResponse>

    @PUT("/api/notes")
    suspend fun updateNote(
        @Header("Authorization") token: String,
        @Body request: NoteUpdateRequest
    ): Response<NoteUpdateResponse>

    @HTTP(method = "DELETE", path = "/api/notes", hasBody = true)
    suspend fun deleteNote(
        @Header("Authorization") token: String,
        @Body request: NoteDeleteRequest
    ): Response<NoteDeleteResponse>
}
