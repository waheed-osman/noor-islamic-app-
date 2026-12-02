package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlAdhanTimingsResponse(
    val code: Int,
    val status: String,
    val data: AlAdhanData?
)

@JsonClass(generateAdapter = true)
data class AlAdhanData(
    val timings: AlAdhanTimings,
    val date: AlAdhanDateWrapper
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimings(
    @Json(name = "Fajr") val fajr: String,
    @Json(name = "Sunrise") val sunrise: String,
    @Json(name = "Dhuhr") val dhuhr: String,
    @Json(name = "Asr") val asr: String,
    @Json(name = "Maghrib") val maghrib: String,
    @Json(name = "Isha") val isha: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanDateWrapper(
    val hijri: AlAdhanHijriDate
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriDate(
    val day: String,
    val month: AlAdhanHijriMonth,
    val year: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriMonth(
    val number: Int,
    val en: String,
    val ar: String
)

@JsonClass(generateAdapter = true)
data class AlQuranMultiEditionResponse(
    val code: Int,
    val status: String,
    val data: List<AlQuranSurahEdition>?
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahEdition(
    val number: Int,
    val name: String,
    val englishName: String,
    val ayahs: List<AlQuranAyahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int
)

interface AlAdhanApi {
    @GET("timings/{date}")
    suspend fun getTimings(
        @Path("date") dateDdMmYyyy: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("school") school: Int
    ): AlAdhanTimingsResponse
}

interface AlQuranCloudApi {
    @GET("surah/{surahNumber}/editions/quran-uthmani,en.sahih,fr.hamidullah,ar.muyassar")
    suspend fun getSurahEditions(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranMultiEditionResponse
}

object IslamicApiClient {
    private val okHttpClient: OkHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .addInterceptor(logger)
            .build()
    }

    val alAdhanApi: AlAdhanApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(AlAdhanApi::class.java)
    }

    val alQuranCloudApi: AlQuranCloudApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(AlQuranCloudApi::class.java)
    }
}
