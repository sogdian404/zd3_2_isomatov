package com.example.zd3_2_isomatov

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitRealization {
    private const val URL= "http://www.omdbapi.com/"
    private const val API="5d7eec32"

private val retrofit:Retrofit by lazy {
    Retrofit.Builder()
        .baseUrl(URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
    val api :OMDbApiService by lazy {
        retrofit.create(OMDbApiService::class.java)
    }
}