package com.sergio.listapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sergio.listapp.di.appModule
import com.sergio.listapp.presentation.UrlShortenerScreen
import com.sergio.listapp.repository.UrlShortenerApi
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@RunWith(AndroidJUnit4::class)
class UrlShortenerIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var mockWebServer: MockWebServer

    @Before
    fun setup() {
        // 1. Start the Mock Web Server on a specific port (e.g., 8080)
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)

        // 2. Stop any existing Koin instance
        stopKoin()

        // 3. Define the Test Module
        val networkTestModule = module {
            single {
                Retrofit.Builder()
                    // FIX: Use hardcoded localhost IP to avoid DNS lookup on Main Thread
                    .baseUrl("http://127.0.0.1:8080/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(UrlShortenerApi::class.java)
            }
        }

        // 4. Start Koin
        startKoin {
            androidContext(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext)
            allowOverride(true)
            modules(appModule, networkTestModule)
        }
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
        stopKoin()
    }

    @Test
    fun shortenUrl_integration_successFlow() {
        // --- ARRANGE ---
        // 1. Queue a fake successful JSON response in the Mock Server
        // This matches the structure expected by your Data Classes
        val successBody = """
            {
                "alias": "999",
                "_links": {
                    "self": "http://my-url",
                    "short": "https://short.ly/999"
                }
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setResponseCode(201).setBody(successBody))

        // 2. Launch the Screen (Koin will inject the real MainViewModel automatically)
        composeTestRule.setContent {
            UrlShortenerScreen()
        }

        // --- ACT ---
        // 3. Type the URL
        composeTestRule.onNodeWithText("https://...")
            .performTextInput("http://my-url")

        // 4. Click Go
        composeTestRule.onNodeWithText("Go")
            .performClick()

        // --- ASSERT ---
        // 5. Verify the UI updates with the data from the MockWebServer
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            // Wait until the node appears to handle async delays
            composeTestRule.onAllNodesWithText("https://short.ly/999").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("https://short.ly/999").assertIsDisplayed()
        composeTestRule.onNodeWithText("http://my-url").assertIsDisplayed()

        // 6. (Optional) Verify the request actually hit the server correctly
        val request = mockWebServer.takeRequest()
        assert(request.path == "/api/alias")
        assert(request.method == "POST")
        assert(request.body.readUtf8().contains("http://my-url"))
    }
}