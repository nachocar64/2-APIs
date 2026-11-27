package com.example.a2apis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a2apis.ui.list.PersonajeListScreen
import com.example.a2apis.ui.list.PersonajeListViewModel
import com.example.a2apis.ui.theme._2APIsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[PersonajeListViewModel::class.java]
        setContent {
            _2APIsTheme {
                val estado by viewModel.estado.collectAsStateWithLifecycle()
                PersonajeListScreen(
                    estado = estado,
                    onBuscar = viewModel::buscar,
                    onFiltrar = viewModel::filtrar,
                    onReintentar = viewModel::reintentar
                )
            }
        }
    }
}
