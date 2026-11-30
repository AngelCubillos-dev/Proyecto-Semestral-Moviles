package com.example.proyectomastermartini.ui.screens.admin

import com.example.proyectomastermartini.ui.components.ServidorBanner
import com.example.proyectomastermartini.model.servidor.EstadoServidor
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectomastermartini.util.Validators
import com.example.proyectomastermartini.model.admin.AdminFormState
import com.example.proyectomastermartini.model.admin.AdminOptions
import com.example.proyectomastermartini.model.content.ContentCatalog
import com.example.proyectomastermartini.model.content.ContentItem
import com.example.proyectomastermartini.model.content.ContentType
import com.example.proyectomastermartini.ui.components.AppTextField
import com.example.proyectomastermartini.ui.components.AppTopBar
import com.example.proyectomastermartini.ui.components.ChipSelector
import com.example.proyectomastermartini.ui.components.ConfirmDialog
import com.example.proyectomastermartini.ui.components.DropdownField
import com.example.proyectomastermartini.ui.components.EmptyState
import com.example.proyectomastermartini.ui.components.PrimaryButton
import com.example.proyectomastermartini.ui.components.SectionHeader
import com.example.proyectomastermartini.ui.components.SuccessDialog
import com.example.proyectomastermartini.ui.components.TypeBadge
import com.example.proyectomastermartini.ui.components.icon
import com.example.proyectomastermartini.viewmodel.AdminViewModel

private fun ContentType.singular() = when (this) {
    ContentType.Recipe -> "Receta"
    ContentType.Video -> "Video"
    ContentType.Course -> "Curso"
}

/**
 * Panel del modo administrador: formulario validado para añadir recetas, videos y cursos
 * (los campos cambian con animación según el tipo) y lista del contenido añadido con opción de eliminar.
 */
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onOpenContent: (ContentItem) -> Unit,
    /** Estado de los microservicios y acción para volver a sincronizar. */
    estadoServidor: EstadoServidor,
    onSincronizar: () -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    val state = viewModel.state
    val added by viewModel.addedItems.collectAsState()
    val videos by viewModel.availableVideos.collectAsState()
    val focus = LocalFocusManager.current
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<ContentItem?>(null) }
    val listState = rememberLazyListState()

    // Avisos del ViewModel (eliminado, error del servidor, sin conexión) como snackbar.
    LaunchedEffect(state.notice) {
        state.notice?.let {
            snackbar.showSnackbar(it)
            viewModel.dismissNotice()
        }
    }
    // Al elegir "Editar" se vuelve al formulario.
    LaunchedEffect(state.editingId) {
        if (state.editingId != null) listState.animateScrollToItem(0)
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            AppTopBar("Panel de administración", onBack)
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).imePadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { ServidorBanner(estadoServidor, onReintentar = onSincronizar) }
                item {
                    if (state.editingId == null) {
                        SectionHeader(
                            "Añadir contenido",
                            subtitle = "Recetas y cursos se guardan en el servidor; los videos, en el teléfono"
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionHeader("Editar ${state.type.singular().lowercase()}", Modifier.weight(1f), subtitle = "Modifica los campos y guarda los cambios")
                            TextButton(onClick = viewModel::cancelEdit) { Text("Cancelar") }
                        }
                    }
                }
                item { TypeSelector(selected = state.type, onSelect = viewModel::onType) }
                item {
                    AppTextField(
                        state.title, viewModel::onTitle, "Título", Icons.Filled.Title,
                        error = state.errors.title,
                        hint = "${state.title.trim().length}/${Validators.TITLE_MAX} caracteres"
                    )
                }
                item {
                    DropdownField(
                        value = state.category, onSelected = viewModel::onCategory,
                        options = ContentCatalog.interests, label = "Categoría",
                        leadingIcon = Icons.Filled.Category, error = state.errors.category
                    )
                }
                item {
                    AppTextField(
                        state.description, viewModel::onDescription, "Descripción", Icons.Filled.Description,
                        error = state.errors.description,
                        hint = "${state.description.trim().length}/${Validators.DESCRIPTION_MAX} caracteres",
                        singleLine = false, minLines = 3, imeAction = ImeAction.Default
                    )
                }
                item {
                    CoverPicker(selected = state.imageName, onSelect = viewModel::onImage, error = state.errors.image)
                }
                item {
                    // Campos específicos del tipo: se reemplazan con un deslizamiento animado.
                    AnimatedContent(
                        targetState = state.type,
                        transitionSpec = {
                            val forward = targetState.ordinal > initialState.ordinal
                            (fadeIn(tween(250)) + slideInHorizontally(tween(300)) { if (forward) it / 3 else -it / 3 }) togetherWith
                                (fadeOut(tween(150)) + slideOutHorizontally(tween(300)) { if (forward) -it / 3 else it / 3 }) using
                                SizeTransform(clip = false)
                        },
                        label = "adminTypeFields"
                    ) { type ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            when (type) {
                                ContentType.Recipe -> RecipeFields(state, viewModel)
                                ContentType.Video -> VideoFields(state, viewModel)
                                ContentType.Course -> CourseFields(state, viewModel, videos)
                            }
                        }
                    }
                }
                item {
                    PrimaryButton(
                        text = if (state.editingId == null) "Guardar en el catálogo" else "Guardar cambios",
                        onClick = { focus.clearFocus(); viewModel.save() },
                        loading = state.saving,
                        leadingIcon = Icons.Filled.Save
                    )
                }
                item {
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    SectionHeader(
                        "Contenido añadido",
                        subtitle = if (added.size == 1) "1 elemento" else "${added.size} elementos"
                    )
                }
                if (added.isEmpty()) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Inventory2, null, tint = MaterialTheme.colorScheme.outline)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Aún no has añadido contenido. Completa el formulario para publicar el primero.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                items(added, key = { it.id }) { item ->
                    AdminItemRow(
                        item = item,
                        onOpen = { onOpenContent(item) },
                        onEdit = { viewModel.edit(item) },
                        onDelete = { toDelete = item },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }

    toDelete?.let { item ->
        ConfirmDialog(
            title = "Eliminar contenido",
            message = "¿Eliminar «${item.title}» del catálogo? También se quitará de los favoritos. Esta acción no se puede deshacer.",
            confirmText = "Eliminar",
            onConfirm = {
                toDelete = null
                viewModel.delete(item)
            },
            onDismiss = { toDelete = null }
        )
    }

    state.savedTitle?.let { title ->
        SuccessDialog(
            title = "Contenido guardado",
            message = state.savedMessage.ifBlank { "«$title» ya está disponible en Inicio y Explorar." },
            onDismiss = viewModel::dismissSaved
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TypeSelector(selected: ContentType, onSelect: (ContentType) -> Unit) {
    val types = ContentType.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        types.forEachIndexed { index, type ->
            SegmentedButton(
                selected = type == selected,
                onClick = { onSelect(type) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
                icon = {
                    SegmentedButtonDefaults.Icon(active = type == selected) {
                        Icon(type.icon(), contentDescription = null, modifier = Modifier.size(SegmentedButtonDefaults.IconSize))
                    }
                }
            ) {
                Text(type.singular(), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Selector de portada: miniaturas en fila; la elegida se resalta con un borde animado. */
@Composable
private fun CoverPicker(selected: String, onSelect: (String) -> Unit, error: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Imagen de portada", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ContentCatalog.coverImages.entries.toList(), key = { it.key }) { (name, res) ->
                val isSelected = name == selected
                val borderWidth by animateDpAsState(if (isSelected) 4.dp else 0.dp, label = "coverBorder")
                val borderColor by animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "coverBorderColor"
                )
                Box(
                    Modifier
                        .size(84.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(BorderStroke(borderWidth, borderColor), MaterialTheme.shapes.medium)
                        .clickable(role = Role.RadioButton) { onSelect(name) }
                ) {
                    Image(
                        painter = painterResource(res),
                        contentDescription = "Portada $name",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isSelected) {
                        Icon(
                            Icons.Filled.CheckCircle, contentDescription = "Seleccionada",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp)
                        )
                    }
                }
            }
        }
        if (error != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Error, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun RecipeFields(state: AdminFormState, viewModel: AdminViewModel) {
    DropdownField(
        value = state.difficulty, onSelected = viewModel::onDifficulty,
        options = AdminOptions.difficulties, label = "Dificultad",
        leadingIcon = Icons.Filled.Speed, error = state.errors.difficulty
    )
    AppTextField(
        state.minutes, viewModel::onMinutes, "Minutos de preparación", Icons.Filled.Timer,
        error = state.errors.minutes, keyboardType = KeyboardType.Number
    )
    AppTextField(
        state.servings, viewModel::onServings, "Porciones o unidades", Icons.Filled.Restaurant,
        error = state.errors.servings, keyboardType = KeyboardType.Number
    )
    AppTextField(
        state.ingredients, viewModel::onIngredients, "Ingredientes", Icons.AutoMirrored.Filled.List,
        error = state.errors.ingredients, hint = "Uno por línea. Ej: Harina: 180 g",
        singleLine = false, minLines = 4, imeAction = ImeAction.Default
    )
    AppTextField(
        state.steps, viewModel::onSteps, "Pasos de preparación", Icons.Filled.FormatListNumbered,
        error = state.errors.steps, hint = "Un paso por línea",
        singleLine = false, minLines = 4, imeAction = ImeAction.Default
    )
}

@Composable
private fun VideoFields(state: AdminFormState, viewModel: AdminViewModel) {
    AppTextField(
        state.videoUrl, viewModel::onVideoUrl, "Enlace de YouTube", Icons.Filled.Link,
        error = state.errors.videoUrl, hint = "Ej: https://youtu.be/abc123XYZ",
        keyboardType = KeyboardType.Uri
    )
    AppTextField(
        state.minutes, viewModel::onMinutes, "Duración (minutos)", Icons.Filled.Timer,
        error = state.errors.minutes, keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
    )
}

@Composable
private fun CourseFields(state: AdminFormState, viewModel: AdminViewModel, videos: List<ContentItem>) {
    DropdownField(
        value = state.level, onSelected = viewModel::onLevel,
        options = AdminOptions.levels, label = "Nivel",
        leadingIcon = Icons.Filled.School, error = state.errors.level
    )
    AppTextField(
        state.minutes, viewModel::onMinutes, "Duración total (minutos)", Icons.Filled.Timer,
        error = state.errors.minutes, keyboardType = KeyboardType.Number
    )
    AppTextField(
        state.seats, viewModel::onSeats, "Cupos disponibles", Icons.Filled.Groups,
        error = state.errors.seats, keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
    )
    Text("Modalidad", style = MaterialTheme.typography.titleSmall)
    ChipSelector(
        options = AdminOptions.modalities,
        selected = state.modalities,
        onToggle = viewModel::toggleModality,
        error = state.errors.modalities
    )
    Text("Lecciones (videos del catálogo)", style = MaterialTheme.typography.titleSmall)
    val idByTitle = videos.associate { it.title to it.id }
    ChipSelector(
        options = videos.map { it.title },
        selected = videos.filter { it.id in state.lessonIds }.map { it.title }.toSet(),
        onToggle = { title -> idByTitle[title]?.let(viewModel::toggleLesson) },
        error = state.errors.lessons
    )
}

@Composable
private fun AdminItemRow(
    item: ContentItem,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(item.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.small)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TypeBadge(item.type)
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    item.meta, style = MaterialTheme.typography.bodySmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Dónde vive el contenido: servidor (recetas/cursos), pendiente de subir o solo teléfono (videos).
                Text(
                    when {
                        item.remoteId != null -> "En el servidor"
                        item.type == ContentType.Video -> "Solo en el teléfono"
                        else -> "Pendiente de subir al servidor"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.remoteId == null && item.type != ContentType.Video) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar ${item.title}", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${item.title}", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** Se muestra si alguien llega a la ruta del panel sin tener el modo administrador activo. */
@Composable
fun AdminLockedScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Panel de administración", onBack)
        EmptyState(
            Icons.Filled.AdminPanelSettings,
            "Acceso restringido",
            "Activa el modo administrador desde tu perfil para usar este panel."
        )
    }
}
