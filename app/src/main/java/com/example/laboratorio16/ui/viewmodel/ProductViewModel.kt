package com.example.laboratorio16.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laboratorio16.datos.modelo.Producto
import com.example.laboratorio16.datos.repositorio.ProductoRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductoViewModel : ViewModel() {
    private val repositorio = ProductoRepositorio()

    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos

    private val _productState = MutableStateFlow<ProductState>(ProductState.Idle)
    val productState: StateFlow<ProductState> = _productState

    init {
        cargarProductos()
    }

    private fun cargarProductos() {
        viewModelScope.launch {
            repositorio.obtenerProductos().collect { listaProductos ->
                _productos.value = listaProductos
            }
        }
    }

    fun agregarProducto(nombre: String, precio: String, stock: String, categoria: String) {
        if (nombre.isBlank()) {
            _productState.value = ProductState.Error("El nombre es obligatorio")
            return
        }

        val precioDouble = precio.toDoubleOrNull() ?: 0.0
        val stockInt = stock.toIntOrNull() ?: 0

        _productState.value = ProductState.Loading
        viewModelScope.launch {
            val producto = Producto(
                nombre = nombre,
                precio = precioDouble,
                stock = stockInt,
                categoria = categoria
            )
            val result = repositorio.agregarProducto(producto)
            _productState.value = if (result.isSuccess) {
                ProductState.Success
            } else {
                ProductState.Error(result.exceptionOrNull()?.message ?: "Error al agregar")
            }
        }
    }

    fun actualizarProducto(id: String, nombre: String, precio: String, stock: String, categoria: String, userId: String) {
        if (nombre.isBlank()) {
            _productState.value = ProductState.Error("El nombre es obligatorio")
            return
        }

        val precioDouble = precio.toDoubleOrNull() ?: 0.0
        val stockInt = stock.toIntOrNull() ?: 0

        _productState.value = ProductState.Loading
        viewModelScope.launch {
            val producto = Producto(
                id = id,
                nombre = nombre,
                precio = precioDouble,
                stock = stockInt,
                categoria = categoria,
                userId = userId
            )
            val result = repositorio.actualizarProducto(producto)
            _productState.value = if (result.isSuccess) {
                ProductState.Success
            } else {
                ProductState.Error(result.exceptionOrNull()?.message ?: "Error al actualizar")
            }
        }
    }

    fun eliminarProducto(productoId: String) {
        viewModelScope.launch {
            repositorio.eliminarProducto(productoId)
        }
    }

    fun limpiarEstado() {
        _productState.value = ProductState.Idle
    }
}

sealed class ProductState {
    object Idle : ProductState()
    object Loading : ProductState()
    object Success : ProductState()
    data class Error(val message: String) : ProductState()
}