// mp · Autor: Roberto Rocha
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

class CarrerasViewModel : ViewModel() {

    // Estado privado mutable — solo el ViewModel lo modifica
    private val _carreras = MutableStateFlow<List<Carrera>>(emptyList())
    // Estado público de solo lectura — la UI lo observa
    val carreras: StateFlow<List<Carrera>> = _carreras.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // Lista completa en memoria — la fuente de verdad local
    private var todasLasCarreras: List<Carrera> = emptyList()

    // init se ejecuta cuando el ViewModel se crea por primera vez
    init {
        cargarCarreras()
    }

    private fun cargarCarreras() {
        // viewModelScope.launch: coroutine segura atada al ViewModel
        viewModelScope.launch {
            _cargando.value = true
            delay(800) // simula latencia de red — en Paso 5 será una llamada real
            todasLasCarreras = carrerasDeMuestra
            _carreras.value = todasLasCarreras
            _cargando.value = false
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
        // Filtra la lista local sin llamar a la red
        _carreras.value = if (query.isBlank()) {
            todasLasCarreras
        } else {
            todasLasCarreras.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                        it.area.contains(query, ignoreCase = true)
            }
        }
    }

    fun recargar() { cargarCarreras() }
}