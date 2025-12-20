package com.sergio.listapp.repository

import com.sergio.listapp.model.AliasResponse
import com.sergio.listapp.model.Links
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class UrlRepositoryTest {

    // Mock the API interface
    private val api = mockk<UrlShortenerApi>()
    private val repository = UrlRepository(api)

    @Test
    fun `shortenUrl should add item to history and return success when API call succeeds`() = runTest {
        // Arrange
        val originalUrl = "https://google.com"
        val shortUrl = "https://url.com/123"
        val alias = "123"
        val mockResponse = AliasResponse(
            alias = alias,
            _links = Links(self = originalUrl, short = shortUrl)
        )

        coEvery { api.createAlias(any()) } returns mockResponse

        // Act
        val result = repository.shortenUrl(originalUrl)

        // Assert
        assertTrue(result.isSuccess)
        val shortenedLink = result.getOrNull()
        assertNotNull(shortenedLink)
        assertEquals(originalUrl, shortenedLink?.original)
        assertEquals(shortUrl, shortenedLink?.short)

        // Verify history was updated
        val history = repository.getHistory()
        assertEquals(1, history.size)
        assertEquals(shortenedLink, history.first())
    }

    @Test
    fun `shortenUrl should return failure and not update history when API call fails`() = runTest {
        // Arrange
        val exception = RuntimeException("Network Error")
        coEvery { api.createAlias(any()) } throws exception

        // Act
        val result = repository.shortenUrl("https://google.com")

        // Assert
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())

        // Verify history remains empty
        val history = repository.getHistory()
        assertTrue(history.isEmpty())
    }
}