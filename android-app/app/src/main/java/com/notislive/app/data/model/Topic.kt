package com.notislive.app.data.model

data class Topic(
    val id: String,
    val name: String,
    val description: String
)

data class TopicsResponse(
    val topics: List<Topic>
)

data class SubscriptionRequest(
    val token: String,
    val topics: List<String>
)

data class SubscriptionResult(
    val topic: String,
    val success: Boolean,
    val error: String? = null
)

data class SubscriptionResponse(
    val results: List<SubscriptionResult>
)