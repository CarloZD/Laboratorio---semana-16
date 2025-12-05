package com.example.laboratorio16.datos.repositorio

import com.example.laboratorio16.datos.modelo.Producto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ProductoRepositorio {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val productosCollection = firestore.collection("products")

    fun obtenerProductos(): Flow<List<Producto>> = callbackFlow {
        val userId = auth.currentUser?.uid ?: ""

        val listener = productosCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val productos = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Producto::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                trySend(productos)
            }

        awaitClose { listener.remove() }
    }

    suspend fun agregarProducto(producto: Producto): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid ?: throw Exception("Usuario no autenticado")
            val productoConUserId = producto.copy(userId = userId)
            productosCollection.add(productoConUserId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarProducto(producto: Producto): Result<Unit> {
        return try {
            productosCollection.document(producto.id).set(producto).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarProducto(productoId: String): Result<Unit> {
        return try {
            productosCollection.document(productoId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}