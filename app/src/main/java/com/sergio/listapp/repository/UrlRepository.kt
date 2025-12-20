package com.sergio.listapp.repository

import com.sergio.listapp.model.AliasRequest
import com.sergio.listapp.model.ShortenedLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UrlRepository(private val api: UrlShortenerApi) {

    // In-memory storage as requested by FAQ
    private val _history = mutableListOf<ShortenedLink>()

    suspend fun shortenUrl(url: String): Result<ShortenedLink> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.createAlias(AliasRequest(url))
                val newItem = ShortenedLink(
                    original = response._links.self,
                    short = response._links.short,
                    alias = response.alias
                )
                _history.add(0, newItem) // Add to top of list
                Result.success(newItem)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun getHistory(): List<ShortenedLink> = _history
}