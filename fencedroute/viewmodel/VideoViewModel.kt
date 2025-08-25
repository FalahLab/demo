package com.falahlab.fencedroute.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.falahlab.fencedroute.model.YouTubeVideo
import com.falahlab.fencedroute.utils.RetrofitInstance
import com.falahlab.fencedroute.utils.YoutubeApi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private val apiKey = YoutubeApi.API_KEY
    private val channelIds = YoutubeApi.CHANNEL_IDS

    private val _videos = MutableStateFlow<List<YouTubeVideo>>(emptyList())
    val videos: StateFlow<List<YouTubeVideo>> = _videos

    private val gson = Gson()
    private val prefs = application.getSharedPreferences("cached_videos", Context.MODE_PRIVATE)

    init {
        // Load cached videos instantly
        val cached = loadCachedVideos()
        if (cached.isNotEmpty()) {
            _videos.value = cached
        }

        // Always fetch fresh in background
        fetchAllVideos()
    }

    private fun fetchAllVideos() {
        viewModelScope.launch {
            try {
                val deferredList = channelIds.map { id ->
                    async {
                        try {
                            val response = RetrofitInstance.api.getChannelVideos(apiKey, id)
                            response.items.map {
                                YouTubeVideo(
                                    videoId = it.id.videoId,
                                    title = it.snippet.title,
                                    thumbnailUrl = it.snippet.thumbnails.medium.url,
                                    channelName = it.snippet.channelTitle,
                                    publishedAt = it.snippet.publishedAt
                                )
                            }
                        } catch (e: HttpException) {
                            Log.e("VideoViewModel", "HTTP error for channel $id: ${e.code()}")
                            emptyList<YouTubeVideo>()
                        } catch (e: Exception) {
                            Log.e("VideoViewModel", "Error fetching channel $id: ${e.localizedMessage}")
                            emptyList<YouTubeVideo>()
                        }
                    }
                }

                val allVideos = deferredList.flatMap { it.await() } // safe: individual failures return empty list
                val sorted = allVideos.sortedByDescending { it.publishedAt }

                _videos.value = if (sorted.isNotEmpty()) sorted else loadCachedVideos().takeIf { it.isNotEmpty() } ?: emptyList()
                saveCachedVideos(sorted)

            } catch (e: CancellationException) {
                Log.d("VideoViewModel", "Fetch cancelled (ViewModel cleared)")
            } catch (e: Exception) {
                Log.e("VideoViewModel", "Unexpected error: ${e.localizedMessage}")
                _videos.value = loadCachedVideos().takeIf { it.isNotEmpty() } ?: emptyList()
            }
        }
    }



    /** ---------------- CACHE ---------------- */
    private fun saveCachedVideos(videos: List<YouTubeVideo>) {
        val cached = videos.take(20) // store up to 20 videos
        val json = gson.toJson(cached)
        prefs.edit().putString("recent_videos", json).apply()
    }

    private fun loadCachedVideos(): List<YouTubeVideo> {
        val json = prefs.getString("recent_videos", null) ?: return emptyList()
        val type = object : TypeToken<List<YouTubeVideo>>() {}.type
        return try {
            gson.fromJson<List<YouTubeVideo>>(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
}