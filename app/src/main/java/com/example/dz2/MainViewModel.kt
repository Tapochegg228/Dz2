package com.example.dz2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainViewModel() : ViewModel() {
    private val _catImageUrls = MutableStateFlow<List<String>>(listOf())
    val catImageUrls: StateFlow<List<String>> = _catImageUrls.asStateFlow()


    private val _loading = MutableStateFlow<Boolean>(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<Boolean>(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()


    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.thecatapi.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService: ApiService = retrofit.create(ApiService::class.java)

    init {
        loadMoreCatImages()
    }
    fun loadMoreCatImages() {

        if (_loading.value || _error.value) return

        viewModelScope.launch {
            _loading.value = true
            _error.value = false

            try {
                val response = apiService.getRandomCatImages(limit = 10)
                _catImageUrls.value += response.map { it.url }
            } catch (e: Exception) {
                _error.value = true
            } finally {
                _loading.value = false
            }
        }
    }
    fun resetState() {
        _catImageUrls.value = emptyList()
        _loading.value = false
        _error.value = false
    }
}
