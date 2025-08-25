package com.falahlab.fencedroute.utils

import com.falahlab.fencedroute.model.YouTubeResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {
    @GET("search")
    suspend fun getChannelVideos(
        @Query("key") apiKey: String,
        @Query("channelId") channelId: String,
        @Query("part") part: String = "snippet",
        @Query("order") order: String = "date",
        @Query("maxResults") maxResults: Int = 10,
        @Query("type") type: String = "video"
    ): YouTubeResponse
}