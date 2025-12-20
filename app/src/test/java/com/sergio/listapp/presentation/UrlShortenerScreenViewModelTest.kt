package com.sergio.listapp.presentation

import com.sergio.listapp.helper.MainDispatcherRule
import com.sergio.listapp.model.ShortenedLink
import com.sergio.listapp.repository.UrlRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<UrlRepository>(relaxed = true)
    private lateinit var viewModel: UrlShortenerScreenViewModel

    @Test
    fun `initial state should be empty`() {
        viewModel = UrlShortenerScreenViewModel(repository)
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.error)
        assertTrue(state.history.isEmpty())
        assertTrue(viewModel.urlInput.value.isEmpty())
    }

    @Test
    fun `onUrlChanged should update urlInput flow`() {
        viewModel = UrlShortenerScreenViewModel(repository)

        viewModel.onUrlChanged("https://nubank.com")

        assertEquals("https://nubank.com", viewModel.urlInput.value)
    }

    @Test
    fun `shortenUrl should update state to loading then success`() = runTest {
        // Arrange
        viewModel = UrlShortenerScreenViewModel(repository)
        val url = "https://nubank.com"
        val mockLink = ShortenedLink(url, "short", "alias")

        viewModel.onUrlChanged(url)

        // Mock successful repository response
        coEvery { repository.shortenUrl(url) } returns Result.success(mockLink)
        coEvery { repository.getHistory() } returns listOf(mockLink)

        // Act
        viewModel.shortenUrl()

        // Assert
        val state = viewModel.uiState.value

        // Check final state
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(1, state.history.size)
        assertEquals(mockLink, state.history.first())

        // Input should be cleared on success
        assertTrue(viewModel.urlInput.value.isEmpty())
    }

    @Test
    fun `shortenUrl should set error state on failure`() = runTest {
        // Arrange
        viewModel = UrlShortenerScreenViewModel(repository)
        val url = "https://nubank.com"
        val errorMessage = "Network Error"

        viewModel.onUrlChanged(url)

        // Mock failed repository response
        coEvery { repository.shortenUrl(url) } returns Result.failure(Exception(errorMessage))

        // Act
        viewModel.shortenUrl()

        // Assert
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(errorMessage, state.error)

        // Input should NOT be cleared on failure (user might want to retry)
        assertEquals(url, viewModel.urlInput.value)
    }

    @Test
    fun `shortenUrl should do nothing if input is blank`() = runTest {
        // Arrange
        viewModel = UrlShortenerScreenViewModel(repository)
        viewModel.onUrlChanged("   ") // Blank input

        // Act
        viewModel.shortenUrl()

        // Assert
        // Verify repository was never called
        coVerify(exactly = 0) { repository.shortenUrl(any()) }
    }
}