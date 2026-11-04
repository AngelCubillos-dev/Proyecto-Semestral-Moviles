package com.example.proyectomastermartini.util

import java.security.MessageDigest
import java.security.SecureRandom

/** Hash SHA-256 con sal aleatoria: las contraseñas nunca se guardan en texto plano. */
object PasswordHasher {
    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest((salt + password).toByteArray(Charsets.UTF_8)).toHex()
    }

    /** Compara dos hashes en tiempo constante (evita filtrar información por el tiempo de respuesta). */
    fun matches(expectedHex: String, actualHex: String): Boolean =
        MessageDigest.isEqual(expectedHex.toByteArray(Charsets.UTF_8), actualHex.toByteArray(Charsets.UTF_8))

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
