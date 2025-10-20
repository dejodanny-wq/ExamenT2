package com.cibertec.dannyjoyoexament2.repository

import com.cibertec.dannyjoyoexament2.data.DaoGastos
import com.cibertec.dannyjoyoexament2.data.Gastos
import kotlinx.coroutines.flow.Flow

class GastosRepository (private val dao: DaoGastos){

    fun getAllGastos(): Flow<List<Gastos>> = dao.getAllGastos()

    fun getTotalDeGastos(): Flow<Double> = dao.getTotalDeGastos()


    suspend fun getTotalPorCategoriaEnMes(categoria: String, inicioMes: Long, finMes: Long): Double {
        return dao.getTotalPorCategoriaEnMes(categoria, inicioMes, finMes) ?: 0.0
    }

    suspend fun insertarGasto(gastos: Gastos) = dao.insertarGasto(gastos)

    suspend fun eliminarGasto(gastos: Gastos) = dao.deleteGasto(gastos)
}