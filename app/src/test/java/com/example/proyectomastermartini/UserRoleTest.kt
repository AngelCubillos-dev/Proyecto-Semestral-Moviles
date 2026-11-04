package com.example.proyectomastermartini

import com.example.proyectomastermartini.util.Validators
import com.example.proyectomastermartini.model.admin.UserRole
import com.example.proyectomastermartini.model.admin.authorizedAdminEmails
import com.example.proyectomastermartini.model.admin.hasReservedAdminDomain
import com.example.proyectomastermartini.model.admin.isAdminEmail
import com.example.proyectomastermartini.model.admin.roleForEmail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rol según el correo y dominio reservado para administradores. */
class UserRoleTest {

    @Test
    fun correosAutorizadosSonAdminSinImportarMayusculasNiEspacios() {
        assertEquals(UserRole.ADMIN, roleForEmail("AngelCubillos@admin.com"))
        assertEquals(UserRole.ADMIN, roleForEmail("  franciscarojas@ADMIN.com "))
        assertTrue("angelcubillos@admin.com".isAdminEmail())
        assertTrue(authorizedAdminEmails.all { it == it.lowercase() })
    }

    @Test
    fun otrosCorreosSonUsuarios() {
        assertEquals(UserRole.USER, roleForEmail("hola@gmail.com"))
        assertEquals(UserRole.USER, roleForEmail("intruso@admin.com"))
        assertEquals(UserRole.USER, roleForEmail("angelcubillos@admin.cl"))
        assertFalse("".isAdminEmail())
    }

    @Test
    fun dominioReservado() {
        assertTrue("intruso@admin.com".hasReservedAdminDomain())
        assertTrue("Alguien@Admin.COM".hasReservedAdminDomain())
        assertFalse("@admin.com".hasReservedAdminDomain())
        assertFalse("hola@gmail.com".hasReservedAdminDomain())
        assertFalse("hola@subadmin.com".hasReservedAdminDomain())
    }

    @Test
    fun registroBloqueaDominioReservadoSalvoAutorizados() {
        assertNotNull(Validators.registerEmail("intruso@admin.com"))
        assertNull(Validators.registerEmail("angelcubillos@admin.com"))
        assertNull(Validators.registerEmail("hola@gmail.com"))
        // Sigue aplicando la validación normal de correo.
        assertNotNull(Validators.registerEmail("no-es-correo"))
    }
}
