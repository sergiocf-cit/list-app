package com.sergio.listapp.di

import com.sergio.listapp.presentation.UrlShortenerScreenViewModel
import com.sergio.listapp.repository.UrlRepository
import com.sergio.listapp.repository.UrlShortenerApi
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {
    // Network
    single {
        Retrofit.Builder()
            .baseUrl("https://url-shortener-server.onrender.com/") // Base URL [cite: 14]
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UrlShortenerApi::class.java)
    }

    // Repository
    single { UrlRepository(get()) }

    // ViewModel
    viewModel { UrlShortenerScreenViewModel(get()) }
}