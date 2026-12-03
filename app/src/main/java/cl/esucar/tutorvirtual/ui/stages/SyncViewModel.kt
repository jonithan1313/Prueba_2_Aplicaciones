package cl.esucar.tutorvirtual.ui.stages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esucar.tutorvirtual.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Estado de la sincronización con la API REST (HU-11). */
sealed interface SyncState {
    data object Loading : SyncState
    data object Success : SyncState
    data class Error(val message: String) : SyncState
}

class SyncViewModel(private val content: ContentRepository) : ViewModel() {
    private val _state = MutableStateFlow<SyncState>(SyncState.Loading)
    val state: StateFlow<SyncState> = _state.asStateFlow()

    init { retry() }

    fun retry() {
        _state.value = SyncState.Loading
        viewModelScope.launch {
            _state.value = content.syncFromApi().fold(
                onSuccess = { SyncState.Success },
                onFailure = { SyncState.Error(messageFor(it)) }
            )
        }
    }

    private fun messageFor(e: Throwable): String = when (e) {
        is UnknownHostException, is ConnectException, is SocketTimeoutException ->
            "No hay conexión con el servidor."
        is HttpException -> "El servidor respondió con error " + e.code() + "."
        else -> "No se pudo actualizar el contenido."
    }
}