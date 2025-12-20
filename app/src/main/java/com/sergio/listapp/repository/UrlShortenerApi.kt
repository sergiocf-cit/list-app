package com.sergio.listapp.repository
import com.sergio.listapp.model.AliasRequest
import com.sergio.listapp.model.AliasResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface UrlShortenerApi {
    @POST("api/alias")
    suspend fun createAlias(@Body request: AliasRequest): AliasResponse
}