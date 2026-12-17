package cl.duoc.clorocontrol

import android.app.Application
import cl.duoc.clorocontrol.data.local.CloroControlDatabase
import cl.duoc.clorocontrol.data.notifications.AlertNotificationManager
import cl.duoc.clorocontrol.data.network.ConnectivityObserver
import cl.duoc.clorocontrol.data.preferences.SessionStore
import cl.duoc.clorocontrol.data.remote.CloroApiServicesFactory
import cl.duoc.clorocontrol.data.repository.AuthRepository
import cl.duoc.clorocontrol.data.repository.ExternalPostsRepository
import cl.duoc.clorocontrol.data.repository.ChlorineRepository
import cl.duoc.clorocontrol.data.sync.SyncScheduler

class CloroControlApplication : Application() {
    val database by lazy { CloroControlDatabase.getInstance(this) }
    val repository by lazy { ChlorineRepository(database, applicationContext) }
    val sessionStore by lazy { SessionStore(this) }
    val apiServices by lazy { CloroApiServicesFactory.create(sessionStore) }
    val authRepository by lazy { AuthRepository(apiServices.users) }
    val externalPostsRepository by lazy { ExternalPostsRepository(apiServices.external) }
    val connectivityObserver by lazy { ConnectivityObserver(this) }

    override fun onCreate() {
        super.onCreate()
        AlertNotificationManager.createChannel(this)
        SyncScheduler.enqueuePeriodic(this)
    }
}
