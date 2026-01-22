package com.ghostapps.demo_task.data.network

import com.google.gson.Gson
import com.ghostapps.demo_task.domain.model.Task
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val gson = Gson()
        val request = chain.request()
        val path = request.url.encodedPath

        if (path.endsWith("tasks")) {
            val tasks = listOf(
                Task(1, "Task 1", "Description for task 1"),
                Task(2, "Task 2", "Description for task 2"),
                Task(3, "Task 3", "Description for task 3")
            )
            val json = gson.toJson(tasks)
            return Response.Builder()
                .code(200)
                .message(json)
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(json.toResponseBody("application/json".toMediaTypeOrNull()))
                .addHeader("content-type", "application/json")
                .build()
        }
        return chain.proceed(request)
    }
}
