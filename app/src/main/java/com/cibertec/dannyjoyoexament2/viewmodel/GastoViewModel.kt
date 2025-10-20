package com.cibertec.dannyjoyoexament2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cibertec.dannyjoyoexament2.data.Gastos
import com.cibertec.dannyjoyoexament2.data.obtenerCategoriaPorNombre
import com.cibertec.dannyjoyoexament2.repository.GastosRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class GastoViewModel(private val repository: GastosRepository) : ViewModel() {

    val gastos: StateFlow<List<Gastos>> = repository.getAllGastos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    fun insertGastoConValidacion(gasto: Gastos) {
        viewModelScope.launch {
            val categoria = obtenerCategoriaPorNombre(gasto.categoria)
            var totalAnteriorMes = 0.0

            // 1. OBTENEMOS el total del mes ANTES de insertar el nuevo gasto
            if (categoria != null && categoria.limiteMensual > 0) {
                val calendar = Calendar.getInstance().apply { timeInMillis = gasto.fecha }
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                val inicioMes = calendar.timeInMillis
                calendar.add(Calendar.MONTH, 1)
                val finMes = calendar.timeInMillis
                totalAnteriorMes = repository.getTotalPorCategoriaEnMes(gasto.categoria, inicioMes, finMes)
            }

            // 2. INSERTAMOS el nuevo gasto
            repository.insertarGasto(gasto)
            _snackbarEvent.emit("✓ Gasto guardado correctamente")

            // 3. VALIDAMOS si el nuevo total supera el límite y emitimos la advertencia si es necesario
            if (categoria != null && categoria.limiteMensual > 0) {
                val nuevoTotal = totalAnteriorMes + gasto.monto
                if (nuevoTotal > categoria.limiteMensual) {
                    val advertencia = "⚠️ Has excedido el límite de ${categoria.nombre}: S/${String.format("%.2f", nuevoTotal)} de S/${String.format("%.2f", categoria.limiteMensual)}"
                    _snackbarEvent.emit(advertencia)
                }
            }
        }
    }

    fun eliminarGastos(gastos: Gastos){
        viewModelScope.launch {
            repository.eliminarGasto(gastos)
            _snackbarEvent.emit("🗑️ Gasto eliminado")
        }
    }
}

class GastosViewModelFactory(private val repository: GastosRepository): ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GastoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GastoViewModel(repository) as T
        }
        throw IllegalArgumentException("View model desconocido")
    }
}