package com.example.mysmallworld.model.service

import com.example.mysmallworld.model.Network
import com.example.mysmallworld.model.entity.BaseResponse
import com.example.mysmallworld.model.entity.SwiperEntityResponse
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import okhttp3.MultipartBody
import okhttp3.RequestBody

interface HomeService {

    @GET("home/getSwiperImages")
    suspend fun getSwiperImages(
        @Query("userName") userName: String
    ): SwiperEntityResponse

    @Multipart
    @POST("home/updateSwiperImage")
    suspend fun updateSwiperImage(
        @Part userName: MultipartBody.Part,
        @Part index: MultipartBody.Part,
        @Part image: MultipartBody.Part
    ): BaseResponse

    companion object {
        fun instance(): HomeService {
            return Network.createService(HomeService::class.java)
        }
    }
}