package app.goal.goalpulse

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton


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