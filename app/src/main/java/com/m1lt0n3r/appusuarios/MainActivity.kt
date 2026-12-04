package com.m1lt0n3r.appusuarios

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.m1lt0n3r.appusuarios.model.Pantalla
import com.m1lt0n3r.appusuarios.state.AppController
import com.m1lt0n3r.appusuarios.ui.screens.AdminScreen
import com.m1lt0n3r.appusuarios.ui.screens.LoginScreen
import com.m1lt0n3r.appusuarios.ui.screens.MenuScreen
import com.m1lt0n3r.appusuarios.ui.screens.RegistroScreen
import com.m1lt0n3r.appusuarios.ui.theme.AppUsuariosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppUsuariosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppHost()
                }
            }
        }
    }
}

@Composable
fun AppHost(controller: AppController = viewModel()) {
    if (controller.iniciando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (controller.pantallaActual) {
            Pantalla.LOGIN -> LoginScreen(
                errorMensaje = controller.errorAuth,
                onInputChange = controller::limpiarError,
                onLoginClick = controller::login,
                onIrRegistroClick = controller::irARegistro
            )

            Pantalla.REGISTRO -> RegistroScreen(
                errorMensaje = controller.errorAuth,
                onInputChange = controller::limpiarError,
                onRegistrarClick = controller::registrar,
                onVolverLoginClick = controller::volverALogin
            )

            Pantalla.MENU -> MenuScreen(
                usuario = controller.usuarioActual,
                onIrAdminClick = controller::irAAdmin,
                onCerrarSesionClick = controller::cerrarSesion
            )

            Pantalla.ADMIN -> AdminScreen(
                usuarios = controller.usuarios,
                usuarioActualId = controller.usuarioActual?.id,
                usuarioEditando = controller.usuarioEditando,
                errorMensaje = controller.errorAdmin,
                onVolverMenuClick = controller::volverAMenu,
                onEditarClick = controller::iniciarEdicion,
                onGuardarClick = controller::guardarEdicion,
                onCancelarEdicionClick = controller::cancelarEdicion,
                onEliminarClick = controller::eliminarUsuario
            )
        }

        if (controller.ocupado) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .align(Alignment.TopCenter)
            )
        }
    }
}