// viewmodel/UiState_mp.kt
package com.ute.catalogo.viewmodel

sealed class UiState_mp<out T> {
    object Loading : UiState_mp<Nothing>()
    data class Success<T>(val data: T) : UiState_mp<T>()
    data class Error(val message: String) : UiState_mp<Nothing>()
}