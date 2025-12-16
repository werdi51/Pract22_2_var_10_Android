package com.example.pract_22_2_var_10

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

data class SpotifyTrack(
    val id: String,
    val name: String,
    val artists: List<SpotifyArtist>,
    val album: SpotifyAlbum,
    val duration_ms: Int,
    val external_urls: ExternalUrls
)

data class SpotifyArtist(
    val name: String
)

data class SpotifyAlbum(
    val name: String
)

data class ExternalUrls(
    val spotify: String
)

data class SpotifySearchResponse(
    val tracks: TracksContainer
)

data class TracksContainer(
    val items: List<SpotifyTrack>,
    val total: Int
)

data class SpotifyTokenResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int
)

interface SpotifyApiService {
    @GET("v1/search")
    suspend fun searchTracks(
        @Header("Authorization") auth: String,
        @Query("q") query: String,
        @Query("type") type: String = "track",
        @Query("limit") limit: Int = 20,
        @Query("market") market: String = "RU"
    ): SpotifySearchResponse
}

interface SpotifyAuthService {
    @FormUrlEncoded
    @POST("api/token")
    suspend fun getAccessToken(
        @Field("grant_type") grantType: String = "client_credentials",
        @Header("Authorization") auth: String
    ): SpotifyTokenResponse
}

// Основной менеджер
object SpotifyManager {
    private const val CLIENT_ID = "d1bc8cc12edf4e0288ddd09a27d9a32c"
    private const val CLIENT_SECRET = "ab59a4c33fe4472c873655568cbafa08"

    private val authService: SpotifyAuthService by lazy {
        Retrofit.Builder()
            .baseUrl("https://accounts.spotify.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    })
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .build()
            .create(SpotifyAuthService::class.java)
    }

    private val apiService: SpotifyApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.spotify.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    })
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .build()
            .create(SpotifyApiService::class.java)
    }

    private var accessToken: String? = null
    private var tokenExpiryTime: Long = 0

    private fun getBasicAuthHeader(): String {
        val credentials = "$CLIENT_ID:$CLIENT_SECRET"
        val base64 = Base64.encodeToString(
            credentials.toByteArray(),
            Base64.NO_WRAP
        )
        return "Basic $base64"
    }

    private suspend fun getOrRefreshToken(): String? {
        return withContext(Dispatchers.IO) {
            try {
                if (accessToken != null && System.currentTimeMillis() < tokenExpiryTime) {
                    return@withContext accessToken
                }

                val response = authService.getAccessToken(
                    auth = getBasicAuthHeader()
                )

                accessToken = response.access_token
                tokenExpiryTime = System.currentTimeMillis() + (response.expires_in * 1000) - 60000

                accessToken
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    suspend fun searchTracks(query: String): List<MusicItem> {
        return withContext(Dispatchers.IO) {
            try {
                val token = getOrRefreshToken()
                if (token == null) {
                    println("Ошибка: не удалось получить токен Spotify")
                    return@withContext emptyList()
                }

                println("Ищу треки по запросу: $query")
                val response = apiService.searchTracks(
                    auth = "Bearer $token",
                    query = query
                )

                println("Найдено треков: ${response.tracks.items.size}")

                val musicItems = response.tracks.items.map { spotifyTrack ->
                    MusicItem(
                        title = spotifyTrack.name,
                        artist = spotifyTrack.artists.joinToString(", ") { it.name },
                        album = spotifyTrack.album.name,
                        duration = spotifyTrack.duration_ms
                    )
                }

                musicItems
            } catch (e: Exception) {
                println("Ошибка при поиске треков: ${e.message}")
                e.printStackTrace()
                emptyList()
            }
        }
    }
}