package com.m1lt0n3r.appusuarios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.m1lt0n3r.appusuarios.model.Rol
import com.m1lt0n3r.appusuarios.model.Usuario
import com.m1lt0n3r.appusuarios.ui.theme.RojoSuave
import com.m1lt0n3r.appusuarios.ui.theme.RojoVivo
import com.m1lt0n3r.appusuarios.ui.theme.TextoGris

@Composable
fun MenuScreen(
    usuario: Usuario?,
    onIrAdminClick: () -> Unit,
    onCerrarSesionClick: () -> Unit
) {
    val esAdmin = usuario?.rol == Rol.ADMIN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Menú Principal",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = usuario?.nombre ?: "Sin sesión",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Surface(
                        color = if (esAdmin) RojoVivo.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (esAdmin) RojoVivo else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Text(
                            text = (usuario?.rol ?: Rol.USER).name,
                            color = if (esAdmin) RojoSuave else TextoGris,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = usuario?.correo ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoGris
                )
            }
        }

        if (esAdmin) {
            Button(
                onClick = onIrAdminClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Gestionar usuarios (Admin)", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = onCerrarSesionClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, RojoVivo),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Cerrar sesión")
        }
    }
}