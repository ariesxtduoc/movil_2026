package com.example.android_16.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.android_16.model.OrdenTrabajo
import com.example.android_16.model.Perfil
import com.example.android_16.model.RolUsuario
import com.example.android_16.model.UsuarioSistema
import com.example.android_16.model.aUsuarioSistema
import com.example.android_16.viewmodel.AuthViewModel
import com.example.android_16.viewmodel.OrdenTrabajoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicoScreen(
    perfil: Perfil?,
    authViewModel: AuthViewModel,
    ordenViewModel: OrdenTrabajoViewModel,
    onNuevaOrden: () -> Unit,
    onSeleccionarOrden: (String) -> Unit,
    onRolActualizado: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val ordenes by ordenViewModel.ordenes.collectAsState()
    val uiState by ordenViewModel.uiState.collectAsState()
    val authState by authViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val usuario = remember(perfil) { perfil?.aUsuarioSistema() }

    val filtros = listOf("Todas", "Pendiente", "En Proceso", "Completada")
    var filtroActivo by remember { mutableStateOf("Todas") }
    var soloMisOrdenes by remember { mutableStateOf(true) }
    var mostrarEditarPerfil by remember { mutableStateOf(false) }

    val tituloPanel = usuario?.tituloPanel() ?: "Panel Técnico"
    val rolEtiqueta = usuario?.rol?.etiqueta ?: RolUsuario.TECNICO.etiqueta

    LaunchedEffect(Unit) {
        ordenViewModel.sincronizarOrdenes()
    }

    LaunchedEffect(uiState.error, uiState.mensaje, authState.mensaje, authState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            ordenViewModel.limpiarMensajes()
        }
        uiState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            ordenViewModel.limpiarMensajes()
        }
        authState.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.limpiarMensajes()
        }
        authState.error?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.limpiarMensajes()
        }
    }

    if (mostrarEditarPerfil && perfil != null) {
        EditarPerfilDialog(
            perfil = perfil,
            authViewModel = authViewModel,
            onDismiss = { mostrarEditarPerfil = false },
            onGuardado = { actualizado ->
                mostrarEditarPerfil = false
                onRolActualizado(actualizado.rol)
            }
        )
    }

    val ordenesFiltradas = remember(ordenes, filtroActivo, soloMisOrdenes, usuario) {
        val aplicarPropias = if (usuario is UsuarioSistema.Tecnico) true else soloMisOrdenes
        val visibles = usuario?.filtrarOrdenesVisibles(ordenes, aplicarPropias) ?: ordenes
        if (filtroActivo == "Todas") visibles
        else visibles.filter { it.estado.equals(filtroActivo, ignoreCase = true) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(tituloPanel, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${perfil?.nombre?.ifBlank { perfil.email } ?: "Usuario"} · $rolEtiqueta",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { mostrarEditarPerfil = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar perfil")
                    }
                    IconButton(onClick = { ordenViewModel.sincronizarOrdenes() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            if (usuario?.puedeCrearOrden() != false) {
                FloatingActionButton(onClick = onNuevaOrden) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva Orden")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(visible = uiState.isSyncing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (usuario != null) {
                Text(
                    text = usuario.descripcionPermisos(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (usuario?.puedeVerMetricas() == true) {
                MetricasResumenCard(
                    ordenes = ordenes,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (usuario is UsuarioSistema.Tecnico) {
                    item {
                        FilterChip(
                            selected = soloMisOrdenes,
                            onClick = { soloMisOrdenes = !soloMisOrdenes },
                            label = { Text("Mis órdenes") }
                        )
                    }
                }

                items(filtros) { estado ->
                    FilterChip(
                        selected = filtroActivo == estado,
                        onClick = { filtroActivo = estado },
                        label = { Text(estado) }
                    )
                }
            }

            if (ordenesFiltradas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (ordenes.isEmpty()) {
                            "No hay órdenes registradas. Presiona + para crear la primera."
                        } else {
                            "No hay órdenes para el filtro seleccionado."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ordenesFiltradas, key = { it.id }) { orden ->
                        OrdenTrabajoCard(
                            orden = orden,
                            onClick = { onSeleccionarOrden(orden.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricasResumenCard(
    ordenes: List<OrdenTrabajo>,
    modifier: Modifier = Modifier
) {
    val total = ordenes.size
    val pendientes = ordenes.count { it.estado.equals("Pendiente", ignoreCase = true) }
    val enProceso = ordenes.count { it.estado.equals("En Proceso", ignoreCase = true) }
    val completadas = ordenes.count { it.estado.equals("Completada", ignoreCase = true) }
    val firmadas = ordenes.count { it.firmadoCliente }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Resumen Operativo",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricaItem("Total", total)
                MetricaItem("Pend.", pendientes)
                MetricaItem("Proceso", enProceso)
                MetricaItem("Listas", completadas)
                MetricaItem("Firmadas", firmadas)
            }
        }
    }
}

@Composable
private fun MetricaItem(etiqueta: String, valor: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valor.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
fun EditarPerfilDialog(
    perfil: Perfil,
    authViewModel: AuthViewModel,
    onDismiss: () -> Unit,
    onGuardado: (Perfil) -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    var nombre by remember { mutableStateOf(perfil.nombre) }
    var nuevaPassword by remember { mutableStateOf("") }
    var mostrarPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            if (!authState.isLoading) {
                authViewModel.limpiarTodosLosErrores()
                onDismiss()
            }
        },
        title = { Text("Editar Perfil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Correo: ${perfil.email}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        authViewModel.limpiarErrorCampo("nombre")
                    },
                    label = { Text("Nombre completo") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    trailingIcon = {
                        if (authState.errorNombre != null) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    isError = authState.errorNombre != null,
                    supportingText = {
                        authState.errorNombre?.let { Text(it) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nuevaPassword,
                    onValueChange = {
                        nuevaPassword = it
                        authViewModel.limpiarErrorCampo("password")
                    },
                    label = { Text("Nueva contraseña (opcional)") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (authState.errorPassword != null) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = "Error",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                            IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                                Icon(
                                    imageVector = if (mostrarPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Mostrar contraseña"
                                )
                            }
                        }
                    },
                    isError = authState.errorPassword != null,
                    supportingText = {
                        authState.errorPassword?.let { Text(it) }
                    },
                    visualTransformation = if (mostrarPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    authViewModel.actualizarPerfil(
                        nombre = nombre,
                        rol = perfil.rolEnum.clave,
                        nuevaPassword = nuevaPassword,
                        onSuccess = onGuardado
                    )
                },
                enabled = !authState.isLoading
            ) {
                if (authState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    authViewModel.limpiarTodosLosErrores()
                    onDismiss()
                },
                enabled = !authState.isLoading
            ) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun OrdenTrabajoCard(
    orden: OrdenTrabajo,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = orden.codigo,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(
                    onClick = onClick,
                    label = { Text(orden.estado) }
                )
            }

            Text(
                text = orden.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Local: ${orden.local}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (orden.tecnicoNombre.isNotBlank()) {
                Text(
                    text = "Técnico: ${orden.tecnicoNombre}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (orden.latitud != null && orden.longitud != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "GPS",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("GPS", style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (!orden.fotoUrl.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Evidencia",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Foto", style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (orden.firmadoCliente) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Firmada",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Firmada", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}