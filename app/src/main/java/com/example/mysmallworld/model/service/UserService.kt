package com.example.mysmallworld.model.service

import com.example.mysmallworld.model.Network
import com.example.mysmallworld.model.entity.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface UserService {

    @POST("user/signIn")
    suspend fun signIn(
        @Body request: UserSignIn
    ): UserInfoResponse

    @POST("user/register")
    suspend fun register(
        @Body request: UserRegister
    ): UserInfoResponse

    @GET("user/getHeadImage")
    suspend fun getHeadImage(
        @Query("userName") userName: String
    ): UserGetHeadImage

    @Multipart
    @POST("user/updateHeadImage")
    suspend fun updateHeadImage(
        @Part userName: MultipartBody.Part,
        @Part image: MultipartBody.Part
    ): BaseResponse

    companion object {
        fun instance(): UserService {
            return Network.createService(UserService::class.java)
        }
    }

}