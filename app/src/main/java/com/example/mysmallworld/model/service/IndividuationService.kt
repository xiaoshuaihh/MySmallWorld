package com.example.mysmallworld.model.service

import com.example.mysmallworld.model.Network
import com.example.mysmallworld.model.entity.BaseResponse
import com.example.mysmallworld.model.entity.ColorResponse
import com.example.mysmallworld.model.entity.UpdateHeadImageMarginColor
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface IndividuationService {

    @GET("individuation/getHeadImageMarginColor")
    suspend fun getHeadImageMarginColor(
        @Query("userName") userName: String
    ): ColorResponse

    @POST("individuation/updateHeadImageMarginColor")
    suspend fun updateHeadImageMarginColor(
        @Body request: UpdateHeadImageMarginColor
    ): BaseResponse

    companion object {
        fun instance(): IndividuationService {
            return Network.createService(IndividuationService::class.java)
        }
    }

}