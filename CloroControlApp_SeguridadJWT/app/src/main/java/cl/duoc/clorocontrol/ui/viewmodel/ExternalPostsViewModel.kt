package cl.duoc.clorocontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.clorocontrol.data.remote.dto.ExternalPostDto
import cl.duoc.clorocontrol.data.repository.ExternalPostsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class ExternalPostsUiState(
    val posts: List<ExternalPostDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ExternalPostsViewModel(
    private val repository: ExternalPostsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExternalPostsUiState())
    val uiState: StateFlow<ExternalPostsUiState> = _uiState.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val posts = repository.getPosts()
                _uiState.update { it.copy(posts = posts, isLoading = false, error = null) }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                val message = when (error) {
                    is IOException -> "No se pudo obtener información. Verifica tu conexión a Internet."
                    else -> error.message ?: "No fue posible cargar los datos externos."
                }
                _uiState.update { it.copy(isLoading = false, error = message) }
            }
        }
    }
}
