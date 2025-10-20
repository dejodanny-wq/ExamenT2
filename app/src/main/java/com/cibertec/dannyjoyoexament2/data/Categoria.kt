package com.cibertec.dannyjoyoexament2.data

import androidx.compose.ui.graphics.Color

sealed class Categoria(
    val nombre: String,
    val icono: String,
    val color: Color,
    val limiteMensual: Double
) {
    object Alimentacion : Categoria("Alimentación", "🍽️", Color(0xFF4CAF50), 800.00)
    object Transporte : Categoria("Transporte", "🚌", Color(0xFF2196F3), 300.00)
    object Entretenimiento : Categoria("Entretenimiento", "🎬", Color(0xFF9C27B0), 200.00)
    object Vivienda : Categoria("Vivienda", "🏠", Color(0xFFF44336), 1500.00)
    object Salud : Categoria("Salud", "💊", Color(0xFFE91E63), 400.00)
    object Cafe : Categoria("Café/Bebidas", "☕", Color(0xFF795548), 150.00)
    object Compras : Categoria("Compras", "🛒", Color(0xFFFF9800), 500.00)
    object Otros : Categoria("Otros", "📦", Color(0xFF9E9E9E), 300.00)
}

val categoriasDisponibles = listOf(
    Categoria.Alimentacion,
    Categoria.Transporte,
    Categoria.Entretenimiento,
    Categoria.Vivienda,
    Categoria.Salud,
    Categoria.Cafe,
    Categoria.Compras,
    Categoria.Otros
)

fun obtenerCategoriaPorNombre(nombre: String): Categoria? {
    return categoriasDisponibles.find { it.nombre == nombre }
}