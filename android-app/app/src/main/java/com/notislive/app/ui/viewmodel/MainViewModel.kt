package com.notislive.app.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.notislive.app.data.model.Topic
import com.notislive.app.data.repository.TokenRepository
import com.notislive.app.data.repository.TopicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class TopicSubscriptionState(
    val topic: Topic,
    val isSubscribed: Boolean
)

data class MainUiState(
    val isLoading: Boolean = true,
    val topics: List<TopicSubscriptionState> = emptyList(),
    val fcmToken: String = "",
    val error: String? = null,
    val isProcessing: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val topicRepository = TopicRepository(application)
    private val tokenRepository = TokenRepository(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        initializeFcm()
        loadData()
    }

    private fun initializeFcm() {
        viewModelScope.launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                tokenRepository.saveToken(token)
                _uiState.value = _uiState.value.copy(fcmToken = token)
                Log.d(TAG, "FCM Token: $token")
            } catch (e: Exception) {
                Log.e(TAG, "Error getting FCM token", e)
                _uiState.value = _uiState.value.copy(
                    error = "Failed to initialize push notifications: ${e.message}"
                )
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                
                val topics = topicRepository.getTopics()
                
                // Combine topics with subscription status
                topicRepository.getSubscribedTopics().collect { subscribedTopics ->
                    val topicStates = topics.map { topic ->
                        TopicSubscriptionState(
                            topic = topic,
                            isSubscribed = subscribedTopics.contains(topic.id)
                        )
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        topics = topicStates,
                        error = null
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading topics", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load topics: ${e.message}"
                )
            }
        }
    }

    fun toggleTopicSubscription(topicId: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isProcessing = true)
                
                val currentState = _uiState.value.topics.find { it.topic.id == topicId }
                val isCurrentlySubscribed = currentState?.isSubscribed ?: false
                
                val success = if (isCurrentlySubscribed) {
                    topicRepository.unsubscribeFromTopic(topicId)
                } else {
                    topicRepository.subscribeToTopic(topicId)
                }
                
                if (success) {
                    // Update UI state immediately for better UX
                    val updatedTopics = _uiState.value.topics.map { topicState ->
                        if (topicState.topic.id == topicId) {
                            topicState.copy(isSubscribed = !isCurrentlySubscribed)
                        } else {
                            topicState
                        }
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        topics = updatedTopics,
                        isProcessing = false,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        error = "Failed to ${if (isCurrentlySubscribed) "unsubscribe from" else "subscribe to"} $topicId"
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error toggling subscription", e)
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    error = "Error toggling subscription: ${e.message}"
                )
            }
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun refreshTopics() {
        loadData()
    }

    companion object {
        private const val TAG = "MainViewModel"
    }
}