package com.ute.catalogo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.Carrera
import com.ute.catalogo.model.carrerasDeMuestra
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class EstadoUi<out T> {
    object Cargando                       : EstadoUi<Nothing>()
    data class Exito<T>(val data: T)      : EstadoUi<T>()
    data class Fallo(val message: String) : EstadoUi<Nothing>()
}

class CarrerasViewModelRochaPaso2 : ViewModel() {


    private val _uiState = MutableStateFlow<EstadoUi<List<Carrera>>>(EstadoUi.Cargando)
    val uiState: StateFlow<EstadoUi<List<Carrera>>> = _uiState.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private var todasLasCarreras: List<Carrera> = emptyList()

    init { cargarCarreras() }

    fun cargarCarreras(simularError: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = EstadoUi.Cargando
            delay(800)

            if (simularError) {
                // En el Paso 5 esto vendrá de una excepción real de Retrofit
                _uiState.value = EstadoUi.Fallo("Error de conexión (simulado)")
                return@launch
            }

            try {
                todasLasCarreras = carrerasDeMuestra
                _uiState.value = EstadoUi.Exito(todasLasCarreras)
            } catch (e: Exception) {
                _uiState.value = EstadoUi.Fallo(e.message ?: "Error desconocido")
            }
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
        val actual = _uiState.value
        if (actual is EstadoUi.Exito) {
            _uiState.value = EstadoUi.Exito(
                if (query.isBlank()) todasLasCarreras
                else todasLasCarreras.filter {
                    it.nombre.contains(query, ignoreCase = true) ||
                            it.area.contains(query, ignoreCase = true)
                }
            )
        }
    }

    fun recargar() { cargarCarreras() }
}