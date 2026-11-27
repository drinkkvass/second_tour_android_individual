package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

/** A3. Логика загрузки и обновления данных пропуска. */
class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = mutableState
    private var started = false
    private var loading = false

    fun start() {
        if (started || loading) return
        started = true
        loading = true
        scope.launch {
            val result = runCatching { repository.load() }.getOrElse { Result.failure(it) }
            loading = false
            result.fold(
                onSuccess = { mutableState.value = PassScreenState.Content(it, false, false) },
                onFailure = { mutableState.value = PassScreenState.InitialError(it.message?.takeIf(String::isNotBlank) ?: "Не удалось загрузить пропуск") },
            )
        }
    }

    fun refresh() {
        val current = mutableState.value as? PassScreenState.Content ?: return
        if (loading) return
        loading = true
        mutableState.value = current.copy(isRefreshing = true)
        scope.launch {
            val result = runCatching { repository.load() }.getOrElse { Result.failure(it) }
            loading = false
            result.fold(
                onSuccess = { mutableState.value = PassScreenState.Content(it, false, false) },
                onFailure = { mutableState.value = current.copy(isRefreshing = false, isOffline = true) },
            )
        }
    }

    fun retry() {
        if (mutableState.value !is PassScreenState.InitialError || loading) return
        mutableState.value = PassScreenState.InitialLoading
        loading = true
        scope.launch {
            val result = runCatching { repository.load() }.getOrElse { Result.failure(it) }
            loading = false
            result.fold(
                onSuccess = { mutableState.value = PassScreenState.Content(it, false, false) },
                onFailure = { mutableState.value = PassScreenState.InitialError(it.message?.takeIf(String::isNotBlank) ?: "Не удалось загрузить пропуск") },
            )
        }
    }
}
