package com.example.proyectomastermartini.model.admin

/**
 * Rol del usuario según su correo. Los correos de [ADMIN_EMAILS] entran
 * directamente en modo administrador al iniciar sesión o registrarse.
 */
enum class UserRole {
    USER,
    ADMIN
}

fun roleForEmail(email: String): UserRole {
    val normalizedEmail = email.trim().lowercase()
    return if (normalizedEmail in ADMIN_EMAILS) UserRole.ADMIN else UserRole.USER
}

fun String.isAdminEmail(): Boolean = roleForEmail(this) == UserRole.ADMIN

/** true si el correo usa el dominio reservado para administradores (ej: alguien@admin.com). */
fun String.hasReservedAdminDomain(): Boolean {
    val parts = trim().lowercase().split('@')
    return parts.size == 2 && parts[0].isNotBlank() && parts[1] == ADMIN_DOMAIN
}

val authorizedAdminEmails: Set<String>
    get() = ADMIN_EMAILS

private const val ADMIN_DOMAIN = "admin.com"

// Se guardan en minúsculas porque roleForEmail compara el correo normalizado.
private val ADMIN_EMAILS = setOf(
    "angelcubillos@admin.com",
    "franciscarojas@admin.com"
)
