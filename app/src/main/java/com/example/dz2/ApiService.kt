package com.example.dz2

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("v1/images/search")
    suspend fun getRandomCatImages(@Query("limit") limit: Int = 10): List<CatImage>
}
