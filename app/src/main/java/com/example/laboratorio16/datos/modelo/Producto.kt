package com.example.laboratorio16.datos.modelo

data class Producto(
    val id: String = "",
    val nombre: String = "",
    val precio: Double = 0.0,
    val stock: Int = 0,
    val categoria: String = "",
    val userId: String = ""
)