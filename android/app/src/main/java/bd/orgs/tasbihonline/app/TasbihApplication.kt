package bd.orgs.tasbihonline.app

import android.app.Application
import bd.orgs.tasbihonline.app.data.db.TasbihDatabaseHelper
import bd.orgs.tasbihonline.app.data.local.OfflineQuranRepository
import bd.orgs.tasbihonline.app.data.local.PreferencesRepository
import bd.orgs.tasbihonline.app.data.repository.TasbihRepository
import bd.orgs.tasbihonline.app.util.FeedbackController
import bd.orgs.tasbihonline.app.util.NetworkMonitor

/** Application container holding lazy singletons scoped to the process lifecycle. */
class TasbihApplication : Application() {

    val databaseHelper: TasbihDatabaseHelper by lazy { TasbihDatabaseHelper(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val offlineQuranRepository: OfflineQuranRepository by lazy { OfflineQuranRepository(this) }
    val tasbihRepository: TasbihRepository by lazy {
        TasbihRepository(databaseHelper, preferencesRepository)
    }
    val feedbackController: FeedbackController by lazy { FeedbackController(this) }
    val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(this) }

    override fun onTerminate() {
        super.onTerminate()
        feedbackController.release()
        networkMonitor.unregister()
    }
}
