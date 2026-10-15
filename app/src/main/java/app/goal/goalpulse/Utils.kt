package app.goal.goalpulse

import app.goal.goalpulse.data.model.liveMatch.LiveMatches
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton



private val topLeagueIds = listOf(
    2,   // Champions League
    3,   // Europa League
    39,  // Premier League
    140, // La Liga
    78,  // Bundesliga
    135, // Serie A
    61   // Ligue 1
)



@Singleton
class QuotaManager @Inject constructor() {
    private val _remaining = MutableStateFlow(100)
    val remaining = _remaining.asStateFlow()
    private val MIN_RESERVE = 10

    fun update(remaining: Int?) {
        remaining?.let { _remaining.value = it }
    }

    fun isQuotaLow(): Boolean = _remaining.value <= MIN_RESERVE
}

data class DateItem(val apiDate: String, val displayLabel: String)
object Utils {

    fun sortMatchesByLeague(matches: List<LiveMatches>): List<LiveMatches> {
        return matches.sortedWith(
            compareBy<LiveMatches> { match ->
                // If the league is in our top list, use its index as priority (0, 1, 2...)
                // Otherwise, give it a high number so it goes to the bottom
                val priority = topLeagueIds.indexOf(match.league.id)
                if (priority == -1) Int.MAX_VALUE else priority
            }.thenBy { it.league.name }.thenBy { it.league.country } // Secondarily sort alphabetically by league name
        )
    }

    fun getGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Goodnight"
        }
    }

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun getDateOptions(): List<DateItem> {
        val apiFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val labelFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())

        return (0 downTo -10).map { offset -> // Last 10 days
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, offset)

            val apiDate = apiFormat.format(calendar.time)
            val label = when (offset) {
                0 -> "Today"
                -1 -> "Yesterday"
                else -> labelFormat.format(calendar.time)
            }
            DateItem(apiDate, label)
        }
    }
}

sealed interface NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>
    data class Error(val message: String, val exception: Throwable? = null) : NetworkResult<Nothing>
    object Loading : NetworkResult<Nothing>
}

// Helper to make "Chelsea 2 - 3 Arsenal" into usable parts
data class ParsedTitle(val homeShort: String, val score: String, val awayShort: String)

fun parseScoreBatTitle(title: String): ParsedTitle {
    // ScoreBat separates teams with a hyphen, e.g., "Arsenal - Chelsea"
    val parts = title.split("-")

    if (parts.size == 2) {
        val homeName = parts[0].trim()
        val awayName = parts[1].trim()

        // Safely take up to 3 letters
        val home = if (homeName.length >= 3) homeName.take(3).uppercase() else homeName.uppercase()
        val away = if (awayName.length >= 3) awayName.take(3).uppercase() else awayName.uppercase()

        // Since ScoreBat doesn't provide the score in the main feed, we use "VS"
        return ParsedTitle(home, "VS", away)
    }

    // Fallback if the title format is totally unexpected
    return ParsedTitle("HOM", "VS", "AWA")
}

// Simple date formatter for ScoreBat's ISO date string
fun formatScoreBatDate(dateStr: String): String {
    return try {
        // Assume dateStr is "2024-08-16T18:00:00Z"
        val datePart = dateStr.take(10) // "2024-08-16"
        val parts = datePart.split("-")
        if (parts.size == 3) {
            val monthMap = arrayOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            "${parts[2]} ${monthMap[parts[1].toInt()]}" // "16 Aug"
        } else {
            dateStr
        }
    } catch (e: Exception) {
        "Recent"
    }
}