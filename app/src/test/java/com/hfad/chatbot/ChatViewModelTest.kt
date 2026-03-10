package com.hfad.chatbot

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.net.SocketTimeoutException
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    private lateinit var viewModel: ChatViewModel
    private val api: OpenAIApi = mockk()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        viewModel = ChatViewModel(api, testDispatcher) //созадем новую vm перед каждым тестом
    }

    @Test
    fun `sendMessage adds user message`() = runTest {

        coEvery { api.createChatCompletion(any()) } returns fakeResponse("Hello") //если вызываем api возвращаем функцию fakeResponse

        viewModel.sendMessage("Hi")

        advanceUntilIdle()

        assertEquals("Hi", viewModel.messages[0].content)
        assertEquals("user", viewModel.messages[0].role)
    }


    @Test
    fun `sendMessage adds typing message`() = runTest {

        coEvery { api.createChatCompletion(any()) } returns fakeResponse("Hello")

        viewModel.sendMessage("Hi")

        assertEquals("Печатает...", viewModel.messages[1].content)
    }

    @Test
    fun `sendMessage replaces typing with answer`() = runTest(testDispatcher) {

        coEvery { api.createChatCompletion(any()) } returns fakeResponse("Hello")

        viewModel.sendMessage("Hi")

        advanceUntilIdle()

        val lastMessage = viewModel.messages.last()

        assertEquals("assistant", lastMessage.role)
        assertEquals("Hello", lastMessage.content)
    }

    @Test
    fun `sendMessage handles timeout`() = runTest(testDispatcher) {

        coEvery { api.createChatCompletion(any()) } throws SocketTimeoutException() // при вызове выбрасываем ошибку таймаута сети\

        viewModel.sendMessage("Hi")

        advanceUntilIdle()

        val lastMessage = viewModel.messages.last()

        assertEquals("assistant", lastMessage.role)
        assertTrue(lastMessage.content.contains("Таймаут"))
    }

    @Test
    fun `sendMessage handles http error`() = runTest(testDispatcher) {

        val response = Response.error<String>(500, okhttp3.ResponseBody.create(null, "Server error"))

        val exception = HttpException(response)

        coEvery { api.createChatCompletion(any()) } throws exception

        viewModel.sendMessage("Hi")

        advanceUntilIdle()

        val lastMessage = viewModel.messages.last()

        assertEquals("assistant", lastMessage.role)
        assertTrue(lastMessage.content.contains("HTTP"))
    }


    private fun fakeResponse(text: String): ChatResponse {
        return ChatResponse(
            choices = listOf(
                Choice(
                    message = ChatMessage(
                        role = "assistant",
                        content = text
                    )
                )
            )
        )
    }
}