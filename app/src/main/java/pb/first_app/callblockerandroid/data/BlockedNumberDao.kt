
package pb.first_app.callblockerandroid.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedNumberDao {

    @Insert
    suspend fun insert(blockedNumber: BlockedNumber)

    @Update
    suspend fun update(blockedNumber: BlockedNumber)

    @Query("SELECT * FROM blocked_numbers ORDER BY addedAt DESC, id DESC")
    fun getAllBlockedNumbers(): Flow<List<BlockedNumber>>

    @Query("SELECT * FROM blocked_numbers ORDER BY addedAt ASC, id ASC")
    fun getAllOldestFirst(): Flow<List<BlockedNumber>>

    @Query("""
        SELECT * FROM blocked_numbers
        ORDER BY COALESCE(title, '') COLLATE NOCASE ASC, phoneNumber ASC
    """)
    fun getAllTitleAscending(): Flow<List<BlockedNumber>>

    @Query("""
        SELECT * FROM blocked_numbers
        ORDER BY COALESCE(title, '') COLLATE NOCASE DESC, phoneNumber DESC
    """)
    fun getAllTitleDescending(): Flow<List<BlockedNumber>>

    @Query("DELETE FROM blocked_numbers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM blocked_numbers WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("SELECT EXISTS(SELECT 1 FROM blocked_numbers WHERE phoneNumber = :number)")
    suspend fun isNumberBlocked(number: String): Boolean
}
