package com.cibertec.dannyjoyoexament2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName="gastos")
data class Gastos (
    @PrimaryKey(autoGenerate=true)
    val id:Int = 0,
    val monto: Double,
    val descripcion: String,
    val fecha: Long,
    val categoria: String,
)