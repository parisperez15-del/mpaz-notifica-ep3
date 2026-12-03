package com.mpaznotifica.app.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpaznotifica.app.data.externa.EstadoFeriados
import com.mpaznotifica.app.domain.Fechas
import com.mpaznotifica.app.model.EstadoEnvio
import com.mpaznotifica.app.model.Perfil
import com.mpaznotifica.app.navigation.Rutas
import com.mpaznotifica.app.ui.components.AvisoConexion
import com.mpaznotifica.app.ui.components.BarraSuperior
import com.mpaznotifica.app.viewmodel.MpazNotificaViewModel

/**
 * Panel principal, visible después de iniciar sesión. Muestra el perfil activo, un resumen de la
 * bitácora (caché de la API en Room) y los accesos a redactar, historial y apoderados. Las restricciones por perfil
 * no dependen de estos botones: el ViewModel y las reglas de dominio las validan al enviar.
 */
@Composable
fun PanelScreen(
    navController: NavHostController,
    viewModel: MpazNotificaViewModel,
    onCerrarSesion: () -> Unit
) {
    val usuario by viewModel.usuarioActivo.collectAsState()
    val comunicados by viewModel.comunicados.collectAsState()
    val envios by viewModel.envios.collectAsState()
    val estadoDatos by viewModel.estadoDatos.collectAsState()
    val sinSesionRemota by viewModel.sinSesionRemota.collectAsState()
    val feriados by viewModel.feriados.collectAsState()

    val totalAnimado by animateIntAsState(
        targetValue = comunicados.size,
        animationSpec = tween(durationMillis = 600),
        label = "totalComunicados"
    )
    val despachados = envios.count { it.estado == EstadoEnvio.DESPACHADO }
    val fallidos = envios.size - despachados
    val esInspectoria = usuario?.perfil == Perfil.INSPECTORIA_GENERAL

    Scaffold(
        topBar = { BarraSuperior("MPAZ Notifica", navController, onCerrarSesion) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Hola, ${usuario?.nombre.orEmpty()}",
                style = MaterialTheme.typography.titleLarge
            )

            AvisoConexion(
                estado = estadoDatos,
                sinSesionRemota = sinSesionRemota,
                onReintentar = { viewModel.sincronizar() }
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Perfil: ${usuario?.perfil?.etiqueta.orEmpty()}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    usuario?.cursoAsignado?.let { curso ->
                        Text(text = "Curso de jefatura: $curso", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = "Comunicados en la bitácora: $totalAnimado",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(text = " $despachados despachado(s)   ", style = MaterialTheme.typography.bodySmall)
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(text = " $fallidos fallido(s)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { navController.navigate(Rutas.REDACTAR) }
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Redactar comunicado")
            }

            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { navController.navigate(Rutas.HISTORIAL) }
            ) {
                Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Historial de comunicados")
            }

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { navController.navigate(Rutas.APODERADOS) }
            ) {
                Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (esInspectoria) "Apoderados y canal preferente" else "Apoderados de mi curso")
            }

            TarjetaFeriados(estado = feriados, onReintentar = { viewModel.cargarFeriados() })
        }
    }
}

/**
 * API externa (Retrofit): próximos feriados de Chile, útiles para planificar avisos de suspensión
 * de clases. Se muestra igual en modo local y en modo servidor.
 */
@Composable
private fun TarjetaFeriados(estado: EstadoFeriados, onReintentar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Próximos feriados", style = MaterialTheme.typography.titleMedium)
            }
            AnimatedContent(targetState = estado, label = "feriados") { actual ->
                when (actual) {
                    EstadoFeriados.Cargando -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("  Consultando feriados…", style = MaterialTheme.typography.bodySmall)
                    }
                    is EstadoFeriados.Listo -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (actual.feriados.isEmpty()) {
                            Text("No hay feriados próximos.", style = MaterialTheme.typography.bodySmall)
                        }
                        actual.feriados.forEach { feriado ->
                            Text(
                                text = "${Fechas.fechaLegible(feriado.fecha)} · ${feriado.nombre}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            "Fuente: date.nager.at (API pública)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is EstadoFeriados.Error -> Column {
                        Text(actual.mensaje, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = onReintentar) { Text("Reintentar") }
                    }
                }
            }
        }
    }
}
