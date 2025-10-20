package com.cibertec.dannyjoyoexament2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DaoGastos {

    @Query("SELECT * FROM gastos ORDER BY fecha DESC")
    fun getAllGastos(): Flow<List<Gastos>>

    @Query("SELECT SUM(monto) FROM gastos")
    fun getTotalDeGastos():Flow<Double>

    @Query("SELECT SUM(monto) FROM gastos WHERE categoria = :categoria AND fecha >= :inicioMes AND fecha < :finMes")
    suspend fun getTotalPorCategoriaEnMes(categoria: String, inicioMes: Long, finMes: Long): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGasto(gastos: Gastos)

    @Delete
    suspend fun deleteGasto(gastos: Gastos)
}