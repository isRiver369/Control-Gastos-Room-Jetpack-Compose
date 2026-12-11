package com.riveraisrael.gastospersonales

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GastoViewmodel(application: Application) : AndroidViewModel(application) {
    private val repository = GastoRepository(
        AppDatabase.getDatabase(application).gastoDao()
    )

    // exponer lista
    val gastos: StateFlow<List<Gasto>> = repository.gastos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // exponer totalPendiente
    val totalPendiete: StateFlow<Double> = repository.totalPendientes
        .map { it ?: 0.0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0.0
        )

    // funciones viewmodel
    fun agregar(descripcion: String, monto: Double, categoria: String) {
        viewModelScope.launch {
            repository.insertar(
                Gasto(
                    descripcion = descripcion.trim(),
                    monto = monto,
                    categoria = categoria
                )
            )
        }
    }

    fun cambiarPagado(gasto: Gasto, pagado: Boolean) {
        viewModelScope.launch {
            repository.actualizar(gasto.copy(pagado = pagado))
        }
    }

    fun eliminar(gasto: Gasto) {
        viewModelScope.launch {
            repository.eliminar(gasto)
        }
    }
}