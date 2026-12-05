
package pb.first_app.callblockerandroid.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [BlockedNumber::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun blockedNumberDao(): BlockedNumberDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE blocked_numbers ADD COLUMN title TEXT"
                )

                database.execSQL(
                    "ALTER TABLE blocked_numbers ADD COLUMN note TEXT"
                )

                database.execSQL(
                    "ALTER TABLE blocked_numbers ADD COLUMN addedAt INTEGER NOT NULL DEFAULT 0"
                )

                database.execSQL(
                    "UPDATE blocked_numbers SET addedAt = ${System.currentTimeMillis()} WHERE addedAt = 0"
                )
            }
        }
    }
}
