package com.example.lab07_ejercicio2

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.room.Room
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenProduct() {
    val context = LocalContext.current
    val db = remember { createDB(context) }
    val dao = db.productDao()
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var productos by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CRUD Productos") },
                actions = {
                    TextButton(onClick = {
                        scope.launch {
                            val lista = dao.getAll()
                            productos = lista.joinToString("\n") { "${it.id} - ${it.nombre} (${it.precio})" }
                        }
                    }) { Text("Listar") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row {
                Button(onClick = {
                    val producto = Product(nombre = nombre, precio = precio.toDoubleOrNull())
                    scope.launch { dao.insert(producto) }
                    nombre = ""
                    precio = ""
                }) { Text("Agregar") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    scope.launch {
                        val lista = dao.getAll()
                        if (lista.isNotEmpty()) dao.delete(lista.last())
                    }
                }) { Text("Eliminar último") }
            }
            Spacer(Modifier.height(20.dp))
            Text(text = productos)
        }
    }
}

fun createDB(context: Context): ProductDatabase {
    return Room.databaseBuilder(
        context,
        ProductDatabase::class.java,
        "product_db"
    ).build()
}
