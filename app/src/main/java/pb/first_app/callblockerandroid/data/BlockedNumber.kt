
package pb.first_app.callblockerandroid.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "blocked_numbers",
    indices = [Index(value = ["phoneNumber"], unique = true)]
)
data class BlockedNumber(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val phoneNumber: String,

    val title: String? = null,

    val note: String? = null,

    @ColumnInfo(defaultValue = "0")
    val addedAt: Long = System.currentTimeMillis()
)
