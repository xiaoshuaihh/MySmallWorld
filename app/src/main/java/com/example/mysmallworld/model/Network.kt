package com.example.mysmallworld.model

import com.example.mysmallworld.BuildConfig
import com.example.mysmallworld.model.service.HttpLogInterceptor
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object Network {

    //mock 数据请求 url  ddd
    private const val localUrl = "http://127.0.0.1:5000"
    private const val testUrl = "http://192.168.31.83:5000/"
    private const val baseUrl = "https://www.hushuai.com/smallworldapi/"

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLogInterceptor(BuildConfig.DEBUG))
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(
            MoshiConverterFactory.create(
                Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()
            )
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    fun <T> createService(clazz: Class<T>): T {
        return retrofit.create(clazz)
    }

}