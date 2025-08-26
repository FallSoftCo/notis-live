package com.notislive.app.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.messaging.FirebaseMessaging
import com.notislive.app.data.api.NotisApiService
import com.notislive.app.data.model.SubscriptionRequest
import com.notislive.app.data.model.Topic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "topic_prefs")

class TopicRepository(private val context: Context) {

    private val subscribedTopicsKey = stringSetPreferencesKey("subscribed_topics")
    
    private val apiService: NotisApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
            
        Retrofit.Builder()
            .baseUrl(NotisApiService.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NotisApiService::class.java)
    }

    suspend fun getTopics(): List<Topic> {
        return try {
            val response = apiService.getTopics()
            if (response.isSuccessful) {
                response.body()?.topics ?: emptyList()
            } else {
                Log.e(TAG, "Failed to fetch topics: ${response.errorBody()?.string()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching topics", e)
            emptyList()
        }
    }

    suspend fun subscribeToTopic(topicId: String): Boolean {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            val response = apiService.subscribeToTopics(
                SubscriptionRequest(token, listOf(topicId))
            )
            
            if (response.isSuccessful) {
                val result = response.body()?.results?.firstOrNull()
                if (result?.success == true) {
                    saveSubscribedTopic(topicId)
                    true
                } else {
                    Log.e(TAG, "Subscription failed: ${result?.error}")
                    false
                }
            } else {
                Log.e(TAG, "API call failed: ${response.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error subscribing to topic", e)
            false
        }
    }

    suspend fun unsubscribeFromTopic(topicId: String): Boolean {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            val response = apiService.unsubscribeFromTopics(
                SubscriptionRequest(token, listOf(topicId))
            )
            
            if (response.isSuccessful) {
                val result = response.body()?.results?.firstOrNull()
                if (result?.success == true) {
                    removeSubscribedTopic(topicId)
                    true
                } else {
                    Log.e(TAG, "Unsubscription failed: ${result?.error}")
                    false
                }
            } else {
                Log.e(TAG, "API call failed: ${response.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error unsubscribing from topic", e)
            false
        }
    }

    private suspend fun saveSubscribedTopic(topicId: String) {
        context.dataStore.edit { preferences ->
            val currentTopics = preferences[subscribedTopicsKey] ?: emptySet()
            preferences[subscribedTopicsKey] = currentTopics + topicId
        }
    }

    private suspend fun removeSubscribedTopic(topicId: String) {
        context.dataStore.edit { preferences ->
            val currentTopics = preferences[subscribedTopicsKey] ?: emptySet()
            preferences[subscribedTopicsKey] = currentTopics - topicId
        }
    }

    fun getSubscribedTopics(): Flow<Set<String>> {
        return context.dataStore.data.map { preferences ->
            preferences[subscribedTopicsKey] ?: emptySet()
        }
    }

    suspend fun isSubscribedToTopic(topicId: String): Boolean {
        return getSubscribedTopics().first().contains(topicId)
    }

    companion object {
        private const val TAG = "TopicRepository"
    }
}