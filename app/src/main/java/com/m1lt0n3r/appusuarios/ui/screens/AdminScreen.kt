package com.m1lt0n3r.appusuarios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.m1lt0n3r.appusuarios.model.Rol
import com.m1lt0n3r.appusuarios.model.Usuario
import com.m1lt0n3r.appusuarios.ui.theme.RojoVivo
import com.m1lt0n3r.appusuarios.ui.theme.TextoGris

@Composable
fun AdminScreen(
    usuarios: List<Usuario>,
    usuarioActualId: Int?,
    usuarioEditando: Usuario?,
    errorMensaje: String?,
    onVolverMenuClick: () -> Unit,
    onEditarClick: (Usuario) -> Unit,
    onGuardarClick: (id: Int, nombre: String, correo: String, password: String, rol: Rol) -> Unit,
    onCancelarEdicionClick: () -> Unit,
    onEliminarClick: (id: Int) -> Unit
) {
    var nuevoNombre by remember(usuarioEditando) {
        mutableStateOf(usuarioEditando?.nombre ?: "")
    }
    var nuevoCorreo by remember(usuarioEditando) {
        mutableStateOf(usuarioEditando?.correo ?: "")
    }
    var nuevaPassword by remember(usuarioEditando) {
        mutableStateOf(usuarioEditando?.password ?: "")
    }
    var nuevoRol by remember(usuarioEditando) {
        mutableStateOf(usuarioEditando?.rol ?: Rol.USER)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Panel Admin",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${usuarios.size} usuarios registrados",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoGris
                )
            }

            Button(
                onClick = onVolverMenuClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, RojoVivo)
            ) {
                Text("Menú", fontWeight = FontWeight.SemiBold)
            }
        }

        usuarioEditando?.let { objetivo ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RojoVivo.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Editando usuario #${objetivo.id}",
                        style = MaterialTheme.typography.titleSmall,
                        color = RojoVivo,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = nuevoNombre,
                        onValueChange = { nuevoNombre = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nuevoCorreo,
                        onValueChange = { nuevoCorreo = it },
                        label = { Text("Correo") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nuevaPassword,
                        onValueChange = { nuevaPassword = it },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = nuevoRol == Rol.USER,
                            onClick = { nuevoRol = Rol.USER },
                            label = { Text("USER") }
                        )
                        FilterChip(
                            selected = nuevoRol == Rol.ADMIN,
                            onClick = { nuevoRol = Rol.ADMIN },
                            label = { Text("ADMIN") }
                        )
                    }

                    errorMensaje?.let {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onGuardarClick(
                                    objetivo.id,
                                    nuevoNombre,
                                    nuevoCorreo,
                                    nuevaPassword,
                                    nuevoRol
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Guardar")
                        }

                        OutlinedButton(
                            onClick = onCancelarEdicionClick,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(usuarios, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = item.correo,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoGris
                            )
                            Text(
                                text = "Rol: ${item.rol}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.rol == Rol.ADMIN) RojoVivo else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onEditarClick(item) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RojoVivo),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Editar")
                            }

                            Button(
                                enabled = item.id != usuarioActualId,
                                onClick = { onEliminarClick(item.id) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}