package com.example.proyectomastermartini.util

import com.example.proyectomastermartini.model.admin.hasReservedAdminDomain
import com.example.proyectomastermartini.model.admin.isAdminEmail
import kotlin.text.iterator

/**
 * Reglas de validación centralizadas y desacopladas de la UI.
 * Cada función devuelve el mensaje de error, o null si el valor es válido.
 * Son funciones puras, por lo que se pueden probar con tests unitarios.
 */
object Validators {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val NAME_REGEX = Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ' ]+$")
    private val PHONE_REGEX = Regex("^(\\+?56)?9\\d{8}$")

    fun name(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Ingresa tu nombre."
            v.length < 3 -> "El nombre debe tener al menos 3 letras."
            !NAME_REGEX.matches(v) -> "El nombre solo puede contener letras."
            else -> null
        }
    }

    fun email(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Ingresa tu correo."
            !EMAIL_REGEX.matches(v) -> "Ingresa un correo válido, por ejemplo nombre@correo.cl."
            else -> null
        }
    }

    /** Celular chileno: 9 dígitos que parten con 9 (admite prefijo +56). */
    fun phone(value: String): String? {
        val v = value.replace(" ", "")
        return when {
            v.isEmpty() -> "Ingresa tu teléfono."
            !PHONE_REGEX.matches(v) -> "Ingresa un celular válido, ej: 912345678."
            else -> null
        }
    }

    fun password(value: String): String? = when {
        value.isEmpty() -> "Ingresa una contraseña."
        value.length < 8 -> "Debe tener al menos 8 caracteres."
        value.none { it.isLetter() } -> "Debe incluir al menos una letra."
        value.none { it.isDigit() } -> "Debe incluir al menos un número."
        else -> null
    }

    fun loginPassword(value: String): String? =
        if (value.isEmpty()) "Ingresa tu contraseña." else null

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Confirma tu contraseña."
        confirm != password -> "Las contraseñas no coinciden."
        else -> null
    }

    fun acceptTerms(accepted: Boolean): String? =
        if (accepted) null else "Debes aceptar los términos para continuar."

    /** RUT de empresa (opcional). Si se ingresa, se valida con módulo 11. */
    fun rutOptional(value: String): String? {
        val clean = value.replace(".", "").replace("-", "").trim().uppercase()
        if (clean.isEmpty()) return null
        if (clean.length < 8 || clean.length > 9) return "El RUT debe tener 8 o 9 caracteres, ej: 76.123.456-0."
        val body = clean.dropLast(1)
        val dv = clean.last()
        if (!body.all { it.isDigit() }) return "El RUT solo debe contener números y un dígito verificador."
        return if (calculateDv(body) == dv) null else "El RUT ingresado no es válido."
    }

    fun calculateDv(body: String): Char {
        var sum = 0
        var factor = 2
        for (digit in body.reversed()) {
            sum += digit.digitToInt() * factor
            factor = if (factor == 7) 2 else factor + 1
        }
        return when (val result = 11 - (sum % 11)) {
            11 -> '0'
            10 -> 'K'
            else -> result.digitToChar()
        }
    }

    fun addressOptional(value: String): String? {
        val v = value.trim()
        return if (v.isNotEmpty() && v.length < 5) "La dirección debe tener al menos 5 caracteres." else null
    }

    fun required(value: String, message: String): String? =
        if (value.isBlank()) message else null

    fun interests(selected: Collection<String>): String? =
        if (selected.isEmpty()) "Selecciona al menos un interés." else null

    fun subject(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Ingresa un asunto."
            v.length < 5 -> "El asunto debe tener al menos 5 caracteres."
            v.length > 60 -> "El asunto no puede superar los 60 caracteres."
            else -> null
        }
    }

    const val MESSAGE_MAX = 300

    fun message(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Escribe tu consulta."
            v.length < 20 -> "Cuéntanos un poco más (mínimo 20 caracteres)."
            v.length > MESSAGE_MAX -> "El mensaje no puede superar los $MESSAGE_MAX caracteres."
            else -> null
        }
    }

    // ---------------- Modo administrador ----------------

    /**
     * Registro: el dominio de administradores está reservado. Solo los correos
     * autorizados (ver model/admin/UserRole.kt) pueden crear una cuenta con él.
     */
    fun registerEmail(value: String): String? =
        email(value) ?: if (value.hasReservedAdminDomain() && !value.isAdminEmail())
            "Ese dominio está reservado para administradores autorizados."
        else null

    fun adminKey(value: String): String? =
        if (value.isEmpty()) "Ingresa la clave de administrador." else null

    const val TITLE_MAX = 60

    fun contentTitle(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Ingresa un título."
            v.length < 5 -> "El título debe tener al menos 5 caracteres."
            v.length > TITLE_MAX -> "El título no puede superar los $TITLE_MAX caracteres."
            else -> null
        }
    }

    const val DESCRIPTION_MAX = 300

    fun contentDescription(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Escribe una descripción."
            v.length < 20 -> "La descripción debe tener al menos 20 caracteres."
            v.length > DESCRIPTION_MAX -> "La descripción no puede superar los $DESCRIPTION_MAX caracteres."
            else -> null
        }
    }

    /**
     * Número entero dentro de un rango (minutos, porciones, cupos).
     * [label] se usa en el mensaje, ej: "los minutos".
     */
    fun wholeNumber(value: String, label: String, min: Int, max: Int): String? {
        val v = value.trim()
        if (v.isEmpty()) return "Ingresa $label."
        if (!v.all { it.isDigit() }) return "Usa solo números enteros."
        val n = v.toIntOrNull() ?: return "Debe estar entre $min y $max."
        return if (n in min..max) null else "Debe estar entre $min y $max."
    }

    /** Ingredientes: uno por línea con el formato "Ingrediente: cantidad", mínimo 2. */
    fun ingredients(value: String): String? {
        val lines = value.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return "Agrega los ingredientes, uno por línea."
        lines.forEachIndexed { index, line ->
            val name = line.substringBefore(":", "").trim()
            val amount = line.substringAfter(":", "").trim()
            if (name.isEmpty() || amount.isEmpty()) {
                return "Línea ${index + 1}: usa el formato Ingrediente: cantidad (ej: Harina: 180 g)."
            }
        }
        return if (lines.size < 2) "Agrega al menos 2 ingredientes." else null
    }

    /** Pasos de preparación: uno por línea, mínimo 2 y cada uno con al menos 10 caracteres. */
    fun steps(value: String): String? {
        val lines = value.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return "Escribe los pasos de preparación, uno por línea."
        val shortIndex = lines.indexOfFirst { it.length < 10 }
        return when {
            shortIndex >= 0 -> "El paso ${shortIndex + 1} es muy corto (mínimo 10 caracteres)."
            lines.size < 2 -> "Agrega al menos 2 pasos."
            else -> null
        }
    }

    private val YOUTUBE_REGEX = Regex(
        """^https://(www\.|m\.)?(youtube\.com/watch\?v=|youtu\.be/)[A-Za-z0-9_-]{6,}\S*$"""
    )

    fun youtubeUrl(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Ingresa el enlace del video."
            !YOUTUBE_REGEX.matches(v) -> "Ingresa un enlace de YouTube válido, ej: https://youtu.be/abc123XYZ."
            else -> null
        }
    }

    fun atLeastOne(selected: Collection<String>, message: String): String? =
        if (selected.isEmpty()) message else null
}
