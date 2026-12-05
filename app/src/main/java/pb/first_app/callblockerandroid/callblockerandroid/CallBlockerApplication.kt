
package pb.first_app.callblockerandroid.app

import android.app.Application
import androidx.room.Room
import pb.first_app.callblockerandroid.data.AppDatabase

class CallBlockerApplication : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "call_blocker_database"
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }
}
