package com.notislive.app.data.api

import com.notislive.app.data.model.SubscriptionRequest
import com.notislive.app.data.model.SubscriptionResponse
import com.notislive.app.data.model.TopicsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface NotisApiService {
    
    @GET("api/topics")
    suspend fun getTopics(): Response<TopicsResponse>
    
    @POST("api/subscribe")
    suspend fun subscribeToTopics(
        @Body request: SubscriptionRequest
    ): Response<SubscriptionResponse>
    
    @POST("api/unsubscribe")
    suspend fun unsubscribeFromTopics(
        @Body request: SubscriptionRequest
    ): Response<SubscriptionResponse>
    
    companion object {
        const val BASE_URL = "http://10.0.2.2:3000/" // For Android emulator
        // Use "http://localhost:3000/" for real device on same network
        // Or your actual server URL in production
    }
}