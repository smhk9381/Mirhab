package com.example.quran

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlQuranApiResponse(
    val code: Int,
    val status: String,
    val data: AlQuranEditionData?
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionData(
    val surahs: List<AlQuranSurahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahDto(
    val number: Int,
    val ayahs: List<AlQuranAyahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val numberInSurah: Int,
    val text: String
)

interface QuranApiService {
    @GET("v1/quran/{editionId}")
    suspend fun fetchFullTranslation(@Path("editionId") editionId: String): AlQuranApiResponse

    @Streaming
    @GET
    suspend fun downloadAudioFile(@Url fileUrl: String): ResponseBody

    companion object {
        fun create(): QuranApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .build()
            val moshi = com.squareup.moshi.Moshi.Builder()
                .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                .build()
            return Retrofit.Builder()
                .baseUrl("https://api.alquran.cloud/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(QuranApiService::class.java)
        }
    }
}
