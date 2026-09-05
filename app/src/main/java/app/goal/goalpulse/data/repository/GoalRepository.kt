package app.goal.goalpulse.data.repository

import android.util.Log
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.QuotaManager
import app.goal.goalpulse.Utils
import app.goal.goalpulse.data.model.BaseResponse
import app.goal.goalpulse.data.model.Match
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import com.google.firebase.firestore.FirebaseFirestore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Dispatcher
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

interface GoalRepository {
    suspend fun fetchLiveMatches(): NetworkResult<List<LiveMatches>>
    suspend fun fetchMatchesByDate(date: String): NetworkResult<List<LiveMatches>>
}

private const val TAG = "Repository"

class GoalRepositoryImpl @Inject constructor(
    private val client: HttpClient,
    private val firestore: FirebaseFirestore,
    private val quotaManager: QuotaManager
) : GoalRepository {
    private val apiKey = "83b222b695be593f8eb93a20e44e290e"

    private val liveMutex = Mutex()
    private val resultMutex = Mutex()
    private var cachedLive: List<LiveMatches>? = null
    private val cachedResults = mutableMapOf<String, List<LiveMatches>>()

    override suspend fun fetchLiveMatches(): NetworkResult<List<LiveMatches>> = liveMutex.withLock {
        if (quotaManager.isQuotaLow()) return NetworkResult.Error("API Quota Low - Updates Paused")

        try {
            val response = client.get("https://v3.football.api-sports.io/fixtures?live=all") {
                header("x-apisports-key", apiKey)
            }

            quotaManager.update(response.headers["x-ratelimit-requests-remaining"]?.toIntOrNull())

            val base = response.body<BaseResponse<List<LiveMatches>>>()
            if (base.errors.isNotEmpty()) {
                NetworkResult.Error(base.errors.first())
            } else {
                cachedLive = base.response
                NetworkResult.Success(base.response)
            }

        } catch (e: Exception) {
            cachedLive?.let { NetworkResult.Success(it) } ?: NetworkResult.Error("Offline", e)
        }
    }

    override suspend fun fetchMatchesByDate(date: String): NetworkResult<List<LiveMatches>> = resultMutex.withLock {
        cachedResults[date]?.let { return NetworkResult.Success(it) }

        try {
            val doc = firestore.collection(MATCH_RESULT).document(date).get().await()

            if (doc.exists()) {
                val lastUpdated = doc.getLong(TIMESTAMP) ?: 0L
                val jsonString = doc.getString(DATA) ?: ""


                val matches = Json.decodeFromString<List<LiveMatches>>(jsonString)

                // Old dates are permanent. Today expires in 30 mins.
                val isToday = date == Utils.getTodayDateString()
                val isExpired =
                    isToday && (System.currentTimeMillis() - lastUpdated > 30.minutes.inWholeMilliseconds)

                if (!isExpired) {
                    cachedResults[date] = matches
                    return NetworkResult.Success(matches)
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Firestore cache corrupt for $date, falling back to network", e)
            cachedResults[date]?.let {
                NetworkResult.Success(it) // Return stale data on error
            } ?: NetworkResult.Error("Unable to load results. Please check your connection.", e)
        }

        if (quotaManager.isQuotaLow()) return NetworkResult.Error("API Quota low. Showing last cached data.")

        return try {
            val response = client.get("https://v3.football.api-sports.io/fixtures") {
                header("x-apisports-key", apiKey)
                parameter("date", date)
            }

            quotaManager.update(response.headers["x-ratelimit-requests-remaining"]?.toIntOrNull())

            val apiData = response.body<BaseResponse<List<LiveMatches>>>().response

            val firestoreData = mapOf(
                DATA to Json.encodeToString(apiData),
                TIMESTAMP to System.currentTimeMillis()
            )
            firestore.collection(MATCH_RESULT).document(date).set(firestoreData)

            cachedResults[date] = apiData
            NetworkResult.Success(apiData)
        } catch (e: Exception) {
            Log.e(TAG, "api ${e.localizedMessage}, falling back to network", e)
            cachedResults[date]?.let {
                NetworkResult.Success(it) // Return stale data on error
            } ?: NetworkResult.Error("Unable to load results. Please check your connection.", e)
        }
    }

    companion object {

        private const val MATCH_RESULT = "match_results"
        private const val TIMESTAMP = "timestamp"
        private const val DATA = "data"
    }
}