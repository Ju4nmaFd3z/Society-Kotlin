package com.alanturing.society.feature.favoritos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.society.feature.favoritos.data.repository.FavoritoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// Lógica de la lista de favoritas. Solo lee Room, por eso funciona con el móvil sin conexión
@HiltViewModel
class FavoritosViewModel @Inject constructor(
    private val favoritoRepository: FavoritoRepository
) : ViewModel() {

    val estado: StateFlow<FavoritosUiState> = favoritoRepository.favoritas
        .map { piezas -> if (piezas.isEmpty()) FavoritosUiState.Vacia else FavoritosUiState.ConFavoritas(piezas) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritosUiState.Cargando)

    fun quitar(piezaId: String) {
        viewModelScope.launch { favoritoRepository.quitar(piezaId) }
    }
}
