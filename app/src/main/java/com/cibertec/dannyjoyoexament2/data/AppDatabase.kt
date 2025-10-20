package com.cibertec.dannyjoyoexament2.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Gastos::class], version= 1, exportSchema = false)
abstract class AppDatabase: RoomDatabase() {

    abstract fun daoGastos(): DaoGastos

}