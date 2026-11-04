package com.example.proyectomastermartini

import com.example.proyectomastermartini.data.AdminContentMapper
import com.example.proyectomastermartini.util.AdminContentValidator
import com.example.proyectomastermartini.util.Validators
import com.example.proyectomastermartini.model.admin.AdminFormState
import com.example.proyectomastermartini.model.content.ContentType
import com.example.proyectomastermartini.model.content.Ingredient
import com.example.proyectomastermartini.util.AdminAccess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de las validaciones y reglas del modo administrador. */
class AdminValidatorsTest {

    // ---------- Clave de administrador ----------

    @Test
    fun claveCorrectaActivaModoAdmin() {
        assertTrue(AdminAccess.isValidKey("MasterAdmin2026"))
    }

    @Test
    fun claveIncorrectaOVaciaSeRechaza() {
        assertFalse(AdminAccess.isValidKey("masteradmin2026"))
        assertFalse(AdminAccess.isValidKey("MasterAdmin2026 "))
        assertFalse(AdminAccess.isValidKey(""))
        assertNotNull(Validators.adminKey(""))
        assertNull(Validators.adminKey("cualquier"))
    }

    // ---------- Campos comunes ----------

    @Test
    fun tituloValidaLargo() {
        assertNotNull(Validators.contentTitle(""))
        assertNotNull(Validators.contentTitle("   "))
        assertNotNull(Validators.contentTitle("Pan"))
        assertNotNull(Validators.contentTitle("a".repeat(Validators.TITLE_MAX + 1)))
        assertNull(Validators.contentTitle("Tarta de manzana"))
    }

    @Test
    fun descripcionValidaLargo() {
        assertNotNull(Validators.contentDescription(""))
        assertNotNull(Validators.contentDescription("Muy corta"))
        assertNotNull(Validators.contentDescription("x".repeat(Validators.DESCRIPTION_MAX + 1)))
        assertNull(Validators.contentDescription("Una descripción con suficientes caracteres."))
    }

    @Test
    fun numeroEnteroDentroDeRango() {
        assertEquals("Ingresa los minutos.", Validators.wholeNumber("", "los minutos", 1, 100))
        assertEquals("Usa solo números enteros.", Validators.wholeNumber("12.5", "los minutos", 1, 100))
        assertEquals("Usa solo números enteros.", Validators.wholeNumber("-3", "los minutos", 1, 100))
        assertEquals("Debe estar entre 1 y 100.", Validators.wholeNumber("0", "los minutos", 1, 100))
        assertEquals("Debe estar entre 1 y 100.", Validators.wholeNumber("101", "los minutos", 1, 100))
        assertEquals("Debe estar entre 1 y 100.", Validators.wholeNumber("99999999999", "los minutos", 1, 100))
        assertNull(Validators.wholeNumber("45", "los minutos", 1, 100))
    }

    // ---------- Receta ----------

    @Test
    fun ingredientesRequierenFormatoYMinimoDos() {
        assertNotNull(Validators.ingredients(""))
        assertNotNull(Validators.ingredients("Harina: 180 g"))
        assertEquals(
            "Línea 2: usa el formato Ingrediente: cantidad (ej: Harina: 180 g).",
            Validators.ingredients("Harina: 180 g\nAzúcar sin cantidad")
        )
        assertNotNull(Validators.ingredients("Harina: \nAzúcar: 100 g"))
        assertNull(Validators.ingredients("Harina: 180 g\n\nAzúcar: 100 g\n"))
    }

    @Test
    fun pasosRequierenMinimoDosConLargoMinimo() {
        assertNotNull(Validators.steps(""))
        assertNotNull(Validators.steps("Mezclar todos los ingredientes."))
        assertEquals(
            "El paso 2 es muy corto (mínimo 10 caracteres).",
            Validators.steps("Mezclar todos los ingredientes.\nHornear")
        )
        assertNull(Validators.steps("Mezclar todos los ingredientes.\nHornear a 180 °C por 20 minutos."))
    }

    @Test
    fun parseoDeIngredientesYLineas() {
        assertEquals(
            listOf(Ingredient("Harina", "180 g"), Ingredient("Leche", "200 ml")),
            AdminContentMapper.parseIngredients(" Harina : 180 g \n\nsin formato\nLeche: 200 ml")
        )
        assertEquals(listOf("Paso uno", "Paso dos"), AdminContentMapper.lines("Paso uno\n   \nPaso dos  "))
    }

    // ---------- Video ----------

    @Test
    fun enlaceDeYoutube() {
        assertNotNull(Validators.youtubeUrl(""))
        assertNotNull(Validators.youtubeUrl("youtu.be/xoTHn4_-Fhs"))
        assertNotNull(Validators.youtubeUrl("http://youtu.be/xoTHn4_-Fhs"))
        assertNotNull(Validators.youtubeUrl("https://vimeo.com/123456"))
        assertNotNull(Validators.youtubeUrl("https://youtu.be/abc"))
        assertNull(Validators.youtubeUrl("https://youtu.be/xoTHn4_-Fhs"))
        assertNull(Validators.youtubeUrl("https://www.youtube.com/watch?v=xoTHn4_-Fhs&t=30s"))
    }

    // ---------- Formulario completo ----------

    private val recetaValida = AdminFormState(
        type = ContentType.Recipe,
        title = "Tarta de manzana",
        category = "Pastelería de vitrina",
        description = "Una tarta clásica con manzanas caramelizadas.",
        imageName = "pasteleria",
        difficulty = "Media",
        minutes = "60",
        servings = "8",
        ingredients = "Harina: 250 g\nManzanas: 4 unidades",
        steps = "Preparar la masa base.\nHornear a 180 °C por 40 minutos."
    )

    @Test
    fun recetaCompletaNoTieneErrores() {
        assertFalse(AdminContentValidator.validate(recetaValida).hasErrors())
    }

    @Test
    fun formularioVacioMarcaCamposComunesYDelTipo() {
        val errors = AdminContentValidator.validate(AdminFormState(type = ContentType.Recipe))
        assertTrue(errors.hasErrors())
        assertNotNull(errors.title)
        assertNotNull(errors.category)
        assertNotNull(errors.image)
        assertNotNull(errors.ingredients)
        // Los campos de curso y video no se validan en una receta.
        assertNull(errors.videoUrl)
        assertNull(errors.seats)
        assertNull(errors.lessons)
    }

    @Test
    fun videoSoloValidaSusCampos() {
        val video = recetaValida.copy(
            type = ContentType.Video, ingredients = "", steps = "", servings = "", difficulty = "",
            videoUrl = "https://youtu.be/xoTHn4_-Fhs", minutes = "200"
        )
        val errors = AdminContentValidator.validate(video)
        assertNull(errors.ingredients)
        assertNull(errors.videoUrl)
        // Un video puede durar como máximo 180 minutos.
        assertEquals("Debe estar entre 1 y 180.", errors.minutes)
        assertFalse(AdminContentValidator.validate(video.copy(minutes = "15")).hasErrors())
    }

    @Test
    fun cursoRequiereModalidadYLecciones() {
        val curso = recetaValida.copy(
            type = ContentType.Course, level = "Nivel inicial", minutes = "90", seats = "20"
        )
        val errors = AdminContentValidator.validate(curso)
        assertNotNull(errors.modalities)
        assertNotNull(errors.lessons)

        val completo = curso.copy(modalities = setOf("Online"), lessonIds = setOf("video-queque"))
        assertFalse(AdminContentValidator.validate(completo).hasErrors())
    }

    // ---------- Ids ----------

    @Test
    fun idsDeContenidoDelAdministrador() {
        assertEquals("admin-7", AdminContentMapper.contentId(7))
        assertEquals(7L, AdminContentMapper.entityId("admin-7"))
        assertNull(AdminContentMapper.entityId("receta-brownie"))
        assertNull(AdminContentMapper.entityId("admin-abc"))
    }
}
