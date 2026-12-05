
package pb.first_app.callblockerandroid.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import pb.first_app.callblockerandroid.data.BlockListRepository
import pb.first_app.callblockerandroid.data.BlockedNumber
import pb.first_app.callblockerandroid.data.BlockedNumberSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BlockListViewModel(
    private val repository: BlockListRepository
) : ViewModel() {

    val sortOrder = MutableStateFlow(
        BlockedNumberSort.NEWEST_FIRST
    )

    val blockedNumbers = sortOrder
        .combine(repository.getAllBlockedNumbers()) { sort, numbers ->
            when (sort) {
                BlockedNumberSort.NEWEST_FIRST ->
                    numbers.sortedByDescending { it.addedAt }

                BlockedNumberSort.OLDEST_FIRST ->
                    numbers.sortedBy { it.addedAt }

                BlockedNumberSort.TITLE_A_TO_Z ->
                    numbers.sortedWith(
                        compareBy(String.CASE_INSENSITIVE_ORDER) {
                            it.title.orEmpty()
                        }
                    )

                BlockedNumberSort.TITLE_Z_TO_A ->
                    numbers.sortedWith(
                        compareByDescending(String.CASE_INSENSITIVE_ORDER) {
                            it.title.orEmpty()
                        }
                    )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds = _selectedIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    fun setSortOrder(sort: BlockedNumberSort) {
        sortOrder.value = sort
    }

    fun toggleSelection(id: Long) {
        _selectedIds.value = _selectedIds.value.let { selected ->
            if (id in selected) selected - id else selected + id
        }
    }

    fun selectAll() {
        _selectedIds.value = blockedNumbers.value.map { it.id }.toSet()
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    // Compatibility with the current Add Number screen.
    fun addNumber(number: String, onResult: (String) -> Unit) {
        addNumber(number, null, null, onResult)
    }

    fun addNumber(
        number: String,
        title: String?,
        note: String?,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val normalized = normalizeNumber(number)

                if (normalized == null) {
                    onResult(
                        "Enter a valid number without spaces or extra symbols"
                    )
                    return@launch
                }

                if (repository.isNumberBlocked(normalized)) {
                    onResult("Number is already in the list")
                    return@launch
                }

                repository.addNumber(
                    number = normalized,
                    title = title,
                    note = note?.take(100)
                )

                onResult(
                    if (normalized.length == 12 &&
                        normalized.startsWith("91") &&
                        number.filter { it.isDigit() }.length == 10
                    ) {
                        "Number saved with country code 91"
                    } else {
                        "Number saved"
                    }
                )
            } catch (e: Exception) {
                onResult("Unable to add number")
            }
        }
    }

    fun editNumber(
        original: BlockedNumber,
        number: String,
        title: String?,
        note: String?,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val normalized = normalizeNumber(number)

                if (normalized == null) {
                    onResult(
                        "Enter a valid number without spaces or extra symbols"
                    )
                    return@launch
                }

                if (normalized != original.phoneNumber &&
                    repository.isNumberBlocked(normalized)
                ) {
                    onResult("Number is already in the list")
                    return@launch
                }

                repository.updateNumber(
                    original.copy(
                        phoneNumber = normalized,
                        title = title?.trim()?.takeIf { it.isNotEmpty() },
                        note = note?.trim()?.take(100)
                            ?.takeIf { it.isNotEmpty() }
                    )
                )

                onResult("Entry updated")
            } catch (e: Exception) {
                onResult("Unable to update entry")
            }
        }
    }

    fun removeNumber(
        blockedNumber: BlockedNumber,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.removeNumber(blockedNumber.id)
                _selectedIds.value -= blockedNumber.id
                onResult("Number removed successfully")
            } catch (e: Exception) {
                onResult("Unable to remove number")
            }
        }
    }

    fun removeSelected(onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val ids = _selectedIds.value.toList()
                repository.removeNumbers(ids)
                _selectedIds.value = emptySet()
                onResult("Selected entries deleted")
            } catch (e: Exception) {
                onResult("Unable to delete selected entries")
            }
        }
    }

    private fun normalizeNumber(input: String): String? {
        val validCharacters = input.all {
            it in '0'..'9' ||
                    it == '+' ||
                    it == '-' ||
                    it == '(' ||
                    it == ')'
        }

        val plusIsValid =
            input.count { it == '+' } <= 1 &&
                    (!input.contains('+') || input.startsWith('+'))

        if (!validCharacters || !plusIsValid) return null

        val digits = input.filter { it in '0'..'9' }
        if (digits.isEmpty()) return null

        return if (digits.length == 10) "91$digits" else digits
    }
}
