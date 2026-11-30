package com.example.proyectomastermartini.ui.screens.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyectomastermartini.model.servidor.InscripcionFormState
import com.example.proyectomastermartini.ui.components.AppTextField
import com.example.proyectomastermartini.ui.components.PrimaryButton
import com.example.proyectomastermartini.ui.components.SuccessDialog

/** Tarjeta con el formulario validado para inscribirse en un curso (POST al microservicio de cursos). */
@Composable
fun InscripcionCursoCard(
    state: InscripcionFormState,
    onNombre: (String) -> Unit,
    onEmail: (String) -> Unit,
    onInscribir: () -> Unit,
    onCerrarMensajes: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Inscríbete en este curso", style = MaterialTheme.typography.titleMedium)
            AppTextField(state.nombre, onNombre, "Nombre", Icons.Filled.Person, error = state.nombreError)
            AppTextField(
                state.email, onEmail, "Correo", Icons.Filled.Email, error = state.emailError,
                keyboardType = KeyboardType.Email, imeAction = ImeAction.Done
            )
            AnimatedVisibility(visible = state.error != null) {
                Text(
                    state.error.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            PrimaryButton(
                text = "Inscribirme",
                onClick = onInscribir,
                loading = state.enviando,
                leadingIcon = Icons.Filled.HowToReg,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    state.exito?.let { mensaje ->
        SuccessDialog(title = "Inscripción confirmada", message = mensaje, onDismiss = onCerrarMensajes)
    }
}
