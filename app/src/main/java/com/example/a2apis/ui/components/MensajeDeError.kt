package com.example.a2apis.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a2apis.R

@Composable
fun MensajeDeError(onReintentar: () -> Unit) {
    EstadoContenido {
        Text(
            stringResource(R.string.error_personajes),
            textAlign = TextAlign.Center
        )
        Button(onClick = onReintentar) {
            Text(stringResource(R.string.reintentar))
        }
    }
}

@Composable
internal fun EstadoContenido(contenido: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        contenido()
    }
}
