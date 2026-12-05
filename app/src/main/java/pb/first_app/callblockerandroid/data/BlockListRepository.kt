
package pb.first_app.callblockerandroid.data

import kotlinx.coroutines.flow.Flow

enum class BlockedNumberSort {
    NEWEST_FIRST,
    OLDEST_FIRST,
    TITLE_A_TO_Z,
    TITLE_Z_TO_A
}

class BlockListRepository(
    private val dao: BlockedNumberDao
) {

    fun getAllBlockedNumbers(): Flow<List<BlockedNumber>> {
        return dao.getAllBlockedNumbers()
    }

    fun getNumbersSorted(sort: BlockedNumberSort): Flow<List<BlockedNumber>> {
        return when (sort) {
            BlockedNumberSort.NEWEST_FIRST ->
                dao.getAllBlockedNumbers()

            BlockedNumberSort.OLDEST_FIRST ->
                dao.getAllOldestFirst()

            BlockedNumberSort.TITLE_A_TO_Z ->
                dao.getAllTitleAscending()

            BlockedNumberSort.TITLE_Z_TO_A ->
                dao.getAllTitleDescending()
        }
    }

    suspend fun addNumber(
        number: String,
        title: String? = null,
        note: String? = null
    ) {
        dao.insert(
            BlockedNumber(
                phoneNumber = number,
                title = title?.trim()?.takeIf { it.isNotEmpty() },
                note = note?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun updateNumber(blockedNumber: BlockedNumber) {
        dao.update(
            blockedNumber.copy(
                title = blockedNumber.title
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() },
                note = blockedNumber.note
                    ?.trim()
                    ?.take(100)
                    ?.takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun removeNumber(id: Long) {
        dao.deleteById(id)
    }

    suspend fun removeNumbers(ids: List<Long>) {
        if (ids.isNotEmpty()) {
            dao.deleteByIds(ids)
        }
    }

    suspend fun isNumberBlocked(number: String): Boolean {
        return dao.isNumberBlocked(number)
    }
}
