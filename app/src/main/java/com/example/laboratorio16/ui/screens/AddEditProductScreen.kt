package com.example.laboratorio16.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laboratorio16.ui.viewmodel.ProductState
import com.example.laboratorio16.ui.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    productoId: String?,
    onNavigateBack: () -> Unit,
    productoViewModel: ProductoViewModel = viewModel()
) {
    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }

    val productos by productoViewModel.productos.collectAsState()
    val productState by productoViewModel.productState.collectAsState()

    val isEditMode = productoId != null

    LaunchedEffect(productoId) {
        if (isEditMode) {
            val producto = productos.find { it.id == productoId }
            producto?.let {
                nombre = it.nombre
                precio = it.precio.toString()
                stock = it.stock.toString()
                categoria = it.categoria
            }
        }
    }

    LaunchedEffect(productState) {
        if (productState is ProductState.Success) {
            productoViewModel.limpiarEstado()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Editar Producto" else "Agregar Producto") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = stock,
                onValueChange = { stock = it },
                label = { Text("Stock") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it },
                label = { Text("Categoría") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (productState is ProductState.Loading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (isEditMode && productoId != null) {
                            val producto = productos.find { it.id == productoId }
                            productoViewModel.actualizarProducto(
                                productoId, nombre, precio, stock, categoria, producto?.userId ?: ""
                            )
                        } else {
                            productoViewModel.agregarProducto(nombre, precio, stock, categoria)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isEditMode) "Actualizar" else "Guardar")
                }
            }

            if (productState is ProductState.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (productState as ProductState.Error).message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
