package com.ute.techdash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.ui.notificaciones.TokenFcmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificacionesViewModel(
    private val tokenRepo: TokenFcmRepository = TokenFcmRepository()
) : ViewModel() {

    private val _token = MutableStateFlow("")
    val token: StateFlow<String> = _token.asStateFlow()

    private val _suscripciones = MutableStateFlow(setOf<String>())
    val suscripciones: StateFlow<Set<String>> = _suscripciones.asStateFlow()

    init {
        viewModelScope.launch {
            _token.value = tokenRepo.obtenerToken() ?: ""
        }
    }

    fun toggleTopic(topic: String, suscribir: Boolean) {
        viewModelScope.launch {
            if (suscribir) {
                tokenRepo.suscribirA(topic)
                _suscripciones.update { it + topic }
            } else {
                tokenRepo.desuscribirDe(topic)
                _suscripciones.update { it - topic }
            }
        }
    }

    fun registrarTokenCopiado(valor: String) {
        println("Token copiado: $valor")
    }

    companion object {
        fun factory(repo: TokenFcmRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NotificacionesViewModel(repo) as T
                }
            }
    }
}