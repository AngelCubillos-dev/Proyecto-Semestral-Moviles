package com.example.proyectomastermartini.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.proyectomastermartini.util.Validators
import com.example.proyectomastermartini.ui.theme.MartiniSuccess

/** Diálogo de éxito con ícono que aparece con efecto de rebote. */
@Composable
fun SuccessDialog(title: String, message: String, onDismiss: () -> Unit) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Filled.CheckCircle, contentDescription = null, tint = MartiniSuccess,
                modifier = Modifier.size(56.dp).scale(scale.value)
            )
        },
        title = { Text(title) },
        text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Entendido", style = MaterialTheme.typography.labelLarge) } }
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
        title = { Text(title) },
        text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText, style = MaterialTheme.typography.labelLarge) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", style = MaterialTheme.typography.labelLarge) } }
    )
}

/**
 * Diálogo para ingresar la clave del modo administrador.
 * [onSubmit] devuelve true si la clave es correcta; si no, el diálogo muestra el error
 * y se "sacude" horizontalmente como retroalimentación animada.
 */
@Composable
fun AdminKeyDialog(onSubmit: (String) -> Boolean, onDismiss: () -> Unit) {
    var key by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(attempt) {
        if (attempt == 0) return@LaunchedEffect
        for (offset in listOf(-18f, 18f, -12f, 12f, -6f, 6f, 0f)) {
            shake.animateTo(offset, tween(durationMillis = 45))
        }
    }

    fun submit() {
        val emptyError = Validators.adminKey(key)
        if (emptyError != null) {
            error = emptyError
            attempt++
            return
        }
        if (!onSubmit(key)) {
            error = "Clave incorrecta. Inténtalo nuevamente."
            key = ""
            attempt++
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) },
        icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Modo administrador") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Ingresa la clave para añadir o eliminar recetas, videos y cursos del catálogo.",
                    style = MaterialTheme.typography.bodyMedium
                )
                PasswordField(
                    value = key,
                    onValueChange = { key = it; error = null },
                    label = "Clave de administrador",
                    visible = visible,
                    onToggleVisibility = { visible = !visible },
                    error = error,
                    imeAction = ImeAction.Done,
                    onDone = ::submit
                )
            }
        },
        confirmButton = { TextButton(onClick = ::submit) { Text("Ingresar", style = MaterialTheme.typography.labelLarge) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", style = MaterialTheme.typography.labelLarge) } }
    )
}
