package com.example.loginsystem.data.remote

import com.example.loginsystem.core.util.AppError
import com.example.loginsystem.core.util.DataResult
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import retrofit2.Response
import java.io.IOException

class ApiCallTest {

    @Test
    fun `successful response maps to Success`() = runTest {
        val result = safeApiCall { Response.success("payload") }
        assertInstanceOf(DataResult.Success::class.java, result)
        assertEquals("payload", (result as DataResult.Success).data)
    }

    @Test
    fun `401 maps to Unauthorized`() = runTest {
        val result = safeApiCall {
            Response.error<String>(401, "".toResponseBody("application/json".toMediaType()))
        }
        assertEquals(AppError.Unauthorized, (result as DataResult.Error).error)
    }

    @Test
    fun `500 maps to Http error with code`() = runTest {
        val result = safeApiCall {
            Response.error<String>(
                500,
                """{"message":"boom"}""".toResponseBody("application/json".toMediaType()),
            )
        }
        val error = (result as DataResult.Error).error
        assertInstanceOf(AppError.Http::class.java, error)
        assertEquals(500, (error as AppError.Http).code)
        assertEquals("boom", error.message)
    }

    @Test
    fun `IOException maps to Network`() = runTest {
        val result = safeApiCall<String> { throw IOException("offline") }
        assertEquals(AppError.Network, (result as DataResult.Error).error)
    }
}
