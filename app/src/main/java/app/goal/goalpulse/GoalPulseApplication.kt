package app.goal.goalpulse

import android.app.Application
import app.goal.goalpulse.data.AppContainer
import app.goal.goalpulse.data.DefaultAppContainer


class GoalPulseApplication : Application() {

    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()

        container = DefaultAppContainer(this)
    }
}