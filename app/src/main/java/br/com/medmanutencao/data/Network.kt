package br.com.medmanutencao.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface DemoApi {
    @GET("posts")
    suspend fun obterPosts(): List<ApiPost>
}

object ApiClient {
    val service: DemoApi = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DemoApi::class.java)
}
