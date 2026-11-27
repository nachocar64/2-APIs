package com.example.a2apis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.a2apis.ui.screens.PersonajeScreen
import com.example.a2apis.ui.theme._2APIsTheme
import com.example.a2apis.viewmodel.PersonajeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[PersonajeViewModel::class.java]
        setContent {
            _2APIsTheme {
                val estado by viewModel.estado.collectAsStateWithLifecycle()
                PersonajeScreen(
                    estado = estado,
                    onBuscar = viewModel::buscar,
                    onFiltrar = viewModel::filtrar,
                    onReintentar = viewModel::reintentar
                )
            }
        }
    }
}
