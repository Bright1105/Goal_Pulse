package app.goal.goalpulse.data.repository

import android.util.Log
import app.goal.goalpulse.NetworkResult
import app.goal.goalpulse.QuotaManager
import app.goal.goalpulse.Utils
import app.goal.goalpulse.data.model.BaseResponse
import app.goal.goalpulse.data.model.highlight.ScoreBatResponse
import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import app.goal.goalpulse.data.model.matchDetails.MatchEvent
import app.goal.goalpulse.data.model.matchDetails.MatchStatisticsResponse
import com.google.firebase.firestore.FirebaseFirestore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

interface GoalRepository {

    suspend fun fetchMatchStats(fixtureId: Int): NetworkResult<List<MatchStatisticsResponse>>
    suspend fun fetchMatchEvent(fixtureId: Int): NetworkResult<List<MatchEvent>>
    suspend fun fetchLiveMatches(): NetworkResult<List<LiveMatches>>
    suspend fun fetchMatchesByDate(date: String): NetworkResult<List<LiveMatches>>

    suspend fun fetchHighLights(): NetworkResult<ScoreBatResponse>

    fun getCachedMatchById(fixtureId: Int): LiveMatches?
}

private const val TAG = "Repository"

class GoalRepositoryImpl @Inject constructor(
    private val client: HttpClient,
    private val firestore: FirebaseFirestore,
    private val quotaManager: QuotaManager
) : GoalRepository {

    private var cachedHighlights: ScoreBatResponse? = null

    private val liveMutex = Mutex()
    private val resultMutex = Mutex()
    private var cachedLive: List<LiveMatches>? = null

    private val cachedEvents = mutableMapOf<Int, List<MatchEvent>>()
    private val cachedStats = mutableMapOf<Int, List<MatchStatisticsResponse>>()
    private val cachedResults = mutableMapOf<String, List<LiveMatches>>()

    override suspend fun fetchLiveMatches(): NetworkResult<List<LiveMatches>> = liveMutex.withLock {
        if (quotaManager.isQuotaLow()) return NetworkResult.Error("API Quota Low - Updates Paused")

        try {
            val response = client.get("https://v3.football.api-sports.io/fixtures?live=all") {
                header("x-apisports-key", Goal_Pulse.app.BuildConfig.API_SPORTS_KEY)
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

        val liveStatusCodes = listOf("1H", "2H", "HT", "ET", "P", "BT")

        cachedResults[date]?.let { match ->
            val hasLiveMatch = match.any { it.fixture.status.short in liveStatusCodes }
            if (!hasLiveMatch) return NetworkResult.Success(match)
        }

        try {
            val doc = firestore.collection(MATCH_RESULT).document(date).get().await()

            if (doc.exists()) {
                val lastUpdated = doc.getLong(TIMESTAMP) ?: 0L
                val jsonString = doc.getString(DATA) ?: ""


                val matches = Json.decodeFromString<List<LiveMatches>>(jsonString)

                // Old dates are permanent. Today expires in 30 mins.
                val hasLiveMatch = matches.any { it.fixture.status.short in liveStatusCodes }
                val isToday = date == Utils.getTodayDateString()
                val isExpired =
                    isToday && (System.currentTimeMillis() - lastUpdated > 30.minutes.inWholeMilliseconds)

                if (!isExpired && !hasLiveMatch) {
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
                header("x-apisports-key", Goal_Pulse.app.BuildConfig.API_SPORTS_KEY)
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

    override suspend fun fetchMatchEvent(fixtureId: Int): NetworkResult<List<MatchEvent>> {
        // 1. Return cached events instantly if we already fetched them for this match
        cachedEvents[fixtureId]?.let { return NetworkResult.Success(it) }

        if (quotaManager.isQuotaLow()) return NetworkResult.Error("API Quota Low - Cannot load events")

        return try {
            // 2. Correct Endpoint for Events
            val response = client.get("https://v3.football.api-sports.io/fixtures/events") {
                header("x-apisports-key", Goal_Pulse.app.BuildConfig.API_SPORTS_KEY)
                parameter("fixture", fixtureId) // Pass the specific match ID
            }

            quotaManager.update(response.headers["x-ratelimit-requests-remaining"]?.toIntOrNull())

            val base = response.body<BaseResponse<List<MatchEvent>>>()

            if (base.errors.isNotEmpty()) {
                NetworkResult.Error(base.errors.first())
            } else {
                // 3. Save to cache and return
                cachedEvents[fixtureId] = base.response
                NetworkResult.Success(base.response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Failed to load events: ${e.localizedMessage}", e)
        }
    }

    override suspend fun fetchMatchStats(fixtureId: Int): NetworkResult<List<MatchStatisticsResponse>> {
        // 1. Return cached stats instantly
        cachedStats[fixtureId]?.let { return NetworkResult.Success(it) }

        if (quotaManager.isQuotaLow()) return NetworkResult.Error("API Quota Low - Cannot load statistics")

        return try {
            // 2. Correct Endpoint for Statistics
            val response = client.get("https://v3.football.api-sports.io/fixtures/statistics") {
                header("x-apisports-key", Goal_Pulse.app.BuildConfig.API_SPORTS_KEY)
                parameter("fixture", fixtureId) // Pass the specific match ID
            }

            quotaManager.update(response.headers["x-ratelimit-requests-remaining"]?.toIntOrNull())

            val base = response.body<BaseResponse<List<MatchStatisticsResponse>>>()

            if (base.errors.isNotEmpty()) {
                NetworkResult.Error(base.errors.first())
            } else {
                // 3. Save to cache and return
                cachedStats[fixtureId] = base.response
                NetworkResult.Success(base.response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Failed to load statistics: ${e.localizedMessage}", e)
        }
    }


    override fun getCachedMatchById(fixtureId: Int): LiveMatches? {
        cachedLive?.find { it.fixture.id == fixtureId }?.let { return it }

        for (matches in cachedResults.values) {
            matches.find { it.fixture.id == fixtureId }?.let {  return it }
        }

        return null
    }

    override suspend fun fetchHighLights(): NetworkResult<ScoreBatResponse> {
        cachedHighlights?.let { return NetworkResult.Success(it) }

        return try {
            val response = client.get("https://www.scorebat.com/video-api/v3/feed/") {
                parameter("token", Goal_Pulse.app.BuildConfig.SCOREBAT_TOKEN)
            }

            val data = response.body<ScoreBatResponse>()

            cachedHighlights = data
            NetworkResult.Success(data)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch ScoreBat Highlights", e)

            // Fallback to cache if possible
            cachedHighlights?.let {
                NetworkResult.Success(it)
            } ?: NetworkResult.Error("Failed to load highlights. Please check your connection.", e)
        }
    }

    companion object {

        private const val MATCH_RESULT = "match_results"
        private const val TIMESTAMP = "timestamp"
        private const val DATA = "data"
    }
}